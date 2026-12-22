package model;

// Süre sınırı olmadan oynanabilen serbest antrenman modunu temsil eden alt sınıf.
public class SerbestOyun extends Oyun {
    private final int zorlukKaristirmaSayisi;

    // Karıştırma sayısı oyun başında belirlenip sonradan değişmediği için final yapıldı.
    public SerbestOyun(Kullanici oyuncu, int zorlukKaristirmaSayisi) {
        super(oyuncu, zorlukKaristirmaSayisi);
        this.zorlukKaristirmaSayisi = zorlukKaristirmaSayisi;
    }

    @Override
    public String oyunModuAdi() {
        return "Serbest Mod (" + zorlukKaristirmaSayisi + " Hamle Karisik)";
    }

    // Serbest modda süre sınırı olmadığı için her zaman false döner.
    @Override
    public boolean sureDolduMu() {
        return false;
    }

    public int getZorlukKaristirmaSayisi() {
        return zorlukKaristirmaSayisi;
    }

    // Paket içi oyunBilgisiNotu() metodunu kullanarak oyun özetini oluşturur.
    @Override
    public String toString() {
        return oyunBilgisiNotu() + " | " + super.toString() + " | Sure Siniri: Yok";
    }
}
