"""Run the isolated 1000-user IM/WebSocket acceptance test (Java 17, Node 24, Docker).
Build im-manager and trade-websocket before running. All services bind to loopback.
"""

import hashlib
import json
import os
from pathlib import Path
import secrets
import socket
import subprocess
import tempfile
import threading
import time
from contextlib import ExitStack
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.error import URLError
from urllib.request import Request, ProxyHandler, build_opener

ROOT = Path(__file__).resolve().parents[3]
HTTP = build_opener(ProxyHandler({}))


def port():
    with socket.socket() as sock:
        sock.bind(("127.0.0.1", 0))
        return sock.getsockname()[1]


def until(check, seconds, reason):
    deadline = time.monotonic() + seconds
    while time.monotonic() < deadline:
        if check():
            return
        time.sleep(0.25)
    raise RuntimeError(reason)


def request(root, path, data=None, guest=None):
    headers = {"Content-Type": "application/json"}
    if guest:
        headers["X-Im-Guest"] = guest
    req = Request(
        root + path,
        headers=headers,
        data=None if data is None else json.dumps(data).encode(),
    )
    with HTTP.open(req, timeout=6) as response:
        result = json.load(response)
    assert result["success"], result.get("code")
    return result["data"]


def stop(process):
    if process.poll() is None:
        process.terminate()
        try:
            process.wait(timeout=12)
        except subprocess.TimeoutExpired:
            process.kill()
            process.wait()


def main():
    jars = {
        s: ROOT / "trade-service" / s / "target" / (s + ".jar")
        for s in ("im-manager", "trade-websocket")
    }
    for jar in jars.values():
        if not jar.is_file():
            raise RuntimeError(f"Build {jar} first")
    env = dict(
        os.environ,
        MYSQL_ROOT_PASSWORD=secrets.token_hex(24),
        BLADE_TOKEN_SIGNKEY=secrets.token_hex(48),
        BLADE_TOKEN_CRYPTOKEY=secrets.token_hex(16),
    )
    env["MYSQL_PWD"] = env["MYSQL_ROOT_PASSWORD"]
    with ExitStack() as stack:

        def run(args, **kwargs):
            return subprocess.run(args, check=True, env=env, **kwargs)

        def container(image, remote_port, args=()):
            cid = (
                run(
                    [
                        "docker",
                        "run",
                        "-d",
                        "--rm",
                        "-p",
                        f"127.0.0.1::{remote_port}",
                        *args,
                        image,
                    ],
                    capture_output=True,
                )
                .stdout.decode()
                .strip()
            )
            stack.callback(
                subprocess.run,
                ["docker", "rm", "-f", cid],
                stdout=subprocess.DEVNULL,
                stderr=subprocess.DEVNULL,
            )
            host_port = (
                run(["docker", "port", cid, str(remote_port)], capture_output=True)
                .stdout.decode()
                .split(":")[-1]
                .strip()
            )
            return cid, host_port

        db, db_port = container(
            "mysql:8.0", 3306, ("-e", "MYSQL_ROOT_PASSWORD", "-e", "MYSQL_ROOT_HOST=%")
        )
        _, redis_port = container("redis:7.4", 6379)
        _, mqtt_port = container("emqx/emqx:5.4.1", 1883)
        mysql = [
            "docker",
            "exec",
            "-i",
            "-e",
            "MYSQL_PWD",
            db,
            "mysql",
            "--protocol=tcp",
            "-h127.0.0.1",
            "-uroot",
            "-N",
            "-B",
        ]
        until(
            lambda: subprocess.run(
                mysql + ["-e", "SELECT 1"], env=env, capture_output=True
            ).returncode
            == 0,
            90,
            "MySQL startup",
        )
        with (ROOT / "deploy/database/baseline/10-schema.sql").open("rb") as schema:
            run(mysql, stdin=schema, stdout=subprocess.DEVNULL)
        rows = ",".join(f"({4000000+i},'000000','912341',1,0)" for i in range(50))
        run(
            mysql + ["bladex"],
            input=(
                "INSERT INTO blade_tenant(id,tenant_id,tenant_name,is_deleted) VALUES(1,'000000','fixture',0);"
                "INSERT INTO blade_role(id,tenant_id,role_alias,is_deleted) VALUES(912341,'000000','administrator',0);"
                "INSERT INTO blade_user(id,tenant_id,role_id,status,is_deleted) VALUES "
                + rows
                + ";"
            ).encode(),
        )
        entered, release = threading.Event(), threading.Event()

        class Fixture(BaseHTTPRequestHandler):
            def log_message(self, *args):
                pass

            def reply(self, obj):
                data = json.dumps(obj).encode()
                self.send_response(200)
                self.send_header("Content-Type", "application/json")
                self.send_header("Content-Length", str(len(data)))
                self.end_headers()
                try:
                    self.wfile.write(data)
                except (BrokenPipeError, ConnectionResetError):
                    pass

            def do_GET(self):
                # The only simulated Blade dependency is the default multi-device policy.
                if "param" not in self.path.lower():
                    self.send_error(404)
                    return
                self.reply({"success": True, "code": 200, "data": "2"})

            def do_POST(self):
                if self.path != "/api/chat":
                    self.send_error(404)
                    return
                payload = json.loads(
                    self.rfile.read(int(self.headers["Content-Length"]))
                )
                catalog = json.loads(payload["messages"][-1]["content"])["catalog"]
                entered.set()
                release.wait(12)
                self.reply(
                    {"message": {"content": json.dumps({"id": catalog[0]["id"]})}}
                )

        fixture = ThreadingHTTPServer(("127.0.0.1", 0), Fixture)
        stack.callback(fixture.server_close)
        threading.Thread(target=fixture.serve_forever, daemon=True).start()
        stack.callback(fixture.shutdown)
        fixture_url = f"http://127.0.0.1:{fixture.server_port}"
        logs = Path(tempfile.mkdtemp(prefix="vts-im-acceptance-"))
        print(f"Local service logs: {logs}", flush=True)
        ws_port = port()

        def launch(service, http_port, label, extra):
            out = stack.enter_context((logs / (label + ".log")).open("w"))
            cmd = [
                "java",
                "-Xms128m",
                "-Xmx650m",
                "-XX:ActiveProcessorCount=4",
                f"-Duser.home={logs}",
                "-Dnacos.logging.default.config.enabled=false",
                "--add-opens",
                "java.base/java.lang=ALL-UNNAMED",
                "--add-opens",
                "java.base/java.lang.reflect=ALL-UNNAMED",
                "--add-opens",
                "java.base/java.util=ALL-UNNAMED",
                "-jar",
                str(jars[service]),
                "--server.address=127.0.0.1",
                f"--server.port={http_port}",
                "--spring.config.import=optional:classpath:/im-test.yml",
                "--spring.cloud.nacos.config.enabled=false",
                "--spring.cloud.nacos.discovery.enabled=false",
                "--spring.cloud.discovery.enabled=false",
                "--spring.cloud.service-registry.auto-registration.enabled=false",
                f"--spring.datasource.url=jdbc:mysql://127.0.0.1:{db_port}/bladex?allowPublicKeyRetrieval=true&useSSL=false",
                "--spring.datasource.username=root",
                "--spring.data.redis.host=127.0.0.1",
                f"--spring.data.redis.port={redis_port}",
                "--blade.plugin.mqtt.enabled=true",
                f"--blade.plugin.mqtt.host=tcp://127.0.0.1:{mqtt_port}",
                "--blade.plugin.mqtt.env-prefix=imfixture",
                "--blade.plugin.mqtt.inbound-topic=imfixture@@system",
                "--blade.plugin.mqtt.outbound-default-topic=imfixture",
                "--blade.log.request.enabled=false",
                "--blade.mybatis-plus.sql-log=false",
                "--logging.level.root=WARN",
                *extra,
            ]
            process = subprocess.Popen(
                cmd,
                stdout=out,
                stderr=out,
                cwd=ROOT,
                env=dict(env, SPRING_DATASOURCE_PASSWORD=env["MYSQL_PWD"]),
            )
            stack.callback(stop, process)
            return process

        ports = [port(), port()]

        def im(index, label, init):
            root = f"http://127.0.0.1:{ports[index]}"
            proc = launch(
                "im-manager",
                ports[index],
                label,
                [
                    f"--spring.sql.init.mode={init}",
                    "--im.model=fixture",
                    f"--im.model-url={fixture_url}/api/chat",
                ],
            )

            def ready():
                if proc.poll() is not None:
                    raise RuntimeError(label + " exited")
                try:
                    request(root, "/guest/token", {})
                    return True
                except (URLError, OSError):
                    return False

            until(ready, 120, label + " readiness")
            return proc, root

        ws = launch(
            "trade-websocket",
            port(),
            "ws",
            [
                f"--netty.websocket.port={ws_port}",
                "--netty.websocket.ip=127.0.0.1",
                "--netty.websocket.path=/websocketServer",
                "--netty.websocket.all-idle-time-seconds=200",
                "--netty.websocket.boss-group-num=1",
                "--netty.websocket.work-group-num=4",
                f"--spring.cloud.openfeign.client.config.blade-system.url={fixture_url}",
            ],
        )
        first, root = im(0, "node-a", "always")
        guest = request(root, "/guest/token", {})
        sid = request(root, "/guest/sessions", {"language": "en-US"}, guest)["id"]
        path = "/guest/sessions/" + sid
        request(
            root,
            path + "/messages",
            {"clientId": "recovery", "body": "Help me find the support controls"},
            guest,
        )
        assert entered.wait(15), "model did not start"
        first.kill()
        first.wait()
        lost = time.monotonic()
        release.set()
        second, other = im(1, "node-b", "never")
        until(
            lambda: len(request(other, path, guest=guest)["messages"]) >= 2,
            65,
            "lease recovery",
        )
        messages = request(other, path, guest=guest)["messages"]
        assert [m["kind"] for m in messages] == ["USER", "AI"]
        print(
            f"Worker process kill to recovered answer: {time.monotonic()-lost:.2f}s",
            flush=True,
        )
        first, _ = im(0, "node-a-restarted", "never")
        if ws.poll() is not None:
            raise RuntimeError("WebSocket process exited")
        run_env = dict(
            env,
            IM_TEST_KEY=env["BLADE_TOKEN_SIGNKEY"],
            IM_TEST_PORTS=",".join(map(str, ports)),
            IM_TEST_WS_PORT=str(ws_port),
        )
        driver = subprocess.Popen(
            ["node", str(Path(__file__).with_name("online.mjs"))], env=run_env
        )
        stack.callback(stop, driver)
        deadline = time.monotonic() + 480
        server_peak = 0
        # ONLINE has code 2 in OnlineStatus. Restrict the sample to this run's customer IDs.
        online_sql = (
            "SELECT COUNT(DISTINCT user_id) FROM trade_websocket_client_info "
            "WHERE tenant_id='000000' AND user_id BETWEEN 3000000 AND 3000999 AND status=2 AND session_num>0"
        )
        while driver.poll() is None:
            if time.monotonic() >= deadline:
                raise TimeoutError("Online test exceeded its time budget")
            server_peak = max(
                server_peak,
                int(
                    run(
                        mysql + ["bladex", "-e", online_sql], capture_output=True
                    ).stdout
                ),
            )
            time.sleep(3)
        if driver.returncode:
            raise RuntimeError(
                f"Online test failed, driver exit code {driver.returncode}"
            )
        assert server_peak == 1000, server_peak
        print(
            f"Server online registry confirmed {server_peak} distinct customers",
            flush=True,
        )
        for proc in (first, second, ws):
            stop(proc)
        tables = (
            run(
                mysql + ["bladex", "-e", "SHOW TABLES LIKE 'im\\_%'"],
                capture_output=True,
            )
            .stdout.decode()
            .split()
        )
        dump = run(
            [
                "docker",
                "exec",
                "-e",
                "MYSQL_PWD",
                db,
                "mysqldump",
                "-uroot",
                "--single-transaction",
                "--no-tablespaces",
                "--set-gtid-purged=OFF",
                "bladex",
                *tables,
            ],
            capture_output=True,
        ).stdout
        run(mysql + ["-e", "CREATE DATABASE im_restore CHARACTER SET utf8mb4"])
        run(mysql + ["im_restore"], input=dump)
        for table in tables:
            pk = (
                run(
                    mysql
                    + [
                        "bladex",
                        "-e",
                        f"SELECT COLUMN_NAME FROM information_schema.key_column_usage WHERE table_schema='bladex' AND table_name='{table}' AND constraint_name='PRIMARY' ORDER BY ordinal_position",
                    ],
                    capture_output=True,
                )
                .stdout.decode()
                .split()
            )
            sql = f"SELECT * FROM {table} ORDER BY " + ",".join(pk)

            def digest(schema):
                return hashlib.sha256(
                    run(mysql + [schema, "-e", sql], capture_output=True).stdout
                ).digest()

            assert digest("bladex") == digest("im_restore"), table
        print(
            f"Restored and matched all rows across {len(tables)} IM tables", flush=True
        )


if __name__ == "__main__":
    main()
