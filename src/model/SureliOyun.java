package model;

import exception.GecersizHamleException;

// Belirlenen maksimum süre içinde küpün çözülmesi gereken oyun modu.
public class SureliOyun extends Oyun {
    private final long maksimumSureSaniye;

    // Süre sınırını kontrol ederek oyun oluşturur.
    public SureliOyun(Kullanici oyuncu, int karistirmaSayisi,
                      long maksimumSureSaniye) {

        super(oyuncu, karistirmaSayisi);

        if (maksimumSureSaniye < 10 || maksimumSureSaniye > 3600) {
            throw new GecersizHamleException(
                    "Gecersiz sure! 10 ile 3600 saniye arasinda olmali."
            );
        }

        this.maksimumSureSaniye = maksimumSureSaniye;
    }

    // Süreli oyun modunun adını ve zaman sınırını döndürür.
    @Override
    public String oyunModuAdi() {
        return "Sureli Mod (" + maksimumSureSaniye + " sn Limit)";
    }

    // Belirlenen süre dolduğunda true döndürür.
    @Override
    public boolean sureDolduMu() {
        return gecenSureSaniye() >= maksimumSureSaniye;
    }

    // Oyunun kalan süresini saniye cinsinden hesaplar.
    public long kalanSureSaniye() {
        return Math.max(0, maksimumSureSaniye - gecenSureSaniye());
    }

    // Belirlenen maksimum süreyi döndürür.
    public long getMaksimumSureSaniye() {
        return maksimumSureSaniye;
    }

    // Süreli oyun modunun bilgilerini metin olarak döndürür.
    @Override
    public String toString() {
        return oyunBilgisiNotu() + " | "
                + super.toString()
                + " | Sure Siniri: " + maksimumSureSaniye + " sn";
    }
}