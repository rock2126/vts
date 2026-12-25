"""Full isolated MySQL 8.0 replay; no connection to the running application database."""
import importlib.util
import json
import os
from pathlib import Path
import subprocess
import time
import unittest
import uuid

ROOT = Path(__file__).resolve().parents[2]
SPEC = importlib.util.spec_from_file_location("vts_database", ROOT / "deploy/database/manage.py")
DB = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(DB)


class DatabaseBootstrapTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.container = "vts-database-test-" + uuid.uuid4().hex[:10]
        subprocess.run(["docker", "run", "-d", "--name", cls.container, "--network", "none",
                        "--tmpfs", "/var/lib/mysql", "-e", "MYSQL_ALLOW_EMPTY_PASSWORD=yes",
                        "-v", str(ROOT / "deploy/database") + ":/opt/vts-database:ro",
                        "mysql:8.0",
                        "--innodb-buffer-pool-size=64M", "--performance-schema=OFF", "--max-connections=30"],
                       check=True, capture_output=True)
        cls.addClassCleanup(lambda: subprocess.run(["docker", "rm", "-f", cls.container], capture_output=True))
        for _ in range(100):
            if not subprocess.run(["docker", "exec", cls.container, "mysqladmin", "--protocol=tcp",
                                   "-h127.0.0.1", "ping", "--silent"], capture_output=True).returncode:
                break
            time.sleep(.5)
        else:
            raise RuntimeError("Temporary MySQL did not start")
        slots = json.loads((DB.HERE / "baseline/private-slots.json").read_text())
        cls.secrets = json.dumps({r["slot"]: "fixture-" + r["slot"] for r in slots})

    def setUp(self):
        DB.mysql(self.container, "DROP DATABASE IF EXISTS bladex; DROP DATABASE IF EXISTS `xxl-job-v2.4.1`;")
        self.previous = os.environ.get("VTS_SEED_SECRETS_JSON")
        os.environ["VTS_SEED_SECRETS_JSON"] = self.secrets

    def tearDown(self):
        if self.previous is None:
            os.environ.pop("VTS_SEED_SECRETS_JSON", None)
        else:
            os.environ["VTS_SEED_SECRETS_JSON"] = self.previous

    def assert_snapshot(self):
        report = DB.audit(self.container)
        for category in report:
            if category == "seed_tables":
                continue
            self.assertEqual({"missing": [], "extra_or_changed": []}, report[category])
        self.assertTrue(all(r["matches"] for r in report["seed_tables"].values()))
        manifest = json.loads((DB.HERE / "baseline/manifest.json").read_text())
        self.assertIn(["bladex", "follow_lead_rating", "BASE TABLE"], [row[:3] for row in manifest["schema"]["objects"]])
        counts = DB.query(self.container, " UNION ALL ".join(
            "SELECT JSON_ARRAY(" + DB.literal(db + "." + table) + ",COUNT(*)) FROM "
            + DB.ident(db) + "." + DB.ident(table)
            for db, table, kind, *_ in manifest["schema"]["objects"] if kind == "BASE TABLE"))
        for table, count in counts:
            self.assertEqual(manifest["seed_counts"].get(table, 0), count, table)
        self.assertEqual([["admin"], ["manager"]], DB.query(self.container,
                         "SELECT JSON_ARRAY(account) FROM bladex.blade_user ORDER BY account"))
        self.assertEqual([[15]], DB.query(self.container,
            "SELECT JSON_ARRAY(COUNT(*)) FROM `xxl-job-v2.4.1`.`xxl_job_info` "
            "WHERE id BETWEEN 2 AND 16 AND author='VTS'"))
        self.assertEqual([[2]], DB.query(self.container, "SELECT JSON_ARRAY(COUNT(*)) FROM bladex.blade_user_dept"))
        log_grants = DB.query(self.container, """
            SELECT JSON_ARRAY(u.account,COUNT(DISTINCT m.id)) FROM bladex.blade_user u
            JOIN bladex.blade_role r ON FIND_IN_SET(r.id,u.role_id)
            LEFT JOIN bladex.blade_role_menu rm ON rm.role_id=r.id
            LEFT JOIN bladex.blade_menu m ON m.id=rm.menu_id AND m.is_deleted=0
                AND (m.code='logs' OR m.code LIKE 'logs:%' OR m.code IN ('log_api_view','log_error_view','log_usual_view'))
            WHERE u.account IN ('admin','manager') AND u.tenant_id='000000' AND u.is_deleted=0
            GROUP BY u.account ORDER BY u.account""")
        self.assertEqual([["admin", 10], ["manager", 0]], log_grants)
        self.assertEqual([[0]], DB.query(self.container, """
            SELECT JSON_ARRAY(COUNT(*)) FROM bladex.blade_menu m
            WHERE m.is_deleted=0 AND NOT EXISTS (
                SELECT 1 FROM bladex.blade_role_menu rm
                WHERE rm.menu_id=m.id AND rm.role_id=1123598816738675201)"""))
        self.assertEqual([[0]], DB.query(self.container, """
            SELECT JSON_ARRAY(COUNT(*)) FROM bladex.blade_scope_api s
            WHERE s.is_deleted=0 AND NOT EXISTS (
                SELECT 1 FROM bladex.blade_role_scope rs
                WHERE rs.scope_id=s.id AND rs.scope_category=2 AND rs.role_id=1123598816738675201)"""))
        self.assertEqual([[0]], DB.query(self.container,
            "SELECT JSON_ARRAY(COUNT(*)) FROM bladex.blade_role_menu x "
            "LEFT JOIN bladex.blade_role r ON r.id=x.role_id LEFT JOIN bladex.blade_menu m ON m.id=x.menu_id "
            "WHERE r.id IS NULL OR m.id IS NULL"))

    def test_python_replay_matches_every_field_index_and_seed_and_preserves_later_edits(self):
        DB.initialize(self.container)
        self.assert_snapshot()
        DB.mysql(self.container, "UPDATE bladex.blade_country SET name_en='operator-customized' WHERE id=4;")
        DB.initialize(self.container)
        self.assertEqual([["operator-customized"]], DB.query(self.container, "SELECT JSON_ARRAY(name_en) FROM bladex.blade_country WHERE id=4"))
        manifest = json.loads((DB.HERE / "baseline/manifest.json").read_text())
        self.assertEqual([[1]], DB.query(self.container, "SELECT JSON_ARRAY(COUNT(*)) FROM bladex.vts_deploy_migrations"))
        DB.mysql(self.container, "UPDATE bladex.vts_deploy_migrations SET checksum=REPEAT('0',64) WHERE version=" + DB.literal(manifest["baseline"]))
        with self.assertRaisesRegex(RuntimeError, "baseline checksum changed"):
            DB.initialize(self.container)

    def test_system_user_profiles_list_existing_accounts(self):
        import xml.etree.ElementTree as ET
        DB.initialize(self.container)
        mapper = ET.parse(ROOT / "trade-service/trade-crm/src/main/java/org/trade/crm/mapper/ManagerMapper.xml")
        node = mapper.find("./select[@id='selectManagerPage']")
        # Execute the real mapper's unfiltered query, omitting inactive <if> branches.
        sql = node.text + "".join(child.tail or "" for child in node)
        def accounts(query=sql):
            return [next(value for value in row.split("\t") if value in ("admin", "manager"))
                    for row in DB.mysql(self.container, "USE bladex;" + query + ";").splitlines()]
        self.assertEqual(["admin", "manager"], accounts())
        self.assertEqual(["admin"], accounts(sql + " LIMIT 0,1"))
        self.assertEqual(["manager"], accounts(sql + " LIMIT 1,1"))

    def test_fresh_seed_has_vantage_contracts_in_all_active_groups(self):
        DB.initialize(self.container)
        values = DB.query(self.container, """
            SELECT JSON_ARRAY(s.symbol, COUNT(*), SUM(CASE
                WHEN s.symbol='USDHKD' THEN c.trade_license='20'
                WHEN s.symbol='GER40' THEN c.contract_size=1 AND c.min_trade=.1
                    AND c.max_trade=500 AND c.trade_step=.1 AND c.limit_stop_level=50
                WHEN s.classify='50' THEN c.quotation_size * POW(10,-s.symbol_decimal)=.01
                ELSE 1 END))
            FROM bladex.trade_symbols s JOIN (
                SELECT symbol,symbol_conf_id FROM bladex.trade_symbols WHERE is_deleted=0
                UNION ALL SELECT symbols,symbol_conf_id FROM bladex.trade_account_group_symbols
                    WHERE is_deleted=0 AND is_default=0 AND status=1
            ) t ON t.symbol=s.symbol JOIN bladex.trade_symbol_conf c ON c.id=t.symbol_conf_id
            WHERE s.is_deleted=0 GROUP BY s.symbol
        """)
        self.assertEqual(56, len(values))
        symbols = {symbol for symbol, count, matched in values if count == matched == 6}
        self.assertEqual(56, len(symbols))
        self.assertEqual([[0]], DB.query(self.container,
            "SELECT JSON_ARRAY(COUNT(*)) FROM bladex.trade_symbols s "
            "LEFT JOIN bladex.trade_symbol_conf c ON c.id=s.symbol_conf_id WHERE c.id IS NULL"))
        self.assertEqual([[10]], DB.query(self.container,
            "SELECT JSON_ARRAY(COUNT(*)) FROM information_schema.triggers WHERE TRIGGER_SCHEMA='bladex'"))
        self.assertTrue({'USDHKD', 'GER40', 'AAPL'} <= symbols)
        self.assertNotIn('GER30', symbols)
        icons = DB.query(self.container,
            "SELECT JSON_ARRAY(img_url) FROM bladex.trade_symbols WHERE classify='50' AND is_deleted=0")
        self.assertEqual(20, len(icons))
        self.assertEqual(20, len({url for url, in icons}))
        attach = ROOT / "deploy/release-1.1.0/docker-service/docker-minio/attach"
        for url, in icons:
            self.assertTrue(url.startswith("upload/symbol/"), url)
            self.assertTrue((attach / url[len("upload/"):]).is_file(), url)

    def test_snapshot_requires_an_explicit_unused_baseline_version(self):
        current = json.loads((DB.HERE / "baseline/manifest.json").read_text())["baseline"]
        for version in [None, current]:
            with self.assertRaises(RuntimeError):
                DB.snapshot(self.container, version)

    def test_native_docker_entrypoint_replays_and_is_repeatable_without_retaining_secret_input(self):
        result = subprocess.run(["docker", "exec", "-i", self.container, "sh", "-c",
                                 "IFS= read -r VTS_SEED_SECRETS_JSON; export VTS_SEED_SECRETS_JSON; exec /opt/vts-database/init.sh"],
                                input=self.secrets + "\n", text=True, capture_output=True)
        self.assertEqual(0, result.returncode, result.stderr)
        self.assert_snapshot()
        result = subprocess.run(["docker", "exec", self.container, "sh", "/opt/vts-database/init.sh"],
                                text=True, capture_output=True)
        self.assertEqual(0, result.returncode, result.stderr)
        self.assert_snapshot()

    def test_missing_private_settings_fail_before_importing_any_tables(self):
        os.environ.pop("VTS_SEED_SECRETS_JSON")
        with self.assertRaisesRegex(RuntimeError, "Missing runtime private"):
            DB.initialize(self.container)
        self.assertEqual([[0]], DB.query(self.container, "SELECT JSON_ARRAY(COUNT(*)) FROM information_schema.tables WHERE table_schema='bladex'"))

    def test_nonempty_target_cannot_be_overwritten(self):
        DB.mysql(self.container, "CREATE DATABASE bladex; CREATE TABLE bladex.operator_data(id INT); INSERT INTO bladex.operator_data VALUES(7);")
        with self.assertRaisesRegex(RuntimeError, "not empty"):
            DB.initialize(self.container)
        # A receipt from a previous baseline must not enable a second import.
        DB.mysql(self.container, "CREATE TABLE bladex.vts_deploy_migrations(version VARCHAR(128) PRIMARY KEY,checksum CHAR(64)); "
                 "INSERT INTO bladex.vts_deploy_migrations VALUES ('20261202-orbstack-config-v9',REPEAT('9',64));")
        with self.assertRaisesRegex(RuntimeError, "not empty"):
            DB.initialize(self.container)
        result = subprocess.run(["docker", "exec", self.container, "/opt/vts-database/init.sh"], capture_output=True, text=True)
        self.assertNotEqual(0, result.returncode)
        self.assertIn("nonempty database", result.stderr)
        self.assertEqual([["20261202-orbstack-config-v9"]], DB.query(self.container,
            "SELECT JSON_ARRAY(version) FROM bladex.vts_deploy_migrations"))
        self.assertEqual([[7]], DB.query(self.container, "SELECT JSON_ARRAY(id) FROM bladex.operator_data"))

    def test_audit_reports_missing_tables_instead_of_failing_with_unknown_column(self):
        DB.mysql(self.container, "CREATE DATABASE bladex; CREATE TABLE bladex.operator_data(id INT)")
        report = DB.audit(self.container)
        self.assertGreater(len(report["objects"]["missing"]), 0)
        self.assertTrue(all(not r["matches"] for r in report["seed_tables"].values()))

    def test_failed_seed_transaction_can_resume_without_partial_configuration(self):
        settings = json.loads(self.secrets)
        settings["s0001"] = "x" * 1024  # Longer than the OAuth client secret column.
        os.environ["VTS_SEED_SECRETS_JSON"] = json.dumps(settings)
        with self.assertRaises(RuntimeError):
            DB.initialize(self.container)
        self.assertEqual([[0]], DB.query(self.container, "SELECT JSON_ARRAY(COUNT(*)) FROM bladex.blade_country"))
        os.environ["VTS_SEED_SECRETS_JSON"] = self.secrets
        DB.initialize(self.container)
        self.assert_snapshot()

    def test_adopting_an_aligned_existing_database_does_not_replace_operator_data(self):
        DB.initialize(self.container)
        DB.mysql(self.container, "DROP TABLE bladex.vts_deploy_migrations; UPDATE bladex.blade_country SET name_en='operator-customized' WHERE id=4;")
        DB.adopt(self.container)
        self.assertEqual([["operator-customized"]], DB.query(self.container, "SELECT JSON_ARRAY(name_en) FROM bladex.blade_country WHERE id=4"))

    def test_real_mysql_first_boot_uses_the_canonical_entrypoint(self):
        cold = "vts-database-cold-" + uuid.uuid4().hex[:10]
        subprocess.run(["docker", "run", "-d", "--name", cold, "--network", "none", "--tmpfs", "/var/lib/mysql",
                        "-e", "MYSQL_ALLOW_EMPTY_PASSWORD=yes", "-e", "MYSQL_DATABASE=bladex",
                        "-e", "VTS_SEED_SECRETS_JSON=" + self.secrets,
                        "-v", str(ROOT / "deploy/database") + ":/opt/vts-database:ro",
                        "-v", str(ROOT / "deploy/database/docker-init.sh") + ":/docker-entrypoint-initdb.d/10-vts-database.sh:ro",
                        "mysql:8.0",
                        "--innodb-buffer-pool-size=64M", "--performance-schema=OFF", "--max-connections=30",
                        "--character-set-server=utf8mb4", "--collation-server=utf8mb4_unicode_ci"], check=True, capture_output=True)
        self.addCleanup(lambda: subprocess.run(["docker", "rm", "-f", cold], capture_output=True))
        for _ in range(100):
            ready = subprocess.run(["docker", "exec", cold, "mysqladmin", "--protocol=tcp", "-h127.0.0.1", "ping", "--silent"], capture_output=True)
            if not ready.returncode:
                break
            time.sleep(.5)
        else:
            self.fail("Real first-boot initialization failed")
        previous = self.container
        try:
            self.container = cold
            self.assert_snapshot()
        finally:
            self.container = previous

    def test_production_tcp_client_initializes_checks_and_adopts_without_overwriting(self):
        password = "fixture-" + uuid.uuid4().hex
        DB.mysql(self.container, "CREATE USER 'bootstrap_test'@'%' IDENTIFIED BY " + DB.literal(password)
                 + "; GRANT ALL PRIVILEGES ON *.* TO 'bootstrap_test'@'%'")
        command = ["docker", "exec", "-i", "-e", "MYSQL_HOST=127.0.0.1", "-e", "MYSQL_PORT=3306",
                   "-e", "MYSQL_USER=bootstrap_test", "-e", "MYSQL_PASSWORD=" + password,
                   "-e", "MYSQL_SSL_MODE=REQUIRED", self.container]
        result = subprocess.run(command + ["sh", "-c", "IFS= read -r VTS_SEED_SECRETS_JSON; export VTS_SEED_SECRETS_JSON; exec /opt/vts-database/init.sh"],
                                input=self.secrets + "\n", text=True, capture_output=True)
        self.assertEqual(0, result.returncode, result.stderr)
        self.assert_snapshot()
        DB.mysql(self.container, "UPDATE bladex.blade_country SET name_en='production-customized' WHERE id=4; DROP TABLE bladex.vts_deploy_migrations")
        for action in ["check", "adopt", "init"]:
            # Env goes before the container name; the private input is unnecessary for existing data.
            result = subprocess.run(command[:-1] + ["-e", "VTS_DATABASE_ACTION=" + action, command[-1],
                                    "sh", "/opt/vts-database/init.sh"], text=True, capture_output=True)
            self.assertEqual(0, result.returncode, result.stderr)
        self.assertEqual([["production-customized"]], DB.query(self.container, "SELECT JSON_ARRAY(name_en) FROM bladex.blade_country WHERE id=4"))

    def test_production_check_rejects_an_incomplete_schema_without_importing_data(self):
        result = subprocess.run(["docker", "exec", "-e", "VTS_DATABASE_ACTION=check", self.container,
                                 "sh", "/opt/vts-database/init.sh"], text=True, capture_output=True)
        self.assertNotEqual(0, result.returncode)
        self.assertIn("applications must not start", result.stderr)
        self.assertEqual([[0]], DB.query(self.container, "SELECT JSON_ARRAY(COUNT(*)) FROM information_schema.tables WHERE table_schema='bladex'"))

    def test_production_compose_blocks_all_applications_until_database_success(self):
        compose = ["docker", "compose", "--env-file", str(ROOT / "deploy/docker-compose/.env.prod"),
                   "-f", str(ROOT / "deploy/docker-compose/docker-compose_prod.yml"), "config", "--format", "json"]
        env = os.environ | {"VTS_DB_HOST": "test-db.invalid", "VTS_DB_USER": "fixture", "VTS_DB_PASSWORD": "fixture"}
        result = subprocess.run(compose, env=env, text=True, capture_output=True)
        self.assertEqual(0, result.returncode, result.stderr)
        services = json.loads(result.stdout)["services"]
        applications = [service for name, service in services.items() if name != "database-init"]
        self.assertEqual(20, len(applications))
        self.assertTrue(all(s["depends_on"]["database-init"]["condition"] == "service_completed_successfully" for s in applications))
        self.assertEqual("host", services["database-init"]["network_mode"])
        self.assertNotIn("vts-mysql", services)
        for name in ["VTS_DB_HOST", "VTS_DB_USER", "VTS_DB_PASSWORD"]:
            env.pop(name)
        self.assertNotEqual(0, subprocess.run(compose, env=env, capture_output=True).returncode)


if __name__ == "__main__":
    unittest.main()
