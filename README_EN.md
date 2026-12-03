# st2upods

**System-level control for the MOONDROP Space Travel 2 Ultra (MD-TWS-043) on Xiaomi HyperOS**

[![Platform](https://img.shields.io/badge/Platform-Android-green?style=flat-square&logo=android)](https://android.com)
[![LSPosed](https://img.shields.io/badge/Framework-LSPosed-blueviolet?style=flat-square)](https://github.com/LSPosed/LSPosed)
[![HyperOS](https://img.shields.io/badge/ROM-HyperOS-orange?style=flat-square)](https://hyperos.mi.com)
[![License](https://img.shields.io/badge/License-GPL--3.0-blue?style=flat-square)](LICENSE)

Version **1.0** ｜ Package `st2upods.app` ｜ Default language: Simplified Chinese

<p align="center">
  <img src="screenshots/01-light.png" width="30%" />
  <img src="screenshots/02-dark.png" width="30%" />
  <img src="screenshots/04-card.png" width="30%" />
</p>

---

## What this is

Xiaomi's system UI has first-class support for its own earbuds: a notification card, the Focus Island,
the Fusion Device Center, and an advanced headset page in Settings. Third-party earbuds get none of it.

This project is an **LSPosed module** that plugs the Space Travel 2 Ultra into those surfaces. It talks to
the earbuds directly over Qualcomm GAIA v4 on classic Bluetooth SPP — reading battery levels, switching
noise modes and output gain — and feeds the results to the system UI.

**The official app does not need to be running** (in fact the two cannot run at the same time, see below).

---

## Features

### Earbud control

- **Three noise modes** — Transparency / ANC / Off, cycling in the same order as the earbud's button
- **Per-earbud battery** — read directly over GAIA (this model has no charging case)
- **Output gain** — Low / Medium / High
- **State sync** — long-pressing the earbuds updates the UI

### HyperOS integration

| Surface | Behaviour |
|---|---|
| **Notification card** | Product image + `Space Travel 2 Ultra` + battery + cycle-ANC / disconnect |
| **Focus Island** | Shows battery on connect, **auto-collapses after 5 s** (can also be swiped away; the card stays) |
| **Fusion Device Center** | Headset entry card with battery |
| **System Settings** | Advanced headset page and Bluetooth device details |

### UI

- Simplified Chinese / Traditional Chinese / English
- Separate light and dark product artwork
- About page with author, modifier, repository and license

---

## Scope

**Supports MOONDROP Space Travel 2 Ultra (MD-TWS-043) only.**

Wire format and command mapping were verified on real hardware — see
[docs/PROTOCOL.md](docs/PROTOCOL.md); Focus Island implementation notes are in
[docs/ISLAND.md](docs/ISLAND.md) (Chinese).

---

## Requirements

- Xiaomi / Redmi device running **HyperOS** (Android 15+)
- **LSPosed** API ≥ 101, device rooted
- Focus Island features target HyperOS 3

---

## Installation

1. Install the APK;
2. Enable the module in LSPosed and select these scopes:

   ```
   com.android.bluetooth
   com.xiaomi.bluetooth
   com.milink.service
   com.android.systemui
   com.android.settings
   ```

3. Restart the scopes or reboot;
4. Connect the earbuds — the module takes over automatically.

---

## ⚠️ Conflict with the official app

**The official MOONDROP app and this module cannot run at the same time.**

The earbuds' SPP channel serves only one client. With the official app running in the background the
module's connection fails (`RFCOMM connect failed`). Force-stop the official app before using this module.

---

## Known limitations

| Item | Notes |
|---|---|
| Focus Island artwork | The ROM draws its own island using the device model's artwork; it cannot be replaced, so module mode suppresses it and posts its own island instead |
| Card and island share content | On HyperOS 3 both read `iconTextInfo`; "full name on the card, battery only on the island" is not achievable |
| Rapid toggling | ANC reports are ignored for 900 ms after our own SET, to avoid a lagging echo overwriting the state |
| Spatial audio, EQ | Not supported by this model; not exposed in the UI |
| Indicator light | Not supported (`00 1D 26 01` gets no reply); feature removed |

---

## Troubleshooting

**Card and Focus Island disappeared after updating the module?**

Reboot, or force-stop the scoped apps in LSPosed.

Resource IDs can change between module versions, while long-running processes such as
`com.xiaomi.bluetooth` still hold the old resource table — loading the product image then fails
(`product bitmap unavailable` in the log). Restarting the process fixes it.

**The card shows up but the Focus Island does not?**

Check that Settings → Focus Island is set to "Module" and that "Show timing" includes "On connect".

**The module reports as active, but connecting the earbuds does nothing?**

The official MOONDROP app may be holding the SPP channel. Force-stop it and retry.

---

## Building

JDK 21, Android SDK 37, Gradle 9.4.1, AGP 9.1.

```bash
echo "sdk.dir=/path/to/android-sdk" > local.properties
./gradlew :app:assembleRelease
```

> **Two hard requirements**
>
> - AGP 9 needs `compileSdkMinor = 0`, otherwise `platforms;android-37.0` cannot be resolved and the
>   build stops at `Failed to find Platform SDK`.
> - Keep `isShrinkResources = false` in release. Resource shrinking strips strings the hook reads via
>   `R.string.xxx`, which makes the Focus Island builder throw `Resources$NotFoundException`.

---

## Credits & License

Derived from [PuddingPods](https://github.com/lingbai-rong/PuddingPods) (originally for the MOONDROP PUDDING):

- **Original author**: 融億 — [Coolapk](http://www.coolapk.com/u/30640322) ｜ [GitHub](https://github.com/lingbai-rong/PuddingPods)
- **Modified by**: ganshity — [Coolapk](http://www.coolapk.com/u/21149771) ｜ [GitHub](https://github.com/Shizuku-moe)
- **This repository**: <https://github.com/Shizuku-moe/st2u-pods>
- Upstream references: [OppoPods](https://github.com/1812z/OppoPods), [HyperPods](https://github.com/Art-Chen/HyperPods)
- UI components: [Miuix](https://github.com/YuKongA/miuix)

Licensed under **GPL-3.0**, see [LICENSE](LICENSE).
