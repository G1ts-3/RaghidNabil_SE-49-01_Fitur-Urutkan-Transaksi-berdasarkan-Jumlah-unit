package util;

import algoritma.SortStrategy;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.Transaksi;

public class UjiEkstrem {
    private static final String SHELL = "paritas";
    private static final String MERGE = "gabung_maksimum";

    public static void jalankan(List<Transaksi> asli, SortStrategy[] strategi) throws IOException {
        Transaksi[] contoh = new Transaksi[15];
        for (Transaksi t : asli) {
            int q = t.getQuantity();
            if (q > 0 && q < contoh.length && contoh[q] == null) contoh[q] = t;
        }
        for (int i = 1; i <= 14; i++) {
            if (contoh[i] == null) throw new IllegalStateException("Uji ekstrem memerlukan Quantity " + i);
        }
        List<HasilBenchmark> hasil = new ArrayList<>();
        BenchmarkService uji = new BenchmarkService();
        uji.pemanasan(asli, strategi);
        for (int n : new int[] {128, 256, 512}) {
            Transaksi[] paritas = new Transaksi[n];
            for (int i = 0; i < n; i++) paritas[i] = contoh[i % 2 == 0 ? 14 : 1];
            uji.ukur(paritas, SHELL, true, strategi, hasil);
            long m = n / 2;
            long geser = m * (m + 1) / 2;
            if (Laporan.cari(hasil, Laporan.SHELL, SHELL, n).getPerbandingan() < geser)
                throw new IllegalStateException("Batas bawah Shell tidak terpenuhi.");
        }
        for (int n : new int[] {100, 200, 400, 600, 800, 1000}) {
            Transaksi[] susunan = new Transaksi[n];
            isi(susunan, 0, n, contoh, 14, 13);
            uji.ukur(susunan, MERGE, true, strategi, hasil);
            if (Laporan.cari(hasil, Laporan.MERGE, MERGE, n).getPerbandingan() != maksimum(n))
                throw new IllegalStateException("Jumlah perbandingan Merge belum mencapai maksimum.");
        }
        for (HasilBenchmark r : hasil) {
            System.out.printf(Locale.US, "%-17s %4d %-12s %10.6f ms %8d perbandingan%n",
                    r.getSkenario(), r.getN(), r.getAlgoritma(), r.getRataMs(), r.getPerbandingan());
        }
        CsvExporter.tulis("hasil/ekstrem.csv", hasil);
        System.out.println("Batas perbandingan terverifikasi. Lihat hasil/ekstrem.csv.");
    }

    private static void isi(Transaksi[] a, int awal, int n, Transaksi[] contoh, int maks, int kedua) {
        if (n == 1) {
            a[awal] = contoh[maks];
            return;
        }
        int kiri = (n + 1) / 2;
        isi(a, awal, kiri, contoh, kedua, kedua - 1);
        isi(a, awal + kiri, n - kiri, contoh, maks, kedua - 1);
    }

    private static long maksimum(int n) {
        if (n <= 1) return 0;
        return maksimum((n + 1) / 2) + maksimum(n / 2) + n - 1;
    }
}