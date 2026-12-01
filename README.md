# QR-kodgenerator i Java, från grunden

En QR-kodgenerator skriven helt utan bibliotek. Varje steg, från text till ett 21×21-rutnät, är implementerat för hand: bitkodning, aritmetik i ändliga kroppar, Reed–Solomon-felkorrigering och placering av alla mönster i matrisen.

Målet är att förstå hur en QR-kod faktiskt fungerar, inte bara att generera en.

> **Status:** fungerar. `QrMatrix.generate(text)` bygger en färdig, skannbar QR-kod, och `QrFrame` visar den i ett fönster och kan spara den som PNG. Kodning, felkorrigering och funktionsmönster är testade (68/68 tester). Masken är alltid mask 0.

## Hur en QR-kod byggs, och var det sker i koden

Projektet gör **version 1** (21×21 rutor), **byte-läge** (UTF-8) och **felkorrigeringsnivå L**, vilket räcker för upp till 17 tecken.

| Steg | Klass | Vad som händer |
|---|---|---|
| 1. Bitbuffert | `BitBuffer` | Bygger en sekvens av bitar och packar den till bytes. |
| 2. Datakodning | `DataEncoder` | Lägesindikator `0100`, längd (8 bitar), textens bytes, avslutande nollor och utfyllnad med `236`/`17` till 19 databytes. |
| 3. Galoiskropp | `GF256` | Exp- och log-tabeller för GF(2⁸) med polynomet `0x11D`, så att multiplikation blir en tabelluppslagning. |
| 4. Felkorrigering | `ReedSolomon` | Bygger generatorpolynomet och räknar ut 7 felkorrigeringsbytes genom polynomdivision. Resultatet blir ett meddelande på 26 bytes. |
| 5. Matrisen | `QrMatrix` | Ritar de tre finder-mönstren med separatorer, timing-linjerna och den mörka modulen, och reserverar plats för formatinformationen. Kvar blir exakt 208 rutor för data. |
| 6. Dataplacering | `QrMatrix.placeData` | Lägger meddelandets 208 bitar i sicksack, två kolumner i taget, omväxlande uppåt och nedåt från nedre högra hörnet. Reserverade rutor hoppas över. |
| 7. Mask | `QrMatrix.applyMask` | Mask 0: växlar varje ruta där `(rad + kolumn) % 2 == 0`. |
| 8. Formatbitar | `QrMatrix.computeFormatBits`, `drawFormat` | BCH-kod för nivå och mask, XOR med `0x5412`. De 15 bitarna skrivs in på båda ställena i matrisen. |
| 9. Hela kedjan | `QrMatrix.generate` | Kör steg 2–8 i ordning och returnerar en färdig matris. |
| 10. Visning | `QrFrame` | Swing-fönster: skriv en text, se koden (med 4 rutors quiet zone) och spara den som PNG. |

## Bygga och köra

Kräver en JDK (Java 8 eller senare). Stå i repots rotmapp:

```sh
make        # kompilera till classes/
make run    # öppna QR-fönstret (QrFrame)
make test   # kör testerna
make clean  # ta bort kompilerade filer
```

Testerna slutar med `68 ok, 0 fel`. `print()` ritar matrisen i terminalen.

## Om AI

Fönstret i `QrFrame` är gjort med hjälp av AI.

## Kvar att göra

- [x] Skriva in formatbitarna på båda ställena i matrisen
- [ ] Tester för `placeData`, `applyMask`, `computeFormatBits` och `drawFormat`
- [x] Ett program som tar en text och visar en färdig, skannbar QR-kod (`QrFrame`)
- [ ] Välja den bästa av de 8 maskerna med straffpoängsreglerna
- [x] Exportera till PNG
