#!/usr/bin/env python3
"""Upload symbol icons to MinIO for VTS dev environment."""
import boto3
import os
import json
from botocore.exceptions import ClientError

MINIO_URL = "http://localhost:9000"
ACCESS_KEY = "minioadmin"
SECRET_KEY = "minioadmin"
BUCKET = "trade"
ATTACH_DIR = os.path.join(os.path.dirname(__file__),
    "release-1.1.0/docker-service/docker-minio/attach")

# Mapping from DB img_url filename → source file in attach/symbol/
# Handles mismatches between DB paths and release filenames
RENAMES = {
    "BCHUSDT.png": "BCHISDT.png",   # typo in release
    "DOGEUSDT.png": "DOGEUSD.png",  # missing T in release
    "XAUUSD.png": "GOLD.png",       # gold icon renamed
    "XAGUSD.png": "SILVER.png",     # silver icon renamed
}

s3 = boto3.client(
    "s3",
    endpoint_url=MINIO_URL,
    aws_access_key_id=ACCESS_KEY,
    aws_secret_access_key=SECRET_KEY,
    region_name="us-east-1",
)

# ------------------------------------------------------------------
# Create bucket if it doesn't exist
# ------------------------------------------------------------------
try:
    s3.head_bucket(Bucket=BUCKET)
    print(f"Bucket '{BUCKET}' already exists")
except ClientError as e:
    if e.response["Error"]["Code"] == "404":
        s3.create_bucket(Bucket=BUCKET)
        print(f"Created bucket '{BUCKET}'")
    else:
        raise

# Set public-read policy so frontend can load icons without auth
policy = json.dumps({
    "Version": "2012-10-17",
    "Statement": [{
        "Effect": "Allow",
        "Principal": {"AWS": ["*"]},
        "Action": ["s3:GetObject"],
        "Resource": [
            f"arn:aws:s3:::{BUCKET}/upload/symbol/*",
            f"arn:aws:s3:::{BUCKET}/upload/datasource/*",
        ],
    }]
})
s3.put_bucket_policy(Bucket=BUCKET, Policy=policy)
print("Applied public-read policy")

# ------------------------------------------------------------------
# Upload symbol icons
# ------------------------------------------------------------------
symbol_dir = os.path.join(ATTACH_DIR, "symbol")
uploaded = 0
skipped = 0

for dest_name in sorted(os.listdir(symbol_dir)):
    src_path = os.path.join(symbol_dir, dest_name)
    dest_key = f"upload/symbol/{dest_name}"

    # Upload the file under its original name
    with open(src_path, "rb") as f:
        s3.put_object(Bucket=BUCKET, Key=dest_key, Body=f, ContentType="image/png")
    uploaded += 1

# Upload renamed versions (DB paths differ from release filenames)
for dest_name, src_name in RENAMES.items():
    src_path = os.path.join(symbol_dir, src_name)
    if os.path.exists(src_path):
        dest_key = f"upload/symbol/{dest_name}"
        with open(src_path, "rb") as f:
            s3.put_object(Bucket=BUCKET, Key=dest_key, Body=f, ContentType="image/png")
        uploaded += 1
        print(f"  Alias: {src_name} → {dest_name}")
    else:
        print(f"  WARN: source not found for {dest_name} (expected {src_name})")
        skipped += 1

print(f"\nUploaded {uploaded} symbol icons ({skipped} skipped)")

# ------------------------------------------------------------------
# Upload datasource icons
# ------------------------------------------------------------------
datasource_dir = os.path.join(ATTACH_DIR, "datasource")
if os.path.isdir(datasource_dir):
    ds_uploaded = 0
    for fname in sorted(os.listdir(datasource_dir)):
        src_path = os.path.join(datasource_dir, fname)
        dest_key = f"upload/datasource/{fname}"
        with open(src_path, "rb") as f:
            s3.put_object(Bucket=BUCKET, Key=dest_key, Body=f, ContentType="image/png")
        ds_uploaded += 1
    print(f"Uploaded {ds_uploaded} datasource icons")

print("\nDone! Verify icons at http://localhost:8080/trade/upload/symbol/EURUSD.png")
