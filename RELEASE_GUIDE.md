# Pekua Blood Donor — Google Play Release Guide

## 1. App Configuration Summary

- **App Name:** Pekua Blood Donor
- **Application ID:** `com.aistudio.pekuablood.dnkprq`
- **Namespace:** `com.example`
- **Version Code:** `1`
- **Version Name:** `1.0`
- **Min SDK:** `24` (Android 7.0+)
- **Target / Compile SDK:** `37`
- **R8 Minification & Resource Shrinking:** Enabled in `release` build (`isMinifyEnabled = true`, `isShrinkResources = true`)
- **ProGuard Mapping File:** Generated at `app/build/outputs/mapping/release/mapping.txt` (copied to `.build-outputs/mapping.txt`)
- **Permissions:** `INTERNET`, `ACCESS_NETWORK_STATE` (minimal, install-time only — no runtime dangerous permissions required; dialing uses `ACTION_DIAL` intent)
- **Architecture Support:** Pure Kotlin/Compose/Room/OkHttp (no 32-bit native `.so` binaries), compatible with 64-bit devices (`arm64-v8a`, `x86_64`)

## 2. Secure Signing Setup & Keystore Backup

This project reads release signing credentials exclusively from environment variables (never hardcoded in source code):

- `KEYSTORE_PATH` — path to your `.jks` upload keystore (default fallback: `my-upload-key.jks`)
- `STORE_PASSWORD` — keystore password
- `KEY_PASSWORD` — key password
- `keyAlias` — `upload`

### Generate a New Upload Keystore

```bash
bash scripts/generate-upload-keystore.sh
```

> **CRITICAL BACKUP WARNING:** Store your `.jks` upload keystore file and passwords in at least two secure offline locations (e.g., encrypted password manager + offline USB/vault). Never commit `.jks`, `.keystore`, `.p12`, or passwords to GitHub or any public repository.

### Build Signed Release APK & AAB

```bash
export KEYSTORE_PATH="$HOME/android-keystores/pekua-upload-key.jks"
read -s -p "Store password: " STORE_PASSWORD && export STORE_PASSWORD && echo
read -s -p "Key password: " KEY_PASSWORD && export KEY_PASSWORD && echo
bash scripts/build-release.sh
```

Or in **AI Studio**: use the **Settings menu** to export a signed APK/AAB directly using your managed signing configuration.

## 3. Uploading the AAB to Google Play Console

1. Sign in to [Google Play Console](https://play.google.com/console) and click **Create app**.
2. Fill in App Name (`Pekua Blood Donor`), default language, **App**, and **Free**.
3. Enable **Play App Signing** (recommended; Google manages your app signing key while your local `.jks` serves as your upload key).
4. Complete the **App content** checklist:
   - **Privacy Policy:** Replace `https://example.com/privacy-policy` in `AppConstants.kt` with your live hosted Privacy Policy URL before publishing.
   - **Ads:** Select "No, my app does not contain ads."
   - **Data safety:** Declare that the app fetches publicly listed donor directory data from GitHub and caches it locally on device (no analytics, no ad SDKs, no location/media collection).
   - **Target audience / Content rating:** Complete the IARC questionnaire.
5. Prepare **Store listing** assets:
   - Short & full description (Bengali and/or English)
   - High-res app icon (512×512 PNG)
   - Feature graphic (1024×500 PNG)
   - Phone screenshots (minimum 2)
6. Go to **Testing → Internal testing** (or **Production**), create a new release, and upload `app-release.aab`.
7. Upload `.build-outputs/mapping.txt` as the **R8 / ProGuard deobfuscation file** on the same release page so Play Console stack traces are readable.
8. Add release notes, review warnings, and roll out the release.

## 4. Remaining Manual Steps Before Publication

- Replace `PRIVACY_POLICY_URL` (`https://example.com/privacy-policy`) with your real live Privacy Policy URL.
- Generate and securely back up your permanent upload keystore (if not using AI Studio's managed APK/AAB export).
- Verify your live GitHub URLs (`Donors.json` and `notice.json`) contain valid production entries and active/inactive notice status as desired.
- Complete Google Play Console identity verification, store graphics, Data Safety form, and Content Rating questionnaire.
- For future updates, increment `versionCode` (e.g., `2`) and `versionName` (e.g., `"1.1"`) in `app/build.gradle.kts`.
