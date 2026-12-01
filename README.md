# QR-kodgenerator i Java, från grunden

En QR-kodgenerator skriven helt utan bibliotek. Varje steg, från text till ett 21×21-rutnät, är implementerat för hand: bitkodning, aritmetik i ändliga kroppar, Reed–Solomon-felkorrigering och placering av alla mönster i matrisen.

Målet är att förstå hur en QR-kod faktiskt fungerar, inte bara att generera en.

> **Status:** pågående. Kodning, felkorrigering och funktionsmönster är klara och testade (68/68 tester). Datan placeras och maskas, men formatinformationen skrivs inte ut än och det finns inget `main`-program som ritar en färdig kod.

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
| 8. Formatbitar | `QrMatrix.computeFormatBits` | BCH-kod för nivå och mask, XOR med `0x5412`. *Räknas ut men skrivs inte in i matrisen än.* |

## Köra testerna

Kräver en JDK (Java 8 eller senare). Stå i repots rotmapp:

```sh
javac -d out *.java
java -cp out QrCode.Test
```

Utskriften visar varje test och slutar med `68 ok, 0 fel`. `print()` ritar matrisen i terminalen.

## Kvar att göra

- [ ] Skriva in formatbitarna på båda ställena i matrisen
- [ ] Tester för `placeData`, `applyMask` och `computeFormatBits`
- [ ] Ett `Main` som tar en text och skriver ut en färdig, skannbar QR-kod
- [ ] Välja den bästa av de 8 maskerna med straffpoängsreglerna
- [ ] Exportera till PNG
