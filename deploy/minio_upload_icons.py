#!/usr/bin/env python3
"""Upload bundled VTS icons to local MinIO; optionally configure default payment icons."""
import argparse
import json
import mimetypes
import os
from pathlib import Path
import re
import subprocess
from urllib.parse import urlsplit

import boto3
from botocore.config import Config
from botocore.exceptions import ClientError

ROOT = Path(__file__).resolve().parent
ATTACH_DIR = ROOT / "release-1.1.0/docker-service/docker-minio/attach"
PAYMENT_FILES = ("bank.svg", "usdt.png", "trc20.png")
RENAMES = {
    "BCHUSDT.png": "BCHISDT.png",
    "DOGEUSDT.png": "DOGEUSD.png",
    "XAUUSD.png": "GOLD.png",
    "XAGUSD.png": "SILVER.png",
}


def ensure_bucket(s3, bucket):
    try:
        s3.head_bucket(Bucket=bucket)
    except ClientError as exc:
        if exc.response["Error"]["Code"] not in ("404", "NoSuchBucket"):
            raise
        s3.create_bucket(Bucket=bucket)


def allow_icon_reads(s3, bucket):
    """Keep existing permissions and add public GET only for bundled icon objects."""
    try:
        policy = json.loads(s3.get_bucket_policy(Bucket=bucket)["Policy"])
    except ClientError as exc:
        if exc.response["Error"]["Code"] not in ("404", "NoSuchBucketPolicy"):
            raise
        policy = {"Version": "2012-10-17", "Statement": []}
    resources = [f"arn:aws:s3:::{bucket}/upload/{kind}/*" for kind in ("symbol", "datasource")]
    resources += [f"arn:aws:s3:::{bucket}/upload/payment/{name}" for name in PAYMENT_FILES]
    statement = {
        "Sid": "VtsDeployIcons",
        "Effect": "Allow",
        "Principal": {"AWS": ["*"]},
        "Action": ["s3:GetObject"],
        "Resource": resources,
    }
    # Replace only the statement owned by this script; preserve all other statements.
    policy["Statement"] = [item for item in policy.get("Statement", []) if item.get("Sid") != statement["Sid"]]
    policy["Statement"].append(statement)
    s3.put_bucket_policy(Bucket=bucket, Policy=json.dumps(policy))


def upload_file(s3, bucket, source, key):
    content_type = mimetypes.guess_type(source.name)[0] or "application/octet-stream"
    with source.open("rb") as content:
        s3.put_object(Bucket=bucket, Key=key, Body=content, ContentType=content_type)


def upload_icons(s3, bucket, attach_dir=ATTACH_DIR):
    counts = {}
    for kind in ("symbol", "datasource", "payment"):
        source_dir = attach_dir / kind
        # Payment assets are required so a partial checkout cannot silently omit them.
        if kind == "payment":
            for name in PAYMENT_FILES:
                if not (source_dir / name).is_file():
                    raise FileNotFoundError(source_dir / name)
        if not source_dir.is_dir():
            print(f"WARN: icon directory missing: {source_dir}")
            continue
        files = sorted(path for path in source_dir.iterdir() if path.is_file())
        for source in files:
            upload_file(s3, bucket, source, f"upload/{kind}/{source.name}")
        counts[kind] = len(files)
    for destination, source_name in RENAMES.items():
        source = attach_dir / "symbol" / source_name
        if source.is_file():
            upload_file(s3, bucket, source, f"upload/symbol/{destination}")
            counts["symbol"] = counts.get("symbol", 0) + 1
        else:
            print(f"WARN: alias source missing: {source}")
    return counts


def configure_payment_channels(container, database):
    if not re.fullmatch(r"[A-Za-z0-9_]+", database):
        raise ValueError("Invalid MySQL database name")
    sql = b"""
START TRANSACTION;
UPDATE payment_channel_config
SET channel_icon = 'upload/payment/trc20.png', update_time = CURRENT_TIMESTAMP
WHERE channel_no IN ('usdt_trc20', 'usdt_trc20_wd') AND is_deleted = 0
  AND (channel_icon IS NULL OR TRIM(channel_icon) = ''
       OR channel_icon = 'upload/payment/trc20-f5d541b5d824.png');
UPDATE payment_channel_config
SET channel_icon = 'upload/payment/usdt.png', update_time = CURRENT_TIMESTAMP
WHERE channel_no IN ('usdt_erc20', 'usdt_erc20_wd') AND is_deleted = 0
  AND (channel_icon IS NULL OR TRIM(channel_icon) = ''
       OR channel_icon = 'upload/payment/usdt-e65dd07e788e.png');
UPDATE payment_channel_config
SET channel_icon = 'upload/payment/bank.svg', update_time = CURRENT_TIMESTAMP
WHERE channel_no = 'bank_wire' AND is_deleted = 0
  AND (channel_icon IS NULL OR TRIM(channel_icon) = ''
       OR channel_icon = 'upload/payment/bank-6d16f7e78cb0.svg');
COMMIT;
"""
    subprocess.run(
        ["docker", "exec", "-i", container, "sh", "-c",
         'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot "$1"', "sh", database],
        input=sql, check=True,
    )
    print("Default payment channel icons configured; custom icons preserved")


def configure_upload_storage(container, database, bucket, access_key, secret_key):
    """Align only the bundled local MinIO row; do not modify custom OSS providers."""
    if not re.fullmatch(r"[A-Za-z0-9_]+", database):
        raise ValueError("Invalid MySQL database name")
    def literal(value):
        return "CONVERT(0x" + value.encode().hex() + " USING utf8mb4)"
    sql = (
        "UPDATE blade_oss SET endpoint='http://vts-minio:9000',"
        "transform_endpoint='http://localhost:8080',bucket_name=" + literal(bucket)
        + ",access_key=" + literal(access_key) + ",secret_key=" + literal(secret_key)
        + ",update_time=NOW() WHERE id=1132486733992468482 AND category=1 AND oss_code='minio'"
        " AND endpoint IN ('http://127.0.0.1:9000','http://localhost:9000','http://vts-minio:9000');"
    )
    subprocess.run(
        ["docker", "exec", "-i", container, "sh", "-c",
         'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot "$1"', "sh", database],
        input=sql.encode(), check=True, stdout=subprocess.DEVNULL,
    )
    # The OSS row is cached in Redis and in the resource process. Invalidate only this tenant's OSS entry.
    config = json.loads(subprocess.check_output(["docker", "inspect", "vts-redis"]))[0]["Config"]
    args = config.get("Cmd", [])
    redis = ["docker", "exec"]
    if "--requirepass" in args:
        redis += ["-e", "REDISCLI_AUTH=" + args[args.index("--requirepass") + 1]]
    redis += ["vts-redis", "redis-cli", "--raw"]
    subprocess.run(redis + ["DEL", "000000:blade:resource::oss:code:000000"],
                   check=True, stdout=subprocess.DEVNULL)
    subprocess.run(["docker", "restart", "blade-resource"], check=True, stdout=subprocess.DEVNULL)
    print("Local upload storage configured; blade-resource restarted to refresh its OSS client")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--configure-payment-channels", action="store_true",
                        help="Apply payment icon defaults to the local MySQL container after upload")
    parser.add_argument("--configure-upload-storage", action="store_true",
                        help="Align the bundled local OSS row with MinIO and restart blade-resource")
    parser.add_argument("--mysql-container", default="vts-mysql")
    parser.add_argument("--mysql-database", default="bladex")
    args = parser.parse_args()
    bucket = os.getenv("VTS_MINIO_BUCKET", "trade")
    endpoint = os.getenv("VTS_MINIO_URL", "http://localhost:9000")
    s3 = boto3.client(
        "s3", endpoint_url=endpoint,
        aws_access_key_id=os.getenv("VTS_MINIO_ACCESS_KEY", "minioadmin"),
        aws_secret_access_key=os.getenv("VTS_MINIO_SECRET_KEY", "minioadmin"),
        region_name="us-east-1",
        config=Config(proxies={}) if urlsplit(endpoint).hostname in ("localhost", "127.0.0.1", "::1") else None,
    )
    ensure_bucket(s3, bucket)
    counts = upload_icons(s3, bucket)
    allow_icon_reads(s3, bucket)
    print("Uploaded icons: " + json.dumps(counts, ensure_ascii=False))
    if args.configure_payment_channels:
        configure_payment_channels(args.mysql_container, args.mysql_database)
    if args.configure_upload_storage:
        configure_upload_storage(args.mysql_container, args.mysql_database, bucket,
                                 os.getenv("VTS_MINIO_ACCESS_KEY", "minioadmin"),
                                 os.getenv("VTS_MINIO_SECRET_KEY", "minioadmin"))
    print("Verify payment icons at http://localhost:8080/trade/upload/payment/bank.svg")


if __name__ == "__main__":
    main()
