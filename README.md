<h1 align="center">
  <br>
  <img src="./icon.png" alt="Godot Native Flashlight" width=512>
  <br>
  Godot Native Flashlight
  <br>
</h1>

<h4 align="center">Godot plugin to use Flashlight on Android/iOS. Support Godot 3 & 4</a>.</h4>

<p align="center">
  <a href="https://github.com/kyoz/godot-flashlight/releases">
    <img src="https://img.shields.io/github/v/tag/kyoz/godot-flashlight?label=Version&style=flat-square">
  </a>
  <span>&nbsp</span>
  <a href="https://github.com/kyoz/godot-flashlight/actions">
    <img src="https://img.shields.io/github/actions/workflow/status/kyoz/godot-flashlight/release.yml?label=Build&style=flat-square&color=00ad06">
  </a>
  <span>&nbsp</span>
  <a href="https://github.com/kyoz/godot-flashlight/releases">
    <img src="https://img.shields.io/github/downloads/kyoz/godot-flashlight/total?style=flat-square&label=Downloads&color=de3f00">
  </a>
  <span>&nbsp</span>
  <img src="https://img.shields.io/github/stars/kyoz/godot-flashlight?style=flat-square&color=c99e00">
  <span>&nbsp</span>
  <img src="https://img.shields.io/github/license/kyoz/godot-flashlight?style=flat-square&color=fc7b03">
</p>

<p align="center">
  <a href="#about">About</a> •
  <a href="#installation">Installation</a> •
  <a href="#usage">Usage</a> •
  <a href="#api">API</a> •
  <a href="#contribute">Contribute</a> •
  <a href="https://github.com/kyoz/godot-flashlight/releases">Downloads</a> 
</p>

# About

This plugin help turn on/off flashlight for mobile app (Android/iOS).

Was build using automation scripts combine with CI/CD to help faster the release progress and well as release hotfix which save some of our times.

Support Godot 3 & 4.

# Installation

Download the plugin from [Releases](https://github.com/kyoz/godot-flashlight/releases). Choose the files that match your Godot version:

- `android-template-<godot version>.zip` for Android
- `ios-template-<godot version>.zip` for iOS

Then follow the guide for your version: [Godot 4.2+](#godot-42) or [Godot 3.x, 4.0, 4.1](#godot-3x-40-41).

## Godot 4.2+

### Android

1. Extract the Android zip to the root folder of your project (where `project.godot` is).
2. Open `Project > Project Settings > Plugins` and enable `Flashlight`.
3. Open `Project > Install Android Build Template...` and install it, if you haven't yet.
4. Open `Project > Export...`, select your Android preset and enable `Use Gradle Build`.

You don't have to enable any permission.

> **Upgrading from an old version?** Remove `Flashlight.gdap` and `flashlight-release.aar` from `android/plugins` first, or the build can fail because of duplicate classes. Your code stays the same.

### iOS

1. Extract the iOS zip to `ios/plugins` in your project.
2. Open `Project > Export...`, select your iOS preset and enable `Flashlight` in the `Plugins` section.
3. The plugin uses the camera API of Apple to control the flashlight, so you should fill `Privacy > Camera Usage Description` in the iOS export preset, for example `To turn on the flashlight`.

### Autoload

1. Download [Flashlight.gd](./autoload/godot_4/Flashlight.gd) and put it in your project, for example `autoload/Flashlight.gd`.
2. Open `Project > Project Settings > Globals > Autoload` (or the `Autoload` tab on older versions) and add it with the name `Flashlight`.

Your project should look like this:

```
your_project/
├── addons/
│   └── flashlight/
│       ├── flashlight-release.aar
│       ├── flashlight_export_plugin.gd
│       └── plugin.cfg
├── autoload/
│   └── Flashlight.gd
├── ios/
│   └── plugins/
│       └── flashlight/
│           ├── flashlight.debug.a
│           ├── flashlight.gdip
│           └── flashlight.release.a
└── project.godot
```

Now go to [Usage](#usage).

## Godot 3.x, 4.0, 4.1

### Android

1. Install the Android build template, and enable the [custom/Gradle build](https://docs.godotengine.org/en/stable/tutorials/export/android_gradle_build.html) in your Android export preset.
2. Extract the Android zip to `android/plugins` in your project.
3. In your Android export preset, enable the `Flashlight` plugin. Android 5 and older also need the `Camera` permission.

### iOS

1. Extract the iOS zip to `ios/plugins` in your project.
2. Enable the `Flashlight` plugin in your iOS export preset.
3. The plugin uses the camera API of Apple to control the flashlight, so you should fill `Privacy > Camera Usage Description` in the iOS export preset, for example `To turn on the flashlight`.

### Autoload

Download the autoload file for [Godot 3](./autoload/godot_3/Flashlight.gd) or [Godot 4](./autoload/godot_4/Flashlight.gd), then add it to your project's Autoload list with the name `Flashlight`.

# Usage

You will need to add an `autoload` script to use this plugin more easily.

Download [autoload file](./autoload) to your game (Choose correct Godot version). Add it to your project `autoload` list.

Then you can easily use it anywhere with:

```gdscript
Flashlight.init()
Flashlight.on()
Flashlight.off()

# Godot 3
Flashlight.connect("on_error", self, "_on_error")

# Godot 4
Flashlight.on_error.connect(_on_error)
```

Why have to call `init()`. Well, if you don't want to call init, you can change `init()` to `_ready()` on the `autoload` file. But for my experience when using a lots of plugin, init all plugins on `_ready()` is not a good idea. So i let you choose whenever you init the plugin. When showing a loading scene...etc...

For more detail, see [examples](./example/)

# API

## Methods

```gdscript
void on() # Turn flashlight on
void off() # Turn flashlight off
```

## Signals

```gdscript
signal on_error(error_message) # fail on trying to use flashlight, return error_message
```

You will get `on_error` when the device doesn't have a flashlight (many iPads), or the flashlight can't be used now (another app is using the camera, the device is too hot...).

# Contribute

I want to help contribute to Godot community so i create these plugins. I'v prepared almost everything to help the development and release progress faster and easier.

Only one command and you'll build, release this plugin. Read [DEVELOP.md](./DEVELOP.md) for more information.

If you found bug of the plugin, please open issues.

If you have time to fix bugs or improve the plugins. Please open PR, it's always welcome.

# License

MIT © [Kyoz](mailto:banminkyoz@gmail.com)