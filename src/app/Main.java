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

// Konsol menusunu, kullanici secimini ve oyun akisini yoneten ana sinif.
public class Main {
    private static Scanner girdiAl = new Scanner(System.in);
    private static OyunYoneticisi yonetici = OyunYoneticisi.getInstance();

    // Arka plan yedekleme thread'ini baslatir ve cikis secilene kadar ana menuyu calistirir.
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
                case "0":
                    // Cikmadan once son skorlari yedekleyip thread'in kapanmasini bekliyoruz.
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

    // Ilk acilista misafir veya kullanici girisi sorar; sonrasinda kayitli/yeni/misafir sectirir.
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

    // Kullanici adi ve turnuva bilgisini dogrulayarak yeni Oyuncu veya TurnuvaOyuncusu olusturur.
    private static void yeniKullaniciOlustur() {
        while (true) {
            try {
                System.out.print("Kullanici adinizi girin: ");
                String oyuncuAdi = girdiAl.nextLine().trim();

                // E veya H disinda hatali bir giris yapilirsa varsayilan oyuncu acmamak icin tekrar sorar.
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

    // Karistirma sayisini alip sure siniri olmayan serbest oyun modunu baslatir.
    private static void serbestModAc() {
        int karistirmaSayisi = aralikliSayiAl("Karistirma hamle sayisi (Orn: 5): ", 1, 50);
        SerbestOyun oyun = new SerbestOyun(yonetici.getAktifKullanici(), karistirmaSayisi);
        oyunuOynat(oyun, null);
    }

    // Karistirma sayisi ve sure sinirini alip zamanlayici thread'i ile sureli modu baslatir.
    private static void sureliModAc() {
        int karistirmaSayisi = aralikliSayiAl("Karistirma hamle sayisi (Orn: 5): ", 1, 50);
        int maxSure = aralikliSayiAl("Maksimum sure (saniye, Orn: 120): ", 10, 3600);
        SureliOyun oyun = new SureliOyun(yonetici.getAktifKullanici(), karistirmaSayisi, maxSure);

        OyunZamanlayici sayac = new OyunZamanlayici(oyun);
        sayac.start();
        oyunuOynat(oyun, sayac);
    }

    // Kup cozulene, sure dolana veya kullanici cikana kadar hamleleri alip sonucu kaydeder.
    private static void oyunuOynat(Oyun oyun, OyunZamanlayici sayac) {
        // Kup islemleri dogrudan arayuz (interface) turunden referanslarla yurutulur.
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

            // Turnuva oyuncusuysa kulup bilgisini gosterir ve bonus carpanini verime ekler.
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

    // Sureli oyun sayacini durdurur ve thread'in tamamen sonlanmasini en fazla 1 saniye bekler.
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

    // Skor listesini ve HashSet ile hesaplanan benzersiz kayit/oyuncu sayilarini yazdirir.
    private static void skorTablosuYazdir(List<CozumKaydi> skorlar, String baslik) {
        System.out.println("\n=== " + baslik + " ===");
        if (yonetici.listeBoyutuGetir(skorlar) == 0) {
            System.out.println("Henuz kayitli skor bulunmuyor.");
            return;
        }
        // CozumKaydi sinifindaki equals() ve hashCode() metotlari burada dogrudan kullanilir.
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

    // Iki generic metodu (ilkNKaydiGetir ve listeyiYazdir) kullanarak en iyi 3 skoru gosterir.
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

    // Kullanicidan yalnizca belirtilen alt ve ust sinir araliginda bir tam sayi alir.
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
}