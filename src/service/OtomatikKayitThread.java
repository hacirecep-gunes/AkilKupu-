package service;

import exception.DosyaIslemException;
import model.CozumKaydi;
import java.util.List;

// oyun oynanirken belirli araliklarla skorlari yedekleyen thread sinifi
public class OtomatikKayitThread implements Runnable {
    private DosyaYoneticisi dosyaIsleyici;
    private VeriDeposu<CozumKaydi> kayitDeposu;
    private volatile boolean calismaDurumu;

    public OtomatikKayitThread(DosyaYoneticisi dosyaIsleyici, VeriDeposu<CozumKaydi> kayitDeposu) {
        this.dosyaIsleyici = dosyaIsleyici;
        this.kayitDeposu = kayitDeposu;
        this.calismaDurumu = true;
    }

    @Override
    public void run() {
        while (calismaDurumu) {
            try {
                // 30 saniye bekleyip yedekleme yapiyoruz
                Thread.sleep(30000);
                yedekle();
            } catch (InterruptedException kesilme) {
                // program kapanirken thread uyandirilirsa donguden cik
                calismaDurumu = false;
            }
        }
    }

    // ayni anda dosyaya yazma cakismasi olmasin diye synchronized kullandik
    public synchronized void yedekle() {
        try {
            List<CozumKaydi> guncelListe = kayitDeposu.tumunuGetir();
            dosyaIsleyici.kayitlariYaz(guncelListe);
        } catch (DosyaIslemException hata) {
            System.out.println("Yedekleme sirasinda hata oldu: " + hata.getMessage());
        }
    }

    // cikis yapildiginda donguyu guvenli sekilde sonlandirir
    public void durdur() {
        this.calismaDurumu = false;
    }
}
