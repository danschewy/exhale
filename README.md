# Exhale

A breathing app for Android TV and Google TV. A bloom of light opens as you breathe in and closes as you
breathe out. The background is pure black, so on a projector the room brightens and dims with your breath.

![The bloom, fully open](docs/breathe-in.png)

## Techniques

| Technique | Pattern in seconds | For |
|---|---|---|
| Calm | In 4, out 6 | Slowing down |
| Even | In 5, out 5 | A steady pace |
| Box | In 4, hold 4, out 4, hold 4 | Focus |
| 4-7-8 | In 4, hold 7, out 8 | Bedtime |
| Sigh | In 3, a little more 1, out 8 | A quick reset |
| Alternate | In 4, out 6, switching nostrils | Following the light left and right |
| Hum | In 4, hum 8 | Humming softly; the light trembles with you |

| ![Choosing a technique](docs/choose.png) | ![Alternate nostril](docs/alternate.png) | ![Hum](docs/hum.png) |
|---|---|---|

## Install

Needs Android 8 or newer on the TV. There is no touch control, so it is not for phones.

**With a computer.** Turn on USB debugging on the TV, download the APK from
[Releases](https://github.com/danschewy/exhale/releases/latest), then:

```bash
adb connect <tv-ip>:5555
adb install Exhale.apk
```

**With only the TV.** Install Downloader by AFTVnews from the Play Store, allow it to install unknown apps, and enter:

```
github.com/danschewy/exhale/releases/latest/download/Exhale.apk
```

Play Protect may say it does not recognise the app. Turn USB debugging off again when you are done.

## Remote

| Button | Choosing | In a session |
|---|---|---|
| Left, right | Technique | Show the time left |
| Up, down | 1, 2, 3, 5 or 10 minutes | Show the time left |
| OK | Begin | Pause, continue |
| Back | Close | Stop |

It asks for no permissions, so it has no internet access, and it makes no sound.

## Build

JDK 17 to 22 and Android SDK platform 34.

```bash
./gradlew assembleRelease
./install.sh <tv-ip>
```

To add a technique, add an entry to `ALL` in
[Technique.java](app/src/main/java/app/exhale/tv/Technique.java).

## Please note

This is not medical advice. If you feel lightheaded, stop and breathe normally, and skip the long holds.

The [Outfit](https://fonts.google.com/specimen/Outfit) typeface is under the SIL Open Font License
([FONT-LICENSE-OFL.txt](FONT-LICENSE-OFL.txt)). Not affiliated with Apple.
