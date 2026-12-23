package service;

import exception.DosyaIslemException;
import model.CozumKaydi;
import java.util.List;

// Oyun açıkken belirli aralıklarla skorları arka planda dosyaya yedekleyen thread görevi.
public class OtomatikKayitThread implements Runnable {
    // Kilit olarak kullanılan referansların sonradan değişmemesi için final yapıldı.
    private final DosyaYoneticisi dosyaIsleyici;
    private final VeriDeposu<CozumKaydi> kayitDeposu;
    private volatile boolean calismaDurumu;

    public OtomatikKayitThread(DosyaYoneticisi dosyaIsleyici, VeriDeposu<CozumKaydi> kayitDeposu) {
        this.dosyaIsleyici = dosyaIsleyici;
        this.kayitDeposu = kayitDeposu;
        this.calismaDurumu = true;
    }

    // Thread durdurulana kadar 30 saniyede bir yedekleme yapar.
    @Override
    public void run() {
        while (calismaDurumu) {
            try {
                Thread.sleep(30000);
                yedekle();
            } catch (InterruptedException kesilme) {
                // Program kapanırken interrupt gönderildiğinde döngüyü sonlandırır.
                calismaDurumu = false;
            }
        }
    }

    // Liste kopyalama ve dosyaya yazma aynı kilit altında yapılır;
    // böylece eski bir kopyanın yeni yazılan skoru ezmesi engellenir.
    public synchronized void yedekle() {
        synchronized (kayitDeposu) {
            try {
                List<CozumKaydi> guncelListe = kayitDeposu.tumunuGetir();
                dosyaIsleyici.kayitlariYaz(guncelListe);
            } catch (DosyaIslemException hata) {
                System.out.println("Yedekleme sirasinda hata oldu: " + hata.getMessage());
            }
        }
    }

    // Döngünün güvenli şekilde bitmesi için çalışma bayrağını kapatır.
    public void durdur() {
        this.calismaDurumu = false;
    }
}
