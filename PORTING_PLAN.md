# Mobile port plan

## What was verified in upstream

The upstream repository is NotHGM/save-garage. Its README describes a GTA VI story-save editor for PS5. The UI is served locally by a Python service; the service source imports the editor modules and serves the UI/API from ui/. The service defaults to loopback port 7283.

The upstream transfer notes document PS5-to-host TCP connections on ports 1004 (control) and 1005 (data). The service uses GarlicSaves for the PS5 save cryptographic workflow and requires a signed-in account. The UI alone is not the complete application.

## Architecture target

### Android
1. Bundle a pinned upstream source snapshot and preserve its GPL-3.0 licence and NOTICE.
2. Package a compatible Python runtime plus cryptography and psutil dependencies.
3. Start the service inside the app process (or a managed foreground service where Android lifecycle rules require it).
4. Bind the UI/API only to loopback; use a per-session secret and strict origin/host checks.
5. Use Android's document picker for import/export and app-private storage for temporary saves/backups.
6. Add a local-network permission/diagnostic screen and verify inbound PS5 connections on TCP 1004/1005 on physical hardware.
7. Load the local UI in a WebView with file access, arbitrary origins, and cleartext traffic disabled unless a narrowly scoped exception is required.

### iOS
1. Keep the same editor API contract, but use a separately engineered host.
2. Confirm whether an embedded Python runtime can support all upstream dependencies and subprocess behavior on iOS. If not, port the required service components to Swift or isolate unsupported features.
3. Request local-network permission and verify that iOS can accept the PS5's inbound TCP connections while the app is active.
4. Use document-picker APIs and app-private storage; do not assume unrestricted directory access.
5. Validate app lifecycle, backgrounding, and transfer reliability on a physical iPhone/iPad.

## Milestones and acceptance tests

- [x] M0 — Initial upstream audit: pinned tree `cce8bab6ae4cf170a83cfc0cf243fe8d8b85ea0a`; recorded the service/UI shape, transfer ports, API security model, and mobile risks in [UPSTREAM_AUDIT.md](UPSTREAM_AUDIT.md). A full import/subprocess/native-dependency inventory remains part of Android runtime work.
- [ ] M1 — Android runtime: launch the unchanged service and render its UI locally; verify health/state API.
- [ ] M2 — Android transfer: discover PS5, receive a save, show progress, and send it back on a real home network.
- [ ] M3 — Android editor: sign in, decrypt, edit a harmless field, re-encrypt, and confirm the PS5 loads the save.
- [ ] M4 — iOS runtime and UI: reproduce M1 with iOS-native lifecycle and storage.
- [ ] M5 — iOS transfer and edit: reproduce M2/M3 on a real iPhone/iPad.
- [ ] M6 — Release: reproducible builds, checksums, privacy disclosure, backup/restore guidance, and platform-specific troubleshooting.

## Current known blockers

- No mobile runtime has been implemented yet.
- No Android or iOS build has been tested.
- PS5 transfer to a phone has not been verified.
- The upstream UI and engine have not yet been copied into this repository. This avoids shipping an incomplete or stale upstream snapshot before the mobile runtime strategy is proven.

## Upstream references

- Source: https://github.com/NotHGM/save-garage
- Transfer troubleshooting: https://github.com/NotHGM/save-garage/blob/main/docs/transfer-network.md
- Upstream API reference: https://github.com/NotHGM/save-garage/blob/main/docs/API.md