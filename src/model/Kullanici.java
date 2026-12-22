package model;

import exception.GecersizHamleException;
import java.util.Objects;

// Sistemdeki tüm kullanıcı türlerinin ortak özelliklerini barındıran soyut sınıf.
public abstract class Kullanici {
    private static int sayac = 1;

    private final int id;
    private String kullaniciAdi;
    private int toplamOyunSayisi;

    // İsim verilmezse varsayılan olarak Misafir kullanıcısı oluşturur.
    public Kullanici() {
        this("Misafir");
    }

    // Yeni kullanıcı oluşturur ve otomatik ID atar.
    public Kullanici(String kullaniciAdi) {
        this.id = sayac++;
        setKullaniciAdi(kullaniciAdi);
        this.toplamOyunSayisi = 0;
    }

    // Her kullanıcı türünün kendi puan ve unvan hesaplamasını yapmasını sağlar.
    public abstract double puanHesapla(int hamleSayisi, long sureSaniye);

    public abstract String seviyeUnvaniGetir();

    // Sonlandırılan oyun sayısını bir artırır.
    public void oyunSayisiniArtir() {
        this.toplamOyunSayisi++;
    }

    // Kullanıcının ID değerini döndürür.
    public int getId() {
        return id;
    }

    // Kullanıcı adını döndürür.
    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    // Boş veya null kullanıcı adı girilmesini engeller.
    public void setKullaniciAdi(String kullaniciAdi) {
        if (kullaniciAdi == null || kullaniciAdi.trim().isEmpty()) {
            throw new GecersizHamleException("Kullanici adi bos olamaz.");
        }

        this.kullaniciAdi = kullaniciAdi.trim();
    }

    // Toplam oyun sayısını döndürür.
    public int getToplamOyunSayisi() {
        return toplamOyunSayisi;
    }

    // Negatif oyun sayısı atanmasını engeller.
    public void setToplamOyunSayisi(int toplamOyunSayisi) {
        if (toplamOyunSayisi < 0) {
            throw new GecersizHamleException("Oyun sayisi negatif olamaz.");
        }

        this.toplamOyunSayisi = toplamOyunSayisi;
    }

    // Kullanıcıları değişmeyen ID değerlerine göre karşılaştırır.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Kullanici that = (Kullanici) o;

        return id == that.id;
    }

    // equals ile aynı ID üzerinden hash değeri oluşturur.
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // Kullanıcının temel bilgilerini metin olarak döndürür.
    @Override
    public String toString() {
        return "[" + id + "] " + kullaniciAdi
                + " (" + seviyeUnvaniGetir() + ")";
    }
}