import algoritma.MergeSort;
import algoritma.ShellSort;
import algoritma.SortStrategy;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import model.Transaksi;
import util.ArrayUtil;
import util.BenchmarkService;
import util.CsvExporter;
import util.DataGenerator;
import util.DataLoader;
import util.HasilBenchmark;
import util.Laporan;
import util.SortVerifier;
import util.UjiEkstrem;

public class Main {
    private static final String PATH_DATA = "data/Sample - Superstore.csv";
    private static final String PATH_HASIL = "hasil/hasil.csv";
    private static final int PER_HALAMAN = 10;
    private static final String GARIS = "-".repeat(74);
    private static final Locale ID = Locale.forLanguageTag("id-ID");

    public static void main(String[] args) {
        String opsi = args.length == 0 ? "--cli" : args[0];
        if (args.length > 1 || !List.of("--cli", "--uji", "--ekstrem", "--benchmark", "--help").contains(opsi)) {
            bantuan();
            System.exit(2);
        }
        if (opsi.equals("--help")) {
            bantuan();
            return;
        }

        try {
            List<Transaksi> asli = DataLoader.load(PATH_DATA);
            if (asli.isEmpty()) throw new IllegalStateException("CSV tidak berisi transaksi.");
            SortStrategy[] algoritma = {new ShellSort(), new MergeSort()};
            switch (opsi) {
                case "--uji" -> uji(asli, algoritma);
                case "--ekstrem" -> UjiEkstrem.jalankan(asli, algoritma);
                case "--benchmark" -> benchmark(asli, algoritma);
                default -> {
                    try (Scanner sc = new Scanner(System.in)) {
                        menu(sc, asli, algoritma);
                    }
                }
            }
        } catch (IOException | IllegalStateException e) {
            System.err.println("Program berhenti. " + e.getMessage());
            System.err.println("Periksa file CSV dan izin folder hasil. Jalankan dari folder proyek.");
            System.exit(1);
        }
    }

    private static void bantuan() {
        System.out.println("java -cp out Main [--cli | --uji | --benchmark | --ekstrem | --help]");
        System.out.println("Tanpa opsi, program membuka menu interaktif.");
    }

    private static void menu(Scanner sc, List<Transaksi> asli, SortStrategy[] algoritma) {
        while (true) {
            System.out.println("\n" + GARIS);
            System.out.printf(ID, "  SUPERSTORE    /    TRANSAKSI PENJUALAN                  %,d baris%n", asli.size());
            System.out.println(GARIS);
            System.out.println("  1   Lihat urutan asli CSV");
            System.out.println("  2   Urutkan dengan Shell Sort       (iteratif)");
            System.out.println("  3   Urutkan dengan Merge Sort       (rekursif)");
            System.out.println("  4   Bandingkan waktu dan ekspor CSV");
            System.out.println("  5   Uji kebenaran kedua algoritma");
            System.out.println("  6   Uji kasus ekstrem");
            System.out.println("  7   Keluar");
            System.out.println(GARIS);
            int pilih = bacaAngka(sc, "Menu", 1, 7);
            try {
                switch (pilih) {
                    case 1 -> telusuri(sc, asli.toArray(new Transaksi[0]), null);
                    case 2, 3 -> urutkan(sc, asli, algoritma[pilih - 2]);
                    case 4 -> benchmark(asli, algoritma);
                    case 5 -> uji(asli, algoritma);
                    case 6 -> UjiEkstrem.jalankan(asli, algoritma);
                    default -> {
                        System.out.println("Sampai jumpa!");
                        return;
                    }
                }
            } catch (IOException e) {
                System.err.println("Gagal menyimpan hasil. Tutup file CSV jika terbuka. " + e.getMessage());
            }
        }
    }

    private static void urutkan(Scanner sc, List<Transaksi> asli, SortStrategy alg) {
        System.out.println("\n  " + alg.getName() + "   /   Quantity per baris produk");
        System.out.println("  1  Urutan CSV     2  Terurut naik     3  Acak     4  Terbalik");
        int jenis = bacaAngka(sc, "Kondisi awal", 1, 4);
        if (jenis == -1) return;
        int maks = jenis == 1 ? asli.size() : 100000;
        int n = bacaAngka(sc, "Jumlah baris", 1, maks);
        if (n == -1) return;
        System.out.println("  1  Terbesar dulu     2  Terkecil dulu");
        int arah = bacaAngka(sc, "Urutan hasil", 1, 2);
        if (arah == -1) return;
        boolean menurun = arah == 1;

        Transaksi[] awal;
        if (jenis == 1) {
            awal = asli.subList(0, n).toArray(new Transaksi[0]);
        } else {
            Transaksi[] sampel = DataGenerator.ambilData(asli, n, DataGenerator.SEED);
            awal = DataGenerator.buatSkenario(sampel, BenchmarkService.SKENARIO[jenis - 2]);
            if (n > asli.size()) System.out.println("  Sampel dengan pengembalian. Baris dapat berulang.");
        }

        Transaksi[] data = awal.clone();
        long mulai = System.nanoTime();
        alg.sort(data, menurun);
        long durasi = System.nanoTime() - mulai;
        boolean valid = ArrayUtil.isSorted(data, menurun) && SortVerifier.isiSama(awal, data);
        System.out.println("\n" + GARIS);
        System.out.printf(ID, "  %s   /   %s   /   %,d baris%n",
                alg.getName(), menurun ? "Terbesar dulu" : "Terkecil dulu", n);
        System.out.printf(ID, "  Waktu %.6f ms   |   %,d perbandingan   |   Validasi %s%n",
                durasi / 1_000_000.0, alg.getComparisons(), valid ? "LULUS" : "GAGAL");
        System.out.println(GARIS);
        if (!valid) throw new IllegalStateException("Urutan atau isi hasil tidak valid.");
        telusuri(sc, awal, data);
    }

    private static void telusuri(Scanner sc, Transaksi[] awal, Transaksi[] hasil) {
        int halaman = 1, jumlah = (awal.length - 1) / PER_HALAMAN + 1;
        while (halaman > 0) {
            int dari = (halaman - 1) * PER_HALAMAN;
            int batas = Math.min(dari + PER_HALAMAN, awal.length);
            tabel(hasil == null ? "URUTAN CSV" : "SEBELUM", awal, dari, batas);
            if (hasil != null) tabel("SESUDAH", hasil, dari, batas);
            System.out.println(GARIS);
            System.out.println("  Halaman " + halaman + "/" + jumlah + "   |   Ketik nomor halaman, atau 0 untuk kembali ke menu.");
            halaman = bacaAngka(sc, "Halaman", 0, jumlah);
        }
    }

    private static void tabel(String judul, Transaksi[] data, int dari, int batas) {
        System.out.printf("%n  %-9s %-19s %-19s %9s %9s%n", judul, "Order ID", "Kategori", "Diskon", "Unit");
        for (int i = dari; i < batas; i++) {
            Transaksi t = data[i];
            System.out.printf(ID, "  %-9d %-19s %-19s %8.2f%% %9d%n",
                    i + 1, t.getOrderId(), t.getCategory(), t.getDiscount() * 100, t.getQuantity());
        }
    }

    private static void benchmark(List<Transaksi> asli, SortStrategy[] algoritma) throws IOException {
        System.out.printf("%nBENCHMARK | %d pemanasan + %d pengukuran per kombinasi | seed %d%n",
                BenchmarkService.WARMUP, BenchmarkService.ULANG, DataGenerator.SEED);
        System.out.println("Target menaik. Masukan terurut, acak, dan terbalik.");
        List<HasilBenchmark> hasil = new BenchmarkService().jalankan(asli, algoritma);
        Laporan.tampilkan(hasil);
        CsvExporter.tulis(PATH_HASIL, hasil);
        System.out.printf("%n%d hasil disimpan di %s%n", hasil.size(), PATH_HASIL);
    }

    private static void uji(List<Transaksi> asli, SortStrategy[] algoritma) {
        if (!SortVerifier.jalankan(asli, algoritma)) throw new IllegalStateException("Uji gagal.");
        System.out.println("Semua kasus LULUS.");
    }

    private static int bacaAngka(Scanner sc, String label, int min, int max) {
        while (true) {
            System.out.printf("  %s (%d-%d) > ", label, min, max);
            if (!sc.hasNextLine()) return -1;
            String teks = sc.nextLine().trim();
            if (teks.isEmpty()) {
                System.out.println("  Input tidak boleh kosong. Masukkan angka " + min + " sampai " + max + ".");
                continue;
            }
            try {
                int nilai = Integer.parseInt(teks);
                if (nilai >= min && nilai <= max) return nilai;
            } catch (NumberFormatException e) {
            }
            System.out.println("  Input tidak valid. Masukkan angka " + min + " sampai " + max + ".");
        }
    }
}