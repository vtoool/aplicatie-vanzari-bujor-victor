# Evidența vânzărilor — aplicație Android (Java + SQLite)

Aplicație Android pentru evidența produselor, a cumpărătorilor și a vânzărilor unui magazin, dezvoltată ca proiect practic individual (Varianta 4 — Vânzarea produselor) la disciplina *Dezvoltarea aplicațiilor mobile*, ULIM, Facultatea Informatică, Inginerie și Design. Student: Victor Bujor, grupa inf-221-21, anul IV, frecvență redusă, 2026.

Aplicația funcționează **complet offline**; toate datele sunt salvate local într-o bază de date SQLite.

## Tehnologii

- **Java** (fără Kotlin), XML layouts, Android Views clasice, AppCompat
- **SQLite** prin `SQLiteOpenHelper` (3 tabele legate: produse, cumpărători, vânzări)
- **RecyclerView** pentru liste, `ActivityResultLauncher` pentru rezultate
- Gradle Wrapper 8.13, Android Gradle Plugin 8.12.0, JDK 17
- compileSdk 36, targetSdk 34 (vezi nota tehnică mai jos), minSdk 24

## Structura proiectului

```
app/src/main/java/md/ulim/evidentavanzarilor/
├── MainActivity.java            Ecran principal (dashboard cu statistici)
├── ProductListActivity.java     Lista produselor (căutare + filtre)
├── ProductDetailActivity.java   Detaliile unui produs
├── ProductFormActivity.java     Adăugare / modificare produs
├── CustomerListActivity.java    Lista cumpărătorilor
├── CustomerFormActivity.java    Adăugare / modificare cumpărător
├── SaleListActivity.java        Istoricul vânzărilor
├── SaleDetailActivity.java      Detaliile unei vânzări
├── SaleFormActivity.java        Înregistrare / modificare vânzare
├── AboutActivity.java           Despre aplicație
├── DatabaseHelper.java          SQLiteOpenHelper: schema, CRUD, tranzacții stoc
├── Product.java / Customer.java / Sale.java   Modele
├── ProductAdapter.java / CustomerAdapter.java / SaleAdapter.java  Adaptoare RecyclerView
├── MoneyUtils.java              Conversii lei <-> bani (prețurile se păstrează în bani, întregi)
├── SaleCalculator.java          Logică pură de calcul (subtotal, discount 10%, total)
└── UiUtils.java                 Dialoguri de confirmare, formate de dată, validare e-mail
app/src/test/.../                Teste unitare JUnit (SaleCalculatorTest, MoneyUtilsTest)
screenshots/                     Capturi reale de pe emulator
```

## Baza de date

Fișierul `evidenta_vanzari.db`, trei tabele:

- **products**: `id, name, category, price_bani, stock, description`
- **customers**: `id, name, phone, email, customer_type`
- **sales**: `id, product_id, customer_id, quantity, unit_price_bani, discount_bani, total_bani, sale_date, payment_method`

Toate valorile bănești sunt stocate ca **numere întregi în bani** (1850 = 18,50 MDL), ceea ce elimină erorile de rotunjire ale numerelor reale. Adăugarea, modificarea și ștergerea unei vânzări se fac **în tranzacție**, împreună cu actualizarea stocului. Un produs/cumpărător care are vânzări nu poate fi șters (interfața explică motivul).

La prima creare a bazei sunt inserate date fictive de demonstrație (8 produse, 4 cumpărători, 6 vânzări).

## Cerințe pentru compilare

- Android Studio (sau SDK + JDK 17) — proiectul a fost dezvoltat și testat cu Android Studio instalat pe macOS, JDK 17.0.20, platforme Android 35/36.
- Nu sunt necesare conturi, chei API sau servere.

## Compilare și testare

```bash
cd aplicatie-vanzari-proiect-individual
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

APK-ul rezultat: `app/build/outputs/apk/debug/app-debug.apk` (o copie se află și în rădăcina proiectului: `EvidentaVanzarilor-debug.apk`).

## Rulare pe emulator/dispozitiv

1. Deschideți proiectul în Android Studio și apăsați **Run** (emulatorul `Medium_Phone`, API 35, a fost folosit la testare), sau:
2. Din terminal:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n md.ulim.evidentavanzarilor/.MainActivity
```

Pentru date complet proaspete (resetarea bazei de date de demonstrație): dezinstalați aplicația (`adb uninstall md.ulim.evidentavanzarilor`) și reinstalați-o.

## Teste

- Teste unitare JVM pentru calculul vânzării și conversiile bănești: `./gradlew :app:testDebugUnitTest` (9 teste).
- Fluxurile UI au fost verificate pe emulator prin ADB/uiautomator (adăugare/modificare/ștergere produs și cumpărător, înregistrare vânzare, respingere cantitate peste stoc, recalculare total cu discount, dialog DatePicker, căutare/filtrare, reconcilierea stocului la modificarea și ștergerea vânzării, persistență după force-stop — verificată și prin citirea directă a fișierului SQLite). Rezultatele detaliate se află în `COMPLETION_SUMMARY.md`, iar fotografiile de ecran în `screenshots/`.

## Decizii tehnice notabile

- **targetSdk 34**: începând cu Android 15 (API 35), aplicațiile cu targetSdk ≥ 35 sunt forțate în modul edge-to-edge, care — cu bara de aplicație AppCompat clasică — ascundea conținutul sub bara de sus. Am păstrat compileSdk 36, dar targetSdk 34, soluție simplă și explicabilă la susținere.
- **Conflict Kotlin**: bytecode-ul pachetelor AndroidX include `kotlin-stdlib`; versiunile amestecate (1.8.22 și modulele vechi jdk7/jdk8 1.6.21) produceau clase duplicate. Rezolvat prin `force` în `app/build.gradle`, cu comentariu explicativ.
- **Activități neexportate**: doar `MainActivity` este `exported=true`; celelalte activități sunt lansate prin Intent explicit din interiorul aplicației.
- Prețul unei vânzări (`unit_price_bani`) este o „poză” a prețului la momentul vânzării; modificarea ulterioară a prețului produsului nu alterează istoricul.

Documentație completă: `Ghid_Sustinere.md` (pregătirea pentru prezentare), `COMPLETION_SUMMARY.md` (matricea rubricii), raportul `Raport_Proiect_Android_Vanzarea_Produselor_Victor_Bujor.docx`.
