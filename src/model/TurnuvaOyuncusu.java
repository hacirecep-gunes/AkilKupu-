package model;

// Oyuncu sınıfından türeyen 3. seviye dereceli turnuva oyuncusu sınıfı
public class TurnuvaOyuncusu extends Oyuncu {
    private String kulupAdi;
    private double bonusCarpani;

    public TurnuvaOyuncusu(String kullaniciAdi, String kulupAdi) {
        super(kullaniciAdi);
        this.kulupAdi = kulupAdi;
        this.bonusCarpani = 1.25; // Turnuva oyuncularına %25 ekstra puan çarpanı
    }

    // Üst sınıfın puanını hesaplayıp turnuva bonus çarpanını uygular
    @Override
    public double puanHesapla(int hamleSayisi, long sureSaniye) {
        double temelPuan = super.puanHesapla(hamleSayisi, sureSaniye);
        return Math.round(temelPuan * bonusCarpani * 100.0) / 100.0;
    }

    @Override
    public String seviyeUnvaniGetir() {
        return "Turnuva Oyuncusu - " + kulupAdi;
    }

    public String getKulupAdi() { return kulupAdi; }
    public double getBonusCarpani() { return bonusCarpani; }
}