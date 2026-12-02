"""Full isolated MySQL 8.0 replay; no connection to the running application database."""
import importlib.util
import json
import os
import re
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
                        "-v", str(ROOT / "deploy/sql") + ":/opt/vts-sql:ro", "mysql:8.0",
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
        counts = DB.query(self.container, " UNION ALL ".join(
            "SELECT JSON_ARRAY(" + DB.literal(db + "." + table) + ",COUNT(*)) FROM "
            + DB.ident(db) + "." + DB.ident(table)
            for db, table, kind, *_ in manifest["schema"]["objects"] if kind == "BASE TABLE"))
        for table, count in counts:
            self.assertEqual(manifest["seed_counts"].get(table, 0), count, table)
        self.assertEqual([["admin"], ["manager"]], DB.query(self.container,
                         "SELECT JSON_ARRAY(account) FROM bladex.blade_user ORDER BY account"))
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
        self.assertEqual([[1 + len(manifest["migrations"])]], DB.query(self.container, "SELECT JSON_ARRAY(COUNT(*)) FROM bladex.vts_deploy_migrations"))
        DB.mysql(self.container, "UPDATE bladex.vts_deploy_migrations SET checksum=REPEAT('0',64) WHERE version=" + DB.literal(manifest["baseline"]))
        with self.assertRaisesRegex(RuntimeError, "baseline checksum changed"):
            DB.initialize(self.container)

    def test_system_user_profiles_list_existing_accounts_and_repair_is_repeat_safe(self):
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
        protected = "SELECT JSON_ARRAY(id,password,role_id,status) FROM bladex.blade_user ORDER BY id"
        users_before = DB.query(self.container, protected)
        DB.mysql(self.container, "UPDATE bladex.crm_manager SET client_group='preserved-group' WHERE id=1123598821738675201;"
                 "DELETE FROM bladex.crm_manager WHERE id=1123598821738675203;")
        migration = (ROOT / "deploy/sql/20261202_system_user_profiles_and_permission_labels.sql").read_text()
        DB.mysql(self.container, migration)
        DB.mysql(self.container, migration)
        self.assertEqual(["admin", "manager"], accounts())
        self.assertEqual(users_before, DB.query(self.container, protected))
        self.assertEqual([["preserved-group"]], DB.query(self.container,
            "SELECT JSON_ARRAY(client_group) FROM bladex.crm_manager WHERE id=1123598821738675201"))

    def test_business_naming_upgrade_preserves_rows_and_refuses_conflicting_objects(self):
        DB.initialize(self.container)
        migration = (ROOT / "deploy/sql/20261202_business_naming.sql").read_text()
        protected = "SELECT JSON_ARRAY(id,password,role_id,status) FROM bladex.blade_user ORDER BY id"
        users = DB.query(self.container, protected)
        canonical = DB.metadata(self.container)
        # Recreate the supported legacy schema in place, retaining the same records and IDs.
        table_names = {"market_quote_source": "market_datasource",
                       "market_quote_source_sub_alias": "market_datasource_sub_alias",
                       "market_quote_provider": "market_data_source"}
        columns = [("market_quote_source", "quote_source_type", "ds_type"),
                   ("market_quote_source_sub_alias", "quote_source_id", "datasource_id"),
                   ("market_symbol", "quote_source_code", "data_source_code"),
                   ("market_symbol_price", "quote_source_code", "data_source_code"),
                   ("trade_symbols", "quote_source_code", "data_source_code"),
                   ("trade_symbols", "quote_source_symbol", "data_source_symbol"),
                   ("trade_symbols", "hedge_source_code", "hedge_datasource"),
                   ("trade_account_group", "hedge_source_code", "hedge_datasource"),
                   ("blade_email_send_records", "client_group_ids", "business_line"),
                   ("blade_message_send_records", "client_group_ids", "business_line")]
        view = DB.query(self.container, "SELECT JSON_ARRAY(VIEW_DEFINITION) FROM information_schema.views "
                        "WHERE table_schema='bladex' AND table_name='view_symbol_path'")[0][0]
        DB.mysql(self.container, "DROP VIEW bladex.view_symbol_path;" + "".join(
            "ALTER TABLE bladex.`"+t+"` RENAME COLUMN `"+new+"` TO `"+old+"`;" for t,new,old in columns)
            + "".join("RENAME TABLE bladex.`"+new+"` TO bladex.`"+old+"`;" for new,old in table_names.items())
            + "CREATE SQL SECURITY INVOKER VIEW bladex.view_symbol_path AS "
            + view.replace("quote_source_code", "data_source_code").replace("quote_source_symbol", "data_source_symbol") + ";")
        def rows(table):
            cols = [row[0] for row in DB.query(self.container,
                "SELECT JSON_ARRAY(COLUMN_NAME) FROM information_schema.columns WHERE table_schema='bladex' "
                "AND table_name="+DB.literal(table)+" ORDER BY ORDINAL_POSITION")]
            return DB.query(self.container, "SELECT JSON_ARRAY("+",".join(DB.ident(c) for c in cols)
                            +") FROM bladex."+DB.ident(table)+" ORDER BY id")
        source_rows = rows("market_datasource")
        DB.mysql(self.container, migration)
        self.assertEqual(source_rows, rows("market_quote_source"))
        self.assertEqual(users, DB.query(self.container, protected))
        self.assertEqual(canonical, DB.metadata(self.container))
        DB.mysql(self.container, migration)
        self.assertEqual(canonical, DB.metadata(self.container))
        DB.mysql(self.container, "CREATE TABLE bladex.market_datasource(id BIGINT PRIMARY KEY);")
        with self.assertRaises(RuntimeError):
            DB.mysql(self.container, migration)
        self.assertEqual([[1]], DB.query(self.container,
            "SELECT JSON_ARRAY(COUNT(*)) FROM information_schema.views "
            "WHERE table_schema='bladex' AND table_name='view_symbol_path'"))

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
        symbols = {symbol for symbol, count, matched in values if count == matched == 5}
        self.assertEqual(56, len(symbols))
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

    def original_orphan_fixture(self):
        migration = (ROOT / "deploy/sql/20261201_admin_manager_menu_links.sql").read_text()
        values = re.search(r"INSERT INTO vts_original_orphan_links .*? VALUES\n(.*?);", migration, re.S).group(1)
        DB.mysql(self.container,
            "UPDATE bladex.blade_menu SET code='datasources' WHERE id=1793182050816131074; "
            "DELETE FROM bladex.blade_role_menu WHERE id=1838558106849193985; "
            "INSERT INTO bladex.blade_role_menu(id,role_id,menu_id) VALUES " + values + ";")
        return migration

    def test_permission_upgrade_only_repairs_recorded_orphans_and_is_repeatable(self):
        DB.initialize(self.container)
        migration = self.original_orphan_fixture()
        # An unrelated orphan and a formerly broken tuple now repaired by an operator
        # must both survive this narrowly scoped migration.
        DB.mysql(self.container,
            "INSERT INTO bladex.blade_role_menu VALUES(2000000000000000201,1793182050816131074,987654321); "
            "UPDATE bladex.blade_role_menu SET role_id=1792376460753772546,menu_id=1906518447678611457 "
            "WHERE id=1123598817738675363;")
        grants = lambda: DB.query(self.container, "SELECT JSON_ARRAY(id,role_id,menu_id) FROM bladex.blade_role_menu ORDER BY id")
        before = grants()
        DB.mysql(self.container, "USE bladex; " + migration)
        after = grants()
        self.assertEqual(98, len([r for r in before if r not in after]))
        self.assertIn([2000000000000000201,987654321,1793182050816131074], after)
        self.assertIn([1123598817738675363,1792376460753772546,1906518447678611457], after)
        self.assertEqual([[2]], DB.query(self.container,
            "SELECT JSON_ARRAY(COUNT(*)) FROM bladex.blade_role_menu WHERE menu_id=1793182050816131074 "
            "AND role_id IN (1123598816738675201,1792376460753772546)"))
        DB.mysql(self.container, "USE bladex; " + migration)
        self.assertEqual(after, grants())

    def test_permission_upgrade_rolls_back_if_target_role_membership_or_insert_id_changed(self):
        DB.initialize(self.container)
        migration = self.original_orphan_fixture()
        grants = lambda: DB.query(self.container, "SELECT JSON_ARRAY(id,role_id,menu_id) FROM bladex.blade_role_menu ORDER BY id")
        before = grants()
        DB.mysql(self.container, "UPDATE bladex.blade_user SET role_id='' WHERE account='manager'")
        with self.assertRaises(RuntimeError):
            DB.mysql(self.container, "USE bladex; " + migration)
        self.assertEqual(before, grants())
        DB.mysql(self.container,
            "UPDATE bladex.blade_user SET role_id='1792376460753772546' WHERE account='manager'; "
            "UPDATE bladex.blade_role_menu SET role_id=1792376460753772546,menu_id=1906518447678611457 "
            "WHERE id=1838558106849193985")
        before = grants()
        with self.assertRaises(RuntimeError):
            DB.mysql(self.container, "USE bladex; " + migration)
        self.assertEqual(before, grants())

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
                        "-v", str(ROOT / "deploy/sql") + ":/opt/vts-sql:ro", "mysql:8.0",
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
        self.assertEqual(19, len(applications))
        self.assertTrue(all(s["depends_on"]["database-init"]["condition"] == "service_completed_successfully" for s in applications))
        self.assertEqual("host", services["database-init"]["network_mode"])
        self.assertNotIn("vts-mysql", services)
        for name in ["VTS_DB_HOST", "VTS_DB_USER", "VTS_DB_PASSWORD"]:
            env.pop(name)
        self.assertNotEqual(0, subprocess.run(compose, env=env, capture_output=True).returncode)


if __name__ == "__main__":
    unittest.main()
