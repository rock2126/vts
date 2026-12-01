"""Run with python3 deploy/tests/test_kline_migrations.py (requires local mysql:8.4 image)."""
import pathlib
import subprocess
import time
import unittest
import uuid

ROOT = pathlib.Path(__file__).resolve().parents[2]


class KlineMigrationsTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.container = "vts-kline-test-" + uuid.uuid4().hex[:12]
        subprocess.run(["docker", "run", "-d", "--name", cls.container, "--network", "none",
                        "--tmpfs", "/var/lib/mysql", "-e", "MYSQL_ALLOW_EMPTY_PASSWORD=yes", "mysql:8.4"],
                       check=True, capture_output=True)
        cls.addClassCleanup(lambda: subprocess.run(["docker", "rm", "-f", cls.container], capture_output=True))
        for _ in range(80):
            if subprocess.run(["docker", "exec", cls.container, "mysqladmin", "--protocol=tcp", "-h127.0.0.1", "ping", "--silent"],
                              capture_output=True).returncode == 0:
                return
            time.sleep(0.5)
        raise RuntimeError("Temporary MySQL did not start")

    def sql(self, text, success=True):
        result = subprocess.run(["docker", "exec", "-i", self.container, "mysql", "-uroot",
                                 "--batch", "--skip-column-names"], input=text, text=True, capture_output=True)
        self.assertEqual(result.returncode == 0, success, result.stderr)
        return result.stdout.strip()

    def migrate(self, database, name, success=True):
        return self.sql("USE " + database + ";\n" + (ROOT / "deploy/sql" / name).read_text(), success)

    def create(self, database):
        self.sql("CREATE DATABASE " + database + "; USE " + database + ";"
                 "CREATE TABLE market_symbol_kline(id BIGINT AUTO_INCREMENT PRIMARY KEY,symbol VARCHAR(64),"
                 "kline_type VARCHAR(32),kline_time BIGINT,`open` DECIMAL(24,8),high DECIMAL(24,8),"
                 "low DECIMAL(24,8),`close` DECIMAL(24,8));")

    def test_schema_and_calendar_migrations_are_repeatable_and_preserve_legacy_and_managed_bars(self):
        self.create("calendar_test")
        for _ in range(2):
            self.migrate("calendar_test", "20261130_kline_repair.sql")
            self.migrate("calendar_test", "20261130_mt5_history.sql")
            self.migrate("calendar_test", "20261201_kline_tick_bounds.sql")
        self.sql("""USE calendar_test;
INSERT INTO market_symbol_kline(symbol,kline_type,kline_time,`open`,high,low,`close`) VALUES
('LEGACY','1week',1795968000000,42,42,42,42),
('LEGACY','1week',1795996800000,999,999,999,999),
('LEGACY','1min',1796040000000,10,10,10,10),
('FRESH','1week',1795996800000,999,999,999,999),
('FRESH','1mon',1793491200000,999,999,999,999),
('FRESH','1min',1796040000000,10,10,10,10),
('FRESH','1min',1796040060000,20,20,20,20),
('NO_MINUTES','1week',1795996800000,99,99,99,99),
('MANAGED','1week',1795996800000,999,999,999,999);
INSERT INTO market_kline_history_progress VALUES('MANAGED','source','UTC',0,0,0,0);
""")
        for _ in range(2):
            self.migrate("calendar_test", "20261201_kline_legacy_calendar.sql")
        query = "USE calendar_test; "
        self.assertEqual("42.00000000", self.sql(query + "SELECT `open` FROM market_symbol_kline WHERE symbol='LEGACY' AND kline_type='1week'"))
        self.assertEqual("10.00000000\t20.00000000", self.sql(query + "SELECT `open`,`close` FROM market_symbol_kline WHERE symbol='FRESH' AND kline_type='1week'"))
        self.assertEqual("1795968000000", self.sql(query + "SELECT kline_time FROM market_symbol_kline WHERE symbol='FRESH' AND kline_type='1week'"))
        self.assertEqual("1793462400000", self.sql(query + "SELECT kline_time FROM market_symbol_kline WHERE symbol='FRESH' AND kline_type='1mon'"))
        self.assertEqual("1795996800000", self.sql(query + "SELECT kline_time FROM market_symbol_kline WHERE symbol='MANAGED' AND kline_type='1week'"))
        self.assertEqual("0", self.sql(query + "SELECT COUNT(*) FROM market_symbol_kline WHERE symbol='NO_MINUTES'"))
        self.assertEqual("4", self.sql(query + "SELECT COUNT(*) FROM market_kline_calendar_archive"))

    def test_duplicate_business_keys_stop_migration_without_deleting_prices(self):
        self.create("duplicate_test")
        self.sql("USE duplicate_test; INSERT INTO market_symbol_kline(symbol,kline_type,kline_time) VALUES('X','1min',0),('X','1min',0)")
        self.migrate("duplicate_test", "20261130_kline_repair.sql", success=False)
        self.assertEqual("2", self.sql("USE duplicate_test; SELECT COUNT(*) FROM market_symbol_kline"))


if __name__ == "__main__":
    unittest.main()
