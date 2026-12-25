package util;

import algoritma.MergeSort;
import java.util.List;
import java.util.Random;
import model.Transaksi;

public class DataGenerator {
    public static final long SEED = 42L;

    public static Transaksi[] ambilData(List<Transaksi> asli, int n, long seed) {
        if (n < 0 || (n > 0 && asli.isEmpty())) {
            throw new IllegalArgumentException("Ukuran sampel atau data sumber tidak valid.");
        }

        Transaksi[] hasil = new Transaksi[n];

        if (n <= asli.size()) {
            Transaksi[] salinan = asli.toArray(new Transaksi[0]);
            ArrayUtil.kocok(salinan, seed);
            for (int i = 0; i < n; i++) {
                hasil[i] = salinan[i];
            }
        } else {
            Random rnd = new Random(seed);
            for (int i = 0; i < n; i++) {
                hasil[i] = asli.get(rnd.nextInt(asli.size()));
            }
        }

        return hasil;
    }

    public static Transaksi[] skenarioAcak(Transaksi[] dasar) {
        return ArrayUtil.salin(dasar);
    }

    public static Transaksi[] skenarioTerurut(Transaksi[] dasar) {
        Transaksi[] hasil = ArrayUtil.salin(dasar);
        new MergeSort().sort(hasil);
        return hasil;
    }

    public static Transaksi[] skenarioTerbalik(Transaksi[] terurut) {
        return ArrayUtil.balik(terurut);
    }

    public static Transaksi[] buatSkenario(Transaksi[] acak, String nama) {
        if ("terurut".equals(nama)) {
            return skenarioTerurut(acak);
        }
        if ("terbalik".equals(nama)) {
            return skenarioTerbalik(skenarioTerurut(acak));
        }
        return skenarioAcak(acak);
    }
}