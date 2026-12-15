package model;

// Belirlenen saniye sınırı içinde küpü çözmeyi gerektiren oyun modu
public class SureliOyun extends Oyun {
    private final long maksimumSureSaniye;

    public SureliOyun(Kullanici oyuncu, int karistirmaSayisi, long maksimumSureSaniye) {
        super(oyuncu, karistirmaSayisi);
        this.maksimumSureSaniye = maksimumSureSaniye;
    }

    @Override
    public String oyunModuAdi() {
        return "Sureli Mod (" + maksimumSureSaniye + " sn Limit)";
    }

    // Geçen süre belirlenen sınırı aştıysa true döner
    @Override
    public boolean sureDolduMu() {
        return gecenSureSaniye() >= maksimumSureSaniye;
    }

    public long kalanSureSaniye() {
        return Math.max(0, maksimumSureSaniye - gecenSureSaniye());
    }

    public long getMaksimumSureSaniye() { return maksimumSureSaniye; }
}
