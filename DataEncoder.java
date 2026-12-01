package QrCode;

import java.nio.charset.StandardCharsets;

public class DataEncoder {

    static int[] textToBytes(String text) {
        byte[] buffer = text.getBytes(StandardCharsets.UTF_8);
        int[] bytes = new int[buffer.length];
        for (int i = 0; i < bytes.length; i++) {
            byte b = buffer[i];
            bytes[i] = b & 0xff;
        }
        return bytes;
    }

    static int[] encodeData(String text) {
        int[] inBytes = textToBytes(text);
        if (inBytes.length > 17) {
            throw new IllegalArgumentException("Max 17");
        } else {
            BitBuffer bb = new BitBuffer();
            bb.appendBits(4, 4);
            bb.appendBits(inBytes.length, 8);
            for (int i : inBytes) {
                bb.appendBits(i, 8);
            }

            int zeroes = 0;
            while (bb.size() < 152 && zeroes != 4) {
                bb.appendBits(0, 1);
                zeroes++;
            }

            while (bb.size() % 8 != 0) {
                bb.appendBits(0, 1);
            }

            int[] data = new int[19];
            int[] bytes = bb.toBytes();

            for (int i = 0; i < bytes.length; i++) {
                data[i] = bytes[i];
            }

            boolean tts = true;
            for (int i = bytes.length; i < data.length; i++) {
                if (tts) {
                    data[i] = 236;
                    tts = false;
                } else {
                    data[i] = 17;
                    tts = true;
                }
            }

            return data;
        }
    }
}
