# Clocky

A full-screen desk / bedside clock for Android, built with the Galaxy Z Fold in mind.

![Themes](docs/preview_inner.jpg)

## Install

Download **[`dist/Clocky.apk`](dist/Clocky.apk)**, open it on the phone and allow
"Install unknown apps" for your browser / file manager when asked.
Requires Android 8.0+.

## Using it

| Action | What it does |
| --- | --- |
| Tap | Show / hide the settings bar |
| Swipe left / right | Next / previous theme |
| Double-tap | Toggle night mode (very dim) |
| Tap the theme name | Pick a theme from a list |

Settings bar chips: **Color** (themes that support it), **12/24-hour**, **Seconds**,
**Date**, **Brightness** (System, 60%, 35%, 15%, Night), **Fold** (Auto / Split / Full),
**Rotate** (Auto / Landscape / Portrait), **Weather**, **°F/°C**, **Location**.
Everything is remembered.

The screen stays on while Clocky is open, system bars are hidden, and the clock drifts a
few pixels every minute to protect the OLED from burn-in.

## Half-folded (Flex mode)

Clocky reads the hinge angle sensor. When the Fold is half open and sitting like a small
laptop, the clock moves to the top half and the bottom half shows the day, date, next
alarm, weather and battery level.

![Split layout](docs/preview_split.jpg)

If your phone doesn't rotate in that posture, set **Rotate: Landscape**; set
**Fold: Split** to force the split layout, or **Fold: Full** to turn it off.

## Themes

Digital Classic (10 colours), LED Matrix, Color Shift, Minimal, Flip Clock, Nixie Tube,
Analog Classic, Analog Neon, Blade Runner, Star Wars, Synthwave, Vaporwave, Sci-Fi HUD, Matrix,
Buzz Lightyear, Mighty Ducks, Ninja Turtles, Bluey, Cheetos, RGB, Christmas (with a countdown),
Hanukkah (lights the right number of candles each night), Cat, Dog, Nickelodeon, Ocean,
Cozy Fire, Cozy Mountain (the sky follows the real time of day),
Neon Cats (comic halftone wall with glowing neon cats and spell sigils).

The fan themes are inspired by their colours and vibe; they don't use any logos or character art.

## Weather

Current conditions (icon, temperature, high/low) show in the top-right corner, or next to the
date in the bottom half when the Fold is half open. Data comes from [Open-Meteo](https://open-meteo.com)
(free, no account or API key) and refreshes every 20 minutes.

Settings bar chips: **Weather** on/off, **°F/°C**, and the location chip, which opens a dialog
to type a city or go back to the phone's approximate location (Clocky asks for coarse
location permission the first time; deny it and just set a city instead).

## Building

No Gradle or Android Studio needed; `build.sh` uses the Android tools packaged by Ubuntu:

```sh
sudo apt-get install android-sdk-build-tools android-sdk-platform-23 apksigner zipalign dalvik-exchange
./build.sh          # -> dist/Clocky.apk
```

The APK is signed with `signing/clocky.keystore` (password `clocky-sideload`). It is
committed on purpose so that future builds have the same signature and install as updates
over the old one. It's only meant for sideloading, so don't use it for anything published.
GitHub Actions also builds the APK on every push (see the workflow's artifacts).
