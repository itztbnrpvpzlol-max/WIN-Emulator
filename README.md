# WIN Emulator

An Android application for running genuine Windows installations in a persistent virtual machine.

## Current implementation
- Kotlin Android project using Jetpack Compose.
- Select an ISO from device storage through Android's Storage Access Framework.
- Retain the selected document URI permission when the provider supports it.
- Configure guest CPU count, RAM, disk capacity, virtual chipset profile, firmware profile, audio and networking preferences.
- Detect phone model, Android version, supported CPU ABIs, core count, total/available RAM and free internal storage.
- Save machine configuration and create a persistent sparse raw disk image under the app's private `files/machines/<machine>/` directory.
- GitHub Actions workflow builds a debug APK and uploads it as an artifact.

## Not implemented yet
The native QEMU runtime is not integrated, so this build does not boot or install Windows yet. The chipset, BIOS/UEFI, audio and network selections are currently saved machine settings, not active emulated devices. The next major milestone is compiling and packaging QEMU for Android ARM64, integrating EDK2 firmware, and connecting the VM's display, input, storage, audio and user-mode networking to Android.

## Architecture and hardware reality
Android phones generally use ARM processors. A Windows x86/x64 guest therefore requires CPU software translation (QEMU TCG); choosing an Intel or AMD guest CPU model does not change the phone's physical CPU. Expect Windows x86 emulation to be slow on mobile, particularly on lower-end devices. Hardware GPU acceleration is backend- and driver-dependent; the guest GPU is virtual, not a physical desktop GPU.

The virtual disk is stored locally and persists across app restarts. Keep enough free storage for the Windows installation and applications. ISO files remain in the user's chosen document location; the app stores the URI rather than duplicating the ISO.

## Build
Open the project in Android Studio with JDK 17 and Android SDK Platform 35. The CI workflow uses Gradle 8.9 and builds `:app:assembleDebug`.
