#!/usr/bin/env bash
set -euo pipefail

# Securely generates a new Android upload keystore for Google Play App Signing.
# NEVER commit the generated .jks file or passwords to version control.

KEYSTORE_OUT="${1:-$HOME/android-keystores/pekua-upload-key.jks}"
KEY_ALIAS="${KEY_ALIAS:-upload}"
VALIDITY_DAYS="${VALIDITY_DAYS:-10000}"

if [[ -f "$KEYSTORE_OUT" ]]; then
  echo "ERROR: Keystore already exists at: $KEYSTORE_OUT"
  echo "Refusing to overwrite an existing upload key."
  exit 1
fi

mkdir -p "$(dirname "$KEYSTORE_OUT")"

echo "Generating 4096-bit RSA upload keystore at: $KEYSTORE_OUT"
echo "Key alias: $KEY_ALIAS"
echo "You will be prompted interactively for passwords and certificate details."
echo ""

keytool -genkeypair \
  -v \
  -keystore "$KEYSTORE_OUT" \
  -keyalg RSA \
  -keysize 4096 \
  -validity "$VALIDITY_DAYS" \
  -alias "$KEY_ALIAS"

chmod 600 "$KEYSTORE_OUT"

echo ""
echo "Keystore created successfully."
echo "IMPORTANT:"
echo "1. Back up $KEYSTORE_OUT and its passwords in a secure password manager / offline vault."
echo "2. Never commit this file to GitHub or any public repository."
echo "3. Export KEYSTORE_PATH, STORE_PASSWORD, and KEY_PASSWORD before running scripts/build-release.sh"
