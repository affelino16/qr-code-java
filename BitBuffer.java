package QrCode;

import java.util.ArrayList;

public class BitBuffer {
    private ArrayList<Integer> bits = new ArrayList<>();

    public void appendBits(int value, int numBits) {
        for (int i = numBits - 1; i >= 0; i--) {
            bits.add((value >> i) & 1);
        }
    }

    public int size() {
        return this.bits.size();
    }

    public int getBit(int index) {
        return bits.get(index);
    }

    public int[] toBytes() {
        int[] bytes = new int[size() / 8];
        for (int i = 0; i < bytes.length; i++) {
            int value = 0;
            for (int j = i * 8; j < i * 8 + 8; j++) {
                value = value * 2 + getBit(j);
            }
            bytes[i] = value;
        }
        return bytes;
    }

    public String toString() {
        int[] bytes = toBytes();
        String s = "";
        for (int i : bytes) {
            s = s + i + " ";
        }
        return s;
    }
}
