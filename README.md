# TripBuddy

Grupinių kelionių organizavimo sistemos prototipas. Pagrindinis modulis skaičiuoja kelionės išlaidas ir skolas: kiekvienam nariui apskaičiuojama jo dalis, balansas (permoka ar skola) ir optimalūs pervedimai atsiskaitymui. Skaičiavimai atliekami centais (0.01 € tikslumu).

## Reikalingi įrankiai

| Įrankis | Versija |
| :--- | :--- |
| JDK | 25+ |
| Docker Desktop | 4.x (turi veikti) |
| Node.js | 20+ (reikalinga tik UI) |

Maven diegti nereikia, naudojamas projekto `mvnw`.
Technologijos: Spring Boot 4.1, PostgreSQL 17, Flyway, Spring Data JPA, JUnit 5, Testcontainers.

## Paleidimas

Visos komandos vykdomos projekto šakniniame kataloge.

**Backend:**

Linux / macOS / Git Bash:
```bash
./mvnw spring-boot:run
```

Windows PowerShell / cmd:
```powershell
.\mvnw.cmd spring-boot:run
```

Paleidus programą, automatiškai sukuriamas PostgreSQL konteineris iš `compose.yaml`, o Flyway sukuria lenteles ir užpildo jas pradiniais duomenimis.
* API: `http://localhost:8080`
  **Frontend (React):**
```bash
cd frontend
npm install                   # tik pirmą kartą
npm run dev
```
* UI: `http://localhost:5173`
  *Pastaba: jei PowerShell meta klaidą „running scripts is disabled on this system“, vietoj `npm` rašykite `npm.cmd` (pvz. `npm.cmd install`, `npm.cmd run dev`).*

## Konfigūracija

| Parametras | Reikšmė |
| :--- | :--- |
| Duomenų bazė | `tripbuddy` (`localhost:5432`) |
| Prisijungimai | `root` / `tripbuddy` (nustatyta `compose.yaml`) |
| Serverio prievadas | `8080` (keičiama su `--server.port=...`) |

## Testavimas

Linux / macOS / Git Bash:
```bash
./mvnw test
```

Windows PowerShell / cmd:
```powershell
.\mvnw.cmd test
```

Testų aprašymas:
* `DebtCalculatorTest` (įprastas scenarijus): Ugnius sumoka 200 €, Saulius 100 €, Karolis 0 € -> Karolis perveda Ugniui 100 €.
* `DebtCalculatorTest` (ribinis scenarijus): 100 € dalijama trims -> 33.34 / 33.33 / 33.33 €.
* `DebtCalculatorTest` (taisyklė `PAYER`): 100 € sumoka Saulius, dalijama trims -> likęs centas tenka Sauliui (33.33 / 33.34 / 33.33 €).
* `DebtCalculatorTest` (validacija): kai rankinių dalių suma (350 €) nesutampa su išlaidos suma (300 €), išlaida atmetama.
* `TenantIsolationTest`: klientas B negali pasiekti ar keisti kliento A duomenų (gauna 404).
* `TenantSettingsTest`: kliento 2 cento taisyklės pakeitimas pakeičia tik kliento 2 skolas, kliento 1 rezultatas lieka toks pat.
  *Pastaba: `TenantIsolationTest` ir `TenantSettingsTest` naudoja Testcontainers, todėl paleidžiant testus turi veikti Docker.*

## Klientai (Multitenancy)

Visos užklausos į `/api/**` privalo turėti antraštę `X-Tenant-Id` (be jos arba su nežinomu ID grąžinama 400 klaida). Lentelėse `trip`, `member` ir `expense` saugomas `tenant_id`, todėl bandant pasiekti svetimo kliento įrašą grąžinama 404.

Pradiniai duomenys (įkeliami per Flyway):

| `X-Tenant-Id` | Klientas | Kelionė | Nariai |
| :--- | :--- | :--- | :--- |
| `1` | Studentų klubas | 1 – Savaitgalis Rygoje | 1 Ugnius, 2 Saulius, 3 Karolis |
| `2` | Žygeivių draugija | 2 – Žygis Kuršių nerijoje | 4 Ona, 5 Petras |

Abu klientai taip pat turi vienodą kelionę „Savaitgalis Taline“ (klientas 1 – kelionė 3, klientas 2 – kelionė 4): Ugnius, Saulius ir Karolis lygiai dalijasi 100 € vakarienę, kurią sumokėjo Saulius. Ji skirta klientų nustatymams palyginti.

Kelionėje Nr. 1 jau įvesta viena išlaida: „Pramogos“ (300 €, sumokėjo Ugnius, dalijama visiems trims po lygiai).

## Demonstraciniai prisijungimai

Visų naudotojų slaptažodis: `kelione2026`.

| Naudotojas | Klientas | Rolė |
| :--- | :--- | :--- |
| `klubas.admin` | 1 – Studentų klubas | `ADMIN` |
| `klubas.narys` | 1 – Studentų klubas | `USER` |
| `draugija.admin` | 2 – Žygeivių draugija | `ADMIN` |
| `draugija.narys` | 2 – Žygeivių draugija | `USER` |

## Kliento nustatymas: likusio cento taisyklė

Kai suma nesidalija po lygiai, likę centai paskirstomi pagal kliento pasirinktą taisyklę:

| Reikšmė | Kam tenka likę centai | 100 € trims, moka Saulius |
| :--- | :--- | :--- |
| `FIRST_MEMBERS` (numatytoji) | Pirmiesiems dalyviams pagal narių sąrašą, po 1 ct | 33.34 / 33.33 / 33.33 |
| `PAYER` | Mokėtojui; jei jis išlaidoje nedalyvauja – kaip `FIRST_MEMBERS` | 33.33 / 33.34 / 33.33 |

Taisyklės aprašytos `RemainderPolicy`, o `DebtCalculator` jas tik pritaiko, todėl naujai taisyklei skaičiuoklės keisti nereikia. Skolos apskaičiuojamos kiekvienos užklausos metu, todėl pakeista taisyklė galioja ir anksčiau įvestoms išlaidoms. Rankiniu būdu padalytoms išlaidoms ji netaikoma.

## API endpointai

| Metodas | Kelias | Paskirtis |
| :--- | :--- | :--- |
| GET | `/api/settings` | Kliento nustatymai |
| PUT | `/api/settings` | Kliento nustatymų keitimas, pvz. `{ "remainderPolicy": "PAYER" }` |
| GET | `/api/trips` | Kliento kelionių sąrašas |
| GET | `/api/trips/{id}` | Kelionės informacija ir nariai |
| POST | `/api/trips/{id}/members` | Naujo nario pridėjimas |
| GET | `/api/trips/{id}/expenses` | Kelionės išlaidų sąrašas |
| POST | `/api/trips/{id}/expenses` | Naujos išlaidos pridėjimas |
| GET | `/api/trips/{id}/debts` | Skolų ir pervedimų apskaičiavimas |

**Išlaidos pridėjimo JSON pavyzdžiai:**
* Lygus padalijimas (nenurodžius `participantIds`, suma dalijama visiems kelionės nariams):
```json
{ "payerId": 1, "amount": 100.00, "description": "Vakarienė", "participantIds": [1, 2, 3] }
```
* Rankinis padalijimas (dalių suma turi tiksliai atitikti `amount`):
```json
{ "payerId": 1, "amount": 300.00, "description": "Nuoma", "shares": { "1": 100.00, "2": 100.00, "3": 100.00 } }
```

## Demonstravimo žingsniai

### 1. Per vartotojo sąsają (`http://localhost:5173`)
1. **Pradinė situacija:** Pasirinkite klientą `1` ir kelionę „Savaitgalis Rygoje“. Kiekvienam tenka po 100.00 €. Balansai: Ugnius +200.00 €, Saulius −100.00 €, Karolis −100.00 €. Siūlomi pervedimai: `Saulius -> Ugnius: 100.00 €` ir `Karolis -> Ugnius: 100.00 €`.
2. **Apvalinimo tikrinimas:** Pridėkite išlaidą „Vakarienė“ (100 €, sumokėjo Ugnius, dalijama lygiai). Dalys pasiskirsto po 33.34 / 33.33 / 33.33 € (likęs centas skiriamas pirmam nariui sąraše). Balansai: Ugnius +266.66 €, Saulius −133.33 €, Karolis −133.33 €, o visų balansų suma lieka lygi 0.
3. **Klaidos atvejis:** Kurdami 300 € išlaidą pasirinkite „Rankinės dalys“ ir įveskite 100 / 100 / 150. Sistema parodys klaidą `Išlaidos dalių suma (350.00 €) neatitinka bendros išlaidos sumos (300.00 €)` ir įrašo neišsaugos.
4. **Klientų atskyrimas:** Perjunkite klientą į `2`. Sąraše matysite tik „Žygis Kuršių nerijoje“ (Rygos kelionė nepasiekiama).
5. **Kliento nustatymas:** Klientui `2` pasirinkite „Likęs centas tenka: išlaidos mokėtojui“ ir atidarykite „Savaitgalis Taline“: dalys 33.33 / 33.34 / 33.33 €. Perjunkite į klientą `1` ir atidarykite tokią pat kelionę: dalys lieka 33.34 / 33.33 / 33.33 €.

### 2. Per API (`curl`)

Kiekvienam žingsniui pateiktos dvi komandų versijos:
* **Linux / macOS / Git Bash** – įprastas `curl`.
* **Windows PowerShell** – `curl.exe` (PowerShell'e `curl` yra kita komanda). Kiekviena komanda rašoma **vienoje eilutėje**, o `--%` nurodo PowerShell'ui perduoti tekstą `curl.exe` nepakeistą, kad neprapultų kabutės JSON viduje. Lietuviška raidė „ė“ JSON'e užrašyta kaip `ė`, kad nebūtų koduotės problemų (serveris ją išsaugo kaip „ė“).
  *Windows cmd: naudokite PowerShell komandas, tik be `--%`.*

Prieš pradedant **Windows** terminale vieną kartą įvykdykite (kad atsakymuose teisingai rodytųsi lietuviškos raidės):
```powershell
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
```
*(cmd terminale: `chcp 65001`)*

**Pradinių skolų gavimas:**

Linux / macOS / Git Bash:
```bash
curl -H "X-Tenant-Id: 1" http://localhost:8080/api/trips/1/debts
```

Windows PowerShell:
```powershell
curl.exe -H "X-Tenant-Id: 1" http://localhost:8080/api/trips/1/debts
```

Rezultatas: Ugnius +200.00, Saulius −100.00, Karolis −100.00; pervedimai `Saulius -> Ugnius 100.00` ir `Karolis -> Ugnius 100.00`.

**Apvalinimo patikrinimas (100 € vakarienė):**

Linux / macOS / Git Bash:
```bash
curl -X POST -H "X-Tenant-Id: 1" -H "Content-Type: application/json" \
  -d '{"payerId": 1, "amount": 100.00, "description": "Vakarienė"}' \
  http://localhost:8080/api/trips/1/expenses
 
curl -H "X-Tenant-Id: 1" http://localhost:8080/api/trips/1/debts
```

Windows PowerShell:
```powershell
curl.exe --% -X POST -H "X-Tenant-Id: 1" -H "Content-Type: application/json" -d "{\"payerId\": 1, \"amount\": 100.00, \"description\": \"Vakarienė\"}" http://localhost:8080/api/trips/1/expenses
 
curl.exe -H "X-Tenant-Id: 1" http://localhost:8080/api/trips/1/debts
```

Dalys pasiskirsto 33.34 / 33.33 / 33.33 €. Balansai: Ugnius +266.66, Saulius −133.33, Karolis −133.33; pervedimai `Saulius -> Ugnius 133.33` ir `Karolis -> Ugnius 133.33`.

**Klaidingos sumos atmetimas:**

Linux / macOS / Git Bash:
```bash
curl -i -X POST -H "X-Tenant-Id: 1" -H "Content-Type: application/json" \
  -d '{"payerId": 1, "amount": 300, "description": "Nuoma", "shares": {"1": 100, "2": 100, "3": 150}}' \
  http://localhost:8080/api/trips/1/expenses
```

Windows PowerShell:
```powershell
curl.exe --% -i -X POST -H "X-Tenant-Id: 1" -H "Content-Type: application/json" -d "{\"payerId\": 1, \"amount\": 300, \"description\": \"Nuoma\", \"shares\": {\"1\": 100, \"2\": 100, \"3\": 150}}" http://localhost:8080/api/trips/1/expenses
```

Grąžinama `400 Bad Request` su žinute `Išlaidos dalių suma (350.00 €) neatitinka bendros išlaidos sumos (300.00 €)`. (`-i` parodo HTTP statusą atsakymo pradžioje.)

**Klientų izoliacijos patikrinimas:**

Linux / macOS / Git Bash:
```bash
curl -i -H "X-Tenant-Id: 2" http://localhost:8080/api/trips/1
 
curl -i -X POST -H "X-Tenant-Id: 2" -H "Content-Type: application/json" \
  -d '{"payerId": 1, "amount": 10, "description": "x"}' \
  http://localhost:8080/api/trips/1/expenses
```

Windows PowerShell:
```powershell
curl.exe -i -H "X-Tenant-Id: 2" http://localhost:8080/api/trips/1
 
curl.exe --% -i -X POST -H "X-Tenant-Id: 2" -H "Content-Type: application/json" -d "{\"payerId\": 1, \"amount\": 10, \"description\": \"x\"}" http://localhost:8080/api/trips/1/expenses
```

Abi užklausos grąžina `404 Not Found` (`Kelionė 1 nerasta`).

## Duomenų bazės atstatymas

Duomenys saugomi Docker tome. Norint išvalyti pakeitimus ir grįžti į pradinę būseną, sustabdykite programą (`Ctrl+C`) ir projekto šakniniame kataloge įvykdykite (veikia visuose terminaluose):
```bash
docker compose down -v
```
Kitą kartą paleidus programą duomenų bazė bus sukurta iš naujo su pradiniais duomenimis.
