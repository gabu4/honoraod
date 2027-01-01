# ADB setup / ADB-beállítás

This guide explains how to grant Honor AOD the Android permission required to change AOD settings directly. It is available in [Hungarian](#magyar) and [English](#english).

## Magyar

### Mire lesz szükséged?

- A Honor AOD telepítve legyen a telefonon.
- USB-adatátvitelre alkalmas kábel és számítógép.
- Az Android SDK **Platform-Tools** csomag ([letöltés](https://developer.android.com/tools/releases/platform-tools)), amely tartalmazza az `adb` programot. Az `adb` legyen elérhető a parancssorból (`PATH`).
- Bekapcsolt USB-hibakeresés. Root-hozzáférés nem szükséges.

### Fejlesztői beállítások és USB-hibakeresés

1. A telefonon nyisd meg a **Beállítások → A telefon névjegye** részt, majd koppints hétszer a **Buildszám** sorra. Ha kéri, add meg a képernyőzár PIN-kódját.
2. Keresd meg a **Fejlesztői beállítások** menüt (Honor/MagicOS verziótól függően általában a **Rendszer és frissítések** alatt), majd kapcsold be az **USB-hibakeresés** lehetőséget.
3. Csatlakoztasd a feloldott telefont a számítógéphez. A megjelenő RSA-ujjlenyomat-kérdésnél ellenőrizd, hogy a saját számítógépedhez csatlakozol, majd engedélyezd a hibakeresést. A „Mindig engedélyezze erről a számítógépről” lehetőséget csak saját, megbízható gépen válaszd.

### Kapcsolat ellenőrzése

Nyiss parancssort a számítógépen, és futtasd:

```text
adb version
adb devices
```

Az `adb devices` listájában a telefon sorának végén `device` állapotnak kell szerepelnie:

```text
List of devices attached
SERIAL_NUMBER    device
```

- `unauthorized`: oldd fel a telefont, és fogadd el az RSA-kérést.
- `offline`: húzd ki, majd csatlakoztasd újra a kábelt; szükség esetén kapcsold ki és vissza az USB-hibakeresést.
- Üres lista: ellenőrizd, hogy adatátvitelre alkalmas-e a kábel, illetve telepítve van-e a Platform-Tools.

### Engedély megadása

Nyisd meg a projekt gyökérmappáját a parancssorban, és futtasd az operációs rendszeredhez tartozó segédet:

**Windows PowerShell:**

```powershell
.\scripts\grant_write_secure_settings.bat
```

**Windows parancssor (cmd):**

```bat
scripts\grant_write_secure_settings.bat
```

**Linux:**

```bash
bash scripts/grant_write_secure_settings.sh
```

A segéd elindítja az ADB-kiszolgálót, kilistázza a csatlakoztatott eszközöket, majd megadja az engedélyt. Ha csak egy engedélyezett készülék van csatlakoztatva, nem kell további argumentum.

Ha több eszköz szerepel a listában, add meg a telefon sorozatszámát:

```powershell
.\scripts\grant_write_secure_settings.bat SERIAL_NUMBER
```

```bash
bash scripts/grant_write_secure_settings.sh SERIAL_NUMBER
```

Ugyanez a művelet segédprogram nélkül is elvégezhető:

```text
adb shell pm grant com.gabu4.honoraod android.permission.WRITE_SECURE_SETTINGS
```

Több csatlakoztatott eszköz esetén az `adb -s SERIAL_NUMBER` részt is add hozzá:

```text
adb -s SERIAL_NUMBER shell pm grant com.gabu4.honoraod android.permission.WRITE_SECURE_SETTINGS
```

Siker esetén a parancs hibajelzés nélkül visszatér. Ezután nyisd meg a Honor AOD alkalmazást, frissítsd a diagnosztikát, és ellenőrizd, hogy a `WRITE_SECURE_SETTINGS` engedély megadottként jelenik-e meg.

### Hibaelhárítás

- **`adb` nem található:** telepítsd a Platform-Tools csomagot, és add az `adb` könyvtárát a `PATH` változóhoz. Ezután nyiss új parancssori ablakot.
- **A készülék `unauthorized`:** oldd fel a telefont, fogadd el az RSA-kérést, majd futtasd újra a parancsot.
- **Több eszköz / `more than one device`:** használd az `adb devices` által mutatott sorozatszámot az előző példák szerint.
- **`Unknown package` vagy az alkalmazás nem található:** telepítsd a Honor AOD-t ugyanarra a telefonra és Android-felhasználói profilra, amelyhez az ADB-kapcsolat tartozik.
- **`SecurityException` vagy `not allowed`:** ellenőrizd a csomagnevet, az engedélyezett ADB-kapcsolatot és azt, hogy az alkalmazás telepítve van-e. Egyes gyártói rendszerverziók eltérően korlátozhatják a védett beállítások módosítását.
- **Újratelepítetted az alkalmazást:** futtasd újra az engedélyező parancsot; eltávolítás után az engedély elveszhet.

Az USB-hibakeresés engedélyezése után a számítógép hozzáférést kap az ADB-funkciókhoz. Csak megbízható gépet engedélyezz, és ha már nincs rá szükség, kapcsold ki az USB-hibakeresést. A Shizuku alternatív beállítását a [részletes Shizuku-útmutató](shizuku-setup.md) ismerteti; root-hozzáférés szintén használható.

## English

### What you need

- Honor AOD installed on the phone.
- A computer and a USB data cable.
- Android SDK **Platform-Tools** ([download](https://developer.android.com/tools/releases/platform-tools)), which includes `adb`; make sure `adb` is available in your terminal (`PATH`).
- USB debugging enabled. Root access is not required.

### Enable Developer options and USB debugging

1. On the phone, open **Settings → About phone**, then tap **Build number** seven times. Enter the screen-lock PIN if prompted.
2. Find **Developer options** (on Honor/MagicOS this is commonly under **System & updates**) and enable **USB debugging**.
3. Connect the unlocked phone to the computer. Check the RSA fingerprint in the authorization dialog and allow debugging. Select “Always allow from this computer” only for a computer you trust.

### Check the ADB connection

Open a terminal on the computer and run:

```text
adb version
adb devices
```

The phone should appear with the status `device`:

```text
List of devices attached
SERIAL_NUMBER    device
```

- `unauthorized`: unlock the phone and accept the RSA authorization prompt.
- `offline`: reconnect the cable; if needed, toggle USB debugging off and on.
- Empty list: check that the cable supports data and that Platform-Tools is installed.

### Grant the permission

Open a terminal at the project root and run the helper for your operating system:

**Windows PowerShell:**

```powershell
.\scripts\grant_write_secure_settings.bat
```

**Windows Command Prompt (cmd):**

```bat
scripts\grant_write_secure_settings.bat
```

**Linux:**

```bash
bash scripts/grant_write_secure_settings.sh
```

The helper starts the ADB server, lists connected devices, and grants the permission. No extra argument is needed when exactly one authorized device is connected.

If multiple devices are listed, pass the phone’s serial number:

```powershell
.\scripts\grant_write_secure_settings.bat SERIAL_NUMBER
```

```bash
bash scripts/grant_write_secure_settings.sh SERIAL_NUMBER
```

You can also grant it directly without a helper:

```text
adb shell pm grant com.gabu4.honoraod android.permission.WRITE_SECURE_SETTINGS
```

When multiple devices are connected, include `adb -s SERIAL_NUMBER`:

```text
adb -s SERIAL_NUMBER shell pm grant com.gabu4.honoraod android.permission.WRITE_SECURE_SETTINGS
```

On success, the command returns without an error. Open Honor AOD, refresh diagnostics, and confirm that `WRITE_SECURE_SETTINGS` is shown as granted.

### Troubleshooting

- **`adb` not found:** install Platform-Tools and add its directory to `PATH`, then open a new terminal.
- **Device is `unauthorized`:** unlock the phone, accept the RSA prompt, and retry.
- **Multiple devices / `more than one device`:** pass the serial shown by `adb devices`.
- **`Unknown package` or package not found:** install Honor AOD on the same phone and Android user profile used by ADB.
- **`SecurityException` or `not allowed`:** check the package name, ADB authorization, and app installation. Some vendor OS versions may impose additional restrictions on protected settings.
- **After reinstalling the app:** run the grant command again; uninstalling can clear the grant.

USB debugging gives the authorized computer access to ADB functions. Authorize only trusted computers and turn off USB debugging when you no longer need it. The [detailed Shizuku setup guide](shizuku-setup.md) covers the alternative Shizuku method; root access is also supported.
