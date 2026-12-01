package QrCode;

public class GF256 {
    static int[] EXP = new int[256];
    static int[] LOG = new int[256];

    static public void init() {
        int x = 1;
        for (int i = 0; i < 255; i++) {
            EXP[i] = x;
            LOG[x] = i;
            x = x << 1;
            if (x >= 256) {
                x = x ^ 0x11D;
            }
        }
    }

    static int multiply(int a, int b) {
        if (a == 0 || b == 0) {
            return 0;
        } else {
            return EXP[(LOG[a] + LOG[b]) % 255];
        }
    }
}
