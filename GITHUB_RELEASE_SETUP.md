# Automatic Debug APK Build & Permanent GitHub Release Setup

This project includes `.github/workflows/build-apk-release.yml`, a reusable GitHub Actions workflow that works with AI Studio Android apps without hardcoding app names, application IDs, or personal access tokens.

## How It Works
1. Push/publish this project to GitHub (e.g., `https://github.com/pekuadonorsteam/Donorsapk`) via AI Studio's **GitHub** button.
2. GitHub Actions automatically runs **Build Debug APK & Publish Release** on every push to `main`/`master` (or manually via **Actions → Build Debug APK & Publish Release → Run workflow**).
3. It uses GitHub's built-in `GITHUB_TOKEN` (`permissions: contents: write`) — no personal access token is needed.
4. It automatically generates a `debug.keystore` in CI if none exists (or restores `DEBUG_KEYSTORE_BASE64` from repository Secrets if you add one for consistent update signatures).
5. It compiles `:app:assembleDebug`, verifies the APK with `apksigner`, uploads a workflow artifact, and publishes/updates the permanent **`latest`** GitHub Release.

## Permanent Direct APK Download URL
Replace `<OWNER>` and `<REPO>` with your GitHub account and repository name:

```text
https://github.com/<OWNER>/<REPO>/releases/latest/download/app-debug.apk
```

For `pekuadonorsteam/Donors-pekua-apk`:

```text
https://github.com/pekuadonorsteam/Donors-pekua-apk/releases/latest/download/app-debug.apk
```

> **Public vs Private Repo:** Make the repository **public** for direct one-tap downloads on any Android phone. On a **private** repo, sign in to GitHub on your phone browser first.
