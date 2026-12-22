package model;

import exception.GecersizHamleException;

// Kullanici sınıfından türeyen standart oyuncu sınıfı.
public class Oyuncu extends Kullanici {
    private double enIyiPuan;

    public Oyuncu(String kullaniciAdi) {
        super(kullaniciAdi);
        this.enIyiPuan = 0.0;
    }

    // Hamle sayısına ve geçen süreye göre puan hesaplar, en iyi puanı setter ile günceller.
    @Override
    public double puanHesapla(int hamleSayisi, long sureSaniye) {
        double hamlePuani = Math.max(100, 1000 - (hamleSayisi * 10.0));
        double surePuani = Math.max(50, 500 - (sureSaniye * 2.0));
        double toplam = hamlePuani + surePuani;
        if (toplam > enIyiPuan) {
            setEnIyiPuan(toplam);
        }
        return toplam;
    }

    // Oynanan toplam oyun sayısına göre oyuncunun unvanını belirler.
    @Override
    public String seviyeUnvaniGetir() {
        int oyun = getToplamOyunSayisi();
        if (oyun >= 10) return "Usta Cozucu";
        if (oyun >= 3) return "Orta Seviye";
        return "Baslangic";
    }

    public double getEnIyiPuan() { return enIyiPuan; }

    // NaN, sonsuz veya negatif puan atanmasını engeller.
    public void setEnIyiPuan(double enIyiPuan) {
        if (!Double.isFinite(enIyiPuan) || enIyiPuan < 0) {
            throw new GecersizHamleException("Gecersiz puan.");
        }
        this.enIyiPuan = enIyiPuan;
    }

    @Override
    public String toString() {
        return super.toString() + " | En Iyi Puan: " + enIyiPuan;
    }
}
