package app;

import exception.GecersizHamleException;
import model.CozumKaydi;
import model.Kullanici;
import model.Oyun;
import model.Oyuncu;
import model.SerbestOyun;
import model.SureliOyun;
import model.TurnuvaOyuncusu;
import service.OtomatikKayitThread;
import service.OyunYoneticisi;
import service.OyunZamanlayici;
import util.KupCizici;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

// konsol menusunu ve oyun akisini yoneten ana sinif
public class Main {
    private static Scanner giris = new Scanner(System.in);
    private static OyunYoneticisi oyunMerkezi = OyunYoneticisi.getInstance();

    public static void main(String[] args) {
        // skorlari arka planda belli araliklarla yedekleyen gorevi baslat
        OtomatikKayitThread yedekIsi = new OtomatikKayitThread(
                oyunMerkezi.getDosyaYoneticisi(), oyunMerkezi.getSkorDeposu());
        Thread arkaPlanKayit = new Thread(yedekIsi);
        arkaPlanKayit.setDaemon(true);
        arkaPlanKayit.start();

        System.out.println("=== AKIL KUPU OYUNU ===");
        oyuncuTanimla();

        boolean programAcik = true;
        while (programAcik) {
            System.out.println("\n--- MENU (" + oyunMerkezi.getAktifKullanici() + ") ---");
            System.out.println("1 - Serbest Mod");
            System.out.println("2 - Sureli Mod");
            System.out.println("3 - Skor Tablosu (Puan)");
            System.out.println("4 - Skor Tablosu (Sure)");
            System.out.println("5 - Oyuncu Degistir");
            System.out.println("0 - Cikis");
            System.out.print("Secim: ");

            String tercih = giris.nextLine().trim();
            switch (tercih) {
                case "1":
                    serbestModAc();
                    break;
                case "2":
                    sureliModAc();
                    break;
                case "3":
                    tabloGoster(oyunMerkezi.puanaGoreSiraliSkorlar(), "PUANA GORE SKORLAR");
                    break;
                case "4":
                    tabloGoster(oyunMerkezi.sureyeGoreSiraliSkorlar(), "SUREYE GORE SKORLAR");
                    break;
                case "5":
                    oyuncuTanimla();
                    break;
                case "0":
                    // cikmadan once son durumu yedekle ve thread'i durdur
                    yedekIsi.yedekle();
                    yedekIsi.durdur();
                    programAcik = false;
                    System.out.println("Oyun kapatildi, kayitlar guncellendi.");
                    break;
                default:
                    System.out.println("Hatali secim, tekrar deneyin.");
            }
        }
    }

    // kullanicidan isim ve oyuncu tipini alip aktif kullanici olarak ayarlar
    private static void oyuncuTanimla() {
        System.out.print("Kullanici adi: ");
        String isim = giris.nextLine().trim();
        while (isim.length() == 0) {
            System.out.print("Isim bos olamaz, tekrar girin: ");
            isim = giris.nextLine().trim();
        }

        System.out.print("Turnuva oyuncusu musunuz? (E/H): ");
        String yanit = giris.nextLine().trim().toUpperCase();

        Kullanici yeniOyuncu;
        if (yanit.equals("E")) {
            System.out.print("Kulup adi: ");
            String kulupAdi = giris.nextLine().trim();
            if (kulupAdi.length() == 0) {
                kulupAdi = "Bagimsiz";
            }
            yeniOyuncu = new TurnuvaOyuncusu(isim, kulupAdi);
        } else {
            yeniOyuncu = new Oyuncu(isim);
        }
        oyunMerkezi.kullaniciEkleVeSec(yeniOyuncu);
    }

    private static void serbestModAc() {
        int hamleSayisi = araliktakiSayiyiAl("Karistirma hamle sayisi (1-50): ", 1, 50);
        SerbestOyun oyun = new SerbestOyun(oyunMerkezi.getAktifKullanici(), hamleSayisi);
        oyunuOynat(oyun, null);
    }

    private static void sureliModAc() {
        int hamleSayisi = araliktakiSayiyiAl("Karistirma hamle sayisi (1-50): ", 1, 50);
        int maxSure = araliktakiSayiyiAl("Sure siniri saniye (10-3600): ", 10, 3600);
        SureliOyun oyun = new SureliOyun(oyunMerkezi.getAktifKullanici(), hamleSayisi, maxSure);

        // sureli modda geri sayim yapacak thread'i baslat
        OyunZamanlayici sayac = new OyunZamanlayici(oyun);
        sayac.start();
        oyunuOynat(oyun, sayac);
    }

    // kup cozulene ya da sure bitene kadar hamle alinan ana dongu
    private static void oyunuOynat(Oyun aktifOyun, OyunZamanlayici sayac) {
        System.out.println("\nMod: " + aktifOyun.oyunModuAdi());
        System.out.println("Karistirma: " + aktifOyun.getKup().sonKaristirmaAlgoritmasiniGetir());
        System.out.println("Hamle ornegi: 2 3 U  (Yuz 1-6, Dilim 1-6, Yon U/D/R/L)");
        System.out.println("Diger komutlar: geri (son hamleyi al), cik (menuye don)");

        while (!aktifOyun.getKup().cozulduMu() && !aktifOyun.sureDolduMu()) {
            KupCizici.kupuCiz(aktifOyun.getKup());
            System.out.println("Sure: " + aktifOyun.gecenSureSaniye() + " sn | Hamle: "
                    + aktifOyun.getKup().getHamleGecmisi().size());
            System.out.print("Hamle: ");
            String komut = giris.nextLine().trim();

            if (aktifOyun.sureDolduMu()) {
                break;
            }

            if (komut.equalsIgnoreCase("cik")) {
                System.out.println("Menuye donuldu.");
                if (sayac != null) {
                    sayac.durdur();
                }
                return;
            }

            try {
                if (komut.equalsIgnoreCase("geri")) {
                    aktifOyun.getKup().hamleyiGeriAl();
                    System.out.println("Son hamle geri alindi.");
                } else {
                    aktifOyun.getKup().hamleYap(komut);
                }
            } catch (GecersizHamleException hata) {
                System.out.println("Hata: " + hata.getMessage());
            }
        }

        if (sayac != null) {
            sayac.durdur();
        }
        aktifOyun.oyunuBitir();
        KupCizici.kupuCiz(aktifOyun.getKup());

        // oyun cozulduyse puani hesaplayip skor dosyasina kaydet
        if (aktifOyun.isTamamlandiMi()) {
            int toplamHamle = aktifOyun.getKup().getHamleGecmisi().size();
            long gecenSure = Math.max(1, aktifOyun.gecenSureSaniye());
            double puan = aktifOyun.getOyuncu().puanHesapla(toplamHamle, gecenSure);

            System.out.println("Tebrikler, kup cozuldu! Puan: " + puan);
            CozumKaydi yeniKayit = new CozumKaydi(
                    aktifOyun.getOyuncu().getKullaniciAdi(),
                    aktifOyun.oyunModuAdi(),
                    toplamHamle,
                    gecenSure,
                    puan,
                    LocalDateTime.now()
            );
            oyunMerkezi.yeniSkorKaydet(yeniKayit);
        } else {
            System.out.println("Sure bitti, kup cozulemedi.");
        }
    }

    private static void tabloGoster(List<CozumKaydi> skorlar, String baslik) {
        System.out.println("\n=== " + baslik + " ===");
        if (skorlar.size() == 0) {
            System.out.println("Kayitli skor yok.");
            return;
        }
        int sira = 0;
        while (sira < skorlar.size()) {
            System.out.println((sira + 1) + ". " + skorlar.get(sira).kayitOzetiGetir());
            sira++;
        }
    }

    // belirlenen alt ve ust sinir arasinda gecerli sayi alir
    private static int araliktakiSayiyiAl(String uyari, int altSinir, int ustSinir) {
        while (true) {
            System.out.print(uyari);
            try {
                int girilen = Integer.parseInt(giris.nextLine().trim());
                if (girilen >= altSinir && girilen <= ustSinir) {
                    return girilen;
                }
                System.out.println(altSinir + " ile " + ustSinir + " arasinda bir sayi girin.");
            } catch (NumberFormatException hata) {
                System.out.println("Lutfen gecerli bir tam sayi yazin.");
            }
        }
    }
}
