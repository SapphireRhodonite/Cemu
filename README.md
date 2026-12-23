# WatermelonU

<p align="center">
  <img src=".github/images/readme/watermelonu-readme-banner.png" width="900" alt="WatermelonU — Wii U emulation for Android handhelds" />
</p>

WatermelonU is my Wii U emulator for Android handhelds, built on [Cemu](https://cemu.info/) and [SSimco's Android port](https://github.com/SSimco/Cemu). I designed the interface for controllers, with support for single-screen devices and compatible dual-screen handhelds.

<p align="center">
  <a href="https://github.com/SapphireRhodonite/Cemu/releases"><img src=".github/images/readme/github-download-apk.png" width="147" alt="Find WatermelonU on GitHub Releases" /></a>
  <a href="#install"><img src=".github/images/readme/obtainium-official.png" width="147" alt="Get it on Obtainium" /></a>
  <a href="https://github.com/SapphireRhodonite/Cemu/issues/new/choose"><img src=".github/images/readme/report.png" width="147" alt="Report a bug or suggest a feature" /></a>
</p>

[Install](#install) · [Quick start](#quick-start) · [Screens and controls](#screens-and-controls) · [Features](#features) · [Compatibility](#performance-and-compatibility) · [Reporting issues](#reporting-issues) · [Credits](#credits)

<p align="center">
  <img src=".github/images/readme/library.png" width="31%" alt="WatermelonU game library" />
  <img src=".github/images/readme/tv-screen.png" width="31%" alt="Super Mario Maker on the TV screen" />
  <img src=".github/images/readme/gamepad-screen.png" width="31%" alt="Super Mario Maker on the GamePad screen" />
</p>

## Install

| What you need | Details |
| --- | --- |
| **Device** | Android 11 or newer, arm64, and a compatible Vulkan 1.1 or newer driver. |
| **GitHub APK** | Open [GitHub Releases](https://github.com/SapphireRhodonite/Cemu/releases), select a release explicitly identified as **WatermelonU**, and download its APK from **Assets**, not the source archive. Older Cemu Android releases are different apps. If no WatermelonU release is listed, please wait for one. |
| **Obtainium** | Wait until a WatermelonU release is published. In [Obtainium](https://github.com/ImranR98/Obtainium), choose **Add App** and enter `https://github.com/SapphireRhodonite/Cemu`. The repository also contains older Cemu releases: use the release-title and APK filters only after checking the published WatermelonU release and asset names, and verify that the selected APK is WatermelonU before installing. I have not tested this setup with the published release yet. |
| **Games and data** | Games, keys and system files are not included. Use your own legally obtained files. |

Back up your saves before installing or changing emulator builds, and check the selected storage location. Check the release notes for version-specific requirements and limitations.

## Quick start

1. In **Settings → General → Add game path**, select your games folder.
2. If a game requires `keys.txt`, put your own file in the app's data folder, accessible through **Menu → Open WatermelonU folder**. Never share your keys.
3. In **Settings → Input → Controller 1**, assign and configure a controller. A fresh install has no controller assigned.
4. Open a game. On a compatible dual-screen handheld, open the in-game menu and enable **Show GamePad** and **GamePad on other screen**. Both are off on a fresh install.

## Screens and controls

| Setup | What you can do |
| --- | --- |
| **Single screen** | Use WatermelonU on one display and choose how to show the GamePad. |
| **Dual screen** | Show the TV and GamePad on separate displays on compatible devices, swap them, or show the GamePad on the TV screen. |
| **Scaling** | Adjust the TV and GamePad scaling separately; touch input follows the selected scaling. |
| **Controller** | Navigate the library, menus and settings with a controller, and configure your inputs. |

## Features

| Feature | Details |
| --- | --- |
| **Library** | Browse games with artwork and controller-friendly menus. |
| **Wii Remote** | Configure MotionPlus and Nunchuk options and use the TV touch pointer. |
| **amiibo** | Scan from a file and reuse recent entries. |
| **Vulkan** | Use the system driver or a supported custom driver. |

### Wii Remote and motion

Wii Remote emulation includes MotionPlus and Nunchuk options. When your device controller is assigned to a Wii Remote, touches on the TV screen can act as its pointer. Press the emulated Wii Remote's HOME button to connect it. Motion depends on your device's sensors and settings; some Wii Remote motion behavior remains untested.

### amiibo

Scan an amiibo dump from a file through the in-game menu. Recently used files are listed for reuse, and game writes go to an app-owned copy. Physical amiibo scanning through NFC is included, but I haven't tested it on an NFC device yet.

### Vulkan drivers

The system driver and custom drivers such as Turnip can behave differently across games and devices. If a custom driver fails to start, the app falls back to the system driver. Include the exact driver and version when reporting a problem.

## Performance and compatibility

WatermelonU is an early project: some games crash, need system resources from your own Wii U, or have untested areas. Performance and compatibility vary by game, device, GPU, driver and settings. Some fixes were made against particular game regions and updates and may not apply to others.

During development I tested games on an RG DDS with an Adreno GPU using the stock Qualcomm driver and Turnip. I also checked a release build on an AYN Odin 3 and a Retroid Pocket Duo. Coverage on other GPUs is still being explored; those checks do not guarantee compatibility on every device or game. The Wii Balance Board and some other peripherals are not emulated, and some screen-option combinations remain untested. See the [release notes](https://github.com/SapphireRhodonite/Cemu/releases) for specific results and known issues.

## Reporting issues

[Report a bug or suggest a feature](https://github.com/SapphireRhodonite/Cemu/issues/new/choose). For a bug, include the app version, device, game region and update, driver, display settings, steps, and what you expected versus what happened.

For crashes, **Menu → Share log file** can provide `log.txt`. Sharing it is optional: remove personal paths, account information, tokens and other private data first. If you cannot safely redact it, don't upload it. **Do not upload ROMs, game files, keys, NAND, BIOS, firmware or personal data.**

## Credits

- [Cemu team and contributors](https://github.com/cemu-project/Cemu) — Cemu.
- [SSimco and contributors](https://github.com/SSimco/Cemu) — the Android port on which WatermelonU builds.
- dfdx047 — Fractal fixes I ported.
- LuismaSP89 — ZombiU fixes from Cemu pull requests [#2047](https://github.com/cemu-project/Cemu/pull/2047) and [#2048](https://github.com/cemu-project/Cemu/pull/2048).
- Everyone who tested early builds and shared feedback — thank you!

## License

Cemu is licensed under the [Mozilla Public License 2.0](LICENSE.txt). Dependencies and individual files may have their own licenses, as specified in their directories or file headers.
