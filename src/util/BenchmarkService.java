package util;

import algoritma.SortStrategy;
import java.util.ArrayList;
import java.util.List;
import model.Transaksi;

public class BenchmarkService {
    public static final int[] UKURAN = {100, 200, 400, 600, 800, 1000, 5000, 10000, 50000, 100000};
    public static final String[] SKENARIO = {"terurut", "acak", "terbalik"};
    public static final int WARMUP = 5;
    public static final int ULANG = 200;

    public List<HasilBenchmark> jalankan(List<Transaksi> asli, SortStrategy[] algoritma) {
        List<HasilBenchmark> hasil = new ArrayList<>();
        pemanasan(asli, algoritma);
        for (int n : UKURAN) {
            System.out.printf("  Menguji n = %-6d%s%n", n,
                    n > asli.size() ? " (sampling dengan pengembalian)" : "");
            Transaksi[] acak = DataGenerator.ambilData(asli, n, DataGenerator.SEED);
            Transaksi[] terurut = DataGenerator.skenarioTerurut(acak);
            Transaksi[] terbalik = DataGenerator.skenarioTerbalik(terurut);
            Transaksi[][] data = {terurut, acak, terbalik};
            for (int i = 0; i < SKENARIO.length; i++) {
                ukur(data[i], SKENARIO[i], n > asli.size(), algoritma, hasil);
            }
        }
        return hasil;
    }

    void pemanasan(List<Transaksi> asli, SortStrategy[] algoritma) {
        Transaksi[] awal = DataGenerator.ambilData(asli, 5000, DataGenerator.SEED);
        for (int i = 0; i < 100; i++) {
            for (SortStrategy alg : algoritma) alg.sort(awal.clone());
        }
    }

    void ukur(Transaksi[] awal, String skenario, boolean samplingUlang,
                      SortStrategy[] algoritma, List<HasilBenchmark> hasil) {
        long[] totalNano = new long[algoritma.length];
        long[] jumlah = new long[algoritma.length];

        for (int putaran = 0; putaran < WARMUP + ULANG; putaran++) {
            for (int j = 0; j < algoritma.length; j++) {
                int i = (putaran + j) % algoritma.length;
                SortStrategy alg = algoritma[i];
                Transaksi[] data = awal.clone();

                long mulai = System.nanoTime();
                alg.sort(data);
                long durasi = System.nanoTime() - mulai;

                if (!ArrayUtil.isSorted(data)) {
                    throw new IllegalStateException(alg.getName() + " gagal mengurutkan data.");
                }
                if (putaran < WARMUP) continue;

                if (putaran == WARMUP) {
                    if (!SortVerifier.isiSama(awal, data)) {
                        throw new IllegalStateException(alg.getName() + " mengubah isi sampel.");
                    }
                    jumlah[i] = alg.getComparisons();
                } else if (jumlah[i] != alg.getComparisons()) {
                    throw new IllegalStateException("Hitungan berubah pada input identik: " + alg.getName());
                }
                totalNano[i] += durasi;
            }
        }
        for (int i = 0; i < algoritma.length; i++) {
            double ms = totalNano[i] / (double) ULANG / 1_000_000.0;
            hasil.add(new HasilBenchmark(algoritma[i].getName(), skenario, awal.length,
                    ms, jumlah[i], samplingUlang));
        }
    }
}