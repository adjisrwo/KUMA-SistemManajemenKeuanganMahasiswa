package model;

import java.time.LocalDate;

public class Transaksi {
    private int       id;
    private int       userId;
    private String    tipe;      // "pemasukan" | "pengeluaran"
    private String    kategori;
    private long      nominal;
    private LocalDate tanggal;
    private String    catatan;

    public Transaksi() {}

    public Transaksi(int id, int userId, String tipe, String kategori,
                     long nominal, LocalDate tanggal, String catatan) {
        this.id       = id;
        this.userId   = userId;
        this.tipe     = tipe;
        this.kategori = kategori;
        this.nominal  = nominal;
        this.tanggal  = tanggal;
        this.catatan  = catatan;
    }

    // Getters
    public int       getId()       { return id; }
    public int       getUserId()   { return userId; }
    public String    getTipe()     { return tipe; }
    public String    getKategori() { return kategori; }
    public long      getNominal()  { return nominal; }
    public LocalDate getTanggal()  { return tanggal; }
    public String    getCatatan()  { return catatan == null ? "" : catatan; }

    // Setters
    public void setId(int id)               { this.id = id; }
    public void setUserId(int userId)       { this.userId = userId; }
    public void setTipe(String tipe)        { this.tipe = tipe; }
    public void setKategori(String k)       { this.kategori = k; }
    public void setNominal(long nominal)    { this.nominal = nominal; }
    public void setTanggal(LocalDate t)     { this.tanggal = t; }
    public void setCatatan(String catatan)  { this.catatan = catatan; }

    public boolean isPemasukan()  { return "pemasukan".equalsIgnoreCase(tipe); }
    public boolean isPengeluaran(){ return "pengeluaran".equalsIgnoreCase(tipe); }

    @Override
    public String toString() {
        return "Transaksi{id=" + id + ", tipe='" + tipe + "', nominal=" + nominal +
               ", tanggal=" + tanggal + ", kategori='" + kategori + "'}";
    }
}