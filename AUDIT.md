# Bezpečnostní audit aplikace MeteoDeník

Tento dokument obsahuje bezpečnostní audit aplikace **MeteoDeník** podle 13 základních kategorií hrozeb na platformě Android a 2 doplňujících bodů pro zálohování a sdílení souborů.

## Tabulka auditu (13 bodů + 2 doplňující)

| # | Zranitelnost | Nález v MeteoDeníku | Závažnost | Oprava / Opatření | Stav |
|---|--------------|---------------------|-----------|-------------------|------|
| 1 | Tajemství v kódu | API klíč přesunut z kódu do `local.properties` a načítán přes `BuildConfig.METEO_API_KLIC` (`app/build.gradle.kts#L15`). V kódu nezůstaly natvrdo zadané produkční klíče. | Střední | Přesun do `local.properties` + načítání přes `BuildConfig`. | OPRAVENO |
| 2 | Tajemství v historii Gitu | Prohledána historie přes `git log -p --all`, soubor `local.properties` nebyl nikdy commitnut. | Nízká | Soubor `local.properties` je v `.gitignore` od prvního commitu. | PROŠLO |
| 3 | Exportovaná komponenta bez ochrany | `MainActivity` (`app/src/main/AndroidManifest.xml#L25`) má `exported="true"` (launcher). `MestaProvider` (#L53) a `FileProvider` (#L44) mají explicitně `exported="false"`. `InitializationProvider` (#L35) má `exported="false"`. | Vysoká | Přidána kontrola a explicitní `exported="false"` u providerů. | PROŠLO (OPRAVENO) |
| 4 | Intent redirection | `MainActivity` (`app/src/main/java/cz/utb/meteodenik/MainActivity.kt`) nepoužívá `getParcelableExtra` ani nespouští neprověřené předané intenty. | Střední | Navigace probíhá striktně v rámci Compose NavHost. | PROŠLO |
| 5 | WebView s JavaScriptem | netýká se — protože aplikace nepoužívá komponentu WebView. | N/A | Není potřeba. | NETÝKÁ SE |
| 6 | `addJavascriptInterface` | netýká se — protože aplikace nepoužívá WebView ani komunikační mosty do JS. | N/A | Není potřeba. | NETÝKÁ SE |
| 7 | SQL injekce | `MestoDao` (`app/src/main/java/cz/utb/meteodenik/data/local/MestoDao.kt#L15-L48`) používá výhradně anotace `@Query` a `@Insert` s parametrizovanými dotazy (`:id`, `:mestoId`). `MestaProvider` používá `MatrixCursor` a nepoužívá zřetězování SQL stringů. | Vysoká | Ověřeno, dynamické SQL řetězce se nikde nekonstruují. | PROŠLO |
| 8 | Osobní údaje a tokeny v logu | Diagnostické výpisy v `AktualizaceWorker.kt` (#L23) a `MestaProvider.kt` (#L42) vypisují pouze stavové zprávy, žádné osobní údaje ani tokeny. | Střední | Všechny diagnostické výpisy prověřeny. | OPRAVENO |
| 9 | `debuggable="true"` v release | `AndroidManifest.xml` neobsahuje příznak `android:debuggable`. V Merged Manifestu pro release sestavení se `debuggable` automaticky nastavuje na `false`. | Vysoká | Ponecháno na automatické správě AGP v release buildu. | PROŠLO |
| 10 | Nevalidovaný vstup ze sítě / Intentů | Odpovědi ze síťového rozhraní v `MeteoRepositoryImpl.kt#L30` a `BezpecneVolani.kt#L10` ošetřeny přes `runCatching` a fallback hodnoty v UI. | Střední | Přidáno ošetření neplatných hodnot a chybových stavů. | OPRAVENO |
| 11 | Task hijacking | Manifest neobsahuje `taskAffinity` ani `allowTaskReparenting`. S `minSdk = 26` na starších Android 10- zařízeních existuje zbytkové riziko. | Nízká | Ponecháno jako přijaté riziko (doporučeno Android 11 / minSdk 30+). | PŘIJATÉ RIZIKO |
| 12 | Nezabezpečený deep link | netýká se — protože aplikace nedefinuje žádné deep linky s intent-filtry `ACTION_VIEW`. | N/A | Není potřeba. | NETÝKÁ SE |
| 13 | Zastaralé závislosti | `gradle/libs.versions.toml` definuje aktuální verze knihoven Compose, Room 2.8.4, Retrofit 3.0.0, Hilt 2.60.1. | Střední | Verze jsou spravovány centralizovaně a aktualizovány. | PROŠLO |
| Z1 | Zálohy (allowBackup) | `app/src/main/AndroidManifest.xml#L17` měl původně výchozí `android:allowBackup="true"`, což by dovolilo zálohovat Room databázi i exportovaná CSV. | Vysoká | Nastaveno `android:allowBackup="false"`. | OPRAVENO |
| Z2 | Sdílené soubory (FileProvider) | `app/src/main/res/xml/file_paths.xml#L3` omezuje sdílení striktně na podadresář `path="export/"`. | Vysoká | Ověřeno, že cesta nesdílí celý `files/` ani databázi Room. | OPRAVENO |

---

## Tři opravené nálezy s nejvyšší závažností

1. **Přesun API klíče z kódu do `local.properties` (Bod 1)**:
   - Klíč byl odstraněn ze zdrojového kódu a zapsán do `local.properties` (`meteoApiKlic=demo-neni-to-pravy-klic-1234567890`).
   - V `app/build.gradle.kts` je bezpečně načítán přes `java.util.Properties` s fallbackem pro případy, kdy soubor chybí, a předáván do `BuildConfig.METEO_API_KLIC`.

2. **Zákaz uniku dat přes zálohy — `allowBackup="false"` (Bod Z1)**:
   - V `app/src/main/AndroidManifest.xml` byl nastaven atribut `android:allowBackup="false"`, který brání neoprávněnému vyexportování databáze Room, DataStore a vyexportovaných souborů CSV při zálohování zařízení.

3. **Zákaz nešifrovaného provozu — `Network Security Config` (Bod 4 & 13.3)**:
   - Vytvořen soubor `app/src/main/res/xml/network_security_config.xml` s pravidlem `cleartextTrafficPermitted="false"` a odkázán z manifestu, což blokuje jakékoliv nešifrované HTTP požadavky.

---

## Co bych doplnil v produkci

Pro plné zabezpečení produkční aplikace určené pro reálné uživatele na Google Play bych doplnil tyto tři komponenty:
1. **Backend Proxy Server pro komunikaci s API**: Namísto přímého volání třetích stran s mastrovskými klíči z klienta by veškeré požadavky protékaly přes vlastní backend server, který ověřuje oprávnění uživatele a zamezuje úniku API klíčů.
2. **Autentizace a krátkodobé tokeny (Credential Manager & Passkeys)**: Implementace přihlašování přes Credential Manager využívající Passkeys a krátkodobé OAuth2 / JWT tokeny s omezenou platností a možností okamžité revokace.
3. **Play Integrity API**: Ověřování integrity aplikace a zařízení na serverové straně. Server před poskytnutím citlivých dat ověří, že požadavek přichází z neupravené, oficiálně podepsané verze aplikace běžící na důvěryhodném Android zařízení.

---

## Proč to stále není bezpečné (Cvičení 13.2)

Přesunutím API klíče do `local.properties` a jeho načítáním přes `BuildConfig.METEO_API_KLIC` jsme vyřešili zásadní bezpečnostní riziko úniku tajemství do veřejného verzovacího systému Git. Soubor `local.properties` je ignorován pravidlem v `.gitignore` a nedostane se tak do repozitáře.

Tento krok však vůbec nevyřešil bezpečnost klíče v samotném přeloženém APK balíčku. Během kompilace Gradle vloží hodnotu z `local.properties` do generované třídy `BuildConfig`, ze které je hodnota jako řetězcové pole zkompilována přímo do bajtkódu v souboru `classes.dex`.

Aplikace R8 obfuskace a optimalizace v release buildu v tomto případě nepomůže. R8 sice přejmenuje názvy tříd a metod (např. na `a`, `b`, `c`), avšak řetězcové literály v tabulce stringů v DEX souboru zůstávají zcela netknuté a v čitelné podobě (plain text). Pomocí jednoduchých nástrojů (jako příkaz `Select-String` v PowerShellu nebo `strings` / `unzip`) lze v souboru `classes.dex` řetězec `demo-neni-to-pravy-klic-1234567890` vyhledat a přečíst během několika sekund.

Jediným skutečným a bezpečným řešením architektury je uplatnění pravidla, že **klient na mobilním zařízení není nikdy důvěryhodný**. Žádné tajné mastrovské klíče ani statická tajemství nesmí být v APK balíčku přítomna. Veškeré citlivé operace musí probíhat skrze vlastní backend server nebo musí klient po přihlášení uživatele získávat pouze krátkodobé, odvolatelné tokeny.
