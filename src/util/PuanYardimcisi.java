package util;

// Skor, verimlilik, seviye ve süre biçimlendirme hesaplamalarını yapan yardımcı sınıf.
public class PuanYardimcisi {
    private static final float KATSAYI = 1.5f;
    private static short altSinir;
    private static byte enUstSeviye;

    // Sınıf ilk yüklendiğinde başlangıç sınır değerlerini ayarlar.
    static {
        altSinir = 1;
        enUstSeviye = 5;
    }

    // Varsayılan katsayı ile verimlilik oranını hesaplar.
    public static float oranBul(int hamle, long sure) {
        return oranBul(hamle, sure, KATSAYI);
    }

    // Farklı bir çarpan değeriyle verimlilik oranını hesaplar (overload 1).
    public static float oranBul(int hamle, long sure, float carpan) {
        if (hamle < altSinir || sure <= 0) {
            return 0.0f;
        }
        return (carpan * 100.0f) / (hamle + sure);
    }

    // Alınan puana göre oyuncunun seviyesini (byte) döndürür.
    public static byte seviyeBul(double puan) {
        if (puan >= 800) {
            return enUstSeviye;
        }
        if (puan >= 500) {
            return 3;
        }
        return 1;
    }

    // İstenirse puan detayını da içeren seviye metni döndürür (overload 2).
    public static String seviyeBul(double puan, boolean detayli) {
        byte s = seviyeBul(puan);
        return detayli ? "Seviye " + s + " (Puan: " + puan + ")" : "Seviye " + s;
    }

    // Süreyi düz saniye cinsinden metne çevirir.
    public static String sureyiYaz(long saniye) {
        return saniye + " saniye";
    }

    // İstenirse süreyi dakika ve saniye olarak biçimlendirir (overload 3).
    public static String sureyiYaz(long saniye, boolean detayli) {
        if (detayli) {
            long dakika = saniye / 60;
            long kalan = saniye % 60;
            return dakika + " dakika " + kalan + " saniye";
        }
        return saniye + " saniye";
    }

    // Her 5 oyunda bir bonus günü olup olmadığını mod (%) operatörü ile kontrol eder.
    public static boolean bonusGunMu(int toplamOyun) {
        return toplamOyun > 0 && toplamOyun % 5 == 0;
    }
}
