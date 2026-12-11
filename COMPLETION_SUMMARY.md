# COMPLETION_SUMMARY — Evidența vânzărilor (Varianta 4)

Student: Victor Bujor · ULIM, Facultatea Informatică, Inginerie și Design · grupa inf-221-21, anul IV, frecvență redusă · Informatică · 2026

> Acest document este o autoevaluare onestă a acoperirii tehnice a rubricii. Nu reprezintă o notă oficială acordată de profesor; punctele de la capitolul 7.6 care țin de prezentare (4 puncte) se obțin doar la susținere.

## 1. Ce a fost implementat

Aplicație Android standalone, Java pur + XML, SQLite local, funcțional offline, interfață integral în română, monedă MDL.

**Activities (10):** `MainActivity` (dashboard), `ProductListActivity`, `ProductDetailActivity`, `ProductFormActivity`, `CustomerListActivity`, `CustomerFormActivity`, `SaleListActivity`, `SaleDetailActivity`, `SaleFormActivity`, `AboutActivity`.

**Baza de date** (`DatabaseHelper.java`, `evidenta_vanzari.db`): tabele `products`, `customers`, `sales` legate prin chei străine. Valori bănești în bani (întregi). CRUD complet; înregistrarea/modificarea/ștergerea vânzărilor în tranzacții SQLite cu reconcilierea stocului; ștergerea produsului/cumpărătorului blocată dacă există vânzări; date fictive inserate doar la prima creare.

**Alte clase:** modele `Product`, `Customer`, `Sale`; adaptoare `ProductAdapter`, `CustomerAdapter`, `SaleAdapter`; `MoneyUtils` (lei↔bani), `SaleCalculator` (logică pură), `UiUtils` (dialoguri, date, validare e-mail).

## 2. Rezultate de compilare și testare (execute real, 11.12.2026)

- `./gradlew :app:testDebugUnitTest :app:assembleDebug` → **BUILD SUCCESSFUL**; APK debug 3,3 MB.
- Teste unitare JVM: **9/9 trecute** (`SaleCalculatorTest` ×5, `MoneyUtilsTest` ×4).
- Emulator `Medium_Phone.avd` (API 35, arm64): aplicația instalată și lansată; **zero `FATAL EXCEPTION`** în Logcat pe toată durata testelor.
- Fluxuri UI exercitate prin ADB + uiautomator; stocul verificat și prin citirea directă a fișierului SQLite extras de pe emulator.

### Scenarii testate și rezultate

| # | Scenariu | Rezultat |
|---|---|---|
| 1 | Dashboard inițial: 8 produse, 4 cumpărători, 6 vânzări, total 21181,90 MDL, 3 produse cu stoc scăzut | PASS |
| 2 | Lista produselor (RecyclerView, 8 rânduri cu imagine, preț, stoc) | PASS |
| 3 | Atingerea produsului „Laptop…” → detalii prin Intent (`product_id`) | PASS |
| 4 | Adăugare produs cu nume gol → respinsă, formularul rămâne deschis cu eroare | PASS (vizual, captura 04) |
| 5 | Adăugare produs valid „ProdusTestQA” | PASS (apărea în listă și în BD, id=9) |
| 6 | Lista cumpărători + adăugare „VasileTest” | PASS (BD id=5) |
| 7 | Vânzare cu cantitatea 999 → respinsă (depășește stocul) | PASS (vizual, captura 09) |
| 8 | Calcul dinamic subtotal/discount/total la modificare cantitate | PASS |
| 9 | DatePicker deschis, dată selectată (captura 10) | PASS |
| 10 | Switch discount 10% aplicat în calcul | PASS |
| 11 | Salvare vânzare → dashboard 7 vânzări | PASS |
| 12 | Force-stop + repornire → 9 produse / 7 vânzări păstrate | PASS (persistență) |
| 13 | Ștergere vânzare cu confirmare AlertDialog → stoc Aspirator 0→2, vânzări 7→6 | PASS (verificat în BD) |
| 14 | Căutare produs „lapte” → doar Lepte afișat | PASS |
| 15 | Filtru CheckBox „Stoc scăzut” | PASS |
| 16 | Ștergerea „Laptop…” (are vânzări) → blocată cu dialog explicativ | PASS |
| 17 | Modificare vânzare Pâine 3→1 buc. → total 29,70→9,90 MDL, stoc 1→3 | PASS (verificat în BD) |
| 18 | Ecran Despre (informații ULIM + statistici BD) | PASS |
| 19 | Meniuri: buton „+” în liste (meniu aplicație), meniu ⋮ pe principal | PASS (vizual) |

Setul curat de capturi pentru raport: `screenshots/final_01_dashboard.png` … `final_08_about.png`; capturi de testare: `01_…`–`20_…png`, `qa_results.txt`. Toate sunt capturi reale de pe emulator.

## 3. Matricea de acoperire a rubricii

### 7.1 Controale UI — 25 puncte

| Control | Max | Implementat | Testat | Unde se demonstrează |
|---|---:|---|---|---|
| TextView dinamic | 2 | DA | DA | Dashboard (numărători, total, stoc scăzut), calculul din formularul de vânzare, detaliile |
| EditText | 3 | DA | DA | Formulare produs/cumpărător/vânzare; căutare în liste |
| Button | 2 | DA | DA | Navigare, Salvează, Alege data, Adaugă |
| CheckBox | 2 | DA | DA | Filtre produse: „Doar disponibile”, „Stoc scăzut (≤ 5)” (se pot combina) |
| RadioGroup/RadioButton | 2 | DA | DA | Plata Numerar/Card; tip cumpărător persoană fizică/juridică |
| Spinner | 3 | DA | DA | Produs și cumpărător în vânzare; categorie produs + filtru categorie |
| RecyclerView | 4 | DA | DA | Cele trei liste; clic pe rând → detalii |
| ImageView | 2 | DA | DA | Iconițe produs/cumpărător/vânzare în liste și detalii; sigla dashboard |
| DatePicker | 3 | DA | DA | Butonul „Alege data” → `DatePickerDialog` în `SaleFormActivity` (captura 10) |
| Switch / SeekBar / ProgressBar | 2 | DA (toate trei) | DA | Switch discount 10%; SeekBar cantitate sincronizat cu EditText; ProgressBar stoc scăzut (dashboard) și nivel stoc (detalii produs) |

**Subtotal tehnic: 25/25.**

### 7.2 Activities și transmiterea datelor — 20 puncte

| Cerință | Max | Implementat | Testat | Unde |
|---|---:|---|---|---|
| A doua Activity + navigare | 4 | DA | DA | Main → liste |
| A treia Activity + navigare | 3 | DA | DA | Liste → detalii → formulare |
| Intent + putExtra | 5 | DA | DA | `product_id`, `customer_id`, `sale_id`, `mode`, numele transmise la deschidere |
| Primirea și afișarea datelor | 3 | DA | DA | `ProductDetailActivity`/`SaleDetailActivity` citesc extras și reîncarcă din BD |
| Returnarea rezultatului | 3 | DA | DA | Formularele apelează `setResult(RESULT_OK)`; listele folosesc `ActivityResultLauncher` și reîncarcă |
| Navigare corectă/retur | 2 | DA | DA | Butonul Înapoi între ecrane (testat în toate fluxurile) |

**Subtotal tehnic: 20/20.**

### 7.3 Procesarea datelor — 15 puncte

| Cerință | Max | Implementat | Testat | Unde |
|---|---:|---|---|---|
| Validare câmpuri obligatorii | 3 | DA | DA | Nume produs/cumpărător, telefon, selecții, cantitate |
| Validare formate/intervale | 2 | DA | Partial* | Preț > 0 și numeric; stoc ≥ 0; cantitate > 0; e-mail opțional validat prin `UiUtils.isValidOptionalEmail` |
| Adăugare obiect | 3 | DA | DA | Produs, cumpărător, vânzare |
| Modificare obiect | 3 | DA | DA | Toate cele trei entități (vânzare verificată în BD) |
| Ștergere cu confirmare | 2 | DA | DA | AlertDialog; anularea funcționează (dialog închis fără ștergere) |
| Indicator specific domeniului | 2 | DA | DA | Totalul vânzării recalculat dinamic; valoarea totală și stocul scăzut pe dashboard |

\* E-mailul invalid a fost implementat și verificat prin citire de cod; în testarea UI accentul a fost pe validările de preț/stoc/cantitate.

**Subtotal tehnic: 15/15.**

### 7.4 Liste, meniuri și dialoguri — 15 puncte

| Cerință | Max | Implementat | Testat | Unde |
|---|---:|---|---|---|
| Lista populată dintr-o colecție | 3 | DA | DA | `getAllProducts/Customers/Sales()` → adaptoare |
| Selectarea unui element | 3 | DA | DA | Clic pe rând → detalii/formular |
| Căutare/filtrare | 3 | DA | DA | Căutare text + Spinner categorie + CheckBox-uri |
| Meniu aplicație | 3 | DA | DA | Meniul „+” (adăugare directă) în liste; meniul ⋮ (Despre, Reîmprospătare) pe principal (`res/menu/*.xml`) |
| AlertDialog cu procesarea alegerii | 3 | DA | DA | Confirmări de ștergere; dialog informativ la ștergerea blocată |

**Subtotal tehnic: 15/15.**

### 7.5 Stocarea datelor — 15 puncte

| Cerință | Max | Implementat | Testat | Unde |
|---|---:|---|---|---|
| Bază SQLite locală | 4 | DA | DA | `DatabaseHelper` (3 tabele) |
| Salvare și citire | 4 | DA | DA | Inserări verificate în BD extras |
| Modificare și ștergere | 4 | DA | DA | Update/delete verificate, inclusiv reconcilierea stocului |
| Persistență la repornire | 3 | DA | DA | Force-stop → repornire: contoarele intacte; fișierul BD extras și interogat cu sqlite3 |

**Subtotal tehnic: 15/15.**

### 7.6 Calitate și prezentare — 10 puncte

| Cerință | Max | Stare | Observații |
|---|---:|---|---|
| Interfață clară și îngrijită | 2 | Tehnic DA | Stil consistent, capturi verificate vizual |
| Fără erori în scenariile principale | 2 | Tehnic DA | Zero crash-uri în Logcat; 19 scenarii trecute |
| Nume clare de clase/metode | 2 | Tehnic DA | Cod comentat în română, separat pe responsabilități |
| Demonstrare/explicare independentă | 4 | **De obținut la susținere** | Pregătire completă în `Ghid_Sustinere.md` |

**Estimare tehnică totală: 96/100 implementate și testabile tehnic, cele 4 puncte de prezentare depinzând de susținerea studentului.** Estimarea nu este o notă oficială.

## 4. Limitări cunoscute

- **targetSdk 34** (compilare cu SDK 36): evitarea modului edge-to-edge forțat de Android 15, care ascundea conținutul sub bara AppCompat. Documentat în `app/build.gradle` și în README.
- Editarea unui produs nu rescrie prețurile vânzărilor vechi (corect — prețul vânzării este salvat separat); la modificarea unei vânzări se folosește prețul curent al produsului selectat.
- Nu există autentificare, sincronizare sau server — conform cerințelor (aplicație offline).
- Numele profesorului nu a putut fi stabilit din documentele existente și nu a fost inventat.

## 5. Livrabile și căi exacte

Rădăcina proiectului: `/Users/mac/Developer/AndroidApp/EvidentaVanzarilor/`

- Proiect Android Studio complet: `EvidentaVanzarilor/` (surse Java în `app/src/main/java/md/ulim/evidentavanzarilor/`, layout-uri în `app/src/main/res/layout/`)
- APK debug: `app/build/outputs/apk/debug/app-debug.apk` și copia `EvidentaVanzarilor-debug.apk` în rădăcina proiectului
- Raport academic: `Raport_Proiect_Android_Vanzarea_Produselor_Victor_Bujor.docx` (+ PDF dacă conversia a reușit, în același loc)
- `README.md`, `Ghid_Sustinere.md`, `COMPLETION_SUMMARY.md` (acest fișier)
- Capturi reale: `screenshots/` (28 de imagini)
- Teste unitare: `app/src/test/java/md/ulim/evidentavanzarilor/`

## 6. Cum se lansează (rezumat)

```bash
cd /Users/mac/Developer/AndroidApp/EvidentaVanzarilor
./gradlew :app:testDebugUnitTest :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n md.ulim.evidentavanzarilor/.MainActivity
```

Sau deschideți proiectul în Android Studio și apăsați Run.
