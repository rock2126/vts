#!/usr/bin/env python3
"""Versioned MySQL bootstrap and a credential-safe comparison against OrbStack."""
import argparse
import decimal
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
POLICY = json.loads((HERE / "policy.json").read_text())
DATABASES = POLICY["databases"]


def ident(value):
    return "`" + value.replace("`", "``") + "`"


def literal(value):
    if value is None:
        return "NULL"
    if isinstance(value, bool):
        return "1" if value else "0"
    if isinstance(value, (int, decimal.Decimal)):
        return str(value)
    # All generated SQL sets NO_BACKSLASH_ESCAPES. No shell interpolation is used.
    return "'" + str(value).replace("'", "''") + "'"


def digest(value):
    data = json.dumps(value, ensure_ascii=False, sort_keys=True, default=str, separators=(",", ":"))
    return hashlib.sha256(data.encode()).hexdigest()


def mysql(container, text):
    command = ["docker", "exec", "-i", container, "sh", "-c",
               'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot --default-character-set=utf8mb4 --batch --raw --skip-column-names']
    result = subprocess.run(command, input="SET time_zone='+00:00';\n" + text, text=True, capture_output=True)
    if result.returncode:
        # MySQL syntax errors can include statement fragments containing injected credentials.
        code = re.search(r"ERROR (\d+) \(([^)]+)\)", result.stderr)
        raise RuntimeError("MySQL operation failed: " + (code.group(0) if code else "connection/process error"))
    return result.stdout


def query(container, statement):
    return [json.loads(line, parse_float=decimal.Decimal) for line in mysql(container, statement).splitlines() if line]


def metadata(container):
    schemas = ",".join(literal(x) for x in DATABASES)
    columns = query(container, f"SELECT JSON_ARRAY(TABLE_SCHEMA,TABLE_NAME,COLUMN_NAME,COLUMN_TYPE,IS_NULLABLE,COLUMN_DEFAULT,EXTRA,COLLATION_NAME,GENERATION_EXPRESSION,COLUMN_COMMENT) FROM information_schema.columns WHERE TABLE_SCHEMA IN ({schemas}) AND TABLE_NAME NOT LIKE 'vts_deploy_%' ORDER BY TABLE_SCHEMA,TABLE_NAME,ORDINAL_POSITION")
    indexes = query(container, f"SELECT JSON_ARRAY(TABLE_SCHEMA,TABLE_NAME,INDEX_NAME,NON_UNIQUE,SEQ_IN_INDEX,COLUMN_NAME,COLLATION,SUB_PART,INDEX_TYPE) FROM information_schema.statistics WHERE TABLE_SCHEMA IN ({schemas}) AND TABLE_NAME NOT LIKE 'vts_deploy_%' ORDER BY TABLE_SCHEMA,TABLE_NAME,INDEX_NAME,SEQ_IN_INDEX")
    objects = query(container, f"SELECT JSON_ARRAY(TABLE_SCHEMA,TABLE_NAME,TABLE_TYPE,ENGINE,TABLE_COLLATION) FROM information_schema.tables WHERE TABLE_SCHEMA IN ({schemas}) AND TABLE_NAME NOT LIKE 'vts_deploy_%' ORDER BY TABLE_SCHEMA,TABLE_NAME")
    foreign_keys = query(container, f"SELECT JSON_ARRAY(CONSTRAINT_SCHEMA,TABLE_NAME,CONSTRAINT_NAME,COLUMN_NAME,ORDINAL_POSITION,REFERENCED_TABLE_SCHEMA,REFERENCED_TABLE_NAME,REFERENCED_COLUMN_NAME) FROM information_schema.key_column_usage WHERE CONSTRAINT_SCHEMA IN ({schemas}) AND REFERENCED_TABLE_NAME IS NOT NULL ORDER BY CONSTRAINT_SCHEMA,TABLE_NAME,CONSTRAINT_NAME,ORDINAL_POSITION")
    views = query(container, f"SELECT JSON_ARRAY(TABLE_SCHEMA,TABLE_NAME,VIEW_DEFINITION,CHECK_OPTION,IS_UPDATABLE) FROM information_schema.views WHERE TABLE_SCHEMA IN ({schemas}) ORDER BY TABLE_SCHEMA,TABLE_NAME")
    return {"objects": objects, "columns": columns, "indexes": indexes, "foreign_keys": foreign_keys, "views": views}


def private(table, column, row):
    if column not in POLICY["private_columns"].get(table, []):
        return False
    if table == "bladex.blade_param":
        return bool(re.search(r"secret|token|password|salt|sign|private|access.?key", str(row.get("param_key", "")), re.I))
    return True


def seed_rows(container, schema, allow_missing=False):
    result = {}
    for database, tables in POLICY["seed_tables"].items():
        for table in sorted(tables):
            key = database + "." + table
            cols = [r[2] for r in schema["columns"] if r[:2] == [database, table]]
            if not cols:
                if allow_missing:
                    continue
                raise RuntimeError("Seed policy references missing table: " + key)
            condition = POLICY.get("seed_filters", {}).get(key, "1=1")
            values = query(container, "SELECT JSON_ARRAY(" + ",".join(ident(c) for c in cols) + ") FROM "
                           + ident(database) + "." + ident(table) + " WHERE " + condition)
            rows = [dict(zip(cols, row)) for row in values]
            rows.sort(key=lambda row: json.dumps(row, sort_keys=True, default=str))
            result[key] = (cols, rows)
    return result


def normalized(key, rows):
    result = []
    for source in rows:
        row = dict(source)
        for col, value in POLICY.get("reset_columns", {}).get(key, {}).items():
            if col in row:
                row[col] = value
        for col in row:
            if private(key, col, source):
                row[col] = "<runtime-private>"
        result.append(row)
    return sorted(result, key=lambda row: json.dumps(row, sort_keys=True, default=str))


def schema_check_sql(schema):
    """Read-only MySQL 8 compatibility check, usable by the external production client."""
    specs = [
        ("objects", "tables", ["TABLE_SCHEMA", "TABLE_NAME", "TABLE_TYPE", "ENGINE", "TABLE_COLLATION"],
         ["VARCHAR(64)", "VARCHAR(64)", "VARCHAR(32)", "VARCHAR(64)", "VARCHAR(64)"], 2),
        ("columns", "columns", ["TABLE_SCHEMA", "TABLE_NAME", "COLUMN_NAME", "COLUMN_TYPE", "IS_NULLABLE", "COLUMN_DEFAULT", "EXTRA", "COLLATION_NAME", "GENERATION_EXPRESSION"],
         ["VARCHAR(64)", "VARCHAR(64)", "VARCHAR(64)", "TEXT", "VARCHAR(3)", "TEXT", "TEXT", "VARCHAR(64)", "TEXT"], 3),
        ("indexes", "statistics", ["TABLE_SCHEMA", "TABLE_NAME", "INDEX_NAME", "NON_UNIQUE", "SEQ_IN_INDEX", "COLUMN_NAME", "COLLATION", "SUB_PART", "INDEX_TYPE"],
         ["VARCHAR(64)", "VARCHAR(64)", "VARCHAR(64)", "INT", "INT", "VARCHAR(64)", "VARCHAR(1)", "INT", "VARCHAR(32)"], 5),
        ("foreign_keys", "key_column_usage", ["CONSTRAINT_SCHEMA", "TABLE_NAME", "CONSTRAINT_NAME", "COLUMN_NAME", "ORDINAL_POSITION", "REFERENCED_TABLE_SCHEMA", "REFERENCED_TABLE_NAME", "REFERENCED_COLUMN_NAME"],
         ["VARCHAR(64)"] * 4 + ["INT"] + ["VARCHAR(64)"] * 3, 5),
        ("views", "views", ["TABLE_SCHEMA", "TABLE_NAME", "VIEW_DEFINITION", "CHECK_OPTION", "IS_UPDATABLE"],
         ["VARCHAR(64)", "VARCHAR(64)", "LONGTEXT", "VARCHAR(32)", "VARCHAR(3)"], 2),
    ]
    parts = []
    for name, catalog, columns, types, identity in specs:
        rows = [r[:len(columns)] for r in schema[name]]
        payload = literal(json.dumps(rows, ensure_ascii=False, default=str))
        definitions = ",".join(ident(c) + " " + t + " PATH '$[" + str(i) + "]' NULL ON EMPTY"
                               for i, (c, t) in enumerate(zip(columns, types)))
        join = " AND ".join("a." + ident(c) + " <=> e." + ident(c) for c in columns[:identity])
        mismatch = " OR ".join("NOT (a." + ident(c) + " <=> e." + ident(c) + ")" for c in columns[identity:])
        parts.append("(SELECT COUNT(*) FROM JSON_TABLE(" + payload + ",'$[*]' COLUMNS(" + definitions
                     + ")) e LEFT JOIN information_schema." + catalog + " a ON " + join
                     + " WHERE a." + ident(columns[0]) + " IS NULL OR " + mismatch + ")")
    return ("-- Required baseline objects only; additional production fields are preserved.\n"
            "SET NAMES utf8mb4; SET SESSION sql_mode='NO_BACKSLASH_ESCAPES';\nSELECT "
            + " +\n".join(parts) + ";\n")


def snapshot(container, version):
    if not version or not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9._-]{0,127}", version):
        raise RuntimeError("snapshot requires --baseline-version with an explicit new version")
    previous = HERE / "baseline/manifest.json"
    if previous.exists() and json.loads(previous.read_text())["baseline"] == version:
        raise RuntimeError("Baseline version already exists; choose a new version and review the upgrade path")
    schema = metadata(container)
    schemas = ",".join(literal(x) for x in DATABASES)
    for catalog, schema_column in [("routines", "ROUTINE_SCHEMA"), ("triggers", "TRIGGER_SCHEMA"), ("events", "EVENT_SCHEMA")]:
        if query(container, f"SELECT JSON_ARRAY(COUNT(*)) FROM information_schema.{catalog} WHERE {schema_column} IN ({schemas})")[0][0]:
            raise RuntimeError("Stored " + catalog + " require an explicit export policy before snapshotting")
    known = {(db, table) for group in [POLICY["seed_tables"], POLICY["runtime_tables"]]
             for db, tables in group.items() for table in tables}
    unknown = [(db, table) for db, table, _, _, _ in schema["objects"] if (db, table) not in known]
    if unknown:
        raise RuntimeError("Unclassified database objects: update policy.json before exporting: " + str(unknown))
    baseline = HERE / "baseline"
    baseline.mkdir(exist_ok=True)
    databases = []
    ddl = ["-- OrbStack schema baseline. No business rows or credentials.",
           "SET NAMES utf8mb4; SET FOREIGN_KEY_CHECKS=0;"]
    for database in DATABASES:
        command = ["docker", "exec", container, "sh", "-c",
                   'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysqldump -uroot --no-data --skip-comments --skip-add-drop-table --no-tablespaces --set-gtid-purged=OFF --databases ' + database]
        result = subprocess.run(command, capture_output=True, text=True)
        if result.returncode:
            raise RuntimeError("Schema-only export failed")
        raw = re.sub(r" AUTO_INCREMENT=\d+", "", result.stdout)
        raw = re.sub(r"DEFINER=`[^`]*`@`[^`]*`\s*", "", raw)
        create = re.search(r"CREATE DATABASE.*?;", raw)
        databases.append(create.group(0))
        ddl += [create.group(0), "USE " + ident(database) + ";"]
        tables = re.findall(r"CREATE TABLE `[^`]+` \(.*?\n\) ENGINE=[^\n]*;", raw, re.S)
        ddl += [sql.replace("CREATE TABLE ", "CREATE TABLE IF NOT EXISTS ", 1) for sql in tables]
        view_charsets = {name: (charset, collation) for name, charset, collation in query(
            container, "SELECT JSON_ARRAY(TABLE_NAME,CHARACTER_SET_CLIENT,COLLATION_CONNECTION) "
                       "FROM information_schema.views WHERE TABLE_SCHEMA=" + literal(database))}
        for view in re.findall(r"/\*!50001 VIEW (.*?) \*/;", raw, re.S):
            view_name = re.match(r"`((?:``|[^`])+)`", view).group(1).replace("``", "`")
            charset, collation = view_charsets[view_name]
            ddl.append("SET NAMES " + literal(charset) + " COLLATE " + literal(collation) + ";")
            ddl.append("CREATE OR REPLACE SQL SECURITY INVOKER VIEW " + view + ";")
    ddl.append("SET FOREIGN_KEY_CHECKS=1;\n")
    (baseline / "00-databases.sql").write_text("\n".join(databases)+"\n")
    (baseline / "10-schema.sql").write_text("\n\n".join(ddl))
    seeds = seed_rows(container, schema)
    sql = ["-- Current OrbStack configuration snapshot. Private values are supplied per deployment.",
           "SET NAMES utf8mb4; SET time_zone='+00:00'; SET SESSION sql_mode='STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION,NO_AUTO_VALUE_ON_ZERO,NO_BACKSLASH_ESCAPES';",
           "SET FOREIGN_KEY_CHECKS=0; START TRANSACTION;"]
    # A deployment may reuse its existing secret map. Keep each slot bound to the
    # same row and column even if the sort order or number of source rows changes.
    slots_file = baseline / "private-slots.json"
    previous_slots = json.loads(slots_file.read_text()) if slots_file.exists() else []
    slots = {(s["table"], s["row_key"], s["column"]): s["slot"] for s in previous_slots}
    next_slot = 1 + max((int(s["slot"][1:]) for s in previous_slots), default=0)
    requirements = []
    hashes = {}
    counts = {}
    for key, (cols, rows) in seeds.items():
        db, table = key.rsplit(".", 1)
        counts[key] = len(rows)
        hashes[key] = digest(normalized(key, rows))
        sql.append("-- " + key + ": " + str(len(rows)) + " rows")
        for position, source in enumerate(rows):
            row = dict(source)
            resets = POLICY.get("reset_columns", {}).get(key, {})
            row.update({k: v for k, v in resets.items() if k in row})
            values = []
            row_key = str(row.get("id", position))
            for col in cols:
                if re.search(r"password|secret|(?:^|_)token$|private_key|api_key|license_key|access_key", col, re.I) and not private(key, col, source) and col not in resets:
                    raise RuntimeError("New private-looking column requires a policy: " + key + "." + col)
                if not private(key, col, source) and isinstance(row[col], str) and re.search(r"-----BEGIN .*PRIVATE KEY|gh[pousr]_[A-Za-z0-9_]{30,}|AKIA[A-Z0-9]{16}|://[^/\s]+:[^/@\s]+@", row[col]):
                    raise RuntimeError("Private-looking seed value requires a policy: " + key + "." + col)
                if private(key, col, source) and source[col] not in (None, ""):
                    slot = slots.get((key, row_key, col))
                    if slot is None:
                        slot = f"s{next_slot:04}"
                        next_slot += 1
                    requirements.append({"slot": slot, "table": key, "row_key": row_key,
                                         "column": col, "position": position})
                    values.append("JSON_UNQUOTE(JSON_EXTRACT(@vts_seed_secrets,'$." + slot + "'))")
                else:
                    values.append(literal(row[col]))
            sql.append("INSERT INTO " + ident(db) + "." + ident(table) + " (" + ",".join(ident(c) for c in cols)
                       + ") VALUES (" + ",".join(values) + ");")
    sql.append("SET FOREIGN_KEY_CHECKS=1; -- The bootstrap runner commits seeds and its receipt together.\n")
    (baseline / "20-seed.sql").write_text("\n".join(sql))
    (baseline / "private-slots.json").write_text(json.dumps(requirements, indent=2) + "\n")
    (baseline / "secrets.example.json").write_text(json.dumps({x["slot"]: "<supply-at-deployment>" for x in requirements}, indent=2) + "\n")
    (HERE / "check-schema.sql").write_text(schema_check_sql(schema))
    (HERE / "schema-check.sha256").write_text(hashlib.sha256((HERE / "check-schema.sql").read_bytes()).hexdigest()+"  check-schema.sql\n")
    count_sql = " UNION ALL ".join("SELECT JSON_ARRAY("+literal(db+"."+table)+",COUNT(*)) FROM "+ident(db)+"."+ident(table)
                                  for db,table,_,_,_ in schema["objects"])
    source_counts = dict(query(container, count_sql))
    inventory = {db + "." + table: {"type": kind, "source_rows": source_counts[db+"."+table], "seeded_rows": counts.get(db + "." + table, 0),
                  "purpose": "configuration" if db + "." + table in seeds else "runtime rows excluded"}
                 for db, table, kind, _, _ in schema["objects"]}
    if metadata(container) != schema:
        raise RuntimeError("Source schema changed during snapshot; repeat after the other migration finishes")
    manifest = {"baseline": version, "schema": schema, "seed_counts": counts,
                "seed_hashes": hashes, "inventory": inventory,
                "migrations": POLICY["migrations"]}
    checks = ["JSON_EXTRACT(@vts_seed_secrets,'$."+x["slot"]+"') IS NOT NULL AND JSON_TYPE(JSON_EXTRACT(@vts_seed_secrets,'$."+x["slot"]+"'))='STRING' AND JSON_UNQUOTE(JSON_EXTRACT(@vts_seed_secrets,'$."+x["slot"]+"')) NOT IN ('','<supply-at-deployment>')" for x in requirements]
    (baseline / "validate-secrets.sql").write_text("SELECT JSON_VALID(@vts_seed_secrets) AND " + " AND ".join(checks) + ";\n")
    manifest["checksums"] = {p.name: hashlib.sha256(p.read_bytes()).hexdigest()
                             for p in baseline.glob("*") if p.name != "manifest.json"}
    (baseline / "manifest.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2, default=str) + "\n")
    (HERE / "SHA256SUMS").write_text("".join(value+"  baseline/"+name+"\n" for name,value in sorted(manifest["checksums"].items())))
    (HERE / "baseline.id").write_text(manifest["baseline"]+"\n")
    (HERE / "baseline.checksum").write_text(digest(manifest["checksums"])+"\n")
    (HERE / "migrations.tsv").write_text("".join(m["version"]+"\t"+hashlib.sha256((baseline/m["file"]).read_bytes()).hexdigest()+"\t"+Path(m["file"]).name+"\n" for m in manifest["migrations"]))
    print(json.dumps({"objects": len(schema["objects"]), "columns": len(schema["columns"]),
                      "seed_tables": len(seeds), "seed_rows": sum(counts.values()), "private_slots": len(requirements)}))


def runtime_secrets(container):
    manifest = json.loads((HERE / "baseline/manifest.json").read_text())
    seeds = seed_rows(container, manifest["schema"])
    result = {}
    for spec in json.loads((HERE / "baseline/private-slots.json").read_text()):
        rows = seeds[spec["table"]][1]
        matches = [r for pos, r in enumerate(rows) if str(r.get("id", pos)) == spec["row_key"]]
        if len(matches) != 1:
            raise RuntimeError("Private seed row changed; refresh snapshot: " + spec["slot"])
        result[spec["slot"]] = matches[0][spec["column"]]
    return result


def initialize(target, source=None):
    baseline = HERE / "baseline"
    manifest = json.loads((baseline / "manifest.json").read_text())
    for filename, expected in manifest["checksums"].items():
        if hashlib.sha256((baseline / filename).read_bytes()).hexdigest() != expected:
            raise RuntimeError("Baseline checksum mismatch: " + filename)
    existing = query(target, "SELECT JSON_ARRAY(TABLE_SCHEMA,TABLE_NAME) FROM information_schema.tables WHERE TABLE_SCHEMA IN ('bladex','xxl-job-v2.4.1') AND TABLE_NAME NOT LIKE 'vts_deploy_%'")
    ledger_exists = query(target, "SELECT JSON_ARRAY(COUNT(*)) FROM information_schema.tables WHERE TABLE_SCHEMA='bladex' AND TABLE_NAME='vts_deploy_migrations'")[0][0]
    if ledger_exists:
        ledger = query(target, "SELECT JSON_ARRAY(version,checksum) FROM bladex.vts_deploy_migrations")
        versions = dict(ledger)
    else:
        versions = {}
    fingerprint = digest(manifest["checksums"])
    if manifest["baseline"] in versions and versions[manifest["baseline"]] != fingerprint:
        raise RuntimeError("Applied baseline checksum changed; use an explicit migration")
    # A supported upgrade reuses a completed predecessor receipt, then runs explicit migrations.
    predecessor = False
    for line in (HERE / "compatible-baselines.tsv").read_text().splitlines():
        current, version, checksum = line.split("\t")
        if current == manifest["baseline"] and version in versions:
            if versions[version] != checksum:
                raise RuntimeError("Applied baseline checksum changed: " + version)
            predecessor = True
    if manifest["baseline"] not in versions and not (predecessor and manifest["baseline"] + ":preparing" not in versions):
        preparing = versions.get(manifest["baseline"]+":preparing")
        if preparing is not None and preparing != fingerprint:
            raise RuntimeError("Interrupted baseline checksum changed")
        if existing and preparing is None:
            raise RuntimeError("Target is not empty. Baseline import refused; audit and use explicit upgrades. Existing data is never overwritten.")
        secrets = runtime_secrets(source) if source else json.loads(os.environ.get("VTS_SEED_SECRETS_JSON", "{}"))
        required = [s["slot"] for s in json.loads((baseline / "private-slots.json").read_text())]
        if any(not isinstance(secrets.get(slot), str) or secrets.get(slot) in ("", "<supply-at-deployment>") for slot in required):
            raise RuntimeError("Missing runtime private settings; provide --runtime-source-container or VTS_SEED_SECRETS_JSON. See baseline/private-slots.json.")
        mysql(target, (baseline / "00-databases.sql").read_text())
        mysql(target, "CREATE TABLE IF NOT EXISTS bladex.vts_deploy_migrations(version VARCHAR(128) PRIMARY KEY,checksum CHAR(64) NOT NULL,applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP); INSERT IGNORE INTO bladex.vts_deploy_migrations(version,checksum) VALUES (" + literal(manifest["baseline"]+":preparing") + "," + literal(fingerprint) + ")")
        text = "SET SESSION sql_mode='STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION,NO_AUTO_VALUE_ON_ZERO';\n" + (baseline / "10-schema.sql").read_text()
        text += "\nSET SESSION sql_mode='STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION,NO_AUTO_VALUE_ON_ZERO,NO_BACKSLASH_ESCAPES'; SET @vts_seed_secrets=" + literal(json.dumps(secrets, default=str)) + ";\n"
        text += (baseline / "20-seed.sql").read_text()
        text += "INSERT INTO bladex.vts_deploy_migrations(version,checksum) VALUES (" + literal(manifest["baseline"]) + "," + literal(fingerprint) + "); DELETE FROM bladex.vts_deploy_migrations WHERE version="+literal(manifest["baseline"]+":preparing")+"; COMMIT;"
        mysql(target, text)
        print("Baseline initialized (private values streamed in memory; not saved)")
    else:
        print("Baseline already applied; rows preserved")
    for migration in manifest["migrations"]:
        path = (baseline / migration["file"]).resolve()
        content = path.read_text()
        checksum = hashlib.sha256(content.encode()).hexdigest()
        if migration["version"] in versions:
            if versions[migration["version"]] != checksum:
                raise RuntimeError("Applied migration checksum changed: " + migration["version"])
            continue
        mysql(target, "USE bladex;\n" + content)
        mysql(target, "INSERT INTO bladex.vts_deploy_migrations(version,checksum) VALUES (" + literal(migration["version"]) + "," + literal(checksum) + ")")
        print("Migration applied: " + migration["version"])


def audit(container, output=None):
    manifest = json.loads((HERE / "baseline/manifest.json").read_text())
    actual = metadata(container)
    expected = manifest["schema"]
    report = {}
    for name in expected:
        want = {json.dumps(r, default=str) for r in expected[name]}
        have = {json.dumps(r, default=str) for r in actual[name]}
        report[name] = {"missing": sorted(want - have), "extra_or_changed": sorted(have - want)}
    rows = seed_rows(container, actual, allow_missing=True)
    report["seed_tables"] = {key: {"expected_rows": manifest["seed_counts"][key], "actual_rows": len(rows.get(key, ([], []))[1]),
                               "matches": key in rows and digest(normalized(key, rows[key][1])) == manifest["seed_hashes"][key]}
                             for key in manifest["seed_counts"]}
    if output:
        Path(output).write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n")
    print(json.dumps({"missing_objects": len(report["objects"]["missing"]), "missing_columns": len(report["columns"]["missing"]),
                      "missing_indexes": len(report["indexes"]["missing"]), "different_seed_tables": [k for k, v in report["seed_tables"].items() if not v["matches"]]}))
    return report


def adopt(container):
    """Register an already aligned database without importing or replacing its data."""
    report = audit(container)
    if any(any(value.values()) for key, value in report.items() if key != "seed_tables"):
        raise RuntimeError("Existing schema differs from the baseline; review the audit and apply explicit migrations first")
    manifest = json.loads((HERE / "baseline/manifest.json").read_text())
    for filename, checksum in manifest["checksums"].items():
        if hashlib.sha256((HERE / "baseline" / filename).read_bytes()).hexdigest() != checksum:
            raise RuntimeError("Baseline checksum mismatch: " + filename)
    checksum = digest(manifest["checksums"])
    mysql(container, "CREATE TABLE IF NOT EXISTS bladex.vts_deploy_migrations(version VARCHAR(128) PRIMARY KEY,checksum CHAR(64) NOT NULL,applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP); INSERT IGNORE INTO bladex.vts_deploy_migrations(version,checksum) VALUES(" + literal(manifest["baseline"]) + "," + literal(checksum) + ")")
    initialize(container)
    print("Existing schema registered; all operator data preserved")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("action", choices=["snapshot", "init", "audit", "adopt"])
    parser.add_argument("--container", default="vts-mysql")
    parser.add_argument("--runtime-source-container")
    parser.add_argument("--baseline-version", help="Required new version for snapshot; applied baselines are immutable")
    parser.add_argument("--output")
    args = parser.parse_args()
    try:
        if args.action == "snapshot":
            snapshot(args.container, args.baseline_version)
        elif args.action == "init":
            if args.runtime_source_container == args.container:
                raise RuntimeError("Runtime source must differ from the fresh target")
            initialize(args.container, args.runtime_source_container)
        elif args.action == "adopt":
            adopt(args.container)
        else:
            report = audit(args.container, args.output)
            if any(any(value.values()) for key, value in report.items() if key != "seed_tables") or any(not value["matches"] for value in report["seed_tables"].values()):
                return 2
    except Exception as failure:
        print(str(failure), file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
