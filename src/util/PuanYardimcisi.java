package util;

// skor ve seviye icin ufak hesaplamalar
public class PuanYardimcisi {
    private static final float KATSAYI = 1.5f;
    private static short altSinir;
    private static byte enUstSeviye;

    static {
        altSinir = 1;
        enUstSeviye = 5;
    }

    public static float oranBul(int hamle, long sure) {
        if (hamle < altSinir || sure <= 0) {
            return 0.0f;
        }
        return (KATSAYI * 100.0f) / (hamle + sure);
    }

    public static byte seviyeBul(double puan) {
        if (puan >= 800) {
            return enUstSeviye;
        }
        if (puan >= 500) {
            return 3;
        }
        return 1;
    }
}
