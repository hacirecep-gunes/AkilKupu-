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
import util.PuanYardimcisi;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

// konsol menusunu ve oyun akisini yoneten sinif
public class Main {
    private static Scanner girdiAl = new Scanner(System.in);
    private static OyunYoneticisi yonetici = OyunYoneticisi.getInstance();

    public static void main(String[] args) {
        // arkada skorlari yedekleyen thread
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
            System.out.println("5. Kullanici Istatistikleri");
            System.out.println("6. Son 7 Gunun Ozeti");
            System.out.println("7. Son Skor Kaydini Sil");
            System.out.println("8. Kullanici Degistir");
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
                    yonetici.kullaniciIstatistikleriniYazdir();
                    break;
                case "6":
                    yonetici.sonYediGunOzeti();
                    break;
                case "7":
                    if (yonetici.sonKaydiSil()) {
                        System.out.println("Son skor kaydi silindi.");
                    } else {
                        System.out.println("Silinecek kayit bulunamadi.");
                    }
                    break;
                case "8":
                    kullaniciSec();
                    break;
                case "0":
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
    }

    private static void kullaniciSec() {
        List<Kullanici> kayitlilar = yonetici.getOyuncuListesi();

        // program ilk acildiginda kayitli yoksa misafir mi kullanici mi diye sor
        if (kayitlilar.isEmpty()) {
            System.out.println("\n1. Misafir olarak gir");
            System.out.println("2. Kullanici girisi");
            System.out.print("Seciminiz: ");
            String girisTipi = girdiAl.nextLine().trim();

            if (girisTipi.equals("1")) {
                yonetici.kullaniciEkleVeSec(new Oyuncu("Misafir"));
                System.out.println("Misafir olarak giris yapildi.");
            } else {
                yeniKullaniciOlustur();
            }
            return;
        }

        // sonradan kullanici degistir deyince cikacak menu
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

    private static void yeniKullaniciOlustur() {
        System.out.print("Kullanici adinizi girin: ");
        String oyuncuAdi = girdiAl.nextLine().trim();
        while (oyuncuAdi.length() == 0) {
            System.out.print("Bos birakilamaz, tekrar girin: ");
            oyuncuAdi = girdiAl.nextLine().trim();
        }

        System.out.print("Turnuva oyuncusu musunuz? (E/H): ");
        String cevap = girdiAl.nextLine().trim().toUpperCase();

        Kullanici yeniKullanici;
        if (cevap.equals("E")) {
            System.out.print("Kulup adinizi girin: ");
            String kulupAdi = girdiAl.nextLine().trim();
            if (kulupAdi.length() == 0) {
                kulupAdi = "Bagimsiz";
            }
            yeniKullanici = new TurnuvaOyuncusu(oyuncuAdi, kulupAdi);
        } else {
            yeniKullanici = new Oyuncu(oyuncuAdi);
        }
        yonetici.kullaniciEkleVeSec(yeniKullanici);
    }

    private static void serbestModAc() {
        int karistirmaSayisi = aralikliSayiAl("Karistirma hamle sayisi (Orn: 5): ", 1, 50);
        SerbestOyun oyun = new SerbestOyun(yonetici.getAktifKullanici(), karistirmaSayisi);
        oyunuOynat(oyun, null);
    }

    private static void sureliModAc() {
        int karistirmaSayisi = aralikliSayiAl("Karistirma hamle sayisi (Orn: 5): ", 1, 50);
        int maxSure = aralikliSayiAl("Maksimum sure (saniye, Orn: 120): ", 10, 3600);
        SureliOyun oyun = new SureliOyun(yonetici.getAktifKullanici(), karistirmaSayisi, maxSure);

        OyunZamanlayici sayac = new OyunZamanlayici(oyun);
        sayac.start();
        oyunuOynat(oyun, sayac);
    }

    private static void oyunuOynat(Oyun oyun, OyunZamanlayici sayac) {
        System.out.println("\nMod: " + oyun.oyunModuAdi());
        System.out.println("Karistirma: " + oyun.getKup().sonKaristirmaAlgoritmasiniGetir());
        System.out.println("Hamle formati: [Yuz 1-6] [Dilim 1-6] [Yon U/D/R/L] (Orn: 2 3 U)");
        System.out.println("Komutlar: 'geri' (son hamleyi geri al), 'cik' (oyundan cik)");

        while (!oyun.getKup().cozulduMu() && !oyun.sureDolduMu()) {
            KupCizici.kupuCiz(oyun.getKup());
            System.out.println("Gecen Sure: " + oyun.gecenSureSaniye() + " sn | Hamle: " + oyun.getKup().getHamleGecmisi().size());
            System.out.print("Hamleniz: ");
            String hamleMetni = girdiAl.nextLine().trim();

            if (oyun.sureDolduMu()) {
                break;
            }

            if (hamleMetni.equalsIgnoreCase("cik")) {
                System.out.println("Oyundan cikildi.");
                if (sayac != null) {
                    sayac.durdur();
                }
                return;
            }

            try {
                if (hamleMetni.equalsIgnoreCase("geri")) {
                    oyun.getKup().hamleyiGeriAl();
                    System.out.println("Son hamle geri alindi.");
                } else {
                    oyun.getKup().hamleYap(hamleMetni);
                }
            } catch (GecersizHamleException hata) {
                System.out.println("Hata: " + hata.getMessage());
            }
        }

        if (sayac != null) {
            sayac.durdur();
        }
        oyun.oyunuBitir();
        KupCizici.kupuCiz(oyun.getKup());

        if (oyun.isTamamlandiMi()) {
            int toplamHamle = oyun.getKup().getHamleGecmisi().size();
            long gecenSure = Math.max(1, oyun.gecenSureSaniye());
            double kazanilanPuan = oyun.getOyuncu().puanHesapla(toplamHamle, gecenSure);

            System.out.println("Tebrikler! Kup cozuldu. Puaniniz: " + kazanilanPuan);

            float verim = PuanYardimcisi.oranBul(toplamHamle, gecenSure);
            byte seviye = PuanYardimcisi.seviyeBul(kazanilanPuan);
            System.out.printf("Verim: %.2f | Seviye: %d\n", verim, seviye);

            // turnuva oyuncusuysa kulup bilgisini goster (instanceof + downcasting)
            if (oyun.getOyuncu() instanceof TurnuvaOyuncusu) {
                TurnuvaOyuncusu turnuva = (TurnuvaOyuncusu) oyun.getOyuncu();
                System.out.println("Turnuva kulubu: " + turnuva.getKulupAdi());
            }

            CozumKaydi yeniKayit = new CozumKaydi(
                    oyun.getOyuncu().getKullaniciAdi(),
                    oyun.oyunModuAdi(),
                    toplamHamle,
                    gecenSure,
                    kazanilanPuan,
                    LocalDateTime.now()
            );
            yonetici.yeniSkorKaydet(yeniKayit);
        } else {
            System.out.println("Sure doldu! Kup cozulemedi.");
        }
    }

    private static void skorTablosuYazdir(List<CozumKaydi> skorlar, String baslik) {
        System.out.println("\n=== " + baslik + " ===");
        if (yonetici.listeBoyutuGetir(skorlar) == 0) {
            System.out.println("Henuz kayitli skor bulunmuyor.");
            return;
        }
        Set<String> farkliOyuncular = new HashSet<>();
        int sira = 0;
        while (sira < skorlar.size()) {
            CozumKaydi k = skorlar.get(sira);
            farkliOyuncular.add(k.getOyuncuAdi());
            System.out.println((sira + 1) + ". " + k.kayitOzetiGetir());
            sira++;
        }
        System.out.println("Toplam farkli oyuncu sayisi: " + farkliOyuncular.size());
    }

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
