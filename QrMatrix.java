package QrCode;

public class QrMatrix {
    static final int SIZE = 21;
    boolean[][] dark;
    boolean[][] reserved;

    public QrMatrix() {
        dark = new boolean[SIZE][SIZE];
        reserved = new boolean[SIZE][SIZE];
    }

    private void setFunction(int row, int col, boolean isDark) {
        dark[row][col] = isDark;
        reserved[row][col] = true;
    }

    void drawFinder(int row0, int col0) {
        for (int dr = -1; dr <= 7; dr++) {
            for (int dc = -1; dc <= 7; dc++) {
                int r = row0 + dr;
                int c = col0 + dc;

                if (r < 0 || r > 20 || c < 0 || c > 20) {
                    continue;
                } else {
                    int dist = Math.max(Math.abs(dr - 3), Math.abs(dc - 3));
                    boolean black;
                    if (dist != 2 && dist != 4) {
                        black = true;
                    } else {
                        black = false;
                    }

                    setFunction(r, c, black);
                }
            }
        }
    }

    void drawTiming() {
        for (int i = 8; i <= 12; i++) {
            setFunction(6, i, i % 2 == 0);
            setFunction(i, 6, i % 2 == 0);
        }
    }

    void drawDarkModule() {
        setFunction(13, 8, true);
    }

    void reserveFormat() {
        int r0 = 8;

        for (int c = 0; c <= 20; c++) {
            if (c != 6 && (c <= 8 || c >= 13)) {
                reserved[r0][c] = true;
            } else {
                continue;
            }
        }

        int c0 = 8;

        for (int r = 0; r <= 20; r++) {
            if (r != 6 && (r <= 8 || r >= 14)) {
                reserved[r][c0] = true;
            } else {
                continue;
            }
        }
    }

    public void print() {
        for (int r = -4; r <= SIZE + 3; r++) {
            for (int c = -4; c <= SIZE + 3; c++) {
                boolean black = false;
                if (r < 0 || c < 0 || r > 20 || c > 20) {
                    black = false;
                } else {
                    black = dark[r][c];
                }

                if (black) {
                    System.out.print("  ");
                } else {
                    System.out.print("██");
                }
            }
            System.out.println();
        }
    }

    public int getSize() {
        return SIZE;
    }

    public boolean getModule(int row, int col) {
        return dark[row][col];
    }



    int placeData(int[] message) {
        int k = 0;
        int[] pairs = {20, 18, 16, 14, 12, 10, 8, 5, 3, 1};
        boolean up = true;

        for (int c : pairs) {
            for (int i = 0; i <= 20; i++) {
                int r;
                if (up) {
                    r = 20 - i;         
                } else {
                    r = i;        
                }
                k = placeBit(r, c, message, k);       
                k = placeBit(r, c - 1, message, k);  
            }
            up = !up;   
        }
        return k;
    }

  
    int placeBit(int r, int c, int[] message, int k) {
        if (reserved[r][c] || k >= 208) {
            return k;
        }
        int bit = (message[k / 8] >> (7 - k % 8)) & 1;
        dark[r][c] = (bit == 1);
        return k + 1;
    }

    void applyMask() {
        for (int r = 0; r < 21; r++) {
            for (int c = 0; c < 21; c++) {
                if (!reserved[r][c] && (r + c) % 2 == 0) {
                    dark[r][c] = !dark[r][c];
                }
            }
        }
    }

    static int computeFormatBits(int ecBits, int mask) {
        int data = (ecBits << 3) | mask;
        int rest = data << 10;

        for (int i = 14; i >= 10; i--) {
            if (((rest >> i) & 1) == 1) {
                rest ^= 0x537 << (i - 10);
            }
        }  return ((data << 10) | rest) ^ 0x5412;
    }

    void drawFormat(int formatBits) {

        for (int i = 0; i <= 14; i++) {

            boolean black = ((formatBits >> i) & 1) == 1;

            int r1; 
            int c1;
            if (i <= 5) {
                r1 = i;      c1 = 8;
            } else if (i == 6) {
                r1 = 7;      c1 = 8;      
            } else if (i == 7) {
                r1 = 8;      c1 = 8;
            } else if (i == 8) {
                r1 = 8;      c1 = 7;
            } else {
                r1 = 8;      c1 = 14 - i;
            }


            int r2;
            int c2;
            if (i <= 7) {
                r2 = 8;      c2 = 20 - i;
            } else {
                r2 = 6 + i;  c2 = 8;
            }

            setFunction(r1, c1, black);
            setFunction(r2, c2, black);
        }
    }

    public static QrMatrix generate(String text) {
        GF256.init();
        int[] data = DataEncoder.encodeData(text);
        int[] ec = ReedSolomon.computeEC(data, 7);
        int[] message = ReedSolomon.buildMessage(data, ec);
        QrMatrix qr = new QrMatrix();
        qr.drawFinder(0, 0);
        qr.drawFinder(0, 14);
        qr.drawFinder(14, 0);
        qr.drawTiming();
        qr.drawDarkModule();
        qr.reserveFormat();
        qr.placeData(message);
        qr.applyMask();
        qr.drawFormat(QrMatrix.computeFormatBits(1, 0));
        return qr;

    }
}