package model;

import java.util.Objects;

// Tüm kullanıcı tiplerinin ortak özelliklerini barındıran soyut temel sınıf
public abstract class Kullanici {
    private static int sayac = 1;

    private final int id;
    private String kullaniciAdi;
    private int toplamOyunSayisi;

    // Yeni kullanıcı oluşturur ve otomatik artan benzersiz ID atar
    public Kullanici(String kullaniciAdi) {
        this.id = sayac++;
        this.kullaniciAdi = kullaniciAdi;
        this.toplamOyunSayisi = 0;
    }

    // Alt sınıfların kendi kurallarına göre dolduracağı soyut metotlar
    public abstract double puanHesapla(int hamleSayisi, long sureSaniye);
    public abstract String seviyeUnvaniGetir();

    public void oyunSayisiniArtir() {
        this.toplamOyunSayisi++;
    }

    public int getId() { return id; }
    public String getKullaniciAdi() { return kullaniciAdi; }
    public void setKullaniciAdi(String kullaniciAdi) { this.kullaniciAdi = kullaniciAdi; }
    public int getToplamOyunSayisi() { return toplamOyunSayisi; }

    // Kullanıcı adı üzerinden nesne eşitliği kontrolü (equals ve hashCode şartı)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Kullanici that = (Kullanici) o;
        return Objects.equals(kullaniciAdi.toLowerCase(), that.kullaniciAdi.toLowerCase());
    }

    @Override
    public int hashCode() {
        return Objects.hash(kullaniciAdi.toLowerCase());
    }

    @Override
    public String toString() {
        return "[" + id + "] " + kullaniciAdi + " (" + seviyeUnvaniGetir() + ")";
    }
}