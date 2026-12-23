#!/usr/bin/env python3
"""Giry Desktop: small, consent-based ADB helper for the Giry debug APK."""

import argparse
import getpass
import hashlib
import hmac
import os
import secrets
import subprocess
import sys
from pathlib import Path

PACKAGE = "com.giry.mobile"
BASE = Path.home() / ".giry"
TOKEN_FILE = BASE / "token"


def run_adb(*args: str) -> subprocess.CompletedProcess:
    try:
        return subprocess.run(
            ["adb", *args],
            capture_output=True,
            text=True,
            timeout=20,
            check=False,
        )
    except FileNotFoundError:
        raise RuntimeError("adb не найден. Установите Android Platform Tools и добавьте adb в PATH.")
    except subprocess.TimeoutExpired:
        raise RuntimeError("ADB не ответил за отведённое время.")


def ensure_token() -> str:
    BASE.mkdir(parents=True, exist_ok=True)
    if not TOKEN_FILE.exists():
        token = secrets.token_urlsafe(32)
        TOKEN_FILE.write_text(token, encoding="utf-8")
        try:
            os.chmod(TOKEN_FILE, 0o600)
        except OSError:
            pass
        print(f"Создан локальный токен: {TOKEN_FILE}")
        print("Сохраните его в менеджере паролей. Для первого запуска введите его ниже.")
        return token
    return TOKEN_FILE.read_text(encoding="utf-8").strip()


def authenticate() -> bool:
    expected = ensure_token()
    supplied = getpass.getpass("Giry token: ")
    return hmac.compare_digest(expected, supplied)


def selected_serial(args) -> list[str]:
    return ["-s", args.serial] if args.serial else []


def check_device(args) -> bool:
    result = run_adb(*selected_serial(args), "get-state")
    if result.returncode != 0 or result.stdout.strip() != "device":
        print("Устройство не готово. Проверьте adb devices и подтвердите RSA/беспроводной запрос на телефоне.")
        if result.stderr.strip():
            print(result.stderr.strip())
        return False
    print("ADB: устройство подключено и авторизовано.")
    return True


def get_logs(args) -> int:
    # run-as works only for this app's debuggable build; release builds must use in-app SAF export.
    result = run_adb(
        *selected_serial(args),
        "exec-out", "run-as", PACKAGE,
        "cat", "files/events.jsonl"
    )
    if result.returncode != 0:
        print("Не удалось прочитать журнал. Нужна debug-сборка Giry Mobile.")
        if result.stderr.strip():
            print(result.stderr.strip())
        return 2
    BASE.mkdir(parents=True, exist_ok=True)
    destination = BASE / "events.jsonl"
    destination.write_text(result.stdout, encoding="utf-8")
    print(f"Журнал сохранён: {destination}")
    return 0


def main() -> int:
    parser = argparse.ArgumentParser(prog="giry", description="Giry Anti-Theft Desktop CLI")
    parser.add_argument("command", choices=("status", "logs"))
    parser.add_argument("--serial", help="ADB serial, если подключено несколько устройств")
    args = parser.parse_args()

    if not authenticate():
        print("Доступ запрещён.")
        return 1
    if not check_device(args):
        return 2

    if args.command == "status":
        print("Giry Mobile: ADB доступен. Проверка наличия приложения...")
        result = run_adb(*selected_serial(args), "shell", "pm", "path", PACKAGE)
        print("Приложение установлено." if result.returncode == 0 and result.stdout.strip()
              else "Пакет Giry Mobile не найден.")
        return 0
    return get_logs(args)


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except RuntimeError as exc:
        print(f"Ошибка: {exc}", file=sys.stderr)
        raise SystemExit(2)
