package service;

import exception.DosyaIslemException;
import model.CozumKaydi;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// oyun skorlarini metin belgesinde saklamak ve geri getirmek icin
public class DosyaYoneticisi {
    private String hedefYol;

    public DosyaYoneticisi(String hedefYol) {
        this.hedefYol = hedefYol;
    }

    // thread cakismasi olmasin diye synchronized ekledik
    public synchronized void kayitlariYaz(List<CozumKaydi> skorListesi) throws DosyaIslemException {
        BufferedWriter dosyaYazici = null;
        try {
            dosyaYazici = new BufferedWriter(new FileWriter(hedefYol));
            int sira = 0;
            while (sira < skorListesi.size()) {
                CozumKaydi tekKayit = skorListesi.get(sira);
                // sadece kurallara uyan gecerli kayitlari yaz
                if (tekKayit.gecerliKayitMi()) {
                    dosyaYazici.write(tekKayit.dosyaFormatinaCevir());
                    dosyaYazici.newLine();
                }
                sira++;
            }
        } catch (IOException hata) {
            throw new DosyaIslemException("Skor dosyasi yazilirken sorun cikti: " + hata.getMessage());
        } finally {
            // is bitince dosyayi kapatmayi unutmuyoruz
            if (dosyaYazici != null) {
                try {
                    dosyaYazici.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    // program acildiginda onceden kaydedilmis skorlari okur
    public synchronized List<CozumKaydi> kayitlariOku() throws DosyaIslemException {
        List<CozumKaydi> bulunanSkorlar = new ArrayList<>();
        File kayitDosyasi = new File(hedefYol);

        // ilk defa calisiyorsa dosya olmayabilir, bos liste don
        if (!kayitDosyasi.exists()) {
            return bulunanSkorlar;
        }

        BufferedReader satirOkuyucu = null;
        try {
            satirOkuyucu = new BufferedReader(new FileReader(kayitDosyasi));
            String okunanSatir = satirOkuyucu.readLine();
            while (okunanSatir != null) {
                String temizSatir = okunanSatir.trim();
                // bos satir denk gelirse nesneye cevirmeye calisma
                if (temizSatir.length() > 0) {
                    CozumKaydi skor = CozumKaydi.dosyadanOku(temizSatir);
                    if (skor != null) {
                        bulunanSkorlar.add(skor);
                    }
                }
                okunanSatir = satirOkuyucu.readLine();
            }
        } catch (IOException hata) {
            throw new DosyaIslemException("Eski skorlar okunurken sorun cikti: " + hata.getMessage());
        } finally {
            if (satirOkuyucu != null) {
                try {
                    satirOkuyucu.close();
                } catch (IOException ignored) {
                }
            }
        }

        return bulunanSkorlar;
    }
}
