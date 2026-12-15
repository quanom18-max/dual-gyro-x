# DUAL GYRO X

A two-phone Android gaming-controller experiment:
- **Controller** app for the LG X42019: reads the phone's gyroscope and provides a customizable controller-layout prototype.
- **Receiver** app for the Samsung Galaxy A16 LTE: checks Android USB accessory detection.

## Compatibility limits

This is an early prototype, not a finished game-input injector. A cable alone does not make one Android phone a USB gamepad. The phones need compatible USB host/accessory roles and a communication protocol. Injecting touch into arbitrary games requires an authorized Android input method and may be restricted by firmware or game anti-cheat.

The first milestone is verifying gyro readings and USB role negotiation. PUBG Mobile, Blood Strike, and Minecraft compatibility is not yet established. No anti-cheat bypass is included.

## Build

GitHub Actions builds debug APKs on pushes to `main` and manual workflow runs. Open **Actions → Android APK builds → latest run → Artifacts**.

APK outputs:
- `controller/build/outputs/apk/debug/controller-debug.apk`
- `receiver/build/outputs/apk/debug/receiver-debug.apk`

The apps currently provide diagnostic screens only. Customizable buttons, swipe aiming, USB data transport, and game-input integration are future milestones.
