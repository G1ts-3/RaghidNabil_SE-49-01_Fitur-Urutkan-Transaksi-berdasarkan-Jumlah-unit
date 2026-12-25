package algoritma;

import model.Transaksi;

public interface SortStrategy {
    String getName();

    long getComparisons();

    default void sort(Transaksi[] data) {
        sort(data, false);
    }

    void sort(Transaksi[] data, boolean menurun);
}