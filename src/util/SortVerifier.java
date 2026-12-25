package util;

import algoritma.MergeSort;
import algoritma.SortStrategy;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import model.Transaksi;

public class SortVerifier {
    public static boolean isiSama(Transaksi[] awal, Transaksi[] akhir) {
        if (awal.length != akhir.length) return false;
        Map<Transaksi, Integer> jumlah = new IdentityHashMap<>();
        for (Transaksi t : awal) jumlah.put(t, jumlah.getOrDefault(t, 0) + 1);
        for (Transaksi t : akhir) {
            int sisa = jumlah.getOrDefault(t, 0);
            if (sisa == 0) return false;
            jumlah.put(t, sisa - 1);
        }
        return true;
    }

    private static boolean stabil(Transaksi[] awal, Transaksi[] akhir) {
        int i = 0;
        while (i < akhir.length) {
            int q = akhir[i].getQuantity();
            int mulai = i;
            for (Transaksi t : awal) {
                if (t.getQuantity() == q && (i >= akhir.length || t != akhir[i++])) return false;
            }
            if (i == mulai) return false;
        }
        return true;
    }

    public static boolean jalankan(List<Transaksi> asli, SortStrategy[] algoritma) {
        Transaksi[] acak = DataGenerator.ambilData(asli, 1000, DataGenerator.SEED);
        Transaksi[] naik = DataGenerator.skenarioTerurut(acak);
        Transaksi a = asli.get(0), b = asli.get(1 % asli.size());
        Transaksi c = asli.get(2 % asli.size()), d = asli.get(3 % asli.size());
        String[] nama = {"Kosong", "Satu elemen", "Dua elemen", "Quantity sama",
                "Campuran dan duplikat", "Terurut", "Acak", "Terbalik"};
        Transaksi[][] kasus = {{}, {a}, {b, a}, {a, a, a, a}, {a, b, c, d, b},
                naik, acak, ArrayUtil.balik(naik)};
        boolean semuaLulus = true;
        for (boolean menurun : new boolean[] {false, true}) {
            semuaLulus &= periksa(algoritma, nama, kasus, menurun);
        }
        return semuaLulus;
    }

    private static boolean periksa(SortStrategy[] algoritma, String[] nama, Transaksi[][] kasus, boolean menurun) {
        System.out.println(menurun ? "URUTAN MENURUN" : "URUTAN MENAIK");
        boolean semuaLulus = true;
        Transaksi[][] acuan = new Transaksi[kasus.length][];
        for (SortStrategy alg : algoritma) {
            System.out.println("\n" + alg.getName());
            for (int i = 0; i < kasus.length; i++) {
                Transaksi[] awal = kasus[i];
                Transaksi[] data = awal.clone();
                alg.sort(data, menurun);
                long hitung = alg.getComparisons();
                boolean ok = ArrayUtil.isSorted(data, menurun) && isiSama(awal, data);
                if (acuan[i] == null) acuan[i] = data;
                else ok &= ArrayUtil.samaQuantity(acuan[i], data);
                if (alg instanceof MergeSort && ok) ok = stabil(awal, data);
                if (awal.length <= 1) ok &= hitung == 0;
                if (awal.length == 2) ok &= hitung == 1;
                alg.sort(awal.clone(), menurun);
                ok &= hitung == alg.getComparisons();
                System.out.printf("  [%-5s] %-23s %8d perbandingan%n",
                        ok ? "LULUS" : "GAGAL", nama[i], hitung);
                semuaLulus &= ok;
            }
        }
        return semuaLulus;
    }
}