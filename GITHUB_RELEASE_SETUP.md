# Automatic APK Build & Permanent GitHub Release Setup

This project includes `.github/workflows/build-apk-release.yml`, a reusable GitHub Actions workflow that compiles and publishes **both** `app-debug.apk` and the R8-optimized `app-release.apk` automatically using GitHub's built-in `GITHUB_TOKEN`.

## Permanent Direct Download URLs (`pekuadonorsteam/DX`)

- **Release APK (R8 optimized, smallest):**
  ```text
  https://github.com/pekuadonorsteam/DX/releases/latest/download/app-release.apk
  ```
- **Debug APK:**
  ```text
  https://github.com/pekuadonorsteam/DX/releases/latest/download/app-debug.apk
  ```

## Release Signing (Production vs Testing)
- If you do **not** add signing secrets, CI automatically creates a temporary test key (deleted right after the build) so `app-release.apk` is immediately installable for testing.
- For **permanent production signing**, add these three Repository Secrets under **Settings → Secrets and variables → Actions**:
  - `RELEASE_KEYSTORE_BASE64` — base64-encoded `.jks` upload keystore (key alias `upload`)
  - `RELEASE_STORE_PASSWORD`
  - `RELEASE_KEY_PASSWORD`
