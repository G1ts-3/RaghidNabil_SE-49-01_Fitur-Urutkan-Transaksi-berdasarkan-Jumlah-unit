package algoritma;

import model.Transaksi;

public class ShellSort implements SortStrategy {
    private long perbandingan;

    @Override
    public long getComparisons() {
        return perbandingan;
    }

    @Override
    public String getName() {
        return "Shell Sort";
    }

    @Override
    public void sort(Transaksi[] data, boolean menurun) {
        perbandingan = 0;
        int n = data.length;

        for (int gap = n / 2; gap > 0; gap = gap / 2) {
            for (int i = gap; i < n; i++) {
                Transaksi temp = data[i];
                int j = i;

                while (j >= gap) {
                    perbandingan++;
                    if (menurun ? data[j - gap].getQuantity() >= temp.getQuantity()
                        : data[j - gap].getQuantity() <= temp.getQuantity()) {
                        break;
                    }
                    data[j] = data[j - gap];
                    j = j - gap;
                }

                data[j] = temp;
            }
        }
    }
}