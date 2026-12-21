package service;

import exception.DosyaIslemException;
import model.CozumKaydi;
import model.Kullanici;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// oyun akisini, kullanicilari ve skorlari tek yerden yoneten singleton sinif
public class OyunYoneticisi {
    private static OyunYoneticisi tekYonetici;

    private VeriDeposu<CozumKaydi> kayitDeposu;
    private List<Kullanici> oyuncuListesi;
    private DosyaYoneticisi dosyaIsleyici;
    private Kullanici seciliKullanici;

    // disaridan new ile baska ornek acilmasin diye private yaptik
    private OyunYoneticisi() {
        this.kayitDeposu = new VeriDeposu<>();
        this.oyuncuListesi = new ArrayList<>();
        this.dosyaIsleyici = new DosyaYoneticisi("skorlar.txt");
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
                kayitDeposu.ekle(okunanKayitlar.get(sira));
                sira++;
            }
        } catch (DosyaIslemException hata) {
            System.out.println("Eski skorlar yuklenemedi: " + hata.getMessage());
        }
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

    // yeni skoru hem depoya ekler hem de dosyayi gunceller
    public synchronized void yeniSkorKaydet(CozumKaydi yeniKayit) {
        kayitDeposu.ekle(yeniKayit);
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

    public Kullanici getAktifKullanici() {
        return seciliKullanici;
    }

    public VeriDeposu<CozumKaydi> getSkorDeposu() {
        return kayitDeposu;
    }

    public DosyaYoneticisi getDosyaYoneticisi() {
        return dosyaIsleyici;
    }
}
