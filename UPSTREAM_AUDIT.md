# Upstream audit

Audited upstream: https://github.com/NotHGM/save-garage
Audited main tree: cce8bab6ae4cf170a83cfc0cf243fe8d8b85ea0a

## Runtime shape

- Entry point: engine/main.py. It starts the service by importing engine/app.py.
- Local service: engine/app.py uses Python's ThreadingHTTPServer and serves both the web UI and JSON API.
- Default editor address: http://127.0.0.1:7283.
- UI assets: ui/index.html, ui/app.js, ui/styles.css, ui/tokens.css and local fonts/art assets. The UI is plain HTML/CSS/JavaScript; no frontend package manager or bundler is required by the inspected index.
- Declared Python requirements: cryptography >=41,<45 and psutil >=7,<8. This is not a complete dependency inventory; imports and subprocess calls throughout engine/ and vendor/ still need a systematic audit before packaging.
- The engine launches worker modules in subprocesses through engine/main.py --mod. A mobile runtime must account for this rather than only embedding the HTTP server.

## PS5 transfer

- Upstream transfer implementation is under vendor/poc/ (including discovery, pairing, download, metadata, source, and backend modules).
- The upstream transfer troubleshooting guide identifies TCP 1004 for the control connection and TCP 1005 for save data.
- The documented transfer requires the phone/host and PS5 to be on the same LAN with client isolation disabled.
- Mobile implementation must validate IPv4/IPv6 address advertisement, local-network permissions, and inbound socket acceptance on real devices.

## Service security and API

- The local API is documented in docs/API.md.
- The service defaults to loopback and restricts allowed networks and Host/Origin values.
- Desktop sessions can use a random port and SAVEGARAGE_TOKEN. The app's WebView bridge must preserve equivalent session isolation and must not expose the editor API to arbitrary LAN clients.
- GarlicSaves sign-in credentials and worker keys are stored in the service's private config; they must never be placed in WebView JavaScript, logs, or mobile app analytics.

## Mobile feasibility notes

- Android is the first implementation target because a bundled Python runtime and native Android WebView host are plausible, but Python subprocess behavior, cryptography wheels/native libraries, and inbound PS5 transfer sockets must be proven.
- iOS is a separate engineering problem. The existing Python service's subprocess model and network listeners cannot be assumed to work unchanged in an iOS app sandbox. A Swift host or carefully constrained service rewrite may be necessary.
- No app build or real-console test has been run in this audit. No mobile compatibility is claimed yet.

## Source and legal notices

The upstream project is GPL-3.0 and includes NOTICE terms for NotHGM's contributions. This repository retains the upstream LICENSE and NOTICE. The required modified-project attribution and distinct name are included in README.md. Upstream game artwork is separately copyrighted and has not been copied into this repository.