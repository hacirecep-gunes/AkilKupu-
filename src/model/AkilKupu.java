package model;

import exception.GecersizHamleException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// 6 yüzlü akıl küpünün verisini ve [Yüz Dilim Yön] hareketlerini yöneten ana sınıf
public class AkilKupu implements Karistirilabilir, HamleYapilabilir {

    // Küpün değişmeyen temel ölçü sabitleri
    public static final int YUZ_SAYISI = 6;
    public static final int BOYUT = 3;

    // Küpün renklerini [Yüz 0-5][Satır 0-2][Sütun 0-2] olarak tutan 3 boyutlu dizi
    private char[][][] matris;
    // Oyuncunun yaptığı hamleleri geri alabilmek için sırayla tutan liste
    private List<String> hamleGecmisi;
    // Son karıştırmada uygulanan hamlelerin metin kaydı
    private String sonKaristirma;

    // Parametresiz yapıcı: çözülmüş halde sıfır bir küp oluşturur
    public AkilKupu() {
        this.matris = new char[YUZ_SAYISI][BOYUT][BOYUT];
        this.hamleGecmisi = new ArrayList<>();
        this.sonKaristirma = "";
        sifirla();
    }

    // Parametreli yapıcı: küpü oluşturur ve belirtilen sayı kadar karıştırılmış halde verir
    public AkilKupu(int karistirmaSayisi) {
        this();
        karistir(karistirmaSayisi);
    }

    // KupYuzu enum'ındaki sabit renkleri kullanarak tüm yüzleri başlangıç durumuna döndürür
    @Override
    public void sifirla() {
        for (KupYuzu yuz : KupYuzu.values()) {
            int idx = yuz.getIndeks();
            char renk = yuz.getRenkKodu();
            for (int i = 0; i < BOYUT; i++) {
                for (int j = 0; j < BOYUT; j++) {
                    matris[idx][i][j] = renk;
                }
            }
        }
        hamleGecmisi.clear();
    }

    // Belirtilen sayıda rastgele [Yüz Dilim Yön] komutu üretip küpü karıştırır
    @Override
    public void karistir(int hamleSayisi) {
        if (hamleSayisi <= 0) {
            throw new GecersizHamleException("Karistirma sayisi pozitif olmalidir!");
        }
        Random rnd = new Random();
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < hamleSayisi; i++) {
            int yuz = rnd.nextInt(6) + 1;
            int dilim = rnd.nextInt(6) + 1;
            // Sütun seçildiyse (1-3) U veya D; satır seçildiyse (4-6) R veya L üretir
            char yon = (dilim <= 3) ? (rnd.nextBoolean() ? 'U' : 'D') : (rnd.nextBoolean() ? 'R' : 'L');
            String komut = yuz + " " + dilim + " " + yon;
            komutuCalistir(komut);
            sb.append(komut).append(" | ");
        }
        this.sonKaristirma = sb.toString();
        // Karıştırma hamleleri oyuncunun hamlesi olmadığı için geçmişi temizliyoruz
        this.hamleGecmisi.clear();
    }

    // Son karıştırmada hangi hamlelerin yapıldığını metin olarak döndürür
    @Override
    public String sonKaristirmaAlgoritmasiniGetir() {
        return sonKaristirma.isEmpty() ? "Henuz karistirilmadi" : sonKaristirma;
    }

    // Kullanıcının girdiği komutu önce doğrular, sonra küpe uygular ve geçmişe kaydeder
    @Override
    public void hamleYap(String hamleNotasyonu) {
        String temizKomut = dogrulaVeDuzenle(hamleNotasyonu);
        komutuCalistir(temizKomut);
        hamleGecmisi.add(temizKomut);
    }

    // Geçmişteki son hamleyi listeden çıkarır ve ters yönünü uygulayarak geri alır
    @Override
    public void hamleyiGeriAl() {
        if (hamleGecmisi.isEmpty()) {
            throw new GecersizHamleException("Geri alinacak hamle yok!");
        }
        String son = hamleGecmisi.remove(hamleGecmisi.size() - 1);
        String[] parcalar = son.split(" ");
        char yon = parcalar[2].charAt(0);
        // U <-> D ve R <-> L dönüşümü yaparak hamlenin tersini bulur
        char tersYon = (yon == 'U') ? 'D' : (yon == 'D') ? 'U' : (yon == 'R') ? 'L' : 'R';
        komutuCalistir(parcalar[0] + " " + parcalar[1] + " " + tersYon);
    }

    // 6 yüzün her birindeki 9 karenin kendi içinde tek renk olup olmadığını kontrol eder
    @Override
    public boolean cozulduMu() {
        for (int y = 0; y < YUZ_SAYISI; y++) {
            char referans = matris[y][0][0]; // Yüzün sol üst karesini örnek renk alır
            for (int i = 0; i < BOYUT; i++) {
                for (int j = 0; j < BOYUT; j++) {
                    if (matris[y][i][j] != referans) {
                        return false; // Farklı tek bir kare bile varsa küp henüz çözülmemiştir
                    }
                }
            }
        }
        return true;
    }

    // Klavyeden girilen metni parçalar ve [1-6] [1-6] [U/D/R/L] kurallarına göre denetler
    private String dogrulaVeDuzenle(String girdi) {
        if (girdi == null || girdi.trim().isEmpty()) {
            throw new GecersizHamleException("Hamle komutu bos olamaz! Ornek: 2 3 U");
        }
        String[] parcalar = girdi.trim().toUpperCase().split("\\s+");
        if (parcalar.length != 3) {
            throw new GecersizHamleException("Hatali format! [Yuz] [Dilim] [Yon] seklinde girin (Orn: 2 3 U)");
        }

        // İlk iki parçanın rakam olup olmadığını kontrol eder
        int yuz, dilim;
        try {
            yuz = Integer.parseInt(parcalar[0]);
            dilim = Integer.parseInt(parcalar[1]);
        } catch (NumberFormatException e) {
            throw new GecersizHamleException("Yuz ve dilim 1-6 arasi rakam olmalidir!");
        }

        // Yüz ve dilim numaralarının 1-6 aralığında olduğunu denetler
        if (yuz < 1 || yuz > 6 || dilim < 1 || dilim > 6) {
            throw new GecersizHamleException("Yuz ve dilim 1 ile 6 arasinda olmalidir!");
        }

        String yonStr = parcalar[2];
        if (yonStr.length() != 1) {
            throw new GecersizHamleException("Yon tek harf olmalidir (U, D, R, L)!");
        }
        char yon = yonStr.charAt(0);

        // Dilim 1-3 ise sütundur (sadece U/D), dilim 4-6 ise satırdır (sadece R/L)
        if (dilim <= 3 && yon != 'U' && yon != 'D') {
            throw new GecersizHamleException("Sutun seciminde (1-3) yon sadece U (Yukari) veya D (Asagi) olabilir!");
        }
        if (dilim >= 4 && yon != 'R' && yon != 'L') {
            throw new GecersizHamleException("Satir seciminde (4-6) yon sadece R (Sag) veya L (Sol) olabilir!");
        }

        return yuz + " " + dilim + " " + yon;
    }

    // Doğrulanmış komutu dilim numarasına göre sütun (1-3) veya satır (4-6) döndürmeye yollar
    private void komutuCalistir(String komut) {
        String[] p = komut.split(" ");
        int yuz = Integer.parseInt(p[0]);
        int dilim = Integer.parseInt(p[1]);
        char yon = p[2].charAt(0);

        if (dilim <= 3) {
            int sutun = dilim - 1; // Kullanıcı 1-3 girer, dizi indeksi 0-2'dir
            sutunDondur(yuz, sutun, yon == 'U');
        } else {
            int satir = dilim - 4; // Kullanıcı 4-6 girer, dizi indeksi 0-2'dir
            satirDondur(yuz, satir, yon == 'R');
        }
    }

    // Seçilen yüzdeki dikey sütunu yukarı (1 kez) veya aşağı (3 kez yukarı) döndürür
    private void sutunDondur(int yuz, int col, boolean yukariMi) {
        int tekrar = yukariMi ? 1 : 3;
        for (int t = 0; t < tekrar; t++) {
            switch (yuz) {
                case 3: // Ön yüz dikey hareketi
                    kaydirOnDikey(col);
                    if (col == 0) yuzuSaatYonuTersiCevir(1); // Sol kenar döndüyse Sol yüz (2) de döner
                    if (col == 2) yuzuSaatYonundeCevir(3);   // Sağ kenar döndüyse Sağ yüz (4) de döner
                    break;
                case 5: // Arka yüzün yukarısı, Ön yüzün ters sütununun aşağısıyla aynıdır
                    sutunDondur(3, 2 - col, !yukariMi);
                    return;
                case 1: // Üst ve Alt yüzlerin dikey hareketi Ön yüzle aynı halkadadır
                case 6:
                    sutunDondur(3, col, yukariMi);
                    return;
                case 2: // Sol yüz dikey hareketi
                    kaydirSolDikey(col);
                    if (col == 0) yuzuSaatYonuTersiCevir(4); // Arka kenar döndüyse Arka yüz (5) de döner
                    if (col == 2) yuzuSaatYonundeCevir(2);   // Ön kenar döndüyse Ön yüz (3) de döner
                    break;
                case 4: // Sağ yüzün yukarısı, Sol yüzün ters sütununun aşağısıyla aynıdır
                    sutunDondur(2, 2 - col, !yukariMi);
                    return;
            }
        }
    }

    // Seçilen yüzdeki yatay satırı sağa (1 kez) veya sola (3 kez sağa) döndürür
    private void satirDondur(int yuz, int row, boolean sagaMi) {
        int tekrar = sagaMi ? 1 : 3;
        for (int t = 0; t < tekrar; t++) {
            switch (yuz) {
                case 2: case 3: case 4: case 5: // Ortadaki 4 yüzün ortak yatay kuşağı
                    char[] gecici = matris[4][row].clone();
                    matris[4][row] = matris[3][row].clone();
                    matris[3][row] = matris[2][row].clone();
                    matris[2][row] = matris[1][row].clone();
                    matris[1][row] = gecici;
                    if (row == 0) yuzuSaatYonuTersiCevir(0); // Üst satır döndüyse Üst yüz (1) de döner
                    if (row == 2) yuzuSaatYonundeCevir(5);   // Alt satır döndüyse Alt yüz (6) de döner
                    break;
                case 1: // Üst yüzün yatay satırı Sol-Üst-Sağ-Alt halkasını çevirir
                    kaydirUstYatay(row);
                    if (row == 0) yuzuSaatYonuTersiCevir(4);
                    if (row == 2) yuzuSaatYonundeCevir(2);
                    break;
                case 6: // Alt yüzün yatay satırı Üst yüzün ters satırıyla aynıdır
                    satirDondur(1, 2 - row, !sagaMi);
                    return;
            }
        }
    }

    // Ön(2) -> Üst(0) -> Arka(4) -> Alt(5) yüzleri arasındaki dikey şeridi 1 adım yukarı kaydırır
    private void kaydirOnDikey(int col) {
        int arkaCol = 2 - col;
        char[] temp = {matris[0][0][col], matris[0][1][col], matris[0][2][col]};
        for (int i = 0; i < 3; i++) matris[0][i][col] = matris[2][i][col];
        for (int i = 0; i < 3; i++) matris[2][i][col] = matris[5][i][col];
        for (int i = 0; i < 3; i++) matris[5][i][col] = matris[4][2 - i][arkaCol];
        for (int i = 0; i < 3; i++) matris[4][2 - i][arkaCol] = temp[i];
    }

    // Sol(1) -> Üst(0) -> Sağ(3) -> Alt(5) yüzleri arasındaki dikey şeridi 1 adım yukarı kaydırır
    private void kaydirSolDikey(int col) {
        int ustRow = col;
        int sagCol = 2 - col;
        int altRow = 2 - col;
        char[] temp = {matris[0][ustRow][0], matris[0][ustRow][1], matris[0][ustRow][2]};
        for (int i = 0; i < 3; i++) matris[0][ustRow][2 - i] = matris[1][i][col];
        for (int i = 0; i < 3; i++) matris[1][i][col] = matris[5][altRow][i];
        for (int i = 0; i < 3; i++) matris[5][altRow][i] = matris[3][2 - i][sagCol];
        for (int i = 0; i < 3; i++) matris[3][i][sagCol] = temp[i];
    }

    // Üst(0) yüzün yatay satırını Sol-Üst-Sağ-Alt halkasında sağa kaydırır
    private void kaydirUstYatay(int row) {
        int solCol = row;
        int sagCol = 2 - row;
        int altRow = 2 - row;
        char[] temp = matris[0][row].clone();
        for (int i = 0; i < 3; i++) matris[0][row][i] = matris[1][2 - i][solCol];
        for (int i = 0; i < 3; i++) matris[1][i][solCol] = matris[5][altRow][i];
        for (int i = 0; i < 3; i++) matris[5][altRow][i] = matris[3][2 - i][sagCol];
        for (int i = 0; i < 3; i++) matris[3][i][sagCol] = temp[i];
    }

    // Kenar dilim döndüğünde bitişik yüzün 3x3 matrisini saat yönünde 90 derece çevirir
    private void yuzuSaatYonundeCevir(int idx) {
        char[][] yeni = new char[BOYUT][BOYUT];
        for (int i = 0; i < BOYUT; i++)
            for (int j = 0; j < BOYUT; j++)
                yeni[j][BOYUT - 1 - i] = matris[idx][i][j];
        matris[idx] = yeni;
    }

    // Bitişik yüzü saat yönünün tersine 90 derece (3 kez saat yönünde) çevirir
    private void yuzuSaatYonuTersiCevir(int idx) {
        for (int k = 0; k < 3; k++) yuzuSaatYonundeCevir(idx);
    }

    // Dışarıdan yapılan değişikliklerin gerçek küpü bozmaması için derin kopya döndürür
    public char[][][] getMatris() {
        char[][][] kopya = new char[YUZ_SAYISI][BOYUT][BOYUT];
        for (int i = 0; i < YUZ_SAYISI; i++) {
            for (int j = 0; j < BOYUT; j++) {
                kopya[i][j] = matris[i][j].clone();
            }
        }
        return kopya;
    }

    // Hamle geçmişini dışarıdan doğrudan değiştirilemeyecek kopya liste olarak döndürür
    public List<String> getHamleGecmisi() { return new ArrayList<>(hamleGecmisi); }

    // Küpün güncel durumunu özet metin olarak döndürür
    @Override
    public String toString() {
        return "AkilKupu{cozulduMu=" + cozulduMu() + ", hamleSayisi=" + hamleGecmisi.size() + "}";
    }
}
