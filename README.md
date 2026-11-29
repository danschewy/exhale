<h1 align="center">Exhale</h1>

<p align="center">A breathing app for your TV or projector.<br>Follow the light. It opens as you breathe in and closes as you breathe out.</p>

<p align="center"><img src="docs/breathe.gif" width="600" alt="A bloom of blue and violet light opening on Breathe in and closing on Breathe out"></p>

<p align="center">
  <a href="https://github.com/danschewy/exhale/releases/latest/download/Exhale.apk"><b>Download the APK</b></a>
  &nbsp;&nbsp;|&nbsp;&nbsp; <a href="#install">Install</a>
  &nbsp;&nbsp;|&nbsp;&nbsp; <a href="#build-it-yourself">Build it yourself</a>
</p>

The background is pure black, which on a projector means no light at all. Turn off the lamps and the whole room
brightens and dims with your breath.

- **Seven techniques**, each with its own colours, previewed at real speed before you start.
- **Made for the remote.** Arrows and OK do everything.
- **Words that step back.** After three rounds the instructions fade, so you can just watch.
- **Always ends on a breath out**, never halfway through one.
- **Private and small.** No permissions, no internet access, no account, no ads. Under 200 KB.

## Techniques

| | Technique | Pattern in seconds | Good for |
|:---:|---|---|---|
| <img src="docs/techniques/calm.png" width="84" alt=""> | **Calm** | In 4, out 6 | Slowing down |
| <img src="docs/techniques/even.png" width="84" alt=""> | **Even** | In 5, out 5 | Finding a steady pace |
| <img src="docs/techniques/box.png" width="84" alt=""> | **Box** | In 4, hold 4, out 4, hold 4 | Gathering your focus |
| <img src="docs/techniques/4-7-8.png" width="84" alt=""> | **4-7-8** | In 4, hold 7, out 8 | Bedtime, in warm light |
| <img src="docs/techniques/sigh.png" width="84" alt=""> | **Sigh** | In 3, a little more 1, out 8 | A quick reset |
| <img src="docs/techniques/alternate.png" width="84" alt=""> | **Alternate** | In 4, out 6, switching nostrils | Following the light from side to side |
| <img src="docs/techniques/hum.png" width="84" alt=""> | **Hum** | In 4, hum 8 | Humming softly while the light trembles |

## A look around

| Choose a technique and a length | Alternate leans to the side you breathe through |
|---|---|
| ![The technique picker with Box selected and 3 minutes set](docs/choose.png) | ![The bloom on the left with the words In through the left](docs/alternate.png) |

| Button | While choosing | In a session |
|---|---|---|
| Left, right | Change technique | Show the time left |
| Up, down | 1, 2, 3, 5 or 10 minutes | Show the time left |
| OK | Begin | Pause or continue |
| Back | Close the app | Stop and choose again |

## Install

For Android TV and Google TV with Android 8 or newer. There is no touch control, so it is not for phones.

### On the TV, no computer

1. Install **Downloader by AFTVnews** from the Play Store on your TV.
2. In the TV's settings, allow Downloader to install unknown apps.
3. Enter this address in Downloader and install:

   ```
   github.com/danschewy/exhale/releases/latest/download/Exhale.apk
   ```

### From a computer

1. On the TV, turn on USB debugging in Developer options.
2. Download [Exhale.apk](https://github.com/danschewy/exhale/releases/latest/download/Exhale.apk), then run:

   ```bash
   adb connect <tv-ip>:5555
   adb install Exhale.apk
   ```

3. Turn USB debugging off again.

Play Protect may say it does not recognise the app, because it is not on the Play Store. To remove Exhale,
uninstall it from the TV's app settings.

## Build it yourself

You need a JDK from 17 to 22 and Android SDK platform 34.

```bash
git clone https://github.com/danschewy/exhale
cd exhale
./gradlew assembleRelease
./install.sh <tv-ip>
```

It is plain Java drawn on a canvas, with no libraries. Your build is signed with your own debug key, so uninstall
the released version before installing it.

### Add a technique

Add an entry to `ALL` in [`Technique.java`](app/src/main/java/app/exhale/tv/Technique.java). The picker, colours,
timing and session length all follow from it:

```java
new Technique("Triangle", "Three equal sides", "In 4, hold 4, out 4",
    0xFF3FB283, 0xFF7A6CF0, 1, in(4), hold(4, 1), out(4)),
```

## Before you begin

Exhale is not medical advice. If you feel lightheaded, stop and breathe normally, and skip the long holds.

## License and credits

The code is under the [MIT License](LICENSE).

Set in [Outfit](https://fonts.google.com/specimen/Outfit), under the
[SIL Open Font License](FONT-LICENSE-OFL.txt).
