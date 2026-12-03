<div align="center">

# FILO

**An expressive, fast, and privacy-first Android file manager built with Kotlin & Jetpack Compose.**

[![Latest Release](https://img.shields.io/github/v/release/Rajesh2215043/FILO?style=for-the-badge&color=1B8A6B&label=Release)](https://github.com/Rajesh2215043/FILO/releases)
[![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Rajesh2215043/FILO/releases)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)

</div>

---

## Screenshots

<p align="center">
  <img src="https://raw.githubusercontent.com/Rajesh2215043/FILO/main/screenshots/home.png" width="30%" alt="FILO Home Screen" />
  <img src="https://raw.githubusercontent.com/Rajesh2215043/FILO/main/screenshots/browse.png" width="30%" alt="FILO Browse Screen" />
  <img src="https://raw.githubusercontent.com/Rajesh2215043/FILO/main/screenshots/settings.png" width="30%" alt="FILO Settings Screen" />
</p>

---

## What's New & Key Features

### Expressive Material 3 Design
- **Customisable Look & Feel**: Pure **AMOLED black** mode, **Material You** dynamic colours, expressive cookie-shaped folder badges, custom fonts, corner styles, haptics, and flexible 2/3-column grid or list layouts.
- **Folder-Grouped Media Categories**: Browse **Images, Videos, Audio, and Docs** neatly grouped inside their real folders, alongside quick cards for **Apps, Downloads, Archives, and Large files**.

### Modern Built-in Viewers & Players
- **Redesigned Image Viewer**: Edge-to-edge gallery with smooth pinch-to-zoom, swipe pager, quick thumbnail strip, EXIF & file metadata sheet, favourite toggle, and share/delete actions.
- **Built-in Video Player**: Powered by **AndroidX Media3 (ExoPlayer)** with gesture controls, fullscreen landscape toggle, aspect-ratio switching, mute, and playback controls.
- **Music & Document Experience**: Persistent mini & full-screen audio player, plus an in-app document viewer for **PDF** (including password-protected PDFs), **DOCX**, and text files.

### LocalSend, Cloud & Network Storage
- **Send & Receive (LocalSend)**: Fast, offline peer-to-peer Wi-Fi file sharing with automatic local discovery and transfer sheets.
- **All Your Storage in One Place**: Connect **Google Drive, Dropbox, MEGA, SMB, SFTP, FTP, WebDAV, and Nextcloud** alongside internal storage and SD cards.

### Smart Tools & Privacy
- **Storage & Cleaner**: Find duplicates, large files, and clean up cluttered folders at a glance.
- **Biometric Vault & Trash**: Lock sensitive files behind fingerprint/biometric authentication and safely recover deleted items from the Trash bin.
- **Archives, Dual-Pane & Power Access**: Browse and extract **ZIP & RAR** archives, manage files side-by-side with **Dual-Pane** mode, and optionally unlock system folders with **Shizuku** or **Root (`libsu`)**.
- **Multi-Language Support**: Localized in 15+ languages.

---

## Download

[![Get it on Orion Store](https://raw.githubusercontent.com/RookieEnough/Orion-Store/main/assets/orion-badge.png)](https://rookieenough.github.io/Orion-Data/app/?id=filo)

Or grab the latest signed APK directly from the [GitHub Releases](https://github.com/Rajesh2215043/FILO/releases) page.

---

## Tech Stack

- **UI**: Kotlin, Jetpack Compose, Material 3, Expressive Shapes (`androidx.graphics:graphics-shapes`), Coil
- **Media**: AndroidX Media3 (`media3-exoplayer`, `media3-ui`, `media3-session`)
- **Documents & Archives**: PDFBox Android, Zip4j, Unrar5j
- **Networking & Cloud**: OkHttp, NanoHTTPD (LocalSend), Google Drive API, Dropbox SDK, MEGA SDK, SMBJ, SSHJ, Commons Net, Sardine WebDAV
- **System Integration**: WorkManager, BiometricPrompt, Shizuku, `libsu`

---

## Building from Source

Requires Android SDK 36 and JDK 17+.

```bash
cd android
./gradlew assembleRelease
```
