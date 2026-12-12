package algoritma;

import model.Transaksi;

public class MergeSort implements SortStrategy {

    @Override
    public String getName() {
        return "Merge Sort";
    }

    @Override
    public void sort(Transaksi[] data) {
        if (data.length < 2) {
            return; // kosong atau 1 elemen: sudah terurut
        }
        Transaksi[] aux = new Transaksi[data.length];
        mergeSort(data, aux, 0, data.length - 1);
    }

    private void mergeSort(Transaksi[] a, Transaksi[] aux, int lo, int hi) {
        if (lo >= hi) {
            return; // basis: tinggal 1 elemen
        }
        int mid = lo + (hi - lo) / 2;
        mergeSort(a, aux, lo, mid);      
        mergeSort(a, aux, mid + 1, hi);
        merge(a, aux, lo, mid, hi);
    }

    private void merge(Transaksi[] a, Transaksi[] aux, int lo, int mid, int hi) {
        // salin dulu ke array bantu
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
            } else if (aux[j].getQuantity() < aux[i].getQuantity()) {
                a[k] = aux[j++]; 
            } else {
                a[k] = aux[i++]; 
            }
        }
    }
}
