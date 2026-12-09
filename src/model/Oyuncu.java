package model;

// Kullanici sınıfından türeyen standart oyuncu sınıfı
public class Oyuncu extends Kullanici {
    private double enIyiPuan;

    public Oyuncu(String kullaniciAdi) {
        super(kullaniciAdi);
        this.enIyiPuan = 0.0;
    }

    // Hamle sayısına ve süreye göre standart puan hesaplar
    @Override
    public double puanHesapla(int hamleSayisi, long sureSaniye) {
        double hamlePuani = Math.max(100, 1000 - (hamleSayisi * 10.0));
        double surePuani = Math.max(50, 500 - (sureSaniye * 2.0));
        double toplam = hamlePuani + surePuani;
        if (toplam > enIyiPuan) {
            this.enIyiPuan = toplam;
        }
        return toplam;
    }

    // Oynanan oyun sayısına göre oyuncunun rütbesini belirler
    @Override
    public String seviyeUnvaniGetir() {
        int oyun = getToplamOyunSayisi();
        if (oyun >= 10) return "Usta Cozucu";
        if (oyun >= 3) return "Orta Seviye";
        return "Baslangic";
    }

    public double getEnIyiPuan() { return enIyiPuan; }
}