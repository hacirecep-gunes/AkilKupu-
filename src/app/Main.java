package app;

import exception.GecersizHamleException;
import model.CozumKaydi;
import model.HamleYapilabilir;
import model.Karistirilabilir;
import model.Kaydedilebilir;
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
import util.PuanYardimcisi;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

// Konsol menüsünü, kullanıcı seçimini ve oyun akışını yöneten ana sınıf.
public class Main {
    private static Scanner girdiAl = new Scanner(System.in);
    private static OyunYoneticisi yonetici = OyunYoneticisi.getInstance();

    // Arka plan yedekleme thread'ini başlatır ve çıkış seçilene kadar ana menüyü çalıştırır.
    public static void main(String[] args) {
        OtomatikKayitThread yedekGorevi = new OtomatikKayitThread(
                yonetici.getDosyaYoneticisi(), yonetici.getSkorDeposu());
        Thread yedekThread = new Thread(yedekGorevi);
        yedekThread.setDaemon(true);
        yedekThread.start();

        System.out.println("=== AKIL KUPU OYUNUNA HOS GELDINIZ ===");
        kullaniciSec();

        String secim;
        do {
            System.out.println("\n--- ANA MENU (" + yonetici.getAktifKullanici() + ") ---");
            System.out.println("1. Serbest Mod Oyna");
            System.out.println("2. Sureli Mod Oyna");
            System.out.println("3. Skor Tablosu (Puana Gore)");
            System.out.println("4. Skor Tablosu (Sureye Gore)");
            System.out.println("5. Skor Tablosu (Hamleye Gore)");
            System.out.println("6. Skor Tablosu (Tarihe Gore)");
            System.out.println("7. En Iyi 3 Skoru Goster");
            System.out.println("8. Kullanici Istatistikleri");
            System.out.println("9. Son 7 Gunun Ozeti");
            System.out.println("10. Son Skor Kaydini Sil");
            System.out.println("11. Kullanici Degistir");
            System.out.println("12. Nasil Oynanir?");
            System.out.println("0. Cikis");
            System.out.print("Seciminiz: ");

            secim = girdiAl.nextLine().trim();

            switch (secim) {
                case "1":
                    serbestModAc();
                    break;
                case "2":
                    sureliModAc();
                    break;
                case "3":
                    skorTablosuYazdir(yonetici.puanaGoreSiraliSkorlar(), "PUANA GORE SIRALAMA");
                    break;
                case "4":
                    skorTablosuYazdir(yonetici.sureyeGoreSiraliSkorlar(), "SUREYE GORE SIRALAMA");
                    break;
                case "5":
                    skorTablosuYazdir(yonetici.hamleyeGoreSiraliSkorlar(), "HAMLEYE GORE SIRALAMA");
                    break;
                case "6":
                    skorTablosuYazdir(yonetici.tariheGoreSiraliSkorlar(), "TARIHE GORE SIRALAMA (EN YENI)");
                    break;
                case "7":
                    enIyiUcSkoruYazdir();
                    break;
                case "8":
                    yonetici.kullaniciIstatistikleriniYazdir();
                    break;
                case "9":
                    yonetici.sonYediGunOzeti();
                    break;
                case "10":
                    if (yonetici.sonKaydiSil()) {
                        System.out.println("Son skor kaydi silindi.");
                    } else {
                        System.out.println("Silinecek kayit bulunamadi.");
                    }
                    break;
                case "11":
                    kullaniciSec();
                    break;
                case "12":
                    nasilOynanirYazdir();
                    break;
                case "0":
                    // Çıkmadan önce son skorları yedekleyip thread'in kapanmasını bekliyoruz.
                    yedekGorevi.yedekle();
                    yedekGorevi.durdur();
                    yedekThread.interrupt();
                    try {
                        yedekThread.join(1000);
                    } catch (InterruptedException kesilme) {
                        Thread.currentThread().interrupt();
                    }
                    System.out.println("Oyun kapatildi. Skorlar kaydedildi.");
                    break;
                default:
                    System.out.println("Gecersiz secim yaptiniz.");
                    break;
            }
        } while (!secim.equals("0"));

        girdiAl.close();
    }

    // İlk açılışta misafir veya kullanıcı girişi sorar; sonrasında kayıtlı/yeni/misafir seçtirir.
    private static void kullaniciSec() {
        List<Kullanici> kayitlilar = yonetici.getOyuncuListesi();

        if (kayitlilar.isEmpty()) {
            while (true) {
                System.out.println("\n1. Misafir olarak gir");
                System.out.println("2. Kullanici girisi");
                System.out.print("Seciminiz: ");
                String girisTipi = girdiAl.nextLine().trim();

                if (girisTipi.equals("1")) {
                    yonetici.kullaniciEkleVeSec(new Oyuncu("Misafir"));
                    System.out.println("Misafir olarak giris yapildi.");
                    return;
                } else if (girisTipi.equals("2")) {
                    yeniKullaniciOlustur();
                    return;
                } else {
                    System.out.println("Gecersiz secim, lutfen 1 veya 2 girin.");
                }
            }
        }

        System.out.println("\n1. Kayitli kullanicidan sec");
        System.out.println("2. Yeni kullanici olustur");
        System.out.println("3. Misafir olarak devam et");
        System.out.print("Seciminiz: ");
        String altSecim = girdiAl.nextLine().trim();

        if (altSecim.equals("1")) {
            for (int i = 0; i < kayitlilar.size(); i++) {
                System.out.println((i + 1) + ". " + kayitlilar.get(i));
            }
            int secilenNo = aralikliSayiAl("Kullanici numarasi: ", 1, kayitlilar.size());
            yonetici.kullaniciEkleVeSec(kayitlilar.get(secilenNo - 1));
            System.out.println("Aktif kullanici: " + yonetici.getAktifKullanici());
        } else if (altSecim.equals("2")) {
            yeniKullaniciOlustur();
        } else if (altSecim.equals("3")) {
            yonetici.kullaniciEkleVeSec(new Oyuncu("Misafir"));
            System.out.println("Misafir olarak gecis yapildi.");
        } else {
            System.out.println("Gecersiz secim, mevcut kullanici ile devam ediliyor.");
        }
    }

    // Kullanıcı adı ve turnuva bilgisini doğrulayarak yeni Oyuncu veya TurnuvaOyuncusu oluşturur.
    private static void yeniKullaniciOlustur() {
        while (true) {
            try {
                System.out.print("Kullanici adinizi girin: ");
                String oyuncuAdi = girdiAl.nextLine().trim();

                // E veya H dışında hatalı bir giriş yapılırsa varsayılan oyuncu açmamak için tekrar sorar.
                String cevap;
                while (true) {
                    System.out.print("Turnuva oyuncusu musunuz? (E/H): ");
                    cevap = girdiAl.nextLine().trim().toUpperCase();
                    if (cevap.equals("E") || cevap.equals("H")) {
                        break;
                    }
                    System.out.println("Lutfen E veya H girin.");
                }

                Kullanici yeniKullanici;
                if (cevap.equals("E")) {
                    System.out.print("Kulup adinizi girin: ");
                    String kulupAdi = girdiAl.nextLine().trim();
                    if (kulupAdi.isEmpty()) {
                        kulupAdi = "Bagimsiz";
                    }
                    yeniKullanici = new TurnuvaOyuncusu(oyuncuAdi, kulupAdi);
                } else {
                    yeniKullanici = new Oyuncu(oyuncuAdi);
                }

                yonetici.kullaniciEkleVeSec(yeniKullanici);
                return;
            } catch (GecersizHamleException hata) {
                System.out.println("Hata: " + hata.getMessage());
            } catch (Exception hata) {
                System.out.println("Kullanici olusturulurken beklenmeyen hata: " + hata.getMessage());
            }
        }
    }

    // Karıştırma sayısını alıp süre sınırı olmayan serbest oyun modunu başlatır.
    private static void serbestModAc() {
        int karistirmaSayisi = aralikliSayiAl("Karistirma hamle sayisi (Orn: 5): ", 1, 50);
        SerbestOyun oyun = new SerbestOyun(yonetici.getAktifKullanici(), karistirmaSayisi);
        oyunuOynat(oyun, null);
    }

    // Karıştırma sayısı ve süre sınırını alıp zamanlayıcı thread'i ile süreli modu başlatır.
    private static void sureliModAc() {
        int karistirmaSayisi = aralikliSayiAl("Karistirma hamle sayisi (Orn: 5): ", 1, 50);
        int maxSure = aralikliSayiAl("Maksimum sure (saniye, Orn: 120): ", 10, 3600);
        SureliOyun oyun = new SureliOyun(yonetici.getAktifKullanici(), karistirmaSayisi, maxSure);

        OyunZamanlayici sayac = new OyunZamanlayici(oyun);
        sayac.start();
        oyunuOynat(oyun, sayac);
    }

    // Küp çözülene, süre dolana veya kullanıcı çıkana kadar hamleleri alıp sonucu kaydeder.
    private static void oyunuOynat(Oyun oyun, OyunZamanlayici sayac) {
        // Küpün hamle ve karıştırma işlemleri ilgili arayüzler üzerinden gerçekleştirilir.
        HamleYapilabilir hamleAraci = oyun.getKup();
        Karistirilabilir karistirmaAraci = oyun.getKup();

        System.out.println("\n" + oyun.toString());
        System.out.println("Karistirma: " + karistirmaAraci.sonKaristirmaAlgoritmasiniGetir());
        System.out.println("Hamle formati: [Yuz 1-6] [Dilim 1-6] [Yon U/D/R/L] (Orn: 2 3 U)");
        System.out.println("Komutlar: 'geri' (son hamleyi geri al), 'gecmis' (hamleleri goster), 'cik' (oyundan cik)");

        while (!hamleAraci.cozulduMu() && !oyun.sureDolduMu()) {
            KupCizici.kupuCiz(oyun.getKup());

            if (oyun instanceof SureliOyun) {
                SureliOyun sureli = (SureliOyun) oyun;
                System.out.println("Gecen Sure: " + oyun.gecenSureSaniye()
                        + " sn | Kalan Sure: " + sureli.kalanSureSaniye()
                        + " sn | Hamle: " + oyun.getKup().getHamleGecmisi().size());
            } else {
                System.out.println("Gecen Sure: " + oyun.gecenSureSaniye()
                        + " sn | Hamle: " + oyun.getKup().getHamleGecmisi().size());
            }

            System.out.print("Hamleniz: ");
            String hamleMetni = girdiAl.nextLine().trim();

            if (oyun.sureDolduMu()) {
                break;
            }

            if (hamleMetni.equalsIgnoreCase("cik")) {
                sayaciDurdurVeBekle(sayac);
                oyun.oyunuBitir();
                System.out.println("Oyun sonlandirildi.");
                System.out.println("Toplam oyun sayiniz: " + oyun.getOyuncu().getToplamOyunSayisi());
                return;
            }

            try {
                if (hamleMetni.equalsIgnoreCase("geri")) {
                    hamleAraci.hamleyiGeriAl();
                    System.out.println("Son hamle geri alindi.");
                } else if (hamleMetni.equalsIgnoreCase("gecmis")) {
                    List<String> gecmis = oyun.getKup().getHamleGecmisi();
                    if (gecmis.isEmpty()) {
                        System.out.println("Henuz hamle yapilmadi.");
                    } else {
                        System.out.println("Hamle gecmisi: " + gecmis);
                    }
                } else {
                    hamleAraci.hamleYap(hamleMetni);
                }
            } catch (GecersizHamleException hata) {
                System.out.println("Hata: " + hata.getMessage());
            } catch (Exception hata) {
                System.out.println("Hamle islenirken beklenmeyen hata: " + hata.getMessage());
            }
        }

        sayaciDurdurVeBekle(sayac);
        oyun.oyunuBitir();
        KupCizici.kupuCiz(oyun.getKup());

        if (oyun.isTamamlandiMi()) {
            int toplamHamle = oyun.getKup().getHamleGecmisi().size();
            long gecenSure = Math.max(1, oyun.gecenSureSaniye());
            double kazanilanPuan = oyun.getOyuncu().puanHesapla(toplamHamle, gecenSure);

            String sureMetni = (gecenSure >= 60)
                    ? PuanYardimcisi.sureyiYaz(gecenSure, true)
                    : PuanYardimcisi.sureyiYaz(gecenSure);
            System.out.println("Tebrikler! Kup cozuldu. Sure: " + sureMetni + " | Puaniniz: " + kazanilanPuan);

            // Turnuva oyuncusuysa kulüp bilgisini gösterir ve bonus çarpanını verime ekler.
            float verim;
            if (oyun.getOyuncu() instanceof TurnuvaOyuncusu) {
                TurnuvaOyuncusu turnuva = (TurnuvaOyuncusu) oyun.getOyuncu();
                verim = PuanYardimcisi.oranBul(toplamHamle, gecenSure, 1.5f * (float) turnuva.getBonusCarpani());
                System.out.println("Turnuva kulubu: " + turnuva.getKulupAdi());
            } else {
                verim = PuanYardimcisi.oranBul(toplamHamle, gecenSure);
            }

            byte seviye = PuanYardimcisi.seviyeBul(kazanilanPuan);
            System.out.printf("Verim: %.2f | %s%n", verim, PuanYardimcisi.seviyeBul(kazanilanPuan, seviye >= 3));

            if (PuanYardimcisi.bonusGunMu(oyun.getOyuncu().getToplamOyunSayisi())) {
                System.out.println("Kilometre tasi: " + oyun.getOyuncu().getToplamOyunSayisi() + ". oyununuzu tamamladiniz!");
            }

            CozumKaydi yeniKayit = new CozumKaydi(
                    oyun.getOyuncu().getKullaniciAdi(),
                    oyun.oyunModuAdi(),
                    toplamHamle,
                    gecenSure,
                    kazanilanPuan,
                    oyun.getBitisZamani()
            );
            Kaydedilebilir kaydedilecek = yeniKayit;
            if (kaydedilecek.gecerliKayitMi()) {
                yonetici.yeniSkorKaydet(yeniKayit);
                System.out.println("Kaydedilen ozet: " + kaydedilecek.kayitOzetiGetir());
            } else {
                System.out.println("Kayit kriterleri saglanmadigi icin skor tablosuna eklenmedi.");
            }
        } else {
            System.out.println("Sure doldu! Kup cozulemedi.");
        }
    }

    // Süreli oyun sayacını durdurur ve thread'in tamamen sonlanmasını en fazla 1 saniye bekler.
    private static void sayaciDurdurVeBekle(OyunZamanlayici sayac) {
        if (sayac == null) {
            return;
        }
        sayac.durdur();
        try {
            sayac.join(1000);
        } catch (InterruptedException kesilme) {
            Thread.currentThread().interrupt();
        }
    }

    // Skor listesini ve benzersiz kayıt/oyuncu sayılarını yazdırır.
    private static void skorTablosuYazdir(List<CozumKaydi> skorlar, String baslik) {
        System.out.println("\n=== " + baslik + " ===");
        if (yonetici.listeBoyutuGetir(skorlar) == 0) {
            System.out.println("Henuz kayitli skor bulunmuyor.");
            return;
        }
        // Aynı kabul edilen kayıtların tekrar sayılmasını önlemek için HashSet kullanılır.
        Set<CozumKaydi> benzersizKayitlar = new HashSet<>(skorlar);
        Set<String> farkliOyuncular = new HashSet<>();
        for (int i = 0; i < skorlar.size(); i++) {
            CozumKaydi k = skorlar.get(i);
            farkliOyuncular.add(k.getOyuncuAdi());
            System.out.println((i + 1) + ". " + k.kayitOzetiGetir());
        }
        System.out.println("Benzersiz kayit sayisi: " + benzersizKayitlar.size()
                + " | Farkli oyuncu sayisi: " + farkliOyuncular.size());
    }

    // En yüksek puana sahip üç kaydı ekrana getirir.
    private static void enIyiUcSkoruYazdir() {
        System.out.println("\n=== EN IYI 3 SKOR (PUANA GORE) ===");
        List<CozumKaydi> sirali = yonetici.puanaGoreSiraliSkorlar();
        if (yonetici.listeBoyutuGetir(sirali) == 0) {
            System.out.println("Henuz kayitli skor bulunmuyor.");
            return;
        }
        List<CozumKaydi> ilkUc = yonetici.ilkNKaydiGetir(sirali, 3);
        yonetici.listeyiYazdir(ilkUc);
    }

    // Kullanıcıdan yalnızca belirtilen alt ve üst sınır aralığında bir tam sayı alır.
    private static int aralikliSayiAl(String mesaj, int altSinir, int ustSinir) {
        while (true) {
            System.out.print(mesaj);
            try {
                int girilen = Integer.parseInt(girdiAl.nextLine().trim());
                if (girilen >= altSinir && girilen <= ustSinir) {
                    return girilen;
                }
                System.out.println("Lutfen " + altSinir + " ile " + ustSinir + " arasinda bir sayi girin.");
            } catch (NumberFormatException hata) {
                System.out.println("Gecersiz sayi girdiniz.");
            }
        }
    }

    // Oyunun amacını, hamle notasyonunu, yön mantığını ve puanlamayı ayrıntılı gösterir.
    private static void nasilOynanirYazdir() {
        System.out.println("\n================================================================");
        System.out.println("                    AKIL KUPU - NASIL OYNANIR?");
        System.out.println("================================================================");
        System.out.println();
        System.out.println("1) OYUNUN AMACI");
        System.out.println("   Karistirilmis 6 yuzlu (3x3) kupu hamlelerle dondurerek her");
        System.out.println("   yuzdeki 9 kareyi tek renk haline getirmektir.");
        System.out.println();
        System.out.println("2) YUZ NUMARALARI VE RENKLERI (ACIK SABLON)");
        System.out.println("   Ekranda kup su sekilde acilmis olarak gosterilir:");
        System.out.println();
        System.out.println("                     [1: UST (W)]");
        System.out.println("   [2: SOL (O)]  [3: ON (G)]  [4: SAG (R)]  [5: ARKA (B)]");
        System.out.println("                     [6: ALT (Y)]");
        System.out.println();
        System.out.println("   Renk kodlari: W = Beyaz | O = Turuncu | G = Yesil");
        System.out.println("                 R = Kirmizi | B = Mavi  | Y = Sari");
        System.out.println("   (Not: Bazi terminallerde O harfi mor/magenta tonunda gorunur.)");
        System.out.println();
        System.out.println("3) HAMLE FORMATI: [Yuz] [Dilim] [Yon]");
        System.out.println("   Her hamle arasinda bosluk olan 3 parcayla yazilir.");
        System.out.println("   Buyuk veya kucuk harf fark etmez (Orn: 3 4 r == 3 4 R).");
        System.out.println();
        System.out.println("   - Yuz (1-6): Hangi yuze bakarak hamle yaptiginiz.");
        System.out.println("   - Dilim (1-6):");
        System.out.println("       1, 2, 3 -> Dikey sutunlar (soldan saga)");
        System.out.println("       4, 5, 6 -> Yatay satirlar (yukaridan asagi)");
        System.out.println("   - Yon:");
        System.out.println("       Sutun (1-3) sectiyseniz -> U (Yukari) veya D (Asagi)");
        System.out.println("       Satir (4-6) sectiyseniz -> R (Sag)    veya L (Sol)");
        System.out.println();
        System.out.println("   Ornek yuz numaralandirmasi:");
        System.out.println("           1 2 3");
        System.out.println("         4 [ G G G ]");
        System.out.println("         5 [ G G G ]");
        System.out.println("         6 [ G G G ]");
        System.out.println();
        System.out.println("   Ornek hamleler:");
        System.out.println("     3 3 U -> 3. yuzun (ON) 3. sutununu (sag sutun) YUKARI cevirir.");
        System.out.println("     3 4 R -> 3. yuzun (ON) 4. satirini (ust satir) SAGA cevirir.");
        System.out.println("     2 2 D -> 2. yuzun (SOL) 2. sutununu (orta sutun) ASAGI cevirir.");
        System.out.println("     1 6 L -> 1. yuzun (UST) 6. satirini (alt satir) SOLA cevirir.");
        System.out.println();
        System.out.println("4) SAG, SOL, YUKARI, ASAGI NEYE GORE? (ONEMLI)");
        System.out.println("   Tum yonler SENIN EKRANA BAKIS ACINA goredir:");
        System.out.println("   - R (Sag)    -> Secilen satiri ekranda senin sagina kaydirir.");
        System.out.println("   - L (Sol)    -> Secilen satiri ekranda senin soluna kaydirir.");
        System.out.println("   - U (Yukari) -> Secilen sutunu ekranda yukari kaydirir.");
        System.out.println("   - D (Asagi)  -> Secilen sutunu ekranda asagi kaydirir.");
        System.out.println("   Kup 3: ON yuzu sana, 1: UST yuzu yukari bakiyormus gibi tutulur.");
        System.out.println("   Bu nedenle 2: SOL senin solun, 4: SAG senin sagindir.");
        System.out.println();
        System.out.println("5) OYUN MODLARI");
        System.out.println("   - Serbest Mod: Sure siniri yoktur (karistirma: 1-50 hamle).");
        System.out.println("   - Sureli Mod : Belirlenen sure bitmeden cozulmelidir");
        System.out.println("                  (karistirma: 1-50 hamle, sure: 10-3600 sn).");
        System.out.println();
        System.out.println("6) OYUN ICI KOMUTLAR");
        System.out.println("   - geri   : Son yaptiginiz hamleyi geri alir.");
        System.out.println("   - gecmis : O oyunda yaptiginiz tum hamleleri listeler.");
        System.out.println("   - cik    : Skoru kaydetmeden ana menuye doner.");
        System.out.println();
        System.out.println("7) PUANLAMA, BONUS VE SEVIYE");
        System.out.println("   - Hamle puani : 1000 - (hamle * 10)  [en az 100 puan]");
        System.out.println("   - Sure puani  : 500 - (sure * 2)     [en az 50 puan]");
        System.out.println("   - Turnuva oyuncusu puanlari 1.25x bonus carpani alir.");
        System.out.println("   - Seviye: 500 alti -> Seviye 1 | 500+ -> Seviye 3 | 800+ -> Seviye 5");
        System.out.println("   - Her 5 oyunda bir kilometre tasi bildirimi gosterilir.");
        System.out.println();
        System.out.println("8) KAYIT BILGISI");
        System.out.println("   - Skorlar 'data/skorlar.txt' dosyasina kalici kaydedilir");
        System.out.println("     ve arka planda otomatik yedeklenir.");
        System.out.println("   - Kullanici profilleri program acikken bellekte tutulur.");
        System.out.println("   - Ana menudeki seceneklerle skorlari puan, sure, hamle ve");
        System.out.println("     tarihe gore siralayabilir; istatistikleri inceleyebilirsiniz.");
        System.out.println("================================================================");
    }
}
