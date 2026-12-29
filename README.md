<div align="center">

```
░██                                          ░██                  
░██                                          ░██                  
░██          ░██████   ░████████   ░███████  ░██    ░██ ░██████   
░██               ░██  ░██    ░██ ░██    ░██ ░██   ░██       ░██  
░██          ░███████  ░██    ░██ ░█████████ ░███████   ░███████  
░██         ░██   ░██  ░███   ░██ ░██        ░██   ░██ ░██   ░██  
░██████████  ░█████░██ ░██░█████   ░███████  ░██    ░██ ░█████░██ 
                       ░██                                        
                       ░██                                        
```
</div>

**Lapeka** is a modern Android application built with Kotlin and Jetpack Compose that allows you to install and update apps from APKs.
<br>This app supports **English** and **French**.

## Screenshots

<p align="center" style="display:flex">
  <img src="assets/welcomescreen_light.jpg?raw=true" width="200"/>
  <img src="assets/homescreen_light.jpg?raw=true" width="200"/>

   <img src="assets/welcomescreen_dark.jpg?raw=true" width="200"/>
  <img src="assets/homescreen_dark.jpg?raw=true" width="200"/>
</p>

## Download

There are 2 versions of the app:
#### The FULL app (recommended)
This version come with BirdyWood services (BirdyAuth), and a default manifest url.<br>
You can download the app's APK on the homepage : [https://lapeka.labs.birdywood.fr](https://lapeka.labs.birdywood.fr)

#### The FOSS version
This version come without BirdyWood services, and you have to enter your own JSON manifest endpoint.<br>
You can download the FOSS version in GitHub's Release : https://github.com/Chorizot/Lapeka/releases/latest

## Key Features

- **BirdyAuth Integration**: Secure access to your private manifest via BirdyWood's authentication system.
- **Modern UI**: Full Material Design 3 implementation with support for **Dynamic Theming** and **Dark Mode**.
- **Live Progress Notifications**: Track your app installations with a real-time progress bar in the system tray.
- **Onboarding Flow**: Smooth welcome experience for new users with automated permission handling.
- **Search & Filter**: Quickly find and manage your tracked applications.
- **Pull-to-Refresh**: Easily update your app list with a simple swipe.
- **Background Updates**: Automated version checking via WorkManager.

## How it works (for the FULL version)

1. **Authentication**: Sign in with your BirdyAuth account to access BirdyWood's app list (by default).
2. **Manifest Tracking**: The app polls your configured JSON manifest endpoint and compares `versionCode` against installed packages.
3. **Installation**: When you trigger an update or install, Lapeka downloads the APK, verifies the SHA-256 checksum, and initiates a `PackageInstaller` session.

## Configuration

You can set your own manifest endpoint URL in the **Settings** section (available in both versions).

Your endpoint should return a JSON array with the following structure:

```json
[
  {
    "id": "app-id",
    "name": "App Name",
    "desc": "A short description of the app.",
    "packageName": "com.example.app",
    "versionCode": 42,
    "versionName": "1.2.0",
    "apkUrl": "https://example.com/apks/app-1.2.0.apk",
    "lastUpdate": 1723886400,
    "sha256": "<sha256 of the APK>",
    "status": "stable",
    "changelog": "https://example.com/changelog",
    "iconUrl": "https://example.com/icon.png"
  }
]
```


| Field | Required | Description |
|---|---|---|
| `id` | ✅ | Unique identifier |
| `name`, `desc` | ✅ | Name and short description |
| `packageName` | ✅ | Android package name |
| `versionCode` | ✅ | Integer, increases with each release |
| `versionName` | ✅ | Version shown to users |
| `apkUrl` | ✅ | Direct link to the APK |
| `lastUpdate` | ✅ | Unix timestamp in seconds |
| `sha256` | ✅ | APK checksum, used to verify the download |
| `status` | | `stable` (default), `beta`, `deprecated` or `archived` |
| `changelog` | | Link or text |
| `iconUrl` | | Link to the app icon |

If you want to set it to the default value, clear the app's cache and data.

## Credits

Built with ❤️ by **BirdyWood**.
2026 © BirdyWood
