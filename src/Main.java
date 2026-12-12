import algoritma.MergeSort;
import algoritma.ShellSort;
import algoritma.SortStrategy;
import model.Transaksi;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class Main {

    static final String FILE = "data/Sample - Superstore.csv";

    public static void main(String[] args) throws IOException {
        List<Transaksi> semua = baca(FILE);
        Collections.shuffle(semua, new Random(42)); // acak, biar adil
        System.out.println("Data terbaca: " + semua.size() + " transaksi\n");

        SortStrategy[] algo = { new ShellSort(), new MergeSort() };
        int[] ukuran = { 100, 1000, 5000, 10000, 50000, 100000 };
        int ulang = 5;

        System.out.printf("%-10s %-14s %-14s %s%n", "N", "Shell (ms)", "Merge (ms)", "Lebih cepat");
        for (int n : ukuran) {
            Transaksi[] input = ambil(semua, n);
            double[] ms = new double[algo.length];

            for (int a = 0; a < algo.length; a++) {
                algo[a].sort(Arrays.copyOf(input, n)); // pemanasan JVM
                long total = 0;
                for (int r = 0; r < ulang; r++) {
                    Transaksi[] salinan = Arrays.copyOf(input, n);
                    long t0 = System.nanoTime();
                    algo[a].sort(salinan);
                    total += System.nanoTime() - t0;
                    if (!terurut(salinan))
                        System.out.println("!! " + algo[a].getName() + " GAGAL mengurutkan");
                }
                ms[a] = total / (double) ulang / 1_000_000.0;
            }
            String menang = ms[0] < ms[1] ? algo[0].getName() : algo[1].getName();
            System.out.printf("%-10d %-14.3f %-14.3f %s%n", n, ms[0], ms[1], menang);
        }
    }

    // ambil n data; kalau n > jumlah data asli, diulang (dicycle)
    static Transaksi[] ambil(List<Transaksi> src, int n) {
        Transaksi[] out = new Transaksi[n];
        for (int i = 0; i < n; i++)
            out[i] = src.get(i % src.size());
        return out;
    }

    static boolean terurut(Transaksi[] a) {
        for (int i = 1; i < a.length; i++)
            if (a[i - 1].getQuantity() > a[i].getQuantity())
                return false;
        return true;
    }

    static List<Transaksi> baca(String path) throws IOException {
        List<Transaksi> list = new ArrayList<>();
        // file Superstore umumnya berenkode Windows-1252, jadi pakai ISO_8859_1
        try (BufferedReader br = Files.newBufferedReader(Paths.get(path), StandardCharsets.ISO_8859_1)) {
            String[] h = split(br.readLine());
            int iId = idx(h, "Order ID"), iCat = idx(h, "Category"),
                    iDis = idx(h, "Discount"), iQty = idx(h, "Quantity");
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank())
                    continue;
                String[] c = split(line);
                list.add(new Transaksi(c[iId], c[iCat],
                        Double.parseDouble(c[iDis]), Integer.parseInt(c[iQty].trim())));
            }
        }
        return list;
    }

    // pisah koma, tapi abaikan koma di dalam tanda kutip (mis. nama produk)
    static String[] split(String s) {
        String[] p = s.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
        for (int i = 0; i < p.length; i++)
            p[i] = p[i].replace("\"", "").trim();
        return p;
    }

    static int idx(String[] h, String nama) {
        for (int i = 0; i < h.length; i++)
            if (h[i].replace("\uFEFF", "").equalsIgnoreCase(nama))
                return i;
        throw new IllegalArgumentException("Kolom tidak ketemu: " + nama);
    }
}