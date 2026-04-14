#!/usr/bin/env python3
"""
Manage OneZero SSH tunnels via bastion host.

Default mapping:
  local 10320 -> 147.160.254.6:10320
  local 10319 -> 147.160.254.6:10319

Usage:
  python3 deploy/onezero_ssh_tunnel.py restart
  python3 deploy/onezero_ssh_tunnel.py status
  python3 deploy/onezero_ssh_tunnel.py stop
"""

from __future__ import annotations

import argparse
import os
import socket
import subprocess
import sys
from dataclasses import dataclass


@dataclass(frozen=True)
class Tunnel:
	local_port: int
	remote_host: str
	remote_port: int


DEFAULT_TUNNELS = [
	Tunnel(local_port=10320, remote_host="147.160.254.6", remote_port=10320),
	Tunnel(local_port=10319, remote_host="147.160.254.6", remote_port=10319),
]


def run(cmd: list[str], check: bool = True) -> subprocess.CompletedProcess:
	return subprocess.run(cmd, text=True, capture_output=True, check=check)


def tunnel_pattern(bastion_host: str, tunnel: Tunnel) -> str:
	return (
		f"ssh.*{tunnel.local_port}:{tunnel.remote_host}:{tunnel.remote_port}"
		f".*{bastion_host}"
	)


def stop_tunnels(bastion_host: str, tunnels: list[Tunnel]) -> None:
	for tunnel in tunnels:
		pattern = tunnel_pattern(bastion_host, tunnel)
		run(["pkill", "-f", pattern], check=False)


def check_bastion(user: str, host: str, key_path: str) -> bool:
	cmd = [
		"ssh",
		"-o",
		"ConnectTimeout=8",
		"-o",
		"StrictHostKeyChecking=no",
		"-i",
		key_path,
		f"{user}@{host}",
		"echo",
		"bastion-ok",
	]
	try:
		cp = run(cmd, check=True)
		return "bastion-ok" in cp.stdout
	except subprocess.CalledProcessError:
		return False


def start_tunnels(user: str, host: str, key_path: str, tunnels: list[Tunnel]) -> None:
	for tunnel in tunnels:
		cmd = [
			"ssh",
			"-N",
			"-f",
			"-i",
			key_path,
			"-o",
			"ExitOnForwardFailure=yes",
			"-o",
			"ServerAliveInterval=30",
			"-o",
			"ServerAliveCountMax=3",
			"-o",
			"StrictHostKeyChecking=no",
			"-L",
			f"{tunnel.local_port}:{tunnel.remote_host}:{tunnel.remote_port}",
			f"{user}@{host}",
		]
		run(cmd, check=True)


def is_port_listening(port: int) -> bool:
	try:
		cp = run(["lsof", "-nP", f"-iTCP:{port}", "-sTCP:LISTEN"], check=False)
		return cp.returncode == 0 and bool(cp.stdout.strip())
	except FileNotFoundError:
		return False


def can_connect_local(port: int, timeout: float = 2.0) -> bool:
	with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as sock:
		sock.settimeout(timeout)
		return sock.connect_ex(("127.0.0.1", port)) == 0


def show_status(bastion_host: str, tunnels: list[Tunnel]) -> bool:
	all_ok = True
	print("Tunnel status:")

	for tunnel in tunnels:
		pattern = tunnel_pattern(bastion_host, tunnel)
		cp = run(["pgrep", "-af", pattern], check=False)
		proc_ok = cp.returncode == 0 and bool(cp.stdout.strip())
		listen_ok = is_port_listening(tunnel.local_port)
		connect_ok = can_connect_local(tunnel.local_port)

		ok = proc_ok and listen_ok and connect_ok
		all_ok = all_ok and ok

		print(
			f"- {tunnel.local_port} -> {tunnel.remote_host}:{tunnel.remote_port} | "
			f"proc={'OK' if proc_ok else 'FAIL'} "
			f"listen={'OK' if listen_ok else 'FAIL'} "
			f"tcp={'OK' if connect_ok else 'FAIL'}"
		)

		if proc_ok:
			print(cp.stdout.strip())

	return all_ok


def parse_args() -> argparse.Namespace:
	parser = argparse.ArgumentParser(description="OneZero SSH tunnel manager")
	parser.add_argument(
		"action",
		choices=["start", "stop", "restart", "status"],
		nargs="?",
		default="restart",
		help="Action to execute (default: restart)",
	)
	parser.add_argument("--bastion-user", default="ec2-user")
	parser.add_argument("--bastion-host", default="13.215.120.134")
	parser.add_argument("--ssh-key", default="~/.ssh/id_ed25519_vts")
	return parser.parse_args()


def main() -> int:
	args = parse_args()
	key_path = os.path.expanduser(args.ssh_key)
	if not os.path.exists(key_path):
		print(f"SSH key not found: {key_path}")
		return 2

	if args.action in {"start", "restart"}:
		print("Checking bastion connectivity...")
		if not check_bastion(args.bastion_user, args.bastion_host, key_path):
			print("Bastion connectivity failed.")
			return 3
		print("Bastion reachable.")

	if args.action == "stop":
		stop_tunnels(args.bastion_host, DEFAULT_TUNNELS)
		print("Tunnels stopped.")
		return 0

	if args.action == "start":
		start_tunnels(args.bastion_user, args.bastion_host, key_path, DEFAULT_TUNNELS)
		ok = show_status(args.bastion_host, DEFAULT_TUNNELS)
		return 0 if ok else 1

	if args.action == "restart":
		stop_tunnels(args.bastion_host, DEFAULT_TUNNELS)
		start_tunnels(args.bastion_user, args.bastion_host, key_path, DEFAULT_TUNNELS)
		ok = show_status(args.bastion_host, DEFAULT_TUNNELS)
		return 0 if ok else 1

	ok = show_status(args.bastion_host, DEFAULT_TUNNELS)
	return 0 if ok else 1


if __name__ == "__main__":
	sys.exit(main())
