package service;

import exception.DosyaIslemException;
import model.CozumKaydi;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// skorlari dosyaya yazip okumak icin
public class DosyaYoneticisi {
    private String hedefYol;

    public DosyaYoneticisi(String hedefYol) {
        this.hedefYol = hedefYol;
    }

    public synchronized void kayitlariYaz(List<CozumKaydi> skorListesi) throws DosyaIslemException {
        BufferedWriter dosyaYazici = null;
        try {
            dosyaYazici = new BufferedWriter(new FileWriter(hedefYol));
            int sira = 0;
            while (sira < skorListesi.size()) {
                CozumKaydi tekKayit = skorListesi.get(sira);
                sira++;
                if (!tekKayit.gecerliKayitMi()) {
                    continue;
                }
                dosyaYazici.write(tekKayit.dosyaFormatinaCevir());
                dosyaYazici.newLine();
            }
        } catch (IOException hata) {
            throw new DosyaIslemException("Dosya yazilamadi: " + hata.getMessage());
        } finally {
            if (dosyaYazici != null) {
                try {
                    dosyaYazici.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    // Dosyadaki kayıtları okuyarak belleğe aktarır.
    public synchronized List<CozumKaydi> kayitlariOku() throws DosyaIslemException {
        List<CozumKaydi> bulunanSkorlar = new ArrayList<>();
        File kayitDosyasi = new File(hedefYol);

        if (!kayitDosyasi.exists()) {
            return bulunanSkorlar;
        }

        try (Scanner dosyaOkuyucu = new Scanner(kayitDosyasi)) {
            while (dosyaOkuyucu.hasNextLine()) {
                String temizSatir = dosyaOkuyucu.nextLine().trim();
                if (temizSatir.length() == 0) {
                    continue;
                }
                CozumKaydi skor = CozumKaydi.dosyadanOku(temizSatir);
                if (skor != null) {
                    bulunanSkorlar.add(skor);
                }
            }
        } catch (IOException hata) {
            throw new DosyaIslemException("Eski skorlar okunamadi: " + hata.getMessage());
        }

        return bulunanSkorlar;
    }
}
