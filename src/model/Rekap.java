package model;

public class Rekap {
    private final long pemasukan;
    private final long pengeluaran;

    public Rekap(long pemasukan, long pengeluaran) {
        this.pemasukan   = pemasukan;
        this.pengeluaran = pengeluaran;
    }

    public long getPemasukan()   { return pemasukan; }
    public long getPengeluaran() { return pengeluaran; }
    public long getSaldo()       { return pemasukan - pengeluaran; }

    @Override
    public String toString() {
        return "Rekap{pemasukan=" + pemasukan + ", pengeluaran=" + pengeluaran +
               ", saldo=" + getSaldo() + "}";
    }
}