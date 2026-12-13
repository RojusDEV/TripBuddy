# TripBuddy

Grupinių kelionių išlaidų ir skolų skaičiavimo sistema (SaaS), kuria vienu metu naudojasi kelios organizacijos. Kiekvienam kelionės nariui apskaičiuojama jo dalis, balansas (permoka ar skola) ir pervedimai, kuriais grupė atsiskaito. Skaičiuojama sveikais centais, todėl rezultatas tikslus 0,01 € tikslumu.

Technologijos: Java 25, Spring Boot 4.1, PostgreSQL 17, Flyway, React 19, Docker.

## Dokumentai

* [Architektūros dokumentas](docs/architekturos-dokumentas.docx): sistemos schema, sprendimai ir pokyčiai nuo I etapo
* [Skaičiavimo tikslumo bandymas](docs/tikslumo-bandymas.md): sąlygos, kaip pakartoti ir faktinis rezultatas
* [I etapo dokumentas](kursinisRB.pdf)

## Paleidimas

Reikia tik veikiančio **Docker Desktop**. Visos komandos vykdomos projekto pagrindiniame aplanke.

**1. Paruošimas (vieną kartą).** Susikurkite `.env` failą pagal pavyzdį:

Windows PowerShell:
```powershell
Copy-Item .env.example .env
```

Linux / macOS / Git Bash:
```bash
cp .env.example .env
```

Faile `.env` pakeiskite `POSTGRES_PASSWORD` ir `JWT_SECRET` savo reikšmėmis. Į repozitoriją šis failas nekeliamas.

**2. Paleidimas.**
```bash
docker compose up --build
```

Atidarykite `http://localhost:3000` ir prisijunkite vienu iš demonstracinių naudotojų.

| Komanda | Ką daro |
| :--- | :--- |
| `docker compose down` | Sustabdo sistemą, duomenys išlieka |
| `docker compose down -v` | Sustabdo ir ištrina duomenis; kitą kartą paleidus įkeliami pradiniai |

### Konteineriai

| Konteineris | Atsakomybė |
| :--- | :--- |
| `frontend` | nginx: pateikia React sąsają ir persiunčia `/api/` užklausas serveriui |
| `backend` | Spring Boot API: prisijungimas, teisės, skolų skaičiavimas |
| `postgres` | Duomenų bazė; lenteles ir pradinius duomenis sukuria Flyway |

### Aplinkos kintamieji

| Kintamasis | Paskirtis |
| :--- | :--- |
| `APP_PORT` | Prievadas, kuriuo pasiekiama sistema |
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | Duomenų bazės pavadinimas ir prisijungimas |
| `JWT_SECRET` | Raktas prisijungimo žetonams pasirašyti, bent 32 simboliai |

## Demonstraciniai prisijungimai

Visų naudotojų slaptažodis: `kelione2026`.

| Naudotojas | Klientas | Rolė |
| :--- | :--- | :--- |
| `klubas.admin` | 1 – Studentų klubas | `ADMIN` |
| `klubas.narys` | 1 – Studentų klubas | `USER` |
| `draugija.admin` | 2 – Žygeivių draugija | `ADMIN` |
| `draugija.narys` | 2 – Žygeivių draugija | `USER` |

Pradiniai duomenys:

| Klientas | Kelionė | Nariai | Išlaida |
| :--- | :--- | :--- | :--- |
| 1 | 1 – Savaitgalis Rygoje | Ugnius, Saulius, Karolis | Pramogos, 300 €, sumokėjo Ugnius |
| 1 | 3 – Savaitgalis Taline | Ugnius, Saulius, Karolis | Vakarienė, 100 €, sumokėjo Saulius |
| 2 | 2 – Žygis Kuršių nerijoje | Ona, Petras | Maistas, 50 €, sumokėjo Ona |
| 2 | 4 – Savaitgalis Taline | Ugnius, Saulius, Karolis | Vakarienė, 100 €, sumokėjo Saulius |

Talino kelionė abiem klientams vienoda, kad būtų galima palyginti jų nustatymus.

## Klientai ir teisės

Prisijungus serveris išduoda pasirašytą JWT žetoną, kuriame įrašytas naudotojas, klientas ir rolė. Klientas nustatomas tik iš žetono, todėl pakeitus kelionės numerį užklausoje svetimi duomenys nepasiekiami. Lentelėse `trip`, `member` ir `expense` saugomas `tenant_id`.

| Situacija | Atsakymas |
| :--- | :--- |
| Neprisijungta arba žetonas negalioja | `401` |
| Kelionė priklauso kitam klientui | `404` |
| `USER` bando keisti kliento nustatymą | `403` |

Sesijos serverio atmintyje nėra: kiekvienai užklausai užtenka žetono ir duomenų bazės. Tai galima patikrinti prisijungus, įvykdžius `docker compose restart backend` ir po keliolikos sekundžių atnaujinus puslapį – naudotojas lieka prisijungęs.

## Kliento nustatymas: likusio cento taisyklė

Kai suma nesidalija po lygiai, likę centai paskirstomi pagal kliento pasirinktą taisyklę:

| Reikšmė | Kam tenka likę centai | 100 € trims, moka Saulius |
| :--- | :--- | :--- |
| `FIRST_MEMBERS` (numatytoji) | Pirmiesiems dalyviams pagal narių sąrašą, po 1 ct | 33.34 / 33.33 / 33.33 |
| `PAYER` | Mokėtojui; jei jis išlaidoje nedalyvauja – kaip `FIRST_MEMBERS` | 33.33 / 33.34 / 33.33 |

Taisyklės aprašytos `RemainderPolicy`, o `DebtCalculator` jas tik pritaiko, todėl naujai taisyklei skaičiuoklės keisti nereikia. Skolos apskaičiuojamos kiekvienos užklausos metu, todėl pakeista taisyklė galioja ir anksčiau įvestoms išlaidoms. Rankiniu būdu padalytoms išlaidoms ji netaikoma.

## Testavimas

Reikia JDK 25 ir veikiančio Docker. Maven diegti nereikia.

Windows PowerShell:
```powershell
.\mvnw.cmd test
```

Linux / macOS / Git Bash:
```bash
./mvnw test
```

| Testas | Ką tikrina |
| :--- | :--- |
| `DebtCalculatorTest` | Įprastas atvejis, apvalinimas, taisyklė `PAYER`, klaidingų dalių atmetimas |
| `DebtAccuracyTest` | Skaičiavimo tikslumas: ranka apskaičiuoti atvejai ir 10 000 sugeneruotų kelionių |
| `TenantIsolationTest` | Klientas negali skaityti ar keisti kito kliento kelionės |
| `TenantSettingsTest` | Nustatymas keičia tik to kliento skolas; `USER` jo keisti negali |

### Tikslumo bandymas

Windows PowerShell:
```powershell
.\mvnw.cmd test "-Dtest=DebtAccuracyTest"
```

Linux / macOS / Git Bash:
```bash
./mvnw test -Dtest=DebtAccuracyTest
```

Laukiamas rezultatas: `Sveiki centai: 0 klaidu is 20000 skaiciavimu`. Sąlygos ir palyginimas su `double` aprašyti [bandymo dokumente](docs/tikslumo-bandymas.md).

## Demonstravimas naršyklėje

Skaičiai galioja pradiniams duomenims.

1. **Skolos.** Prisijunkite kaip `klubas.admin` ir pasirinkite „Savaitgalis Rygoje“. Balansai: Ugnius +200.00 €, Saulius −100.00 €, Karolis −100.00 €. Pervedimai: Saulius ir Karolis Ugniui po 100.00 €.
2. **Apvalinimas.** Pridėkite išlaidą „Vakarienė“: 100 €, sumokėjo Ugnius, visiems po lygiai. Jos dalys 33.34 / 33.33 / 33.33 €, balansai: Ugnius +266.66 €, Saulius −133.33 €, Karolis −133.33 €.
3. **Klaida.** Įveskite 300 € išlaidą, pažymėkite „Nurodyti kiekvieno dalį“ ir surašykite 100 / 100 / 150. Išlaida neišsaugoma: `Išlaidos dalių suma (350.00 €) neatitinka bendros išlaidos sumos (300.00 €)`.
4. **Rolės.** Atsijunkite ir prisijunkite kaip `klubas.narys`. Kliento nustatymo keisti negalima.
5. **Klientų atskyrimas.** Prisijunkite kaip `draugija.admin`. Rygos kelionės sąraše nėra.
6. **Kliento nustatymas.** Pasirinkite „Likęs centas tenka: išlaidos mokėtojui“ ir atidarykite „Savaitgalis Taline“: dalys 33.33 / 33.34 / 33.33 €. Prisijunkite kaip `klubas.admin` ir atidarykite tokią pat kelionę: dalys lieka 33.34 / 33.33 / 33.33 €.

## API

| Metodas | Kelias | Paskirtis |
| :--- | :--- | :--- |
| POST | `/api/auth/login` | Prisijungimas, grąžina žetoną |
| GET | `/api/settings` | Kliento nustatymai |
| PUT | `/api/settings` | Nustatymų keitimas (tik `ADMIN`), pvz. `{ "remainderPolicy": "PAYER" }` |
| GET | `/api/trips` | Kliento kelionių sąrašas |
| GET | `/api/trips/{id}` | Kelionės informacija ir nariai |
| POST | `/api/trips/{id}/members` | Naujo nario pridėjimas, pvz. `{ "name": "Mantas" }` |
| GET | `/api/trips/{id}/expenses` | Kelionės išlaidų sąrašas |
| POST | `/api/trips/{id}/expenses` | Naujos išlaidos pridėjimas |
| GET | `/api/trips/{id}/debts` | Skolos ir pervedimai |

Visoms užklausoms, išskyrus prisijungimą, reikia antraštės `Authorization: Bearer <žetonas>`.

Išlaida dalijama po lygiai (nenurodžius `participantIds`, dalijama visiems nariams):
```json
{ "payerId": 1, "amount": 100.00, "description": "Vakarienė", "participantIds": [1, 2, 3] }
```

Išlaida dalijama nurodytomis dalimis (jų suma turi sutapti su `amount`):
```json
{ "payerId": 1, "amount": 300.00, "description": "Nuoma", "shares": { "1": 100.00, "2": 100.00, "3": 100.00 } }
```

### Pavyzdžiai: Windows PowerShell

Prisijungimas. Žetonas išsaugomas kintamajame, todėl kitas komandas vykdykite tame pačiame lange:
```powershell
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$api = "http://localhost:3000/api"
$token = ('{"username":"klubas.narys","password":"kelione2026"}' | curl.exe -s -H "Content-Type: application/json" -d "@-" "$api/auth/login" | ConvertFrom-Json).token
```

Savo kelionės skolos, `200`:
```powershell
curl.exe -i -H "Authorization: Bearer $token" "$api/trips/1/debts"
```

Kito kliento kelionė, `404`:
```powershell
curl.exe -i -H "Authorization: Bearer $token" "$api/trips/2/debts"
```

Be prisijungimo, `401`:
```powershell
curl.exe -i "$api/trips/1/debts"
```

`USER` keičia nustatymą, `403`:
```powershell
'{"remainderPolicy":"PAYER"}' | curl.exe -i -X PUT -H "Authorization: Bearer $token" -H "Content-Type: application/json" -d "@-" "$api/settings"
```

Dalių suma nesutampa su išlaida, `400`:
```powershell
'{"payerId":1,"amount":300,"description":"Nuoma","shares":{"1":100,"2":100,"3":150}}' | curl.exe -i -H "Authorization: Bearer $token" -H "Content-Type: application/json" -d "@-" "$api/trips/1/expenses"
```

### Pavyzdžiai: Linux / macOS / Git Bash

```bash
api="http://localhost:3000/api"
token=$(curl -s -H "Content-Type: application/json" -d '{"username":"klubas.narys","password":"kelione2026"}' "$api/auth/login" | sed -E 's/.*"token":"([^"]+)".*/\1/')

curl -i -H "Authorization: Bearer $token" "$api/trips/1/debts"

curl -i -H "Authorization: Bearer $token" "$api/trips/2/debts"

curl -i "$api/trips/1/debts"

curl -i -X PUT -H "Authorization: Bearer $token" -H "Content-Type: application/json" -d '{"remainderPolicy":"PAYER"}' "$api/settings"

curl -i -H "Authorization: Bearer $token" -H "Content-Type: application/json" -d '{"payerId":1,"amount":300,"description":"Nuoma","shares":{"1":100,"2":100,"3":150}}' "$api/trips/1/expenses"
```

Laukiami atsakymai iš eilės: `200`, `404`, `401`, `403`, `400`.

## Paleidimas kuriant

Kuriant patogiau serverį ir sąsają paleisti atskirai. Reikia JDK 25, Node.js 24, Docker ir `.env` failo su `JWT_SECRET`.

```powershell
.\mvnw.cmd spring-boot:run
```

Duomenų bazė paleidžiama automatiškai pagal `compose.dev.yaml`, API veikia adresu `http://localhost:8080`. Kitame lange:

```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```

Sąsaja pasiekiama adresu `http://localhost:5173`. Linux, macOS ir Git Bash vietoj `.\mvnw.cmd` naudokite `./mvnw`, vietoj `npm.cmd` – `npm`.

Šios duomenų bazės išvalymas:
```bash
docker compose -f compose.dev.yaml down -v
```
