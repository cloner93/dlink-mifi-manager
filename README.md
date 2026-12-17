# D-Link DWR-930M Companion Manager (Compose Multiplatform)

یک برنامه چندسکویی (**اندروید** و **ویندوز**) برای مدیریت کامل مودم جیبی **D-Link DWR-930M** بدون نیاز به باز کردن مرورگر و پنل وب، ساخته شده با **Kotlin** و **Compose Multiplatform**.

A **Compose Multiplatform** companion app for **Android** and **Windows Desktop** to manage **D-Link DWR-930M** pocket LTE modems (`http://192.168.0.1`) directly over LAN without opening the web panel.

---

## Features

- **Live Dashboard**: Battery gauge, operator & network generation (`4G/3G/2G`), signal bars, RSSI (`dBm`), `SINR`, LTE band, WAN IP, uptime, and connected device count.
- **Battery Low & Overcharge Protection Alerts**: Configurable low-battery threshold (`15%`/`20%`/`25%`) and full-charge protection threshold (`85%`/`90%`/`95%`/`100%`) with native Android notifications and Windows System Tray alerts.
- **Network Controls & Traffic Stats**: One-tap Mobile Data & Roaming switches, `4G`/`3G`/`2G` mode selector, download/upload/total/speed counters, clear traffic, plus confirmation-protected Reboot & Power Off.
- **Persian SMS & USSD Dialer**: Paginated SMS inbox with full UTF-8 Persian support, compose/send/delete SMS, automatic detection of USSD codes inside SMS text, and a dedicated USSD dialer with reply history.
- **Wi-Fi & Guest Access Controls**:
  - Edit Wi-Fi SSID, password, max connected clients (`1..10`), and **Hide Wi-Fi SSID** toggle.
  - Offline **Wi-Fi QR Code** generator for instant guest connection.
  - Mark personal devices as **Trusted** (`دستگاه خودی`) and block untrusted guests or unknown MAC addresses individually or in one tap via the hardware MAC Blacklist (`Deny` filter).
- **Android Home-Screen Overview Widget**: Shows battery percentage & color-coded bar, operator/signal, connected device count, Mobile Data status, total traffic used, and one-tap refresh.

---

## Build & Run

Requires **JDK 17 or 21** (`JAVA_HOME`) and **Android SDK** (`compileSdk 35`) for Android targets.

### Run Unit Tests
```bash
./gradlew testDebugUnitTest desktopTest
```

### Build Android Debug APK
```bash
./gradlew assembleDebug
```
Output: `composeApp/build/outputs/apk/debug/composeApp-debug.apk`

### Build & Run Windows Desktop Uber JAR
```bash
./gradlew packageUberJarForCurrentOS
```
Output: `composeApp/build/compose/jars/DLinkMiFiManager-windows-x64-1.0.0.jar` (or launch via `run-windows.bat`).
