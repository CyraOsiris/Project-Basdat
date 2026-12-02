#!/usr/bin/env python3
"""Generate a PBKDF2 hash compatible with PinHashUtil.java."""
import base64
import getpass
import hashlib
import secrets
import sys

ITERATIONS = 210_000
SALT_BYTES = 16

pin = getpass.getpass("Masukkan PIN (6-12 digit): ")
if not pin.isdigit() or not 6 <= len(pin) <= 12:
    print("PIN harus berupa 6 sampai 12 digit angka.", file=sys.stderr)
    raise SystemExit(1)
confirm = getpass.getpass("Ulangi PIN: ")
if pin != confirm:
    print("PIN tidak sama.", file=sys.stderr)
    raise SystemExit(1)
salt = secrets.token_bytes(SALT_BYTES)
derived = hashlib.pbkdf2_hmac("sha256", pin.encode(), salt, ITERATIONS, dklen=32)
encoded = "pbkdf2${}${}${}".format(
    ITERATIONS,
    base64.b64encode(salt).decode(),
    base64.b64encode(derived).decode(),
)
print("\nHash PIN (salin ke application-local.properties):")
print(encoded)
