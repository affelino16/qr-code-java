package QrCode;   // ta bort den här raden om dina andra filer inte har någon package-rad

import java.util.Arrays;

/**
 * Testar BitBuffer, DataEncoder, GF256, ReedSolomon och QrMatrix (steg 5).
 *
 * Med package QrCode (stå i mappen OVANFÖR QrCode):
 *     javac QrCode/*.java && java QrCode.Test
 * Utan package (stå i samma mapp som filerna):
 *     javac *.java && java -cp . Test
 */
public class Test {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        GF256.init();   // tabellerna måste finnas innan något annat testas

        section("BitBuffer");
        testBitBuffer();

        section("DataEncoder");
        testDataEncoder();

        section("GF256");
        testGF256();

        section("ReedSolomon");
        testReedSolomon();

        section("QrMatrix");
        testQrMatrix();

        System.out.println();
        System.out.println(passed + " ok, " + failed + " fel");
    }

    // ------------------------------------------------------------
    // BitBuffer
    // ------------------------------------------------------------

    private static void testBitBuffer() {
        BitBuffer buf = new BitBuffer();
        check("tom buffert har size 0", buf.size(), 0);

        buf.appendBits(4, 4);
        check("size efter appendBits(4, 4)", buf.size(), 4);
        checkBits("appendBits(4, 4)", buf, 0, "0100");

        buf.appendBits(72, 8);
        check("size efter appendBits(72, 8)", buf.size(), 12);
        checkBits("'H' på plats 4-11", buf, 4, "01001000");

        BitBuffer buf2 = new BitBuffer();
        buf2.appendBits(0b11110101, 4);
        checkBits("bara de 4 lägsta bitarna av 0b11110101", buf2, 0, "0101");

        BitBuffer buf3 = new BitBuffer();
        buf3.appendBits(2, 8);
        checkBits("appendBits(2, 8) behåller nollorna först", buf3, 0, "00000010");

        BitBuffer buf4 = new BitBuffer();
        buf4.appendBits(255, 8);
        checkArray("toBytes på 11111111", buf4.toBytes(), new int[] {255});

        BitBuffer buf5 = new BitBuffer();
        buf5.appendBits(4, 4);
        buf5.appendBits(2, 8);
        buf5.appendBits(72, 8);
        buf5.appendBits(0, 4);
        checkArray("toBytes på 0100 + 2 + 'H' + 0000", buf5.toBytes(), new int[] {64, 36, 128});

        checkArray("toBytes på tom buffert", new BitBuffer().toBytes(), new int[] {});
    }

    // ------------------------------------------------------------
    // DataEncoder
    // ------------------------------------------------------------

    private static void testDataEncoder() {
        checkArray("textToBytes(\"Hi\")", DataEncoder.textToBytes("Hi"), new int[] {72, 105});
        checkArray("textToBytes(\"ä\") (inga negativa tal)", DataEncoder.textToBytes("ä"), new int[] {195, 164});

        checkArray("encodeData(\"Hi\")", DataEncoder.encodeData("Hi"), HI_DATA);

        checkArray("encodeData(\"\")", DataEncoder.encodeData(""), new int[] {
            64, 0, 236, 17, 236, 17, 236, 17, 236, 17,
            236, 17, 236, 17, 236, 17, 236, 17, 236
        });

        checkArray("encodeData(\"ä\")", DataEncoder.encodeData("ä"), new int[] {
            64, 44, 58, 64, 236, 17, 236, 17, 236, 17,
            236, 17, 236, 17, 236, 17, 236, 17, 236
        });

        checkArray("encodeData med 17 tecken (ingen utfyllnad)",
            DataEncoder.encodeData("abcdefghijklmnopq"), new int[] {
            65, 22, 22, 38, 54, 70, 86, 102, 118, 134,
            150, 166, 182, 198, 214, 230, 247, 7, 16
        });

        try {
            DataEncoder.encodeData("abcdefghijklmnopqr");
            fail("18 tecken ska ge IllegalArgumentException", "inget undantag kastades");
        } catch (IllegalArgumentException e) {
            pass("18 tecken ger IllegalArgumentException");
        } catch (Exception e) {
            fail("18 tecken ska ge IllegalArgumentException", "fick " + e.getClass().getSimpleName());
        }
    }

    // ------------------------------------------------------------
    // GF256
    // ------------------------------------------------------------

    private static void testGF256() {
        // enstaka värden i tabellerna
        check("EXP[0]", GF256.EXP[0], 1);
        check("EXP[1]", GF256.EXP[1], 2);
        check("EXP[7]", GF256.EXP[7], 128);
        check("EXP[8] (första gången 0x11D används)", GF256.EXP[8], 29);
        check("EXP[9]", GF256.EXP[9], 58);
        check("LOG[1]", GF256.LOG[1], 0);
        check("LOG[2]", GF256.LOG[2], 1);
        check("LOG[29]", GF256.LOG[29], 8);

        // varje tal 1-255 ska finnas exakt en gång i EXP[0..254]
        int[] count = new int[256];
        for (int i = 0; i < 255; i++) {
            int v = GF256.EXP[i];
            if (v >= 0 && v <= 255) {
                count[v]++;
            }
        }
        boolean allOnce = count[0] == 0;
        for (int v = 1; v <= 255; v++) {
            if (count[v] != 1) {
                allOnce = false;
            }
        }
        checkTrue("EXP[0..254] innehåller varje tal 1-255 exakt en gång", allOnce);

        // LOG ska vara EXP baklänges
        boolean inverse = true;
        for (int i = 0; i < 255; i++) {
            if (GF256.LOG[GF256.EXP[i]] != i) {
                inverse = false;
            }
        }
        checkTrue("LOG[EXP[i]] == i för alla i 0-254", inverse);

        // multiply
        check("multiply(2, 128)", GF256.multiply(2, 128), 29);
        check("multiply(3, 7)", GF256.multiply(3, 7), 9);
        check("multiply(5, 1)", GF256.multiply(5, 1), 5);
        check("multiply(1, 5)", GF256.multiply(1, 5), 5);
        check("multiply(0, 7)", GF256.multiply(0, 7), 0);
        check("multiply(7, 0)", GF256.multiply(7, 0), 0);
        check("multiply(255, 255)", GF256.multiply(255, 255), 226);
        check("multiply(100, 200)", GF256.multiply(100, 200), 79);
        check("multiply(200, 100) (ordningen spelar ingen roll)", GF256.multiply(200, 100), 79);
    }

    // ------------------------------------------------------------
    // ReedSolomon
    // ------------------------------------------------------------

    private static void testReedSolomon() {
        // generator
        checkArray("generator(1)  (x + 1)", ReedSolomon.generator(1), new int[] {1, 1});
        checkArray("generator(2)  (x + 1)(x + 2)", ReedSolomon.generator(2), new int[] {1, 3, 2});
        checkArray("generator(7)", ReedSolomon.generator(7), new int[] {1, 127, 122, 154, 164, 11, 68, 117});
        checkArray("generator(10)", ReedSolomon.generator(10),
            new int[] {1, 216, 194, 159, 111, 199, 94, 95, 113, 157, 193});

        // computeEC
        checkArray("computeEC(\"Hi\"-data, 7)", ReedSolomon.computeEC(HI_DATA, 7), HI_EC);

        checkArray("computeEC med Thonkys exempel, 10 EC-kodord",
            ReedSolomon.computeEC(new int[] {32, 91, 11, 120, 209, 114, 220, 77, 67, 64, 236, 17, 236, 17, 236, 17}, 10),
            new int[] {196, 35, 39, 119, 235, 215, 231, 226, 93, 23});

        checkArray("computeEC på bara nollor ger bara nollor",
            ReedSolomon.computeEC(new int[19], 7), new int[7]);

        // computeEC får inte ändra datan den får in
        int[] dataCopy = HI_DATA.clone();
        ReedSolomon.computeEC(dataCopy, 7);
        checkArray("computeEC ändrar inte data-arrayen", dataCopy, HI_DATA);

        // buildMessage
        int[] message = ReedSolomon.buildMessage(HI_DATA, HI_EC);
        check("buildMessage har längd 26", message.length, 26);
        checkArray("buildMessage: plats 0-18 är datan", Arrays.copyOfRange(message, 0, 19), HI_DATA);
        checkArray("buildMessage: plats 19-25 är EC", Arrays.copyOfRange(message, 19, 26), HI_EC);

        // hela kedjan från text till 26 kodord
        int[] data = DataEncoder.encodeData("Hi");
        int[] full = ReedSolomon.buildMessage(data, ReedSolomon.computeEC(data, 7));
        checkArray("hela kedjan: \"Hi\" -> 26 kodord", full, new int[] {
            64, 36, 134, 144, 236, 17, 236, 17, 236, 17,
            236, 17, 236, 17, 236, 17, 236, 17, 236,
            124, 184, 84, 251, 70, 17, 95
        });
    }

    // ------------------------------------------------------------
    // QrMatrix (steg 5: funktionsmönstren)
    // ------------------------------------------------------------

    private static void testQrMatrix() {
        QrMatrix m = new QrMatrix();
        check("getSize()", m.getSize(), 21);

        // en ny matris ska vara helt vit och helt ledig
        boolean allWhite = true;
        boolean noneReserved = true;
        for (int r = 0; r < 21; r++) {
            for (int c = 0; c < 21; c++) {
                if (m.getModule(r, c)) allWhite = false;
                if (m.reserved[r][c]) noneReserved = false;
            }
        }
        checkTrue("ny matris är helt vit", allWhite);
        checkTrue("ny matris har inga reserverade rutor", noneReserved);

        // ett finder-mönster i taget
        m.drawFinder(0, 0);
        checkTrue("drawFinder(0, 0): hörnet (0,0) är svart", m.getModule(0, 0));
        checkTrue("drawFinder(0, 0): (1,1) i vita ringen är vit", !m.getModule(1, 1));
        checkTrue("drawFinder(0, 0): mitten (3,3) är svart", m.getModule(3, 3));
        checkTrue("drawFinder(0, 0): separatorn (7,7) är vit", !m.getModule(7, 7));
        checkTrue("drawFinder(0, 0): separatorn (7,7) är reserverad", m.reserved[7][7]);
        checkTrue("drawFinder(0, 0): (8,8) är inte rörd", !m.reserved[8][8]);

        // resten av funktionsmönstren
        m.drawFinder(0, 14);
        m.drawFinder(14, 0);
        m.drawTiming();
        m.drawDarkModule();
        m.reserveFormat();

        checkTrue("drawTiming: (6,8) är svart", m.getModule(6, 8));
        checkTrue("drawTiming: (6,9) är vit", !m.getModule(6, 9));
        checkTrue("drawTiming: (10,6) är svart", m.getModule(10, 6));
        checkTrue("drawDarkModule: (13,8) är svart", m.getModule(13, 8));
        checkTrue("reserveFormat: (8,0) är reserverad", m.reserved[8][0]);
        checkTrue("reserveFormat: (20,8) är reserverad", m.reserved[20][8]);
        checkTrue("reserveFormat: (6,8) är fortfarande svart timing", m.getModule(6, 8));

        // hela matrisen jämförs rad för rad med facit
        checkGrid("färgerna (# = svart)", m, EXPECTED_DARK, true);
        checkGrid("reserverade rutor (R = reserverad)", m, EXPECTED_RESERVED, false);

        int free = 0;
        for (int r = 0; r < 21; r++) {
            for (int c = 0; c < 21; c++) {
                if (!m.reserved[r][c]) free++;
            }
        }
        check("antal lediga rutor för data", free, 208);

        // print ska inte krascha (och du kan titta på resultatet)
        System.out.println();
        System.out.println("print():");
        try {
            m.print();
            pass("print() kör utan fel");
        } catch (Exception e) {
            fail("print() kör utan fel", "kastade " + e);
        }
    }

    /** Jämför matrisen med 21 strängar. dark = true jämför färger, annars reserved. */
    private static void checkGrid(String name, QrMatrix m, String[] expected, boolean dark) {
        char on = dark ? '#' : 'R';
        boolean ok = true;
        StringBuilder diff = new StringBuilder();
        for (int r = 0; r < 21; r++) {
            StringBuilder row = new StringBuilder();
            for (int c = 0; c < 21; c++) {
                boolean v = dark ? m.getModule(r, c) : m.reserved[r][c];
                row.append(v ? on : '.');
            }
            if (!row.toString().equals(expected[r])) {
                ok = false;
                diff.append(String.format("%n       rad %2d: fick       %s%n               förväntade %s",
                                          r, row, expected[r]));
            }
        }
        if (ok) {
            pass(name);
        } else {
            fail(name, diff.toString());
        }
    }

    private static final String[] EXPECTED_DARK = {
        "#######.......#######",
        "#.....#.......#.....#",
        "#.###.#.......#.###.#",
        "#.###.#.......#.###.#",
        "#.###.#.......#.###.#",
        "#.....#.......#.....#",
        "#######.#.#.#.#######",
        ".....................",
        "......#..............",
        ".....................",
        "......#..............",
        ".....................",
        "......#..............",
        "........#............",
        "#######..............",
        "#.....#..............",
        "#.###.#..............",
        "#.###.#..............",
        "#.###.#..............",
        "#.....#..............",
        "#######..............",
    };

    private static final String[] EXPECTED_RESERVED = {
        "RRRRRRRRR....RRRRRRRR",
        "RRRRRRRRR....RRRRRRRR",
        "RRRRRRRRR....RRRRRRRR",
        "RRRRRRRRR....RRRRRRRR",
        "RRRRRRRRR....RRRRRRRR",
        "RRRRRRRRR....RRRRRRRR",
        "RRRRRRRRRRRRRRRRRRRRR",
        "RRRRRRRRR....RRRRRRRR",
        "RRRRRRRRR....RRRRRRRR",
        "......R..............",
        "......R..............",
        "......R..............",
        "......R..............",
        "RRRRRRRRR............",
        "RRRRRRRRR............",
        "RRRRRRRRR............",
        "RRRRRRRRR............",
        "RRRRRRRRR............",
        "RRRRRRRRR............",
        "RRRRRRRRR............",
        "RRRRRRRRR............",
    };

    // ------------------------------------------------------------
    // Facit och hjälpmetoder
    // ------------------------------------------------------------

    private static final int[] HI_DATA = {
        64, 36, 134, 144, 236, 17, 236, 17, 236, 17,
        236, 17, 236, 17, 236, 17, 236, 17, 236
    };

    private static final int[] HI_EC = {124, 184, 84, 251, 70, 17, 95};

    private static void section(String name) {
        System.out.println();
        System.out.println("=== " + name + " ===");
    }

    private static void check(String name, int actual, int expected) {
        if (actual == expected) {
            pass(name);
        } else {
            fail(name, "fick " + actual + ", förväntade " + expected);
        }
    }

    private static void checkTrue(String name, boolean ok) {
        if (ok) {
            pass(name);
        } else {
            fail(name, "villkoret var falskt");
        }
    }

    /** Läser bitar med getBit från start och jämför med en sträng av '0' och '1'. */
    private static void checkBits(String name, BitBuffer buf, int start, String expected) {
        StringBuilder actual = new StringBuilder();
        for (int i = 0; i < expected.length(); i++) {
            int index = start + i;
            actual.append(index < buf.size() ? String.valueOf(buf.getBit(index)) : "?");
        }
        if (actual.toString().equals(expected)) {
            pass(name);
        } else {
            fail(name, "fick " + actual + ", förväntade " + expected);
        }
    }

    private static void checkArray(String name, int[] actual, int[] expected) {
        if (Arrays.equals(actual, expected)) {
            pass(name);
        } else {
            fail(name, "\n       fick       " + Arrays.toString(actual)
                     + "\n       förväntade " + Arrays.toString(expected));
        }
    }

    private static void pass(String name) {
        passed++;
        System.out.println("OK   " + name);
    }

    private static void fail(String name, String reason) {
        failed++;
        System.out.println("FEL  " + name + ": " + reason);
    }
}