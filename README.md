# DANZ HOSTING V3

Responsive Android hosting panel redesign, shared-storage project manager, ZIP extraction with path-traversal protection, local backups, embedded Node.js Mobile runtime integration, and a local-only worker manager.

## Build
Push this repository to GitHub `main`. GitHub Actions downloads the official Node.js Mobile v18.20.4 Android release archive, packages `libnode.so`, and builds the APK. Artifact: `DANZ-HOSTING-V3-debug`.

## Runtime design
One embedded Node.js runtime hosts a local manager on `127.0.0.1:37291`. Each deployment is loaded in a Node `worker_threads` worker; start/stop/status endpoints are loopback-only. Project source belongs under `/storage/emulated/0/DANZ-HOSTING/Projects`.

## Important limits
- Projects must already include compatible `node_modules`; the app does not run `npm install`.
- Node.js Mobile is not identical to desktop Node. Some APIs, especially APIs that create child processes, are unsupported. Native npm addons must be Android-compatible.
- One Node runtime instance is used; projects run as worker threads within it. Worker termination may not gracefully close every external socket; bots should handle shutdown signals.
- The GitHub workflow depends on the upstream Node.js Mobile release asset naming and archive layout. If upstream changes the archive, the workflow will fail visibly instead of producing a fake runtime APK.
- Android may restrict background execution. Foreground service notification is used, but 24/7 operation is not guaranteed.
- WhatsApp automation must follow WhatsApp's terms and may disconnect. Protect auth/session folders and bot tokens.
