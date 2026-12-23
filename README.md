# DANZ HOSTING v2

A redesigned Android local project/deployment manager with dark premium navigation and GitHub Actions APK build.

## Important capability disclosure
This build is a local project manager, not yet a functioning Node.js hosting runtime. It can create project folders and import ZIP archives into app-private storage. It does not extract ZIPs, install npm dependencies, launch Node.js, connect Discord.js or Baileys, provide live process logs, or keep bots running. Buttons intentionally report that runtime execution is unavailable rather than pretending a bot started.

The Android app uses app-private storage. This is safer and reliable, but it is not directly browsable as a normal shared folder in every file manager. A future Storage Access Framework implementation can let the user choose a shared folder.

## Build
Push to GitHub main. GitHub Actions builds `app-debug.apk`; download it from the workflow Artifacts.
