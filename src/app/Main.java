package app;

import exception.GecersizHamleException;
import model.CozumKaydi;
import model.Kullanici;
import model.Oyun;
import model.Oyuncu;
import model.SerbestOyun;
import model.SureliOyun;
import model.TurnuvaOyuncusu;
import model.HamleYapilabilir;
import model.Karistirilabilir;
import service.OtomatikKayitThread;
import service.OyunYoneticisi;
import service.OyunZamanlayici;
import util.KupCizici;
import util.PuanYardimcisi;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

// Programın ana menüsünü ve oyun akışını yöneten sınıf.
public class Main {

    private static final Scanner girdiAl = new Scanner(System.in);
    private static final OyunYoneticisi yonetici = OyunYoneticisi.getInstance();

    // Programı başlatır ve ana menü üzerinden kullanıcı işlemlerini yönetir.
    public static void main(String[] args) {

        // Skorları belirli aralıklarla yedekleyen thread oluşturulur.
        OtomatikKayitThread yedekGorevi = new OtomatikKayitThread(
                yonetici.getDosyaYoneticisi(),
                yonetici.getSkorDeposu()
        );

        Thread yedekThread = new Thread(yedekGorevi);
        yedekThread.setDaemon(true);
        yedekThread.start();

        System.out.println("======================================");
        System.out.println("       AKIL KUPU OYUNUNA HOS GELDINIZ");
        System.out.println("======================================");

        kullaniciSec();

        String secim;

        do {
            System.out.println("\n======================================");
            System.out.println("--- ANA MENU ---");
            System.out.println("Aktif Kullanici: " + yonetici.getAktifKullanici());
            System.out.println("======================================");

            System.out.println("1. Serbest Mod Oyna");
            System.out.println("2. Sureli Mod Oyna");
            System.out.println("3. Skor Tablosu (Puana Gore)");
            System.out.println("4. Skor Tablosu (Sureye Gore)");
            System.out.println("5. Skor Tablosu (Hamle Sayisina Gore)");
            System.out.println("6. Kullanici Istatistikleri");
            System.out.println("7. Son 7 Gunun Ozeti");
            System.out.println("8. Son Skor Kaydini Sil");
            System.out.println("9. Kullanici Degistir");
            System.out.println("0. Cikis");

            System.out.print("\nSeciminiz: ");

            secim = girdiAl.nextLine().trim();

            switch (secim) {

                case "1":
                    serbestModAc();
                    break;

                case "2":
                    sureliModAc();
                    break;

                case "3":
                    skorTablosuYazdir(
                            yonetici.puanaGoreSiraliSkorlar(),
                            "PUANA GORE SIRALAMA"
                    );
                    break;

                case "4":
                    skorTablosuYazdir(
                            yonetici.sureyeGoreSiraliSkorlar(),
                            "SUREYE GORE SIRALAMA"
                    );
                    break;

                case "5":
                    skorTablosuYazdir(
                            hamleSayisinaGoreSirala(),
                            "HAMLE SAYISINA GORE SIRALAMA"
                    );
                    break;

                case "6":
                    yonetici.kullaniciIstatistikleriniYazdir();
                    break;

                case "7":
                    yonetici.sonYediGunOzeti();
                    break;

                case "8":
                    if (yonetici.sonKaydiSil()) {
                        System.out.println("Son skor kaydi silindi.");
                    } else {
                        System.out.println("Silinecek kayit bulunamadi.");
                    }
                    break;

                case "9":
                    kullaniciSec();
                    break;

                case "0":
                    // Program kapanmadan önce son yedekleme yapılır.
                    yedekGorevi.yedekle();
                    yedekGorevi.durdur();
                    yedekThread.interrupt();

                    try {
                        yedekThread.join();
                    } catch (InterruptedException hata) {
                        Thread.currentThread().interrupt();
                        System.out.println("Yedekleme thread'i beklenirken kesinti oldu.");
                    }

                    System.out.println("\nOyun kapatildi. Skorlar kaydedildi.");
                    break;

                default:
                    System.out.println("Gecersiz secim yaptiniz. Tekrar deneyin.");
                    break;
            }

        } while (!secim.equals("0"));
    }

    // Kullanıcının misafir, kayıtlı veya yeni kullanıcı olarak devam etmesini sağlar.
    private static void kullaniciSec() {

        List<Kullanici> kayitlilar = yonetici.getOyuncuListesi();

        // İlk açılışta henüz kayıtlı kullanıcı bulunmuyorsa giriş yapılır.
        if (kayitlilar.isEmpty()) {

            while (true) {
                System.out.println("\n1. Misafir olarak devam et");
                System.out.println("2. Yeni kullanici olustur");

                System.out.print("Seciminiz: ");
                String secim = girdiAl.nextLine().trim();

                if (secim.equals("1")) {
                    yonetici.kullaniciEkleVeSec(new Oyuncu("Misafir"));
                    System.out.println("Misafir olarak giris yapildi.");
                    break;

                } else if (secim.equals("2")) {
                    yeniKullaniciOlustur();
                    break;

                } else {
                    System.out.println("Gecersiz secim yaptiniz.");
                }
            }

            return;
        }

        // Daha önce kullanıcı oluşturulmuşsa kullanıcı değiştirme menüsü açılır.
        while (true) {

            System.out.println("\n--- KULLANICI SECIMI ---");
            System.out.println("1. Kayitli kullanicidan sec");
            System.out.println("2. Yeni kullanici olustur");
            System.out.println("3. Misafir olarak devam et");
            System.out.println("0. Mevcut kullaniciya geri don");

            System.out.print("Seciminiz: ");

            String altSecim = girdiAl.nextLine().trim();

            if (altSecim.equals("1")) {

                for (int i = 0; i < kayitlilar.size(); i++) {
                    System.out.println((i + 1) + ". " + kayitlilar.get(i));
                }

                int secilenNo = aralikliSayiAl(
                        "Kullanici numarasi: ",
                        1,
                        kayitlilar.size()
                );

                yonetici.kullaniciEkleVeSec(kayitlilar.get(secilenNo - 1));

                System.out.println("Aktif kullanici: " + yonetici.getAktifKullanici());
                return;

            } else if (altSecim.equals("2")) {

                yeniKullaniciOlustur();
                return;

            } else if (altSecim.equals("3")) {

                yonetici.kullaniciEkleVeSec(new Oyuncu("Misafir"));

                System.out.println("Misafir olarak gecis yapildi.");
                return;

            } else if (altSecim.equals("0")) {

                return;

            } else {

                System.out.println("Gecersiz secim yaptiniz.");
            }
        }
    }

    // Kullanıcıdan bilgi alarak yeni oyuncu oluşturur.
    private static void yeniKullaniciOlustur() {

        System.out.print("\nKullanici adinizi girin: ");

        String oyuncuAdi = girdiAl.nextLine().trim();

        while (oyuncuAdi.isEmpty()) {
            System.out.print("Kullanici adi bos birakilamaz: ");
            oyuncuAdi = girdiAl.nextLine().trim();
        }

        String cevap;

        while (true) {
            System.out.print("Turnuva oyuncusu musunuz? (E/H): ");
            cevap = girdiAl.nextLine().trim();

            if (cevap.equalsIgnoreCase("E") || cevap.equalsIgnoreCase("H")) {
                break;
            }

            System.out.println("Lutfen E veya H girin.");
        }

        Kullanici yeniKullanici;

        if (cevap.equalsIgnoreCase("E")) {

            System.out.print("Kulup adinizi girin: ");

            String kulupAdi = girdiAl.nextLine().trim();

            while (kulupAdi.isEmpty()) {
                System.out.print("Kulup adi bos birakilamaz: ");
                kulupAdi = girdiAl.nextLine().trim();
            }

            yeniKullanici = new TurnuvaOyuncusu(oyuncuAdi, kulupAdi);

        } else {

            yeniKullanici = new Oyuncu(oyuncuAdi);
        }

        yonetici.kullaniciEkleVeSec(yeniKullanici);

        System.out.println("Kullanici olusturuldu: " + yeniKullanici);
    }

    // Kullanıcıdan karıştırma sayısını alarak serbest oyun başlatır.
    private static void serbestModAc() {

        int karistirmaSayisi = aralikliSayiAl(
                "Karistirma hamle sayisi (1-50): ",
                1,
                50
        );

        SerbestOyun oyun = new SerbestOyun(
                yonetici.getAktifKullanici(),
                karistirmaSayisi
        );

        oyunuOynat(oyun, null);
    }

    // Kullanıcıdan süre ve karıştırma bilgilerini alarak süreli oyun başlatır.
    private static void sureliModAc() {

        int karistirmaSayisi = aralikliSayiAl(
                "Karistirma hamle sayisi (1-50): ",
                1,
                50
        );

        int maksimumSure = aralikliSayiAl(
                "Maksimum sure (saniye, 10-3600): ",
                10,
                3600
        );

        SureliOyun oyun = new SureliOyun(
                yonetici.getAktifKullanici(),
                karistirmaSayisi,
                maksimumSure
        );

        OyunZamanlayici sayac = new OyunZamanlayici(oyun);

        sayac.start();

        oyunuOynat(oyun, sayac);
    }

    // Oyun akışını yönetir, hamleleri kontrol eder ve sonuçları kaydeder.
    private static void oyunuOynat(Oyun oyun, OyunZamanlayici sayac) {

        // Küpün işlemlerine interface türünden referanslar üzerinden erişilir.
        HamleYapilabilir hamleIslemleri = oyun.getKup();
        Karistirilabilir karistirmaIslemleri = oyun.getKup();

        boolean kullaniciCikti = false;

        System.out.println("\n======================================");
        System.out.println("Oyun Modu: " + oyun.oyunModuAdi());
        System.out.println("Karistirma: " +
                karistirmaIslemleri.sonKaristirmaAlgoritmasiniGetir());

        System.out.println("\nHamle formati:");
        System.out.println("[Yuz 1-6] [Dilim 1-6] [Yon U/D/R/L]");
        System.out.println("Ornek: 2 3 U");

        System.out.println("\nKomutlar:");
        System.out.println("geri   -> Son hamleyi geri al");
        System.out.println("gecmis -> Hamle gecmisini goster");
        System.out.println("cik    -> Oyundan cik");

        System.out.println("======================================");

        while (!hamleIslemleri.cozulduMu() && !oyun.sureDolduMu()) {

            KupCizici.kupuCiz(oyun.getKup());

            System.out.println("\nGecen Sure: " +
                    PuanYardimcisi.sureyiYaz(oyun.gecenSureSaniye()));

            if (oyun instanceof SureliOyun) {

                SureliOyun sureli = (SureliOyun) oyun;

                System.out.println("Kalan Sure: " +
                        PuanYardimcisi.sureyiYaz(sureli.kalanSureSaniye()));
            }

            System.out.println("Toplam Hamle: " +
                    oyun.getKup().getHamleGecmisi().size());

            System.out.print("\nHamleniz: ");

            String hamleMetni = girdiAl.nextLine().trim();

            // Kullanıcı giriş yaparken süre dolmuş olabilir.
            if (oyun.sureDolduMu()) {
                break;
            }

            // Oyuncu oyunu kendi isteğiyle sonlandırabilir.
            if (hamleMetni.equalsIgnoreCase("cik")) {

                System.out.println("Oyundan cikiliyor...");

                kullaniciCikti = true;
                break;
            }

            // Yapılan hamlelerin geçmişini gösterir.
            if (hamleMetni.equalsIgnoreCase("gecmis")) {

                hamleGecmisiniYazdir(oyun.getKup().getHamleGecmisi());

                continue;
            }

            try {

                // Son hamleyi geri alır.
                if (hamleMetni.equalsIgnoreCase("geri")) {

                    hamleIslemleri.hamleyiGeriAl();

                    System.out.println("Son hamle geri alindi.");

                } else {

                    // Girilen hamleyi küpe uygular.
                    hamleIslemleri.hamleYap(hamleMetni);

                    System.out.println("Hamle uygulandi.");
                }

            } catch (GecersizHamleException hata) {

                System.out.println("Hamle hatasi: " + hata.getMessage());
            }
        }

        // Oyun bittikten sonra zamanlayıcı durdurulur ve bitmesi beklenir.
        sayaciDurdurVeBekle(sayac);

        boolean cozuldu = hamleIslemleri.cozulduMu();
        boolean sureDoldu = !cozuldu && oyun.sureDolduMu();

        // Oyun yalnızca bir kez sonlandırılır.
        oyun.oyunuBitir();

        KupCizici.kupuCiz(oyun.getKup());

        System.out.println("\n======================================");

        if (oyun.isTamamlandiMi()) {

            // Çözüm süresi ve hamle sayısı hesaplanır.
            int toplamHamle = oyun.getKup().getHamleGecmisi().size();

            long gecenSure = Math.max(1, oyun.gecenSureSaniye());

            double kazanilanPuan = oyun.getOyuncu().puanHesapla(
                    toplamHamle,
                    gecenSure
            );

            System.out.println("TEBRIKLER! KUP COZULDU.");
            System.out.println("Toplam Hamle: " + toplamHamle);

            System.out.println("Cozum Suresi: " +
                    PuanYardimcisi.sureyiYaz(gecenSure, true));

            System.out.println("Kazanilan Puan: " + kazanilanPuan);

            // Verimlilik ve oyuncu seviyesi hesaplanır.
            float verim = PuanYardimcisi.oranBul(
                    toplamHamle,
                    gecenSure
            );

            String seviye = PuanYardimcisi.seviyeBul(
                    kazanilanPuan,
                    true
            );

            System.out.printf("Verimlilik: %.2f%n", verim);
            System.out.println("Seviye: " + seviye);

            // Turnuva oyuncusuysa kulüp bilgisi gösterilir.
            if (oyun.getOyuncu() instanceof TurnuvaOyuncusu) {

                TurnuvaOyuncusu turnuva =
                        (TurnuvaOyuncusu) oyun.getOyuncu();

                System.out.println("Turnuva Kulubu: " +
                        turnuva.getKulupAdi());
            }

            // Çözüm kaydı oluşturulur.
            CozumKaydi yeniKayit = new CozumKaydi(
                    oyun.getOyuncu().getKullaniciAdi(),
                    oyun.oyunModuAdi(),
                    toplamHamle,
                    gecenSure,
                    kazanilanPuan,
                    LocalDateTime.now()
            );

            // Yeni skor yöneticiye gönderilir.
            yonetici.yeniSkorKaydet(yeniKayit);

            System.out.println("Cozum kaydi basariyla kaydedildi.");

        } else if (sureDoldu) {

            System.out.println("SURE DOLDU! KUP COZULEMEDI.");

        } else if (kullaniciCikti) {

            System.out.println("Oyuncu kendi istegiyle oyundan cikti.");

        } else {

            System.out.println("Oyun tamamlandi.");
        }

        System.out.println("Toplam Oyun Sayisi: " +
                oyun.getOyuncu().getToplamOyunSayisi());

        System.out.println("======================================");
    }

    // Oyun zamanlayıcısını durdurur ve thread'in bitmesini bekler.
    private static void sayaciDurdurVeBekle(OyunZamanlayici sayac) {

        if (sayac != null) {

            sayac.durdur();

            try {
                sayac.join();
            } catch (InterruptedException hata) {

                Thread.currentThread().interrupt();

                System.out.println("Zamanlayici beklenirken kesinti oldu.");
            }
        }
    }

    // Küp üzerinde yapılan hamleleri sırasıyla ekrana yazdırır.
    private static void hamleGecmisiniYazdir(List<String> gecmis) {

        System.out.println("\n--- HAMLE GECMISI ---");

        if (gecmis.isEmpty()) {
            System.out.println("Henuz hamle yapilmadi.");
            return;
        }

        for (int i = 0; i < gecmis.size(); i++) {

            System.out.println((i + 1) + ". " + gecmis.get(i));
        }

        System.out.println("Toplam Hamle: " + gecmis.size());
    }

    // Verilen skor listesini ekrana yazdırır ve benzersiz kayıtları hesaplar.
    private static void skorTablosuYazdir(
            List<CozumKaydi> skorlar,
            String baslik) {

        System.out.println("\n======================================");
        System.out.println(baslik);
        System.out.println("======================================");

        if (yonetici.listeBoyutuGetir(skorlar) == 0) {

            System.out.println("Henuz kayitli skor bulunmuyor.");
            return;
        }

        Set<String> farkliOyuncular = new HashSet<>();

        // CozumKaydi sınıfının equals ve hashCode metotları burada kullanılır.
        Set<CozumKaydi> benzersizKayitlar = new HashSet<>();

        int sira = 0;

        while (sira < skorlar.size()) {

            CozumKaydi kayit = skorlar.get(sira);

            farkliOyuncular.add(kayit.getOyuncuAdi());
            benzersizKayitlar.add(kayit);

            System.out.println(
                    (sira + 1) + ". " + kayit.kayitOzetiGetir()
            );

            sira++;
        }

        System.out.println("--------------------------------------");
        System.out.println("Toplam Kayit: " + skorlar.size());
        System.out.println("Benzersiz Kayit: " + benzersizKayitlar.size());
        System.out.println("Farkli Oyuncu Sayisi: " + farkliOyuncular.size());
    }

    // Skorları en az hamle yapan oyuncu üstte olacak şekilde sıralar.
    private static List<CozumKaydi> hamleSayisinaGoreSirala() {

        List<CozumKaydi> sirali =
                yonetici.getSkorDeposu().tumunuGetir();

        sirali.sort(CozumKaydi.hamleyeGoreSirala());

        return sirali;
    }

    // Kullanıcıdan belirlenen aralıkta geçerli bir tam sayı alır.
    private static int aralikliSayiAl(
            String mesaj,
            int altSinir,
            int ustSinir) {

        while (true) {

            System.out.print(mesaj);

            try {

                int girilen = Integer.parseInt(
                        girdiAl.nextLine().trim()
                );

                if (girilen >= altSinir && girilen <= ustSinir) {
                    return girilen;
                }

                System.out.println(
                        "Lutfen " + altSinir + " ile " + ustSinir
                                + " arasinda bir sayi girin."
                );

            } catch (NumberFormatException hata) {

                System.out.println("Gecersiz sayi girdiniz.");
            }
        }
    }
}