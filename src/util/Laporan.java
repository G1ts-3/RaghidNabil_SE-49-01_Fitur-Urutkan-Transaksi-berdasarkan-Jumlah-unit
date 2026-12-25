package util;

import java.util.List;
import java.util.Locale;

public class Laporan {
    static final String SHELL = "Shell Sort";
    static final String MERGE = "Merge Sort";

    static String teoriRata(String algoritma) {
        return SHELL.equals(algoritma) ? "bergantung pada gap dan distribusi input" : "O(n log n)";
    }

    static String teoriBuruk(String algoritma) {
        return SHELL.equals(algoritma) ? "O(n^2)" : "O(n log n)";
    }

    public static double acuan(int n) {
        return n * (Math.log(n) / Math.log(2));
    }

    public static HasilBenchmark cari(List<HasilBenchmark> hasil, String nama, String skenario, int n) {
        for (HasilBenchmark h : hasil) {
            if (h.getN() == n && h.getAlgoritma().equals(nama) && h.getSkenario().equals(skenario)) {
                return h;
            }
        }
        throw new IllegalStateException("Hasil tidak lengkap untuk " + nama + " / " + skenario + " / " + n);
    }

    public static String tercepat(List<HasilBenchmark> hasil, String skenario, int n) {
        double shell = cari(hasil, SHELL, skenario, n).getRataMs();
        double merge = cari(hasil, MERGE, skenario, n).getRataMs();
        if (shell == merge) return "Seri";
        return shell < merge ? SHELL : MERGE;
    }

    public static void tampilkan(List<HasilBenchmark> hasil) {
        for (String skenario : BenchmarkService.SKENARIO) {
            System.out.println("\nINPUT " + skenario.toUpperCase(Locale.ROOT));
            System.out.printf("%8s | %11s %12s | %11s %12s | %s%n",
                    "n", "Shell (ms)", "Banding", "Merge (ms)", "Banding", "Lebih cepat");
            System.out.println("-".repeat(78));
            for (int n : BenchmarkService.UKURAN) {
                HasilBenchmark s = cari(hasil, SHELL, skenario, n);
                HasilBenchmark m = cari(hasil, MERGE, skenario, n);
                System.out.printf(Locale.US, "%8s | %11.6f %12d | %11.6f %12d | %s%n",
                        n + (s.isSamplingUlang() ? "*" : ""), s.getRataMs(), s.getPerbandingan(),
                        m.getRataMs(), m.getPerbandingan(), tercepat(hasil, skenario, n));
            }
        }
        System.out.println("\n* Sampling dengan pengembalian. Baris sumber bisa terpilih berulang.");
        System.out.println("Banding = jumlah perbandingan Quantity per satu kali pengurutan.");
        System.out.println("Waktu = rata-rata per pengurutan. Semua hasil lolos validasi urutan.");
        cetakTeori();
        cetakPertumbuhan(hasil);
        cetakGrafik(hasil);
    }

    private static void cetakTeori() {
        System.out.println("\nKOMPLEKSITAS TEORI");
        System.out.println("Shell Sort (gap dibagi dua)");
        System.out.println("  Best O(n log n) | Average " + teoriRata(SHELL));
        System.out.println("  Worst " + teoriBuruk(SHELL) + " | Ruang tambahan O(1) | Tidak stabil");
        System.out.println("Merge Sort");
        System.out.println("  Best, average, worst " + teoriRata(MERGE) + " | Ruang tambahan O(n) | Stabil");
        System.out.println("Terurut, acak, dan terbalik menyimulasikan best, average, dan worst case.");
        System.out.println("Urutan terbalik tidak menjamin jumlah perbandingan terbesar.");
    }

    private static void cetakPertumbuhan(List<HasilBenchmark> hasil) {
        System.out.println("\nTEORI VS AKTUAL | INPUT ACAK");
        System.out.printf("%7s | %14s %13s | %15s %13s%n",
                "n", "n log2 n", "Shell aktual", "Merge aktual", "Shell/acuan");
        System.out.println("-".repeat(72));
        for (int n : BenchmarkService.UKURAN) {
            System.out.printf(Locale.US, "%7d | %14.2f %13d | %15d %13.3f%n",
                    n, acuan(n), cari(hasil, SHELL, "acak", n).getPerbandingan(),
                    cari(hasil, MERGE, "acak", n).getPerbandingan(),
                    cari(hasil, SHELL, "acak", n).getPerbandingan() / acuan(n));
        }
        System.out.println("Aktual = perbandingan Quantity. n log2 n adalah acuan pertumbuhan Merge Sort.");
    }

    private static void cetakGrafik(List<HasilBenchmark> hasil) {
        System.out.println("\nGRAFIK WAKTU RATA-RATA (ms)");
        System.out.println("Skala sama untuk satu pasangan grafik. Titik berarti kurang dari 0,5 blok.");
        for (String skenario : BenchmarkService.SKENARIO) {
            grafikRentang(hasil, skenario, 100, 1000);
            grafikRentang(hasil, skenario, 5000, 100000);
        }
    }

    private static void grafikRentang(List<HasilBenchmark> hasil, String skenario, int min, int maks) {
        double maksimum = 0;
        for (HasilBenchmark h : hasil) {
            if (skenario.equals(h.getSkenario()) && h.getN() >= min && h.getN() <= maks) {
                maksimum = Math.max(maksimum, h.getRataMs());
            }
        }
        System.out.printf(Locale.US, "\n%s | %d-%d baris | 24 blok = %.6f ms%n",
                skenario.toUpperCase(Locale.ROOT), min, maks, maksimum);
        System.out.printf("%7s | %-24s %10s | %-24s %10s%n", "Baris", SHELL, "ms", MERGE, "ms");
        for (int n : BenchmarkService.UKURAN) {
            if (n < min || n > maks) continue;
            double shell = cari(hasil, SHELL, skenario, n).getRataMs();
            double merge = cari(hasil, MERGE, skenario, n).getRataMs();
            System.out.printf(Locale.US, "%7d | %-24s %10.6f | %-24s %10.6f%n",
                    n, batang(shell, maksimum), shell, batang(merge, maksimum), merge);
        }
    }

    private static String batang(double waktu, double maksimum) {
        int blok = maksimum == 0 ? 0 : (int) Math.round(waktu * 24 / maksimum);
        return blok == 0 && waktu > 0 ? "." : "#".repeat(blok);
    }
}