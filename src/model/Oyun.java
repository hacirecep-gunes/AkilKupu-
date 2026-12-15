package model;

import java.time.Duration;
import java.time.LocalDateTime;

// Farklı oyun modlarının ortak özelliklerini tutan temel sınıf
public abstract class Oyun {
    protected Kullanici oyuncu;
    protected AkilKupu kup;
    protected LocalDateTime baslangicZamani;
    protected LocalDateTime bitisZamani;
    protected boolean tamamlandiMi;

    public Oyun(Kullanici oyuncu, int karistirmaSayisi) {
        this.oyuncu = oyuncu;
        this.kup = new AkilKupu(karistirmaSayisi);
        this.baslangicZamani = LocalDateTime.now();
        this.tamamlandiMi = false;
    }

    // Alt sınıfların kendi kurallarına göre dolduracağı metotlar
    public abstract String oyunModuAdi();
    public abstract boolean sureDolduMu();

    // Oyunu bitirir ve bitiş zamanını kaydeder
    public void oyunuBitir() {
        this.bitisZamani = LocalDateTime.now();
        this.tamamlandiMi = kup.cozulduMu();
        if (tamamlandiMi) {
            oyuncu.oyunSayisiniArtir();
        }
    }

    // Oyun başlangıcından itibaren geçen süreyi saniye cinsinden döndürür
    public long gecenSureSaniye() {
        LocalDateTime son = (bitisZamani != null) ? bitisZamani : LocalDateTime.now();
        return Duration.between(baslangicZamani, son).getSeconds();
    }

    public Kullanici getOyuncu() { return oyuncu; }
    public AkilKupu getKup() { return kup; }
    public LocalDateTime getBaslangicZamani() { return baslangicZamani; }
    public boolean isTamamlandiMi() { return tamamlandiMi; }
}
