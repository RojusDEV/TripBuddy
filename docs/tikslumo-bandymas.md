# Skaičiavimo tikslumo bandymas

**Sėkmės kriterijus:** visos dalys ir skolos apskaičiuojamos 0,01 € tikslumu, 0 klaidų.

**Sąlygos:** 10 000 sugeneruotų kelionių (`SEED = 2026`), 2–10 narių, 1–20 išlaidų,
sumos 0,01–1000 €, lygios ir nelygios dalys, abi cento taisyklės.

**Kaip pakartoti:**

```
.\mvnw.cmd test "-Dtest=DebtAccuracyTest"
```

| Skaičiavimo būdas | Skaičiavimai | Klaidos |
| :--- | ---: | ---: |
| Sveiki centai ir likusio cento taisyklė (TripBuddy) | 20 000 | 0 |
| `double`, kiekvieno nario dalis suapvalinama | 10 000 | 5 160 |

**Testo patikrinimas:** pašalinus likusio cento paskirstymą iš `DebtCalculator`,
testas nepraeina su klaida „Balansų suma turi būti 0“.

**Išvada:** kriterijus pasiektas.