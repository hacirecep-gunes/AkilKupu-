package service;

import exception.DosyaIslemException;
import model.CozumKaydi;
import model.Kullanici;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// oyun akisini, kullanicilari ve skorlari tek yerden yoneten singleton sinif
public class OyunYoneticisi {
    private static OyunYoneticisi tekYonetici;

    private VeriDeposu<CozumKaydi> kayitDeposu;
    private List<Kullanici> oyuncuListesi;
    private DosyaYoneticisi dosyaIsleyici;
    private Kullanici seciliKullanici;
    // kullanici adina gore skorlari gruplamak icin ic ice koleksiyon
    private Map<String, List<CozumKaydi>> kullaniciSkorHaritasi;

    // disaridan new ile baska ornek acilmasin diye private yaptik
    private OyunYoneticisi() {
        this.kayitDeposu = new VeriDeposu<>();
        this.oyuncuListesi = new ArrayList<>();
        this.kullaniciSkorHaritasi = new HashMap<>();

        // platform bagimsiz dosya yolu (data/skorlar.txt)
        File veriKlasoru = new File("data");
        if (!veriKlasoru.exists()) {
            veriKlasoru.mkdirs();
        }
        String dosyaYolu = "data" + File.separator + "skorlar.txt";
        this.dosyaIsleyici = new DosyaYoneticisi(dosyaYolu);

        eskiSkorlariYukle();
    }

    // uygulama boyunca sadece tek bir yonetici dondurur
    public static synchronized OyunYoneticisi getInstance() {
        if (tekYonetici == null) {
            tekYonetici = new OyunYoneticisi();
        }
        return tekYonetici;
    }

    // ilk acilista varsa onceki skorlari dosyadan okur
    private void eskiSkorlariYukle() {
        try {
            List<CozumKaydi> okunanKayitlar = dosyaIsleyici.kayitlariOku();
            int sira = 0;
            while (sira < okunanKayitlar.size()) {
                CozumKaydi kayit = okunanKayitlar.get(sira);
                kayitDeposu.ekle(kayit);
                haritayaSkorEkle(kayit);
                sira++;
            }
        } catch (DosyaIslemException hata) {
            System.out.println("Eski skorlar yuklenemedi: " + hata.getMessage());
        }
    }

    // ic ice map yapisina yeni skoru ekler
    private void haritayaSkorEkle(CozumKaydi kayit) {
        String ad = kayit.getOyuncuAdi();
        if (!kullaniciSkorHaritasi.containsKey(ad)) {
            kullaniciSkorHaritasi.put(ad, new ArrayList<>());
        }
        kullaniciSkorHaritasi.get(ad).add(kayit);
    }

    // oyuncu zaten listedeyse onu secer, yoksa yeni ekler
    public void kullaniciEkleVeSec(Kullanici gelenKullanici) {
        int sira = 0;
        while (sira < oyuncuListesi.size()) {
            Kullanici mevcut = oyuncuListesi.get(sira);
            if (mevcut.equals(gelenKullanici)) {
                this.seciliKullanici = mevcut;
                return;
            }
            sira++;
        }
        oyuncuListesi.add(gelenKullanici);
        this.seciliKullanici = gelenKullanici;
    }

    // yeni skoru hem depoya hem map'e ekler ve dosyayi gunceller
    public synchronized void yeniSkorKaydet(CozumKaydi yeniKayit) {
        kayitDeposu.ekle(yeniKayit);
        haritayaSkorEkle(yeniKayit);
        try {
            dosyaIsleyici.kayitlariYaz(kayitDeposu.tumunuGetir());
        } catch (DosyaIslemException hata) {
            System.out.println("Skor kaydedilirken hata olustu: " + hata.getMessage());
        }
    }

    // puan siralamasi (Comparable)
    public List<CozumKaydi> puanaGoreSiraliSkorlar() {
        List<CozumKaydi> sirali = kayitDeposu.tumunuGetir();
        Collections.sort(sirali);
        return sirali;
    }

    // sure siralamasi (Comparator)
    public List<CozumKaydi> sureyeGoreSiraliSkorlar() {
        List<CozumKaydi> sirali = kayitDeposu.tumunuGetir();
        sirali.sort(CozumKaydi.sureyeGoreSirala());
        return sirali;
    }

    // entrySet ile kullanici bazli oyun sayilarini yazdirir
    public void kullaniciIstatistikleriniYazdir() {
        if (kullaniciSkorHaritasi.isEmpty()) {
            System.out.println("Henuz istatistik olusmadi.");
            return;
        }
        for (Map.Entry<String, List<CozumKaydi>> girdi : kullaniciSkorHaritasi.entrySet()) {
            System.out.println(girdi.getKey() + " -> Toplam cozum: " + girdi.getValue().size());
        }
    }

    // tarih karsilastirma (isAfter), hesaplama (minusDays) ve formatlama ornegi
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

    // wildcard (?) ornegi: herhangi bir listenin eleman sayisini dondurur
    public int listeBoyutuGetir(List<?> liste) {
        return liste == null ? 0 : liste.size();
    }

    // generic metot ornegi: herhangi bir tipteki listeyi konsola basar
    public <T> void listeyiYazdir(List<T> liste) {
        for (T eleman : liste) {
            System.out.println(eleman);
        }
    }

    // son kaydi silmek icin ornek metot
    public boolean sonKaydiSil() {
        List<CozumKaydi> tumu = kayitDeposu.tumunuGetir();
        if (tumu.isEmpty()) {
            return false;
        }
        CozumKaydi silinecek = tumu.get(tumu.size() - 1);
        kayitDeposu.sil(silinecek);
        try {
            dosyaIsleyici.kayitlariYaz(kayitDeposu.tumunuGetir());
        } catch (DosyaIslemException hata) {
            System.out.println("Silme sonrasi dosya guncellenemedi: " + hata.getMessage());
        }
        return true;
    }

    public Kullanici getAktifKullanici() {
        return seciliKullanici;
    }

    public List<Kullanici> getOyuncuListesi() {
        return oyuncuListesi;
    }

    public VeriDeposu<CozumKaydi> getSkorDeposu() {
        return kayitDeposu;
    }

    public DosyaYoneticisi getDosyaYoneticisi() {
        return dosyaIsleyici;
    }
}
