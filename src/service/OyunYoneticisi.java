package service;

import exception.DosyaIslemException;
import model.CozumKaydi;
import model.Kullanici;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Oyun akışını, kullanıcı listesini ve skorları tek merkezden yöneten Singleton sınıfı.
public class OyunYoneticisi {
    private static OyunYoneticisi tekYonetici;

    // Kilit olarak da kullanılan depo ve dosya yardımcısı değişmesin diye final yapıldı.
    private final VeriDeposu<CozumKaydi> kayitDeposu;
    private final DosyaYoneticisi dosyaIsleyici;
    private List<Kullanici> oyuncuListesi;
    private Kullanici seciliKullanici;
    // Kullanıcı adına göre skorları gruplamak için iç içe koleksiyon yapısı.
    private Map<String, List<CozumKaydi>> kullaniciSkorHaritasi;

    // Dışarıdan new ile ikinci bir örnek açılmasını engellemek için private yapıldı (Singleton).
    private OyunYoneticisi() {
        this.kayitDeposu = new VeriDeposu<>();
        this.oyuncuListesi = new ArrayList<>();
        this.kullaniciSkorHaritasi = new HashMap<>();

        // İşletim sistemine uygun göreli dosya yolu oluşturur (data/skorlar.txt).
        File veriKlasoru = new File("data");
        if (!veriKlasoru.exists()) {
            veriKlasoru.mkdirs();
        }
        String dosyaYolu = "data" + File.separator + "skorlar.txt";
        this.dosyaIsleyici = new DosyaYoneticisi(dosyaYolu);

        eskiSkorlariYukle();
    }

    // Uygulama boyunca yalnızca tek bir OyunYoneticisi örneği döndürür.
    public static synchronized OyunYoneticisi getInstance() {
        if (tekYonetici == null) {
            tekYonetici = new OyunYoneticisi();
        }
        return tekYonetici;
    }

    // Açılışta dosyadaki eski skorları okuyup yalnızca geçerli olanları depo ve haritaya yükler.
    private void eskiSkorlariYukle() {
        try {
            List<CozumKaydi> okunanKayitlar = dosyaIsleyici.kayitlariOku();
            for (int i = 0; i < okunanKayitlar.size(); i++) {
                CozumKaydi kayit = okunanKayitlar.get(i);
                if (kayit != null && kayit.gecerliKayitMi()) {
                    kayitDeposu.ekle(kayit);
                    haritayaSkorEkle(kayit);
                }
            }
        } catch (DosyaIslemException hata) {
            System.out.println("Eski skorlar yuklenemedi: " + hata.getMessage());
        } catch (Exception hata) {
            // Dosya satırında bozuk sayı veya tarih biçimi varsa programın çökmesini önler.
            System.out.println("Skor dosyasi okunurken beklenmeyen hata: " + hata.getMessage());
        }
    }

    // Verilen skoru ilgili kullanıcının haritadaki listesine ekler.
    private void haritayaSkorEkle(CozumKaydi kayit) {
        String ad = kayit.getOyuncuAdi();
        if (!kullaniciSkorHaritasi.containsKey(ad)) {
            kullaniciSkorHaritasi.put(ad, new ArrayList<>());
        }
        kullaniciSkorHaritasi.get(ad).add(kayit);
    }

    // Silinen kaydı istatistik haritasından da çıkararak depo ile haritayı uyumlu tutar.
    private void haritadanSkorSil(CozumKaydi silinecek) {
        String ad = silinecek.getOyuncuAdi();
        List<CozumKaydi> liste = kullaniciSkorHaritasi.get(ad);
        if (liste == null) {
            return;
        }
        // Son eklenen kayıt silindiği için sondan geriye doğru aranır.
        for (int i = liste.size() - 1; i >= 0; i--) {
            if (liste.get(i).equals(silinecek)) {
                liste.remove(i);
                break;
            }
        }
        // Kullanıcının hiç skoru kalmadıysa haritada boş liste tutmamak için anahtar da silinir.
        if (liste.isEmpty()) {
            kullaniciSkorHaritasi.remove(ad);
        }
    }

    // ID eşleşirse mevcut kullanıcıyı seçer; aynı adla tekrar gelindiyse kopya açmadan yönetir.
    public synchronized void kullaniciEkleVeSec(Kullanici gelenKullanici) {
        if (gelenKullanici == null) {
            return;
        }
        for (int i = 0; i < oyuncuListesi.size(); i++) {
            Kullanici mevcut = oyuncuListesi.get(i);
            if (mevcut.equals(gelenKullanici)) {
                this.seciliKullanici = mevcut;
                return;
            }
            if (mevcut.getKullaniciAdi().equalsIgnoreCase(gelenKullanici.getKullaniciAdi())) {
                if (mevcut.getClass() == gelenKullanici.getClass()) {
                    // Aynı ad ve aynı türle yeniden girildiğinde mevcut nesne ve istatistikleri korunur.
                    this.seciliKullanici = mevcut;
                } else {
                    // Aynı adla farklı tür (ör. Oyuncu -> TurnuvaOyuncusu) gelirse listede güncellenir.
                    gelenKullanici.setToplamOyunSayisi(mevcut.getToplamOyunSayisi());
                    oyuncuListesi.set(i, gelenKullanici);
                    this.seciliKullanici = gelenKullanici;
                }
                return;
            }
        }
        oyuncuListesi.add(gelenKullanici);
        this.seciliKullanici = gelenKullanici;
    }

    // Yeni geçerli skoru depo, harita ve dosyaya aynı kilit altında güvenli şekilde kaydeder.
    public synchronized void yeniSkorKaydet(CozumKaydi yeniKayit) {
        if (yeniKayit == null || !yeniKayit.gecerliKayitMi()) {
            return;
        }
        synchronized (kayitDeposu) {
            kayitDeposu.ekle(yeniKayit);
            haritayaSkorEkle(yeniKayit);
            try {
                dosyaIsleyici.kayitlariYaz(kayitDeposu.tumunuGetir());
            } catch (DosyaIslemException hata) {
                System.out.println("Skor kaydedilirken hata olustu: " + hata.getMessage());
            }
        }
    }

    // Skorları doğal sıralamaya (Comparable - yüksek puan önce) göre döndürür.
    public List<CozumKaydi> puanaGoreSiraliSkorlar() {
        List<CozumKaydi> sirali = kayitDeposu.tumunuGetir();
        Collections.sort(sirali);
        return sirali;
    }

    // Skorları en kısa süreden en uzuna doğru (Comparator) sıralar.
    public List<CozumKaydi> sureyeGoreSiraliSkorlar() {
        List<CozumKaydi> sirali = kayitDeposu.tumunuGetir();
        sirali.sort(CozumKaydi.sureyeGoreSirala());
        return sirali;
    }

    // Skorları en az hamle sayısından en fazlaya doğru (Comparator) sıralar.
    public List<CozumKaydi> hamleyeGoreSiraliSkorlar() {
        List<CozumKaydi> sirali = kayitDeposu.tumunuGetir();
        sirali.sort(CozumKaydi.hamleyeGoreSirala());
        return sirali;
    }

    // Anonim iç sınıf Comparator ile skorları en yeni tarihten en eskiye doğru sıralar.
    public List<CozumKaydi> tariheGoreSiraliSkorlar() {
        List<CozumKaydi> sirali = kayitDeposu.tumunuGetir();
        sirali.sort(new Comparator<CozumKaydi>() {
            @Override
            public int compare(CozumKaydi ilk, CozumKaydi ikinci) {
                if (ilk.getTarihSaat() == null && ikinci.getTarihSaat() == null) return 0;
                if (ilk.getTarihSaat() == null) return 1;
                if (ikinci.getTarihSaat() == null) return -1;
                return ikinci.getTarihSaat().compareTo(ilk.getTarihSaat());
            }
        });
        return sirali;
    }

    // entrySet ile her kullanıcının toplam kayıtlı çözüm sayısını yazdırır.
    public synchronized void kullaniciIstatistikleriniYazdir() {
        if (kullaniciSkorHaritasi.isEmpty()) {
            System.out.println("Henuz istatistik olusmadi.");
            return;
        }
        for (Map.Entry<String, List<CozumKaydi>> girdi : kullaniciSkorHaritasi.entrySet()) {
            System.out.println(girdi.getKey() + " -> Toplam cozum: " + girdi.getValue().size());
        }
    }

    // Tarih çıkarma (minusDays), karşılaştırma (isAfter) ve formatlama ile son 7 günün özetini verir.
    public void sonYediGunOzeti() {
        LocalDateTime simdi = LocalDateTime.now();
        LocalDateTime birHaftaOnce = simdi.minusDays(7);
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

        int sayac = 0;
        List<CozumKaydi> tumu = kayitDeposu.tumunuGetir();
        for (CozumKaydi k : tumu) {
            if (k.getTarihSaat() != null && k.getTarihSaat().isAfter(birHaftaOnce)) {
                sayac++;
            }
        }
        System.out.println("Son 7 gun (" + birHaftaOnce.format(format) + " sonrasi) cozum sayisi: " + sayac);
    }

    // Wildcard (?) kullanımı: herhangi bir tipteki listenin eleman sayısını döndürür.
    public int listeBoyutuGetir(List<?> liste) {
        return liste == null ? 0 : liste.size();
    }

    // Generic metot 1: verilen listedeki tüm elemanları konsola yazdırır.
    public <T> void listeyiYazdir(List<T> liste) {
        for (T eleman : liste) {
            System.out.println(eleman);
        }
    }

    // Generic metot 2: verilen listenin en fazla ilk N elemanını yeni bir liste olarak döndürür.
    public <T> List<T> ilkNKaydiGetir(List<T> liste, int adet) {
        List<T> sonuc = new ArrayList<>();
        if (liste == null || adet <= 0) {
            return sonuc;
        }
        int sinir = Math.min(adet, liste.size());
        for (int i = 0; i < sinir; i++) {
            sonuc.add(liste.get(i));
        }
        return sonuc;
    }

    // Son eklenen skoru depo, harita ve dosyadan aynı kilit altında güvenli şekilde siler.
    public synchronized boolean sonKaydiSil() {
        synchronized (kayitDeposu) {
            CozumKaydi silinecek = kayitDeposu.sonElemaniSil();
            if (silinecek == null) {
                return false;
            }
            haritadanSkorSil(silinecek);
            try {
                dosyaIsleyici.kayitlariYaz(kayitDeposu.tumunuGetir());
            } catch (DosyaIslemException hata) {
                System.out.println("Silme sonrasi dosya guncellenemedi: " + hata.getMessage());
            } catch (Exception hata) {
                System.out.println("Silme sirasinda beklenmeyen hata: " + hata.getMessage());
            }
            return true;
        }
    }

    public synchronized Kullanici getAktifKullanici() {
        return seciliKullanici;
    }

    // Dışarıdan doğrudan listeye müdahale edilmemesi için kopya liste döndürür.
    public synchronized List<Kullanici> getOyuncuListesi() {
        return new ArrayList<>(oyuncuListesi);
    }

    public VeriDeposu<CozumKaydi> getSkorDeposu() {
        return kayitDeposu;
    }

    public DosyaYoneticisi getDosyaYoneticisi() {
        return dosyaIsleyici;
    }
}
