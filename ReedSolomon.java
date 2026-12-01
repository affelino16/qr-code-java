package QrCode;

public class ReedSolomon {

    static public int[] generator(int degree) {
        int[] g = {1};
        for (int i = 0; i < degree; i++) {
            int[] ng = new int[g.length + 1];

            for (int j = 0; j < g.length; j++) {
                ng[j] ^= g[j];
                ng[j + 1] ^= GF256.multiply(g[j], GF256.EXP[i]);
            }

            g = ng;
        }
        return g;
    }

    static public int[] computeEC(int[] data, int degree) {
        int[] gen = generator(degree);
        int[] rest = new int[degree];
        for (int d : data) {
            int factor = d ^ rest[0];
            for (int i = 0; i < degree - 1; i++) {
                rest[i] = rest[i + 1];
            }
            rest[degree - 1] = 0;

            for (int j = 0; j < degree; j++) {
                rest[j] ^= GF256.multiply(gen[j + 1], factor);
            }
        }
        return rest;
    }

    static public int[] buildMessage(int[] data, int[] ec) {
        int[] msg = new int[26];

        for (int i = 0; i < data.length; i++) {
            msg[i] = data[i];
        }

        for (int i = data.length; i < msg.length; i++) {
            msg[i] = ec[i - data.length];
        }

        return msg;
    }
}
