# Honor AOD

A small Android app for configuring Honor Always-On Display (AOD) options.

## Magyar

### Használat

1. Telepítsd az alkalmazást egy AOD-t támogató Honor készülékre.
2. A főképernyőn kapcsold be vagy ki az AOD-t, majd válassz megjelenítési módot:
   - **Intelligens** – a készülék kezeli, mikor jelenjen meg az AOD.
   - **Időzített** – add meg a bekapcsolási és kikapcsolási időt; ezek a mezők csak ebben a módban láthatók.
   - **Egész nap** – folyamatos AOD-megjelenítés.
3. Válaszd ki a stilizált **Teljes képernyő** vagy **Részleges képernyő** megjelenést, és állítsd be, hogy megjelenjenek-e az értesítési ikonok.
4. A beállítások módosításkor azonnal alkalmazódnak. A művelet eredményéről szóló üzenet 3 másodperc után eltűnik.
5. A fejléc **EN/HU** gombjával válthatsz angol és magyar nyelv között.

A módok a következő `Settings.Secure` értékeket használják: `aod_display_mode` (0 = intelligens, 1 = időzített, 2 = egész nap), `enable_full_screen_AOD` (0 = részleges, 1 = teljes képernyő, 2 = teljes képernyőhöz igazított részleges), `aod_switch` (0/1 = ki/be), `aod_show_notice_switch` (0/1 = értesítési ikonok ki/be). Az időzítés a `aod_start_hour`, `aod_start_minute`, `aod_end_hour` és `aod_end_minute` kulcsokat használja. A támogatás a készülék Honor/MagicOS-verziójától függhet.

### WRITE_SECURE_SETTINGS engedély megadása ADB-vel

Az alkalmazás közvetlen beállításmódosításához egyszer meg kell adni a `WRITE_SECURE_SETTINGS` engedélyt. Ehhez nem kell root, de a telefonon engedélyezni kell az USB-hibakeresést.

Részletes, hibaelhárítást is tartalmazó útmutató: [ADB-beállítás lépésről lépésre](docs/adb-setup.md).

1. Telepítsd az alkalmazást a telefonra.
2. A telefonon engedélyezd a **Fejlesztői beállítások → USB-hibakeresés** lehetőséget, csatlakoztasd a számítógéphez, és fogadd el az RSA-engedélykérést.
3. Telepítsd az Android SDK **Platform-Tools** csomagját, és legyen az `adb` parancs a `PATH` változóban. Ellenőrzés: `adb devices`.
4. A projekt főkönyvtárából futtasd a megfelelő segédet:
   - **Windows:** `scripts\grant_write_secure_settings.bat`
   - **Linux:** `bash scripts/grant_write_secure_settings.sh`
5. Ha több készülék csatlakozik, add meg az `adb devices` által mutatott sorozatszámot argumentumként:
   - **Windows:** `scripts\grant_write_secure_settings.bat SOROZATSZÁM`
   - **Linux:** `bash scripts/grant_write_secure_settings.sh SOROZATSZÁM`
6. Sikeres futás után nyisd meg az alkalmazást, és frissítsd a diagnosztikát.

A segéd sikertelenül leáll, ha az `adb` nem található, a készülék nincs engedélyezve vagy az alkalmazás nincs telepítve. Újratelepítés után az engedélyt ismét meg kell adni. Alternatívaként Shizuku vagy root-hozzáférés is használható; részletes leírás: [Shizuku beállítása](docs/shizuku-setup.md).

## English

### Using the app

1. Install the app on a Honor device that supports Always-On Display.
2. On the main screen, turn AOD on or off and choose a display mode:
   - **Intelligent** – the device decides when AOD appears.
   - **Scheduled** – set the start and end times; these controls are shown only in this mode.
   - **All day** – keep AOD available continuously.
3. Choose the styled **Full screen** or **Partial screen** appearance, and toggle notification icons.
4. Changes are applied immediately. The result message at the bottom disappears after 3 seconds.
5. Use the **EN/HU** button in the header to switch between English and Hungarian.

The modes use these `Settings.Secure` values: `aod_display_mode` (0 = intelligent, 1 = scheduled, 2 = all day), `enable_full_screen_AOD` (0 = partial, 1 = full screen, 2 = partial adapted to full screen), `aod_switch` (0/1 = off/on), and `aod_show_notice_switch` (0/1 = notification icons off/on). Scheduling uses `aod_start_hour`, `aod_start_minute`, `aod_end_hour`, and `aod_end_minute`. Support may vary by Honor/MagicOS version.

### Granting WRITE_SECURE_SETTINGS with ADB

The app needs the `WRITE_SECURE_SETTINGS` permission to change settings directly. Root access is not required, but USB debugging must be enabled on the phone.

For the full walkthrough and troubleshooting, see the [step-by-step ADB setup guide](docs/adb-setup.md).

1. Install the app on the phone.
2. Enable **Developer options → USB debugging**, connect the phone to the computer, and accept the RSA authorization prompt.
3. Install Android SDK **Platform-Tools** and make sure `adb` is on your `PATH`. Check with `adb devices`.
4. From the project root, run the helper for your operating system:
   - **Windows:** `scripts\grant_write_secure_settings.bat`
   - **Linux:** `bash scripts/grant_write_secure_settings.sh`
5. If more than one device is connected, pass the serial shown by `adb devices` as an argument:
   - **Windows:** `scripts\grant_write_secure_settings.bat SERIAL`
   - **Linux:** `bash scripts/grant_write_secure_settings.sh SERIAL`
6. After it succeeds, open the app and refresh diagnostics.

The helper exits with an error if `adb` is missing, the device is unauthorized, or the app is not installed. Grant the permission again after reinstalling the app. Shizuku or root access are also supported alternatives; see the [detailed Shizuku setup guide](docs/shizuku-setup.md).

## License

### Magyar

A Honor AOD saját forráskódja a **GNU General Public License v3.0 only** (`GPL-3.0-only`) licence alatt érhető el. A teljes licencszöveget a gyökérkönyvtárban lévő [`LICENSE`](LICENSE) fájl tartalmazza; az alkalmazás bármelyik képernyőjének alján található **Névjegy és licenc** gombbal is megnyitható. Az egyes külső függőségekre és harmadik féltől származó tartalmakra azok saját licencei vonatkoznak.

### English

Honor AOD's own source code is licensed under the **GNU General Public License v3.0 only** (`GPL-3.0-only`). The complete license is in the root [`LICENSE`](LICENSE) file and can also be opened with the **About and license** button at the bottom of either app screen. External dependencies and third-party materials remain under their respective licenses.
