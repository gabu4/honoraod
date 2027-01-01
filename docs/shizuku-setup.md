# Shizuku setup / Shizuku beállítása

This guide explains how to let Honor AOD run supported settings commands through Shizuku. It is available in [Hungarian](#magyar) and [English](#english).

Shizuku is an alternative to granting `WRITE_SECURE_SETTINGS` with ADB. For the official instructions and additional troubleshooting, see the [Shizuku user guide](https://shizuku.rikka.app/guide/setup/) and [official releases](https://github.com/RikkaApps/Shizuku/releases).

## Magyar

### Mire való a Shizuku?

A Shizuku lehetővé teszi, hogy egy engedélyezett alkalmazás Android shell-parancsokat futtasson. A Honor AOD ezen keresztül tudja végrehajtani a támogatott AOD-beállításokat. A vezeték nélküli hibakereséses indításhoz nem kell root, számítógép vagy USB-kábel; a Shizuku szolgáltatást azonban minden telefon-újraindítás után újra el kell indítani.

A Shizuku használata alternatíva az ADB-vel megadott `WRITE_SECURE_SETTINGS` engedélyre. Ha mindkét mód elérhető, az alkalmazás először a közvetlen Settings API-t próbálja használni; ez normális, és nem jelenti azt, hogy a Shizuku hibás.

### Amire szükséged lesz

- Honor AOD telepítve legyen a telefonon.
- A hivatalos Shizuku alkalmazás. A letöltési lehetőségeket az [official releases](https://github.com/RikkaApps/Shizuku/releases) oldalon találod.
- Android 11 vagy újabb rendszer, valamint **USB-hibakeresés és Vezeték nélküli hibakeresés** támogatás. A Honor AOD Android 14-től telepíthető.
- Bekapcsolt Fejlesztői beállítások és aktív Wi-Fi-kapcsolat (internetkapcsolat nem feltétlenül szükséges).

A menüpontok neve MagicOS-verziónként eltérhet.

### 1. Fejlesztői beállítások és vezeték nélküli hibakeresés

1. Nyisd meg a **Beállítások → A telefon névjegye** részt, majd koppints hétszer a **Buildszám** sorra. Ha kéri, add meg a képernyőzár PIN-kódját.
2. Nyisd meg a **Fejlesztői beállítások** menüt (gyakran a **Rendszer és frissítések** alatt található).
3. Kapcsold be az **USB-hibakeresést** és a **Vezeték nélküli hibakeresést**. Ha megerősítést kér, fogadd el.
4. A párosításhoz a telefon és a Shizuku alkalmazás legyen használható állapotban; a menü elnevezése gyártónként változhat.

### 2. A telefon párosítása a Shizukuval

A párosítás általában csak egyszer szükséges, amíg nem felejted el a párosított eszközt és nem állítod vissza a vezeték nélküli hibakeresést.

1. Nyisd meg a Shizuku alkalmazást, és válaszd a **Pairing / Párosítás** lehetőséget. Ha kéri, engedélyezd az értesítéseket, hogy a párosítási kódot be tudd írni.
2. A telefon **Fejlesztői beállítások → Vezeték nélküli hibakeresés** képernyőjén válaszd a **Párosítás párosítási kóddal** lehetőséget.
3. Az Android megjelenít egy ideiglenes kódot. Koppints a Shizuku értesítésére, írd be a kódot, majd térj vissza a Shizuku alkalmazásba.
4. A párosítás sikerét a Shizuku visszajelzése jelzi. A párosítási kódot ne oszd meg mással.

### 3. A Shizuku szolgáltatás elindítása

1. A Shizuku főképernyőjén koppints a **Start / Indítás** gombra.
2. Várd meg, amíg az állapot **Running / Fut** értékre vált.
3. Ha nem indul el, kapcsold ki, majd vissza a **Vezeték nélküli hibakeresést**, és próbáld újra. Ellenőrizd, hogy a Shizuku futhat-e a háttérben.

Az Android korlátozása miatt a vezeték nélküli hibakereséses Shizuku-szolgáltatást minden telefon-újraindítás után újra el kell indítani. A korábbi párosítás általában megmarad, így többnyire csak a **Start / Indítás** lépést kell megismételni.

### 4. Engedély megadása a Honor AOD-nak

1. Nyisd meg a Honor AOD alkalmazást. Ha a diagnosztika nem látszik, a fejléc diagnosztika ikonjával nyisd meg a **Készülékdiagnosztika** képernyőt.
2. Frissítsd a diagnosztikát, és ellenőrizd, hogy a **Shizuku shell szolgáltatás** elérhetőként jelenik-e meg.
3. Ha a szolgáltatás fut, de az alkalmazás még nem kapott engedélyt, megjelenik a **Shizuku** gomb. Koppints rá.
4. A Shizuku engedélykérésénél engedélyezd a hozzáférést a **Honor AOD** számára.
5. Térj vissza a Honor AOD-hoz, frissítsd a diagnosztikát, és ellenőrizd, hogy a Shizuku állapota **Aktív és engedélyezett** legyen.
6. Térj vissza az AOD-beállításokhoz, és próbálj meg egy beállítást módosítani.

A **Shizuku** gomb csak akkor jelenik meg, ha a szolgáltatás fut, de Honor AOD-nak még nincs engedélye. Ha a diagnosztika azt mutatja, hogy a Shizuku nem fut vagy nem érhető el, előbb indítsd el a Shizuku alkalmazásban, majd frissítsd újra a diagnosztikát.

### Hibaelhárítás

- **A Shizuku nem fut újraindítás után:** ez várható működés. Nyisd meg a Shizukut, és koppints ismét a **Start / Indítás** gombra.
- **A Shizuku nem talál párosítási szolgáltatást:** ellenőrizd, hogy a Vezeték nélküli hibakeresés be van-e kapcsolva. Próbáld ki- és bekapcsolni, és engedélyezd a Shizuku háttérben futását.
- **Nem érkezik párosítási értesítés:** ellenőrizd az értesítési sávot, és engedélyezd a Shizuku értesítéseit; ezután indítsd újra a párosítást.
- **A Honor AOD-ban nem látszik a Shizuku gomb:** frissítsd a diagnosztikát. A gomb csak futó szolgáltatásnál, még meg nem adott alkalmazásengedélynél jelenik meg. Ha az állapot nem futó, indítsd el a Shizukut; ha már aktív, nincs szükség újabb engedélykérésre.
- **A Shizuku időnként leáll:** a MagicOS akkumulátorkezelésében engedélyezd a Shizuku háttérben futását / automatikus indítását. A beállítás neve rendszerverziónként változhat.
- **Az AOD-módosítás továbbra sem sikerül:** frissítsd a Honor AOD diagnosztikáját. A Shizuku-sornak aktív engedélyt kell jeleznie. Egyes MagicOS-verziók bizonyos védett beállításokat ettől függetlenül korlátozhatnak.

### Engedély visszavonása és biztonság

A Shizuku alkalmazás engedélykezelőjében vond vissza a Honor AOD hozzáférését, ha már nem szeretnéd használni. A Vezeték nélküli hibakeresést is kikapcsolhatod, amikor nincs rá szükség. Csak megbízható alkalmazásnak adj Shizuku-engedélyt: a Shizuku shell-hozzáférést biztosít, de önmagában nem rootolja a telefont.

## English

### What Shizuku does

Shizuku lets an authorized app run supported Android shell commands. Honor AOD can use it to apply supported AOD settings. Starting Shizuku through wireless debugging does not require root, a computer, or a USB cable, but Android requires you to start the Shizuku service again after each phone reboot.

Shizuku is an alternative to granting `WRITE_SECURE_SETTINGS` through ADB. If both methods are available, Honor AOD tries the direct Settings API first; this is expected and does not mean Shizuku is broken.

### Requirements

- Honor AOD installed on the phone.
- The official Shizuku app. Find download options on the [official releases page](https://github.com/RikkaApps/Shizuku/releases).
- Android 11 or later with **USB debugging and Wireless debugging** support. Honor AOD itself requires Android 14 or later.
- Developer options enabled and Wi-Fi connected on the phone (an internet connection is not necessarily required).

Menu names may differ between MagicOS versions.

### 1. Enable Developer options and Wireless debugging

1. Open **Settings → About phone**, then tap **Build number** seven times. Enter the screen-lock PIN if prompted.
2. Open **Developer options** (often under **System & updates**).
3. Enable **USB debugging** and **Wireless debugging**, then confirm if prompted.

### 2. Pair the phone with Shizuku

Pairing usually needs to be done only once, unless you remove the paired device or reset Wireless debugging.

1. Open Shizuku and choose **Pairing**. Allow notifications if prompted so you can enter the pairing code from the notification.
2. On the phone, open **Developer options → Wireless debugging** and tap **Pair device with pairing code**.
3. Android displays a temporary code. Tap the Shizuku notification, enter the code, then return to Shizuku.
4. Shizuku will confirm that pairing succeeded. Do not share the pairing code.

### 3. Start the Shizuku service

1. On Shizuku's main screen, tap **Start**.
2. Wait until the status says **Running**.
3. If startup fails, toggle **Wireless debugging** off and on and try again. Make sure Shizuku is allowed to run in the background.

Due to Android system restrictions, Shizuku started via wireless debugging must be started again after every phone reboot. The pairing usually remains, so in most cases you only need to repeat the **Start** step.

### 4. Grant Honor AOD permission

1. Open Honor AOD. If diagnostics is not already open, use the diagnostics icon in the header to open **Device diagnostics**.
2. Refresh diagnostics and check the **Shizuku shell service** row.
3. When Shizuku is running but Honor AOD has not been authorized yet, a **Shizuku** button appears. Tap it.
4. Approve the Shizuku permission request for **Honor AOD**.
5. Return to Honor AOD, refresh diagnostics, and confirm the status is **Active and granted**.
6. Return to the AOD settings screen and try changing a setting.

The **Shizuku** button appears only when the service is running and Honor AOD still needs permission. If diagnostics says Shizuku is unavailable or not running, start it in the Shizuku app first, then refresh diagnostics.

### Troubleshooting

- **Shizuku stopped after a reboot:** this is expected. Open Shizuku and tap **Start** again.
- **Shizuku cannot find the pairing service:** check that Wireless debugging is enabled; toggle it off and on, then retry. Allow Shizuku to run in the background.
- **No pairing notification appears:** check the notification shade and allow notifications for Shizuku, then start pairing again.
- **The Shizuku button is missing in Honor AOD:** refresh diagnostics. The button appears only while the service is running and app permission is not yet granted. Start Shizuku if it is stopped; if it is already active, no new permission request is needed.
- **Shizuku stops unexpectedly:** in MagicOS battery management, allow Shizuku to run in the background / start automatically. The setting name varies by system version.
- **AOD changes still fail:** refresh Honor AOD diagnostics and confirm Shizuku permission is active. Some MagicOS versions may still restrict particular protected settings.

### Revoke access and security

Revoke Honor AOD's access in Shizuku's app permission manager when you no longer want to use it. You can also turn off Wireless debugging when it is not needed. Grant Shizuku access only to apps you trust: Shizuku provides shell access, but does not root the phone by itself.
