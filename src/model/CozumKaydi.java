package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Objects;

// Tamamlanan oyunların skor, süre ve tarih bilgilerini tutan kayıt sınıfı
public class CozumKaydi implements Kaydedilebilir, Comparable<CozumKaydi> {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String oyuncuAdi;
    private final String oyunModu;
    private final int hamleSayisi;
    private final long sureSaniye;
    private final double puan;
    private final LocalDateTime tarihSaat;

    public CozumKaydi(String oyuncuAdi, String oyunModu, int hamleSayisi, long sureSaniye, double puan, LocalDateTime tarihSaat) {
        this.oyuncuAdi = oyuncuAdi;
        this.oyunModu = oyunModu;
        this.hamleSayisi = hamleSayisi;
        this.sureSaniye = sureSaniye;
        this.puan = puan;
        this.tarihSaat = tarihSaat;
    }

    // Varsayılan sıralama (Comparable): En yüksek puandan en düşüğe doğru sıralar
    @Override
    public int compareTo(CozumKaydi diger) {
        return Double.compare(diger.puan, this.puan);
    }

    // Alternatif sıralama 1 (Comparator): En kısa sürede bitireni en üste alır
    public static Comparator<CozumKaydi> sureyeGoreSirala() {
        return Comparator.comparingLong(CozumKaydi::getSureSaniye);
    }

    // Alternatif sıralama 2 (Comparator): En az hamle yapanı en üste alır
    public static Comparator<CozumKaydi> hamleyeGoreSirala() {
        return Comparator.comparingInt(CozumKaydi::getHamleSayisi);
    }

    // Kaydı dosyaya yazılacak noktalı virgüllü satır formatına dönüştürür
    @Override
    public String dosyaFormatinaCevir() {
        return oyuncuAdi + ";" + oyunModu + ";" + hamleSayisi + ";" + sureSaniye + ";" + puan + ";" + tarihSaat.format(FORMATTER);
    }

    // Dosyadan okunan satırı tekrar CozumKaydi nesnesine dönüştürür
    public static CozumKaydi dosyadanOku(String satir) {
        String[] p = satir.split(";");
        if (p.length != 6) return null;
        return new CozumKaydi(
                p[0],
                p[1],
                Integer.parseInt(p[2]),
                Long.parseLong(p[3]),
                Double.parseDouble(p[4]),
                LocalDateTime.parse(p[5], FORMATTER)
        );
    }

    @Override
    public String kayitOzetiGetir() {
        return String.format("%-14s | %-28s | Hamle: %-3d | Sure: %-4d sn | Puan: %-7.2f | %s",
                oyuncuAdi, oyunModu, hamleSayisi, sureSaniye, puan, tarihSaat.format(FORMATTER));
    }

    @Override
    public boolean gecerliKayitMi() {
        return oyuncuAdi != null && !oyuncuAdi.trim().isEmpty() && hamleSayisi > 0 && puan >= 0;
    }

    public String getOyuncuAdi() { return oyuncuAdi; }
    public String getOyunModu() { return oyunModu; }
    public int getHamleSayisi() { return hamleSayisi; }
    public long getSureSaniye() { return sureSaniye; }
    public double getPuan() { return puan; }
    public LocalDateTime getTarihSaat() { return tarihSaat; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CozumKaydi that = (CozumKaydi) o;
        return hamleSayisi == that.hamleSayisi && sureSaniye == that.sureSaniye &&
                Objects.equals(oyuncuAdi, that.oyuncuAdi) && Objects.equals(tarihSaat, that.tarihSaat);
    }

    @Override
    public int hashCode() {
        return Objects.hash(oyuncuAdi, hamleSayisi, sureSaniye, tarihSaat);
    }

    @Override
    public String toString() {
        return kayitOzetiGetir();
    }
}
