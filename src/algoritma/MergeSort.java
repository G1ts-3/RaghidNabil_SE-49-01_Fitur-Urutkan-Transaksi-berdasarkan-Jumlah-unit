package algoritma;

import model.Transaksi;

public class MergeSort implements SortStrategy {
    private long perbandingan;

    @Override
    public long getComparisons() {
        return perbandingan;
    }

    @Override
    public String getName() {
        return "Merge Sort";
    }

    @Override
    public void sort(Transaksi[] data, boolean menurun) {
        perbandingan = 0;
        if (data.length < 2) {
            return;
        }

        Transaksi[] aux = new Transaksi[data.length];
        mergeSort(data, aux, 0, data.length - 1, menurun);
    }

    private void mergeSort(Transaksi[] a, Transaksi[] aux, int lo, int hi, boolean menurun) {
        if (lo >= hi) {
            return;
        }

        int mid = lo + (hi - lo) / 2;
        mergeSort(a, aux, lo, mid, menurun);
        mergeSort(a, aux, mid + 1, hi, menurun);
        merge(a, aux, lo, mid, hi, menurun);
    }

    private void merge(Transaksi[] a, Transaksi[] aux, int lo, int mid, int hi, boolean menurun) {
        for (int k = lo; k <= hi; k++) {
            aux[k] = a[k];
        }

        int i = lo;
        int j = mid + 1;

        for (int k = lo; k <= hi; k++) {
            if (i > mid) {
                a[k] = aux[j++];
            } else if (j > hi) {
                a[k] = aux[i++];
            } else {
                perbandingan++;
                if (menurun ? aux[i].getQuantity() >= aux[j].getQuantity()
                        : aux[i].getQuantity() <= aux[j].getQuantity()) {
                    a[k] = aux[i++];
                } else {
                    a[k] = aux[j++];
                }
            }
        }
    }
}