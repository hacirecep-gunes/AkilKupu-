package model;

// Süre sınırı olmadan antrenman yapılabilen oyun modu
public class SerbestOyun extends Oyun {
    private int zorlukKaristirmaSayisi;

    public SerbestOyun(Kullanici oyuncu, int zorlukKaristirmaSayisi) {
        super(oyuncu, zorlukKaristirmaSayisi);
        this.zorlukKaristirmaSayisi = zorlukKaristirmaSayisi;
    }

    @Override
    public String oyunModuAdi() {
        return "Serbest Mod (" + zorlukKaristirmaSayisi + " Hamle Karisik)";
    }

    // Serbest modda süre sınırı olmadığı için her zaman false döner
    @Override
    public boolean sureDolduMu() {
        return false;
    }

    public int getZorlukKaristirmaSayisi() { return zorlukKaristirmaSayisi; }
}
