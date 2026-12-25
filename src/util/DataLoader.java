package util;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import model.Transaksi;

public class DataLoader {
    public static List<Transaksi> load(String path) throws IOException {
        List<Transaksi> hasil = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(Path.of(path), StandardCharsets.ISO_8859_1)) {
            String record = bacaRecord(reader);
            if (record == null) {
                throw new IOException("File CSV kosong.");
            }

            if (record.startsWith("\u00ef\u00bb\u00bf")) record = record.substring(3);
            List<String> header = pisahKolom(record);
            int id = cariIndeks(header, "Order ID");
            int kategori = cariIndeks(header, "Category");
            int diskon = cariIndeks(header, "Discount");
            int jumlah = cariIndeks(header, "Quantity");

            while ((record = bacaRecord(reader)) != null) {
                List<String> kolom = pisahKolom(record);
                int nomor = hasil.size() + 1;

                if (kolom.size() != header.size()) {
                    throw new IOException("Jumlah kolom salah pada data ke-" + nomor);
                }

                try {
                    String orderId = kolom.get(id).trim();
                    String category = kolom.get(kategori).trim();
                    double discount = Double.parseDouble(kolom.get(diskon).trim());
                    int quantity = Integer.parseInt(kolom.get(jumlah).trim());
                    hasil.add(new Transaksi(orderId, category, discount, quantity));
                } catch (NumberFormatException e) {
                    throw new IOException("Discount atau Quantity tidak valid pada data ke-" + nomor, e);
                }
            }
        }

        return hasil;
    }

    private static int cariIndeks(List<String> header, String nama) {
        for (int i = 0; i < header.size(); i++) {
            if (header.get(i).trim().equalsIgnoreCase(nama)) {
                return i;
            }
        }

        throw new IllegalStateException("Kolom wajib tidak ditemukan: " + nama);
    }

    private static String bacaRecord(BufferedReader reader) throws IOException {
        StringBuilder record = new StringBuilder();
        int jumlahKutip = 0;
        String baris;

        while ((baris = reader.readLine()) != null) {
            if (record.length() == 0 && baris.isBlank()) {
                continue;
            }

            if (record.length() > 0) {
                record.append('\n');
            }
            record.append(baris);

            for (int i = 0; i < baris.length(); i++) {
                if (baris.charAt(i) == '"') {
                    jumlahKutip++;
                }
            }

            if (jumlahKutip % 2 == 0) {
                return record.toString();
            }
        }

        if (jumlahKutip % 2 != 0) {
            throw new IOException("Tanda kutip belum ditutup hingga akhir file CSV.");
        }
        return null;
    }

    private static List<String> pisahKolom(String record) {
        List<String> kolom = new ArrayList<>();
        StringBuilder isi = new StringBuilder();
        boolean dalamKutip = false;

        for (int i = 0; i < record.length(); i++) {
            char c = record.charAt(i);

            if (c == '"') {
                if (dalamKutip && i + 1 < record.length() && record.charAt(i + 1) == '"') {
                    isi.append('"');
                    i++;
                } else {
                    dalamKutip = !dalamKutip;
                }
            } else if (c == ',' && !dalamKutip) {
                kolom.add(isi.toString());
                isi.setLength(0);
            } else {
                isi.append(c);
            }
        }

        kolom.add(isi.toString());
        return kolom;
    }
}