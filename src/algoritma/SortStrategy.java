package algoritma;
 
import model.Transaksi;

public interface SortStrategy {
    String getName();

    void sort(Transaksi[] data);
}