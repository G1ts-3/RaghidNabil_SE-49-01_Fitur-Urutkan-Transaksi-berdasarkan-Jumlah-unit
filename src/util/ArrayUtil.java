package util;

import java.util.Random;
import model.Transaksi;

public class ArrayUtil {
    public static Transaksi[] salin(Transaksi[] a) {
        Transaksi[] hasil = new Transaksi[a.length];
        for (int i = 0; i < a.length; i++) {
            hasil[i] = a[i];
        }
        return hasil;
    }

    public static Transaksi[] balik(Transaksi[] a) {
        Transaksi[] hasil = new Transaksi[a.length];
        for (int i = 0; i < a.length; i++) {
            hasil[i] = a[a.length - 1 - i];
        }
        return hasil;
    }

    public static void kocok(Transaksi[] a, long seed) {
        Random rnd = new Random(seed);

        for (int i = a.length - 1; i > 0; i--) {
            int r = rnd.nextInt(i + 1);
            Transaksi temp = a[i];
            a[i] = a[r];
            a[r] = temp;
        }
    }

    public static boolean isSorted(Transaksi[] a) {
        return isSorted(a, false);
    }

    public static boolean isSorted(Transaksi[] a, boolean menurun) {
        for (int i = 1; i < a.length; i++) {
            int kiri = a[i - 1].getQuantity(), kanan = a[i].getQuantity();
            if (menurun ? kiri < kanan : kiri > kanan) {
                return false;
            }
        }
        return true;
    }

    public static boolean samaQuantity(Transaksi[] a, Transaksi[] b) {
        if (a.length != b.length) {
            return false;
        }

        for (int i = 0; i < a.length; i++) {
            if (a[i].getQuantity() != b[i].getQuantity()) {
                return false;
            }
        }
        return true;
    }

    public static long jumlahQuantity(Transaksi[] a) {
        long total = 0;
        for (Transaksi t : a) {
            total += t.getQuantity();
        }
        return total;
    }
}