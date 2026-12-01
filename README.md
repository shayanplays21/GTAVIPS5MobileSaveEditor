# Garage Mobile (unofficial)

An in-progress mobile companion/port for editing GTA VI story-mode saves on PS5.

**This is a modified, unofficial project. It is not the official Save Garage app and is not made, checked, or supported by NotHGM.**

Based on Save Garage by NotHGM (https://github.com/NotHGM/save-garage)

Original project: https://github.com/NotHGM/save-garage

## Status

This repository is the mobile port workspace. The first milestone is a verified mobile runtime for the existing editor and its local service. It is **not yet a working save editor or installable Android/iOS app**.

The original application is not just a static webpage. Its browser UI calls a Python local service (engine/app.py), and the PS5 connects to the computer during Data Transfer. The service also coordinates GarlicSaves sign-in and save decryption/re-encryption. A WebView pointed at the original website cannot replace those components.

## Platform plan

- **Android:** package the original Python engine and its dependencies with a native Android shell; expose the local editor UI through a restricted WebView; implement and test the PS5 transfer listeners and file storage on-device.
- **iOS:** build a separate native host and evaluate an iOS-compatible Python/runtime strategy. Do not assume Android networking, filesystem, or background behavior carries over to iOS.
- **Shared UI:** adapt the original mobile-responsive web UI, retaining its editor and save-format logic rather than reimplementing GTA save parsing in JavaScript.

## Important constraints

- The PS5 and phone must be on the same network for the documented local transfer workflow. Guest Wi-Fi/client isolation can prevent the PS5 from reaching the phone.
- The upstream transfer flow uses TCP ports 1004 and 1005. Mobile OS firewall, local-network permission, and listener behavior must be tested on real devices.
- Save editing requires a GarlicSaves account and internet access for decrypt/re-encrypt operations.
- A successful build is not proof of a successful PS5 transfer. Each platform milestone must be tested separately.
- Always keep an untouched copy of the original save. Editing can corrupt a save.

## Android prototype

An initial native Android diagnostics shell now lives in `android/`. It reports Wi-Fi connectivity, local IPv4 addresses, and whether TCP ports 1004/1005 can be bound. This is deliberately only a network-readiness prototype: it does **not** run the Save Garage Python engine, accept PS5 transfers, or edit saves. The GitHub Actions workflow in `.github/workflows/android.yml` is configured to build a debug APK and publish it as an artifact when the workflow completes.

## Build status

See [PORTING_PLAN.md](PORTING_PLAN.md) for the implementation stages and verification checklist.

## Credits and licence

Save Garage is GPL-3.0. This project must retain the upstream LICENSE and NOTICE when upstream code is incorporated. The upstream NOTICE contains additional terms for NotHGM's contributions, including the attribution above, a clear modified/unofficial label, and a different project name and logo. Artwork and other assets are separately licensed; do not copy them unless their terms allow it.

This project is not affiliated with Sony Interactive Entertainment, Rockstar Games, or Take-Two Interactive.