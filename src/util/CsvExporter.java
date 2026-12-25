package util;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class CsvExporter {
    public static void tulis(String path, List<HasilBenchmark> hasil) throws IOException {
        Path file = Path.of(path);
        if (file.getParent() != null) Files.createDirectories(file.getParent());
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write("algoritma,skenario,n,rata2_ms,perbandingan,tercepat,teori_best,teori_average,"
                    + "teori_worst,rumus_acuan_acak,nilai_acuan_acak,sampling_ulang,seed,warmup,ulangan");
            writer.newLine();
            for (HasilBenchmark h : hasil) {
                String nama = h.getAlgoritma();
                boolean acak = h.getSkenario().equals("acak");
                String seed = h.getSkenario().equals("paritas") || h.getSkenario().equals("gabung_maksimum")
                        ? "" : Long.toString(DataGenerator.SEED);
                String rumus = "n log2 n";
                String nilai = String.format(Locale.US, "%.2f", Laporan.acuan(h.getN()));
                writer.write(String.format(Locale.US, "%s,%s,%d,%.6f,%d,%s,%s,%s,%s,%s,%s,%s,%s,%d,%d",
                        nama, h.getSkenario(), h.getN(), h.getRataMs(), h.getPerbandingan(),
                        Laporan.tercepat(hasil, h.getSkenario(), h.getN()), "O(n log n)",
                        Laporan.teoriRata(nama), Laporan.teoriBuruk(nama),
                        acak ? rumus : "", acak ? nilai : "", h.isSamplingUlang() ? "ya" : "tidak",
                        seed, BenchmarkService.WARMUP, BenchmarkService.ULANG));
                writer.newLine();
            }
        }
    }
}