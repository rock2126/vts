# K线数据导入工具

## 概述

完整的 MT5 K线数据导出 → 存储后端导入工作流。  
支持**所有品种**（AUDUSD、XAUUSD、BTCUSD 等）和**所有时间刻度**（1M/5M/15M/30M/1H/4H/1D/1W/1MN）。

### 支持的导入目标

| `--target` | 说明 |
|------------|------|
| `mysql` | 写入 MySQL（`market_symbol_kline`） |
| `s3` | 上传 Parquet 文件至 AWS S3 |
| `r2` | 上传 Parquet 文件至 Cloudflare R2（S3 兼容接口） |

## 文件说明

| 文件 | 说明 |
| ---- | ---- |
| `Mt5ImportAllKline.py` | 主工具（支持 MySQL / S3 / R2） |
| `Export_Metals_Commodities.mq5` | 贵金属/商品批量导出脚本 |
| `Export_Crypto.mq5` | 加密货币批量导出脚本 |
| `Export_Indices.mq5` | 股指批量导出脚本 |
| `Export_US_Stocks.mq5` | 美股批量导出脚本 |

### 现成的 4 个分类导出脚本

如果不想维护一个超长 `InpSymbols`，可以直接使用仓库里拆好的 4 个脚本：

| 脚本 | 默认品种 |
| ---- | -------- |
| `Export_Metals_Commodities.mq5` | 黄金、白银、钯金、铂金、PAX Gold、Tether Gold、原油、人民币金 |
| `Export_Crypto.mq5` | BTC、ETH、LTC、XRP、DOGE、ADA、BCH、BNB、DOT、LINK、UNI、XLM、XTZ |
| `Export_Indices.mq5` | AUS200、CNA50、DAX40、DOWJ30、EUSTX50、FR40、FTSE100、HK50、JP225、NAS100、SPX500 |
| `Export_US_Stocks.mq5` | README 中配置的 50 个美股 CFD/股票代码 |

4 个脚本的导出逻辑完全一致，只是默认 `InpSymbols` 不同。若经纪商品种名与默认值不一致，先运行 `ListAllSymbols`，再按 `all_symbols.csv` 中的真实名称修改对应脚本。

---

## 第一步：MT5 导出数据

### 使用方式

1. 打开 MetaTrader 5，点击 **工具 → MetaEditor**。
2. 在左侧"Scripts"文件夹上右键 → **新建脚本**，命名为 `MultiSymbolExporter`。
3. 粘贴以下代码并点击 **编译（Compile）**。
4. 回到 MT5 主界面，将脚本拖到任意图表运行，配置品种/周期/时间范围后执行。

### 导出脚本（MQL5）

```mql5
//+------------------------------------------------------------------+
//|                    MultiSymbol_MultiPeriod_Exporter.mq5          |
//+------------------------------------------------------------------+
#property copyright "Jong"
#property version   "2.00"
#property script_show_inputs

// 外汇(46) + 贵金属/商品(11) + 加密货币(13) + 股指(11) + 美股(50) = 131个品种
// 注意: 品种名称因经纪商而异(如部分商品/股指/股票带后缀)，无法获取数据的品种会自动跳过
// 以下为按 ListAllSymbols 导出的 all_symbols.csv 核对后的实际可用品种
input string   InpSymbols = "AUDUSD,EURUSD,GBPUSD,USDCAD,USDCHF,USDJPY,AUDCAD,AUDCHF,AUDJPY,AUDNZD,CADCHF,CADJPY,CHFJPY,EURAUD,EURCAD,EURCHF,EURGBP,EURNZD,GBPAUD,GBPCAD,GBPCHF,GBPJPY,GBPNZD,NZDCAD,NZDCHF,USDCNH,AUDSGD,CADSGD,CHFSGD,EURJPY,EURSGD,GBPSGD,NZDUSD,USDHKD,USDSGD,NZDJPY,EURNOK,EURSEK,GBPNOK,NZDSGD,SGDJPY,USDMXN,USDNOK,USDSEK,USDUSC,USDDCC,XAUUSD,XAUEUR,XAGUSD,XPDUSD,XPTUSD,PAXUSD,XAUTUSD,UKOIL,USOIL,AUS200,CNA50,DAX40,DOWJ30,EUSTX50,FR40,FTSE100,HK50,JP225,NAS100,SPX500,BTCUSD,ETHUSD,LTCUSD,XRPUSD,DOGEUSD,ADAUSD,BCHUSD,BNBUSD,DOTUSD,LNKUSD,UNIUSD,XLMUSD,XTZUSD,MSFT.NAS,NVDA.NAS,AAPL.NAS,AMZN.NAS,META.NAS,AVGO.NAS,GOOG.NAS,BRKB.NYS,TSLA.NAS,WMT.NAS,JPM.NYS,LLY.NYS,V.NYS,ORCL.NYS,NFLX.NAS,MA.NYS,XOM.NYS,COST.NAS,PG.NYS,JNJ.NYS,GOOGL.NAS,PLTR.NAS,ABBV.NYS,BAC.NYS,HD.NYS,AMD.NAS,GE.NYS,CSCO.NAS,KO.NYS,CVX.NYS,UNH.NYS,IBM.NYS,CAT.NYS,WFC.NYS,MS.NYS,MU.NAS,MRK.NYS,AXP.NYS,GS.NYS,PM.NYS,TMUS.NAS,RTX.NYS,CRM.NYS,APP.NAS,ABT.NYS,TMO.NYS,MCD.NYS,AMAT.NAS,INTC.NAS,PEP.NAS,GAUCNH,XAUCNH";
input string   InpPeriods = "1M,5M,15M,30M,1H,4H,1D,1W,1MN";        // 周期（支持: 1M,5M,15M,30M,1H,4H,1D,1W,1MN）
input datetime Start_Time = D'2024.06.23 00:00';   // 两年前
input datetime End_Time   = D'2026.06.23 00:00';   // 至今

void OnStart()
{
    string symbols[], periods[];
    int symbolCount = StringSplit(InpSymbols, ',', symbols);
    int periodCount = StringSplit(InpPeriods, ',', periods);
    if(symbolCount <= 0 || periodCount <= 0) { Print("错误: 品种或周期配置不正确"); return; }

    // 关键: 开跑前先一次性激活全部品种，让后台并行预下载历史。
    // 否则像加密/美股这类默认不在"市场报价"的品种，要等导出时才临时下载，逐个超时被跳过。
    for(int s = 0; s < symbolCount; s++) {
        string sym0 = symbols[s]; StringTrimLeft(sym0); StringTrimRight(sym0);
        SymbolSelect(sym0, true);
    }
    Print("已激活 ", symbolCount, " 个品种，等待后台预下载历史(15 秒)...");
    Sleep(15000);

    string timeRange = TimeToFileName(Start_Time) + "_" + TimeToFileName(End_Time);
    for(int s = 0; s < symbolCount; s++) {
        string sym = symbols[s]; StringTrimLeft(sym); StringTrimRight(sym);
        for(int p = 0; p < periodCount; p++) {
            string pStr = periods[p]; StringTrimLeft(pStr); StringTrimRight(pStr);
            ENUM_TIMEFRAMES tf = StringToTimeframe(pStr);
            if(tf == PERIOD_CURRENT && pStr != "CURRENT") { Print("跳过无效周期: ", pStr); continue; }
            string fileName = StringFormat("kline\\%s\\%s\\%s_%s_%s.csv", sym, pStr, sym, pStr, timeRange);
            ExportFullData(sym, tf, fileName);
        }
    }
    Print("======= 批量导出任务全部结束 =======");
}

ENUM_TIMEFRAMES StringToTimeframe(string p)
{
    if(p=="1M")  return PERIOD_M1;  if(p=="5M")  return PERIOD_M5;
    if(p=="15M") return PERIOD_M15; if(p=="30M") return PERIOD_M30;
    if(p=="1H")  return PERIOD_H1;  if(p=="4H")  return PERIOD_H4;
    if(p=="1D")  return PERIOD_D1;  if(p=="1W")  return PERIOD_W1;
    if(p=="1MN") return PERIOD_MN1;
    return PERIOD_CURRENT;
}

void ExportFullData(string symbol, ENUM_TIMEFRAMES period, string fileName)
{
    MqlRates rates[];
    ArraySetAsSeries(rates, false);

    // 1) 激活品种：默认不在"市场报价"里的(美股/加密/部分股指)必须先 select 才能取数
    if(!SymbolSelect(symbol, true)) { Print("品种不存在，跳过: ", symbol); return; }

    // 2) 历史异步下载：按"同步状态"智能等待
    //    - 取到数据 → 立即返回
    //    - 仍在与服务器同步(下载中) → 继续等，最多约 30 秒
    //    - 已同步但该范围确实无数据 → 立即跳过，不空等
    int copied = -1;
    for(int attempt = 0; attempt < 150; attempt++) {
        copied = CopyRates(symbol, period, Start_Time, End_Time, rates);
        if(copied > 0) break;
        if((bool)SeriesInfoInteger(symbol, period, SERIES_SYNCHRONIZED)) break;
        Sleep(200);
    }
    if(copied <= 0) { Print("无法获取 ", symbol, " (", EnumToString(period), ") 数据，跳过"); return; }

    // 3) 按品种实际精度输出(JPY=3、股指/加密各异)，不再写死 5 位
    int digits = (int)SymbolInfoInteger(symbol, SYMBOL_DIGITS);

    int fh = FileOpen(fileName, FILE_WRITE|FILE_CSV|FILE_ANSI, ',');
    if(fh != INVALID_HANDLE) {
        FileWrite(fh, "<DATE>","<TIME>","<OPEN>","<HIGH>","<LOW>","<CLOSE>","<TICKVOL>","<VOL>","<SPREAD>");
        for(int i = 0; i < copied; i++) {
            FileWrite(fh,
                TimeToString(rates[i].time, TIME_DATE),
                TimeToString(rates[i].time, TIME_MINUTES|TIME_SECONDS),
                DoubleToString(rates[i].open, digits), DoubleToString(rates[i].high, digits),
                DoubleToString(rates[i].low, digits),  DoubleToString(rates[i].close, digits),
                (string)rates[i].tick_volume, (string)rates[i].real_volume, (string)rates[i].spread
            );
        }
        FileClose(fh);
        Print("成功: ", fileName, " [", copied, "行]");
    }
}

string TimeToFileName(datetime dt)
{
    MqlDateTime mdt; TimeToStruct(dt, mdt);
    return StringFormat("%04d%02d%02d%02d%02d", mdt.year, mdt.mon, mdt.day, mdt.hour, mdt.min);
}
```

### 输出文件路径规则

文件统一输出到 MT5 数据目录的 `MQL5/Files/kline/<SYMBOL>/<TF>/` 下：

```
MQL5/Files/
└── kline/
    ├── AUDUSD/
    │   ├── 5M/
    │   │   └── AUDUSD_5M_202603170000_202603180000.csv
    │   └── 1H/
    │       └── AUDUSD_1H_202603170000_202603180000.csv
    └── XAUUSD/
        └── 1D/
            └── XAUUSD_1D_202602220000_202603140000.csv
```

> **MT5 数据目录位置：** 菜单 **文件 → 打开数据目录** 即可找到。  
> `FileOpen` 使用反斜杠路径，MQL5 会自动创建不存在的子目录。

---

## 排查：导出后发现品种少了？

`CopyRates` 只返回 MT5 能取到数据的品种，**取不到的会静默跳过、不报错**（编译通过 ≠ 数据导出成功）。最常见原因是**经纪商的品种名跟脚本里写的不一致**——比如黄金叫 `GOLD` 而非 `XAUUSD`，标普叫 `US500` 而非 `SPX500`，美股后缀不是 `.NAS` 等。

> 现象：导出目录里只剩外汇对，XAU / 加密货币 / 股指 / 美股 全部消失 → 基本就是名字对不上。

### 第一步：导出经纪商全部可用品种名

新建脚本 `ListAllSymbols`，编译后拖到任意图表运行，会把经纪商**所有品种名 + 描述**写到 `MQL5/Files/all_symbols.csv`：

```mql5
//+------------------------------------------------------------------+
//|                    ListAllSymbols.mq5                            |
//|  导出经纪商全部可用品种名称，用于核对 InpSymbols 配置             |
//+------------------------------------------------------------------+
#property copyright "Winston"
#property version   "1.00"

void OnStart()
{
    int total = SymbolsTotal(false);   // false = 包含未在"市场报价"窗口显示的全部品种
    int fh = FileOpen("all_symbols.csv", FILE_WRITE|FILE_CSV|FILE_ANSI, ',');
    if(fh == INVALID_HANDLE) { Print("无法创建文件"); return; }

    FileWrite(fh, "<SYMBOL>", "<DESCRIPTION>", "<PATH>");
    for(int i = 0; i < total; i++) {
        string name = SymbolName(i, false);
        FileWrite(fh,
            name,
            SymbolInfoString(name, SYMBOL_DESCRIPTION),
            SymbolInfoString(name, SYMBOL_PATH));   // 如 "Forex\EURUSD"、"Metals\GOLD"
    }
    FileClose(fh);
    Print("共 ", total, " 个品种，已写入 MQL5/Files/all_symbols.csv");
}
```

### 第二步：核对并修正 `InpSymbols`

打开 `all_symbols.csv`，按 `<PATH>` 列（如 `Metals\`、`Crypto\`、`Indices\`、`Stocks\`）找到黄金、加密货币、股指、美股的**真实名称**，再回到导出脚本把 `InpSymbols` 里对应的名字改成经纪商实际使用的写法。改完重新运行导出脚本即可。

> 提示：导出脚本已内置 `SymbolSelect(symbol, true)` + 重试等待，会自动激活未在"市场报价"中的品种并等历史下载完成。若个别品种仍取不到，多半是该品种在此账户下确实无历史数据（核对 `all_symbols.csv` 确认名称无误即可）。

---

## 第二步：导入数据

### 工具：`Mt5ImportAllKline.py`

自动从文件名解析品种（symbol）、时间刻度（timeframe）、时间范围（start/end），无需手动指定。

**安装依赖：**

```bash
# MySQL 目标
pip install pymysql

# S3 / R2 目标（Parquet 格式）
pip install boto3 pyarrow
```

---

### 导入 MySQL

#### 数据库表

所有时间刻度统一写入 **`market_symbol_kline`** 单表。MySQL 写入字段：`symbol`、`kline_time`、`kline_type`、`open`、`high`、`low`、`close`（`tick_vol`/`vol`/`spread` 仅保留在 S3/R2 Parquet 中）。

`kline_type` 字段对应关系：

| MT5 文件 tf | kline_type（写入字段） |
|------------|----------------------|
| 1M / M1 | `1min` |
| 5M / M5 | `5min` |
| 15M / M15 | `15min` |
| 30M / M30 | `30min` |
| 1H / H1 | `60min` |
| 4H / H4 | `4hour` |
| 1D / D1 | `1day` |
| 1W / W1 | `1week` |
| 1MN / MN1 | `1mon` |

#### 安全设计

- 文件名解析失败 → 直接退出，不操作数据库
- **默认 dry-run**（只打印计划），加 `--apply` 才真正写库
- 先删除范围内旧数据，校验无残留后再插入

#### 示例命令

**MT5 时间口径（常见场景）**

```bash
python3 Mt5ImportAllKline.py AUDUSD_1M_202603080000_202603120300.csv \
  --target mysql --input-time mt5 \
  --host localhost --port 3306 --user root --password '' --database trading \
  --apply
```

**UTC 时间口径**

```bash
python3 Mt5ImportAllKline.py AUDUSD_1M_202603080000_202603120300.csv \
  --target mysql --input-time utc --mt5-offset-hours 3 \
  --host localhost --port 3306 --user root --password '' --database trading \
  --apply
```

**向前多删 5 小时并取整到整点（清理历史残留）**

```bash
python3 Mt5ImportAllKline.py AUDUSD_1M_202603082125_202603120300.csv \
  --target mysql --input-time mt5 \
  --host localhost --port 3306 --user root --password '' --database trading \
  --delete-lookback-hours 5 --delete-floor-hour \
  --apply
```

---

### 导入 AWS S3

支持两种上传格式（通过 `--s3-format` 指定）：

| `--s3-format` | 说明 |
|--------------|------|
| `parquet`（默认） | Snappy 压缩，包含全部 10 列（推荐，存储效率高） |
| `csv` | UTF-8 文本，包含 header 行 |

**路径结构（按品种 → 时间刻度分层）：**
```
<prefix>/<SYMBOL>/<TF>/<SYMBOL>_<TF>_<START>_<END>.{parquet,csv}
```

所有字段：`symbol`、`kline_time`、`kline_type`、`open`、`high`、`low`、`close`、`tick_vol`、`vol`、`spread`。

```bash
python3 Mt5ImportAllKline.py AUDUSD_1H_202603080000_202603120300.csv \
  --target s3 --input-time mt5 \
  --s3-bucket my-kline-bucket \
  --s3-prefix kline \
  --aws-region us-east-1 \
  --apply
```

上传 CSV 格式：

```bash
python3 Mt5ImportAllKline.py AUDUSD_1H_202603080000_202603120300.csv \
  --target s3 --input-time mt5 \
  --s3-bucket my-kline-bucket \
  --s3-format csv \
  --aws-region us-east-1 \
  --apply
```

使用自定义 Access Key（非 IAM Role 场景）：

```bash
python3 Mt5ImportAllKline.py AUDUSD_1H_202603080000_202603120300.csv \
  --target s3 --input-time mt5 \
  --s3-bucket my-kline-bucket \
  --aws-region us-east-1 \
  --aws-access-key-id AKIAXXXXXXXX \
  --aws-secret-access-key YYYYYYYY \
  --apply
```

---

### 导入 Cloudflare R2

R2 使用 S3 兼容接口（`boto3`），需提供 Account ID 和 API Token。

**在 Cloudflare Dashboard 获取：**

1. 进入 R2 → 管理 API 令牌 → 创建令牌（读+写）
2. 获得 Access Key ID、Secret Access Key 和 Account ID

```bash
python3 Mt5ImportAllKline.py AUDUSD_1H_202603080000_202603120300.csv \
  --target r2 --input-time mt5 \
  --s3-bucket my-r2-bucket \
  --s3-prefix kline \
  --r2-account-id <ACCOUNT_ID> \
  --r2-access-key-id <ACCESS_KEY_ID> \
  --r2-secret-access-key <SECRET_ACCESS_KEY> \
  --apply
```

上传后对象路径示例：

```
# Parquet（默认）
kline/AUDUSD/1H/AUDUSD_1H_202603080000_202603120300.parquet

# 同一品种下多个时间刻度
kline/AUDUSD/1M/AUDUSD_1M_202603080000_202603120300.parquet
kline/AUDUSD/4H/AUDUSD_4H_202603080000_202603120300.parquet

# CSV
kline/AUDUSD/1H/AUDUSD_1H_202603080000_202603120300.csv
```

---

## 批量导入（全部 CSV 文件）

将 MT5 导出的 `kline/` 目录中所有文件批量导入 MySQL：

```bash
cd /path/to/kline-tools

find kline -name "*.csv" | sort | while read f; do
  python3 Mt5ImportAllKline.py "$f" \
    --target mysql --input-time mt5 \
    --host localhost --port 3306 --user root --password root --database bladex \
    --apply
done 2>&1 | grep -E "MySQL 导入完成|Error|Traceback" | tee /tmp/kline_import.log

echo "=== 导入完成 ==="
echo "成功: $(grep -c '导入完成' /tmp/kline_import.log) 个文件"
```

**验证导入结果：**

```sql
-- 查看各品种各时间刻度的数据量
SELECT symbol, kline_type, COUNT(*) AS cnt,
       MIN(FROM_UNIXTIME(kline_time/1000)) AS min_dt,
       MAX(FROM_UNIXTIME(kline_time/1000)) AS max_dt
FROM market_symbol_kline
GROUP BY symbol, kline_type
ORDER BY symbol, kline_type;

-- 汇总统计
SELECT COUNT(*) AS total_rows,
       COUNT(DISTINCT symbol) AS symbols,
       COUNT(DISTINCT kline_type) AS kline_types
FROM market_symbol_kline;
```

---

## 完整参数说明

### 通用参数

| 参数 | 必填 | 默认值 | 说明 |
|------|------|--------|------|
| `file` | ✅ | — | 导入 CSV 文件路径 |
| `--target` | ✅ | — | `mysql` / `s3` / `r2` |
| `--input-time` | ✅ | — | `mt5` 或 `utc` |
| `--mt5-offset-hours` | — | `3` | UTC→MT5 偏移小时数（仅 utc 口径时生效） |
| `--keep-m` | — | false | 保留 symbol 末尾的 `m` |
| `--apply` | — | false | 真正执行写操作（默认只 dry-run） |

### MySQL 参数

| 参数 | 必填 | 默认值 | 说明 |
|------|------|--------|------|
| `--host` | ✅（mysql） | — | 数据库主机 |
| `--port` | ✅（mysql） | — | 端口 |
| `--user` | ✅（mysql） | — | 用户名 |
| `--password` | — | `''` | 密码 |
| `--database` | ✅（mysql） | — | 库名 |
| `--delete-floor-hour` | — | false | 删除起点向下取整到整点 |
| `--delete-lookback-hours` | — | `0` | 删除起点额外向前回溯小时数 |

### S3 / R2 参数

| 参数 | 必填 | 默认值 | 说明 |
|------|------|--------|------|
| `--s3-bucket` | ✅（s3/r2） | — | Bucket 名称 |
| `--s3-prefix` | — | `kline` | 对象路径前缀 |
| `--s3-format` | — | `parquet` | 上传格式：`parquet` 或 `csv` |
| `--aws-region` | — | — | AWS 区域（s3 目标） |
| `--aws-access-key-id` | — | — | AWS Access Key（s3 目标） |
| `--aws-secret-access-key` | — | — | AWS Secret Key（s3 目标） |
| `--r2-account-id` | ✅（r2） | — | Cloudflare Account ID |
| `--r2-access-key-id` | — | — | R2 Access Key |
| `--r2-secret-access-key` | — | — | R2 Secret Key |
