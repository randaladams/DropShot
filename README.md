# Drop Shot for Fire TV

A one-button arcade game: a tennis ball swings on a rope, and you press **Select** to cut it so the ball drops through the hoop.

The game itself is `app/src/main/assets/index.html`. The rest of this folder is a small Android app that shows that page full screen on a Fire TV and passes the remote's buttons to it.

## Controls

| Button | What it does |
|---|---|
| Select (centre of the ring) or Play/Pause | Start, cut the rope, resume |
| Back | Pause; on the pause or title screen, quit |
| Menu | Pause |
| Down (title screen) | Timing calibration |
| Left / Right (title screen) | Fine-tune timing by 10 ms |
| Game controller A / B / Start | Same as Select / Back / Menu |

## Rules

- A clean swish through the hoop scores 2 points. If the ball touches the rim, it scores 1.
- You have 3 balls. A miss costs a ball, and every 5th level gives one back.
- Every level is checked when it is generated, so it can always be beaten. From level 3 you also get pegs, from level 4 moving hoops, and from level 6 pink bumpers.

## Timing

TVs and Bluetooth remotes add delay between pressing a button and seeing the result. To make up for it, the game:

1. Measures how long each button press took to reach the game, and rewinds the swing to the moment you actually pressed.
2. Adds your TV and remote delay, which you measure once with the calibration screen (press Down on the title screen). The game saves it.

Turning on your TV's **Game mode** also helps.

## Build the APK (one time, about 10 minutes)

1. Install **Android Studio** (free) from developer.android.com/studio.
2. **File → Open** and choose this `DropShot-FireTV` folder. Wait for the "Gradle sync" to finish. The first time, it downloads the Android tools.
3. **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
4. When it's done, click **locate**. Your file is `app/build/outputs/apk/debug/app-debug.apk`.

## Put it on your Fire TV Stick 4K (Fire OS 6)

### Turn on developer access

1. Go to **Settings → My Fire TV → Developer options**. If you don't see Developer options, go to **My Fire TV → About** and click the device name 7 times.
2. Turn on **ADB debugging** and **Apps from Unknown Sources**.
3. To find the stick's IP address, go to **Settings → My Fire TV → About → Network**.

### Option A: install straight from Android Studio

1. In Android Studio's **Terminal** tab, run `adb connect 192.168.x.x:5555`, using your stick's IP address.
2. Accept the prompt that appears on the TV.
3. The Fire Stick now shows in the device menu at the top of Android Studio. Press the green **Run ▶** button.

### Option B: install with adb from the command line

```
adb connect 192.168.x.x:5555
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

After it's installed, **Drop Shot** appears under **Your Apps & Channels** on the Fire TV home screen.

## Changing the game

Edit `app/src/main/assets/index.html`, then build and install again. You can test it on your computer first by opening the file in Chrome. On a computer, Enter or Space is Select, Esc is Back, and you can also click.

## Automatic builds

Every push to `main` builds the APK with GitHub Actions and publishes it as a release. The newest APK is always here:

https://github.com/randaladams/DropShot/releases/latest/download/DropShot.apk

On the Fire TV, you can install it with the free **Downloader** app by entering that address. You need to allow Downloader under **Settings → My Fire TV → Developer options → Install unknown apps**.
