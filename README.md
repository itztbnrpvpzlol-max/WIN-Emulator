# WIN Emulator

Kotlin Android application foundation for a persistent Windows virtual machine powered by QEMU.

The repository was empty when inspected. The first milestone is an Android Studio project with ISO selection, device capability reporting, machine configuration, and persistent virtual disk management. QEMU/UEFI integration is a separate native-engine milestone.

Important: Android phones use ARM CPUs. Intel/AMD-compatible guest CPUs and chipsets must be software-emulated; the phone does not become a physical Intel/AMD machine. Performance depends heavily on the device.

Planned engine: QEMU TCG, EDK2/UEFI, virtual CPU/chipset, display/input, audio and NAT networking. Build with Android Studio, JDK 17 and Android SDK 35.