package util;

public class HasilBenchmark {
    private final String algoritma;
    private final String skenario;
    private final int n;
    private final double rataMs;
    private final long perbandingan;
    private final boolean samplingUlang;

    public HasilBenchmark(String algoritma, String skenario, int n, double rataMs,
                          long perbandingan, boolean samplingUlang) {
        this.algoritma = algoritma;
        this.skenario = skenario;
        this.n = n;
        this.rataMs = rataMs;
        this.perbandingan = perbandingan;
        this.samplingUlang = samplingUlang;
    }

    public String getAlgoritma() { return algoritma; }
    public String getSkenario() { return skenario; }
    public int getN() { return n; }
    public double getRataMs() { return rataMs; }
    public long getPerbandingan() { return perbandingan; }
    public boolean isSamplingUlang() { return samplingUlang; }
}