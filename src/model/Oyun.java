package model;

import exception.GecersizHamleException;
import java.time.Duration;
import java.time.LocalDateTime;

// Farklı oyun modlarının ortak özelliklerini ve temel akışını tutan soyut sınıf.
public abstract class Oyun {
    private Kullanici oyuncu;
    private AkilKupu kup;
    private final LocalDateTime baslangicZamani;
    private LocalDateTime bitisZamani;

    // Küpün başarıyla çözülüp çözülmediğini gösterir.
    private boolean tamamlandiMi;

    // Oyunu başlatır, oyuncu ve küp bilgilerini kontrol ederek atar.
    public Oyun(Kullanici oyuncu, int karistirmaSayisi) {
        setOyuncu(oyuncu);
        setKup(new AkilKupu(karistirmaSayisi));

        this.baslangicZamani = LocalDateTime.now();
        this.bitisZamani = null;
        this.tamamlandiMi = false;
    }

    // Alt sınıfların kendi oyun modu ve süre kurallarını belirlemesini sağlar.
    public abstract String oyunModuAdi();

    public abstract boolean sureDolduMu();

    // Oyun tamamlanma durumunu günceller.
    protected void durumGuncelle(boolean bitti) {
        this.tamamlandiMi = bitti;
    }

    // Model paketi içerisindeki sınıfların kullanabileceği bilgi metodudur.
    String oyunBilgisiNotu() {
        return "Aktif mod: " + oyunModuAdi();
    }

    // Oyunu sonlandırır ve bitiş zamanını kaydeder.
    // Aynı oyunun birden fazla kez sayılmasını engeller.
    public void oyunuBitir() {
        if (bitisZamani == null) {
            bitisZamani = LocalDateTime.now();

            boolean cozuldu = kup.cozulduMu();

            durumGuncelle(cozuldu);

            // Başarıyla çözülmese bile sonlandırılan oyun sayılır.
            oyuncu.oyunSayisiniArtir();
        }
    }

    // Oyun bittiyse bitiş zamanına, devam ediyorsa şu ana kadar geçen süreyi hesaplar.
    public final long gecenSureSaniye() {
        LocalDateTime son = (bitisZamani != null)
                ? bitisZamani
                : LocalDateTime.now();

        return Duration.between(baslangicZamani, son).getSeconds();
    }

    // Oyuncu bilgisini döndürür.
    public Kullanici getOyuncu() {
        return oyuncu;
    }

    // Null oyuncu atanmasını engeller.
    public void setOyuncu(Kullanici oyuncu) {
        if (oyuncu == null) {
            throw new GecersizHamleException("Oyuncu bos olamaz.");
        }

        this.oyuncu = oyuncu;
    }

    // Küp nesnesini döndürür.
    public AkilKupu getKup() {
        return kup;
    }

    // Null küp atanmasını engeller.
    public void setKup(AkilKupu kup) {
        if (kup == null) {
            throw new GecersizHamleException("Kup bos olamaz.");
        }

        this.kup = kup;
    }

    // Oyunun başlangıç zamanını döndürür.
    public LocalDateTime getBaslangicZamani() {
        return baslangicZamani;
    }

    // Oyunun bitiş zamanını döndürür.
    public LocalDateTime getBitisZamani() {
        return bitisZamani;
    }

    // Küpün çözülüp çözülmediğini döndürür.
    public boolean isTamamlandiMi() {
        return tamamlandiMi;
    }

    // Oyunun temel bilgilerini metin olarak döndürür.
    @Override
    public String toString() {
        return "Oyuncu: " + oyuncu.getKullaniciAdi()
                + " | Tamamlandi: " + tamamlandiMi;
    }
}