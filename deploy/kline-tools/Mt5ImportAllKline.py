#!/usr/bin/env python3
"""
MT5 K线数据导入工具 —（支持所有品种、所有时间刻度）

支持导入目标：
  --target mysql   写入 MySQL（market_symbol_kline）
  --target s3      上传至 AWS S3（Parquet 格式）
  --target r2      上传至 Cloudflare R2（Parquet 格式，S3 兼容接口）

文件名格式（自动解析 symbol + timeframe + 时间范围）：
  <SYMBOL>_<TF>_<YYYYMMDDHHMM>_<YYYYMMDDHHMM>.csv

支持的 timeframe 写法（大小写均可）：
  1M/M1  →  1分钟    5M/M5  →  5分钟
  15M/M15→ 15分钟   30M/M30→ 30分钟
  1H/H1  → 60分钟    4H/H4  →240分钟    1D/D1 →1440分钟
  1W/W1  → 10080分钟  1MN/MN1→43200分钟

时间口径（--input-time）：
  mt5 : 文件时间 = MT5 显示时间（墙上时间），直接存储
  utc : 文件时间 = UTC，自动 +mt5-offset-hours 转成 MT5 墙上时间

安全设计：
  - 文件名解析失败 → 直接退出，不操作任何后端
  - 默认 dry-run，加 --apply 才真正写入
  - MySQL：导入前先删除范围内旧数据，校验无残留后再插入

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
用法示例

▶ MySQL（常见场景）
  python Mt5ImportAllKline.py AUDUSD_1M_202603080000_202603120300.csv \\
    --target mysql --input-time mt5 \\
    --host localhost --port 3306 --user root --password '' --database trading \\
    --apply

▶ MySQL（UTC 文件 + 清理残留）
  python Mt5ImportAllKline.py AUDUSD_1M_202603082125_202603120300.csv \\
    --target mysql --input-time utc --mt5-offset-hours 3 \\
    --host localhost --port 3306 --user root --password '' --database trading \\
    --delete-lookback-hours 5 --delete-floor-hour \\
    --apply

▶ AWS S3
  python Mt5ImportAllKline.py AUDUSD_1H_202603080000_202603120300.csv \\
    --target s3 --input-time mt5 \\
    --s3-bucket my-kline-bucket --s3-prefix kline \\
    --aws-region us-east-1 \\
    --apply

▶ Cloudflare R2
  python Mt5ImportAllKline.py AUDUSD_1H_202603080000_202603120300.csv \\
    --target r2 --input-time mt5 \\
    --s3-bucket my-r2-bucket --s3-prefix kline \\
    --r2-account-id <ACCOUNT_ID> \\
    --r2-access-key-id <ACCESS_KEY> \\
    --r2-secret-access-key <SECRET_KEY> \\
    --apply

S3/R2 上传路径规则：
  <prefix>/symbol=<SYMBOL>/timeframe=<TF>/
      <SYMBOL>_<TF>_<START>_<END>.parquet
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
"""

from typing import List, Optional, Tuple

import argparse
import datetime
import io
import os
import re
import sys

# ---------------------------------------------------------------------------
# 常量
# ---------------------------------------------------------------------------

BATCH_SIZE = 1000

# MT5 文件名 tf 标识 → kline_type 字符串（与 KlineTypeEnum.code 一致）
TIMEFRAME_MAP: dict = {
    "M1":  "1min",  "1M":  "1min",
    "M5":  "5min",  "5M":  "5min",
    "M15": "15min", "15M": "15min",
    "M30": "30min", "30M": "30min",
    "H1":  "60min", "1H":  "60min",
    "H4":  "4hour", "4H":  "4hour",
    "D1":  "1day",  "1D":  "1day",
    "W1":  "1week", "1W":  "1week",
    "MN1": "1mon",  "1MN": "1mon",
}

# 支持 symbol 中含点号（如 BTCUSD.m）
# 注意：较长的 tf 字符串（MN1/1MN/M15/M30）必须排在短串（M1/1M）之前，防止歧义
FILENAME_RE = re.compile(
    r"^(?P<symbol>[A-Za-z0-9.]+)_"
    r"(?P<tf>(?:MN1|1MN|M15|15M|M30|30M|M1|1M|M5|5M|H4|4H|H1|1H|D1|1D|W1|1W))_"
    r"(?P<start>\d{12})_(?P<end>\d{12})\.[^.]+$",
    re.IGNORECASE,
)

# ---------------------------------------------------------------------------
# 工具函数
# ---------------------------------------------------------------------------

def parse_yyyymmddhhmm(s: str) -> datetime.datetime:
    return datetime.datetime.strptime(s, "%Y%m%d%H%M")


def to_epoch_ms_wall_clock(dt: datetime.datetime) -> int:
    """naive datetime → epoch ms（把 dt 当成 UTC 墙上时间计算）"""
    return int(dt.replace(tzinfo=datetime.timezone.utc).timestamp() * 1000)


def parse_filename_metadata(filename: str, keep_m: bool) -> Tuple[str, str, str, datetime.datetime, datetime.datetime]:
    """
    从文件名解析 symbol、kline_type（如 "1min"）、tf_tag（原始字符串如 "1M"）、start/end datetime。
    返回: (symbol, kline_type, tf_tag, start_dt, end_dt)
    """
    base = os.path.basename(filename)
    m = FILENAME_RE.match(base)
    if not m:
        raise ValueError(f"文件名不符合预期格式: {base}")

    symbol = m.group("symbol")
    if not keep_m and symbol.lower().endswith(".m"):
        symbol = symbol[:-2]

    tf_tag = m.group("tf").upper()
    kline_type = TIMEFRAME_MAP.get(tf_tag)
    if kline_type is None:
        raise ValueError(f"不支持的 timeframe: {tf_tag}")

    start_dt = parse_yyyymmddhhmm(m.group("start"))
    end_dt = parse_yyyymmddhhmm(m.group("end"))
    if end_dt <= start_dt:
        raise ValueError(f"end 必须大于 start: start={start_dt}, end={end_dt}")

    return symbol, kline_type, tf_tag, start_dt, end_dt


TABLE_NAME = "market_symbol_kline"


def parse_line_fields(line: str) -> Optional[Tuple[str, str, float, float, float, float, int, int, int]]:
    """
    解析一行 MT5 导出数据（支持制表符或逗号分隔）。
    期望 9 列：date, time, open, high, low, close, tickvol, vol, spread
    """
    sep = "\t" if "\t" in line else ","
    parts = [p.strip() for p in line.split(sep)]
    if len(parts) != 9:
        return None
    date_str, time_str = parts[0], parts[1]
    try:
        open_val    = float(parts[2])
        high_val    = float(parts[3])
        low_val     = float(parts[4])
        close_val   = float(parts[5])
        tickvol_val = int(float(parts[6]))
        vol_val     = int(float(parts[7]))
        spread_val  = int(float(parts[8]))
    except Exception:
        return None
    return date_str, time_str, open_val, high_val, low_val, close_val, tickvol_val, vol_val, spread_val


def to_db_ts_ms(date_str: str, time_str: str, input_time: str, mt5_offset_hours: int) -> int:
    """
    文件行时间 → DB 存储的 ts(ms)。
    DB 约定：ts 按"MT5 显示时间的墙上时间口径"存储 epoch ms。
    """
    dt_str = f"{date_str.replace('.', '-')} {time_str}"
    dt = datetime.datetime.strptime(dt_str, "%Y-%m-%d %H:%M:%S")
    if input_time == "utc":
        dt = dt + datetime.timedelta(hours=mt5_offset_hours)
    elif input_time != "mt5":
        raise ValueError(f"unsupported input_time: {input_time}")
    return to_epoch_ms_wall_clock(dt)


def scan_file_ts_range(
    filename: str, input_time: str, mt5_offset_hours: int
) -> Tuple[Optional[int], Optional[int], int, int]:
    """扫描文件，返回 (min_ts, max_ts, parsed_rows, skipped_rows)"""
    min_ts: Optional[int] = None
    max_ts: Optional[int] = None
    parsed_rows = 0
    skipped_rows = 0

    with open_csv(filename) as f:
        f.readline()  # 跳过表头
        for raw in f:
            line = raw.strip()
            if not line:
                continue
            parsed = parse_line_fields(line)
            if parsed is None:
                skipped_rows += 1
                continue
            date_str, time_str = parsed[0], parsed[1]
            try:
                ts_ms = to_db_ts_ms(date_str, time_str, input_time, mt5_offset_hours)
            except Exception:
                skipped_rows += 1
                continue
            parsed_rows += 1
            if min_ts is None or ts_ms < min_ts:
                min_ts = ts_ms
            if max_ts is None or ts_ms > max_ts:
                max_ts = ts_ms

    return min_ts, max_ts, parsed_rows, skipped_rows


def floor_ts_to_hour(ts_ms: int) -> int:
    """ts(ms) 向下取整到整点"""
    hour_ms = 60 * 60 * 1000
    return (ts_ms // hour_ms) * hour_ms


def open_csv(filename: str):
    """
    打开 MT5 导出 CSV，自动处理编码。
    MQL5 脚本用 FILE_ANSI 写出（Windows 下为 cp1252），也兼容 utf-8 带 BOM 的情况。
    """
    for enc in ("utf-8-sig", "utf-8", "cp1252", "latin-1"):
        try:
            f = open(filename, "r", encoding=enc, errors="strict")
            f.read(1)           # 触发解码，若编码错误立刻抛出
            f.seek(0)
            return f
        except (UnicodeDecodeError, LookupError):
            continue
    # 最终兜底：忽略解码错误
    return open(filename, "r", encoding="utf-8", errors="replace")


def load_rows(
    filename: str, input_time: str, mt5_offset_hours: int,
    symbol: str, kline_type: str, file_min_ts: int, file_max_ts: int
) -> List[Tuple]:
    """读取文件，返回所有有效行的元组列表
    元组内容: (symbol, kline_time, kline_type, open, high, low, close, tick_vol, vol, spread)
    """
    rows = []
    with open_csv(filename) as f:
        f.readline()
        for raw in f:
            line = raw.strip()
            if not line:
                continue
            parsed = parse_line_fields(line)
            if parsed is None:
                continue
            date_str, time_str, open_val, high_val, low_val, close_val, tickvol_val, vol_val, spread_val = parsed
            try:
                ts_ms = to_db_ts_ms(date_str, time_str, input_time, mt5_offset_hours)
            except Exception:
                continue
            if ts_ms < file_min_ts or ts_ms > file_max_ts:
                continue
            rows.append((symbol, ts_ms, kline_type, open_val, high_val, low_val, close_val, tickvol_val, vol_val, spread_val))
    return rows


# ---------------------------------------------------------------------------
# MySQL 导入
# ---------------------------------------------------------------------------

def import_mysql(args, symbol: str, kline_type: str, file_min_ts: int, file_max_ts: int,
                 delete_start_ts: int, delete_end_ts: int, filename: str) -> int:
    import pymysql

    connection = pymysql.connect(
        host=args.host,
        port=args.port,
        user=args.user,
        password=args.password,
        database=args.database,
        charset="utf8mb4",
        autocommit=False,
    )
    try:
        cursor = connection.cursor()

        # 1. 删除旧数据
        cursor.execute(
            "DELETE FROM market_symbol_kline WHERE symbol=%s AND kline_type=%s AND kline_time >= %s AND kline_time <= %s",
            (symbol, kline_type, delete_start_ts, delete_end_ts),
        )
        deleted = cursor.rowcount
        connection.commit()
        print(f"已删除旧数据行数: {deleted}")

        # 2. 校验无残留
        cursor.execute(
            "SELECT COUNT(*) FROM market_symbol_kline WHERE symbol=%s AND kline_type=%s AND kline_time >= %s AND kline_time <= %s",
            (symbol, kline_type, delete_start_ts, delete_end_ts),
        )
        remain = cursor.fetchone()[0]
        print(f"删除后范围内残留行数: {remain}")
        if remain != 0:
            print("范围内仍有残留数据，已停止导入。请排查 symbol/kline_type 是否正确。", file=sys.stderr)
            return 2

        # 3. 批量插入
        insert_sql = """
INSERT INTO market_symbol_kline
  (symbol, kline_time, kline_type, open, high, low, close)
VALUES (%s, %s, %s, %s, %s, %s, %s)
ON DUPLICATE KEY UPDATE
  open=VALUES(open), high=VALUES(high), low=VALUES(low), close=VALUES(close)
"""
        rows = load_rows(filename, args.input_time, args.mt5_offset_hours,
                         symbol, kline_type, file_min_ts, file_max_ts)
        # MySQL schema only has 7 columns (no vol/tick_vol/spread)
        mysql_rows = [r[:7] for r in rows]
        total = 0
        for i in range(0, len(mysql_rows), BATCH_SIZE):
            batch = mysql_rows[i:i + BATCH_SIZE]
            cursor.executemany(insert_sql, batch)
            connection.commit()
            total += len(batch)

        print(f"MySQL 导入完成: rows={total}, table=market_symbol_kline, kline_type={kline_type}, (vol/tick_vol/spread 仅存储于 S3/R2)")
        return 0
    finally:
        connection.close()


# ---------------------------------------------------------------------------
# S3 / R2 导入（Parquet 或 CSV 格式）
# ---------------------------------------------------------------------------

def import_s3_r2(args, symbol: str, kline_type: str, tf_tag: str,
                 file_min_ts: int, file_max_ts: int, filename: str,
                 start_tag: str, end_tag: str) -> int:
    fmt = getattr(args, "s3_format", "parquet")

    rows = load_rows(filename, args.input_time, args.mt5_offset_hours,
                     symbol, kline_type, file_min_ts, file_max_ts)
    if not rows:
        print("没有有效数据行，跳过上传。", file=sys.stderr)
        return 2

    col_names = ["symbol", "kline_time", "kline_type", "open", "high", "low", "close", "tick_vol", "vol", "spread"]

    if fmt == "parquet":
        try:
            import boto3
            import pyarrow as pa
            import pyarrow.parquet as pq
        except ImportError as e:
            print(f"缺少依赖: {e}\n请执行: pip install boto3 pyarrow", file=sys.stderr)
            return 2

        # 构建 Arrow Table：包含所有字段（含 tick_vol/vol/spread，MySQL 中无这些列）
        table = pa.table({
            col: [r[i] for r in rows]
            for i, col in enumerate(col_names)
        })
        buf = io.BytesIO()
        pq.write_table(table, buf, compression="snappy")
        buf.seek(0)
        upload_bytes = buf.getvalue()
        ext = "parquet"
        content_type = "application/octet-stream"
    else:
        # CSV 格式
        try:
            import boto3
        except ImportError as e:
            print(f"缺少依赖: {e}\n请执行: pip install boto3", file=sys.stderr)
            return 2

        import csv
        buf = io.StringIO()
        writer = csv.writer(buf)
        writer.writerow(col_names)
        writer.writerows(rows)
        upload_bytes = buf.getvalue().encode("utf-8")
        ext = "csv"
        content_type = "text/csv; charset=utf-8"

    # S3 key 路径: <prefix>/<SYMBOL>/<TF>/<file>.<ext>
    prefix = args.s3_prefix.rstrip("/")
    object_key = f"{prefix}/{symbol}/{tf_tag}/{symbol}_{tf_tag}_{start_tag}_{end_tag}.{ext}"

    # 构建 boto3 client
    if args.target == "r2":
        endpoint_url = f"https://{args.r2_account_id}.r2.cloudflarestorage.com"
        s3_client = boto3.client(
            "s3",
            endpoint_url=endpoint_url,
            aws_access_key_id=args.r2_access_key_id,
            aws_secret_access_key=args.r2_secret_access_key,
            region_name="auto",
        )
    else:
        # AWS S3
        kwargs = {}
        if args.aws_region:
            kwargs["region_name"] = args.aws_region
        if args.aws_access_key_id:
            kwargs["aws_access_key_id"] = args.aws_access_key_id
        if args.aws_secret_access_key:
            kwargs["aws_secret_access_key"] = args.aws_secret_access_key
        s3_client = boto3.client("s3", **kwargs)

    print(f"上传至 s3://{args.s3_bucket}/{object_key}  ({len(upload_bytes):,} bytes, {len(rows)} rows)")
    s3_client.put_object(
        Bucket=args.s3_bucket,
        Key=object_key,
        Body=upload_bytes,
        ContentType=content_type,
    )
    print(f"上传完成")
    return 0


# ---------------------------------------------------------------------------
# 主流程
# ---------------------------------------------------------------------------

def main() -> int:
    parser = argparse.ArgumentParser(
        description="MT5 K线数据导入工具 — MySQL / S3 / Cloudflare R2",
        formatter_class=argparse.RawDescriptionHelpFormatter,
    )
    parser.add_argument("file", help="导入 CSV 文件路径")
    parser.add_argument("--keep-m", action="store_true", help='保留 symbol 末尾的 "m"（默认移除）')
    parser.add_argument("--apply", action="store_true", help="真正执行写入（默认仅 dry-run）")
    parser.add_argument(
        "--target", required=True, choices=["mysql", "s3", "r2"],
        help="导入目标：mysql / s3 / r2",
    )
    parser.add_argument(
        "--input-time", required=True, choices=["mt5", "utc"],
        help="文件时间口径：mt5=MT5显示时间；utc=UTC时间",
    )
    parser.add_argument(
        "--mt5-offset-hours", type=int, default=3,
        help="UTC→MT5 偏移小时数（默认3）。仅 --input-time=utc 时生效",
    )

    # MySQL 参数
    mysql_grp = parser.add_argument_group("MySQL 参数（--target mysql）")
    mysql_grp.add_argument("--host")
    mysql_grp.add_argument("--port", type=int)
    mysql_grp.add_argument("--user")
    mysql_grp.add_argument("--password", default="")
    mysql_grp.add_argument("--database")
    mysql_grp.add_argument(
        "--delete-floor-hour", action="store_true",
        help="删除起点向下取整到整点（清理起点前残留旧数据）",
    )
    mysql_grp.add_argument(
        "--delete-lookback-hours", type=int, default=0,
        help="删除起点额外向前回溯小时数（默认0）",
    )

    # S3 / R2 公共参数
    s3_grp = parser.add_argument_group("S3 / R2 公共参数（--target s3 或 r2）")
    s3_grp.add_argument("--s3-bucket", help="Bucket 名称")
    s3_grp.add_argument("--s3-prefix", default="kline", help="对象路径前缀（默认 kline）")
    s3_grp.add_argument(
        "--s3-format", choices=["parquet", "csv"], default="parquet",
        help="上传文件格式：parquet（默认，Snappy压缩）或 csv",
    )

    # AWS S3 专属
    aws_grp = parser.add_argument_group("AWS S3 参数（--target s3）")
    aws_grp.add_argument("--aws-region", default="")
    aws_grp.add_argument("--aws-access-key-id", default="")
    aws_grp.add_argument("--aws-secret-access-key", default="")

    # Cloudflare R2 专属
    r2_grp = parser.add_argument_group("Cloudflare R2 参数（--target r2）")
    r2_grp.add_argument("--r2-account-id", default="")
    r2_grp.add_argument("--r2-access-key-id", default="")
    r2_grp.add_argument("--r2-secret-access-key", default="")

    args = parser.parse_args()

    # ---- 参数校验 ----
    filename = args.file
    if not os.path.exists(filename):
        print(f"文件不存在: {filename}", file=sys.stderr)
        return 2

    if args.target == "mysql":
        for f in ("host", "port", "user", "database"):
            if not getattr(args, f):
                print(f"--target mysql 需要提供 --{f.replace('_','-')}", file=sys.stderr)
                return 2
    else:
        if not args.s3_bucket:
            print(f"--target {args.target} 需要提供 --s3-bucket", file=sys.stderr)
            return 2
        if args.target == "r2" and not args.r2_account_id:
            print("--target r2 需要提供 --r2-account-id", file=sys.stderr)
            return 2

    try:
        symbol, kline_type, tf_tag, start_dt, end_dt = parse_filename_metadata(filename, keep_m=args.keep_m)
    except Exception as e:
        print(f"文件名解析失败，终止执行：{e}", file=sys.stderr)
        return 2

    start_ms  = to_epoch_ms_wall_clock(start_dt)
    end_ms    = to_epoch_ms_wall_clock(end_dt)
    start_tag = start_dt.strftime("%Y%m%d%H%M")
    end_tag   = end_dt.strftime("%Y%m%d%H%M")

    file_min_ts, file_max_ts, file_parsed_rows, file_skipped_rows = scan_file_ts_range(
        filename, input_time=args.input_time, mt5_offset_hours=args.mt5_offset_hours
    )

    # ---- 打印计划 ----
    print("=== 导入计划 ===")
    print(f"file       : {os.path.basename(filename)}")
    print(f"symbol     : {symbol}")
    print(f"kline_type : {kline_type} (tf={tf_tag})")
    print(f"target     : {args.target}")
    if args.target == "mysql":
        print(f"table      : market_symbol_kline")
    else:
        prefix = args.s3_prefix.rstrip("/")
        print(f"s3 path    : s3://{args.s3_bucket}/{prefix}/symbol={symbol}/timeframe={tf_tag}/")
    print(f"input_time : {args.input_time} (mt5_offset_hours={args.mt5_offset_hours})")
    print(f"filename dt: [{start_dt}, {end_dt})")
    print(f"scan rows  : parsed={file_parsed_rows}, skipped={file_skipped_rows}")

    if file_min_ts is None or file_max_ts is None:
        print("文件内容未解析到任何有效数据行：不执行导入。", file=sys.stderr)
        return 2

    print(f"file ts    : [{file_min_ts}, {file_max_ts}]")
    if file_min_ts < start_ms or file_max_ts >= end_ms:
        print("注意：文件内容时间范围与文件名时间范围不一致，请确认文件名是否准确。")

    delete_start_ts = 0
    delete_end_ts = 0
    if args.target == "mysql":
        lookback_ms = max(0, args.delete_lookback_hours) * 60 * 60 * 1000
        delete_start_base = file_min_ts - lookback_ms
        delete_start_ts   = floor_ts_to_hour(delete_start_base) if args.delete_floor_hour else delete_start_base
        delete_end_ts     = file_max_ts
        if args.delete_floor_hour or args.delete_lookback_hours:
            def ts_to_dt(ts: int) -> datetime.datetime:
                return datetime.datetime.fromtimestamp(ts / 1000, tz=datetime.timezone.utc).replace(tzinfo=None)
            print(f"delete ts  : [{delete_start_ts}, {delete_end_ts}]")
            print(f"delete dt  : [{ts_to_dt(delete_start_ts)}, {ts_to_dt(delete_end_ts)}]")
            if args.delete_lookback_hours:
                print(f"delete note: 已向前回溯 {args.delete_lookback_hours} 小时")

    if not args.apply:
        print("dry-run：未执行任何写操作。若确认无误，请加 --apply")
        return 0

    # ---- 执行导入 ----
    if args.target == "mysql":
        return import_mysql(
            args, symbol, kline_type, file_min_ts, file_max_ts,
            delete_start_ts, delete_end_ts, filename
        )
    else:
        return import_s3_r2(
            args, symbol, kline_type, tf_tag,
            file_min_ts, file_max_ts, filename,
            start_tag, end_tag
        )


if __name__ == "__main__":
    raise SystemExit(main())
