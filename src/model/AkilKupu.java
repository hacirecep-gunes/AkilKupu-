package model;

import exception.GecersizHamleException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Akil kupu sinifi
public class AkilKupu implements Karistirilabilir, HamleYapilabilir {

    // Kup olcu sabitleri
    public static final int YUZ_SAYISI = 6;
    public static final int BOYUT = 3;

    // Kup verisi ve gecmis alanlari
    private char[][][] matris;
    private List<String> hamleGecmisi;
    private String sonKaristirma;

    // Bos yapici metot
    public AkilKupu() {
        this.matris = new char[YUZ_SAYISI][BOYUT][BOYUT];
        this.hamleGecmisi = new ArrayList<>();
        this.sonKaristirma = "";
        sifirla();
    }

    // Karistirmali yapici metot
    public AkilKupu(int karistirmaSayisi) {
        this();
        karistir(karistirmaSayisi);
    }

    // Kupu baslangic haline dondurur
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

    // Kupu rastgele karistirir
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
            char yon = (dilim <= 3) ? (rnd.nextBoolean() ? 'U' : 'D') : (rnd.nextBoolean() ? 'R' : 'L');
            String komut = yuz + " " + dilim + " " + yon;
            komutuCalistir(komut);
            sb.append(komut).append(" | ");
        }
        this.sonKaristirma = sb.toString();
        this.hamleGecmisi.clear();
    }

    // Son karistirma adimlarini dondurur
    @Override
    public String sonKaristirmaAlgoritmasiniGetir() {
        return sonKaristirma.isEmpty() ? "Henuz karistirilmadi" : sonKaristirma;
    }

    // Girilen hamleyi uygular
    @Override
    public void hamleYap(String hamleNotasyonu) {
        String temizKomut = dogrulaVeDuzenle(hamleNotasyonu);
        komutuCalistir(temizKomut);
        hamleGecmisi.add(temizKomut);
    }

    // Son hamleyi geri alir
    @Override
    public void hamleyiGeriAl() {
        if (hamleGecmisi.isEmpty()) {
            throw new GecersizHamleException("Geri alinacak hamle yok!");
        }
        String son = hamleGecmisi.remove(hamleGecmisi.size() - 1);
        String[] parcalar = son.split(" ");
        char yon = parcalar[2].charAt(0);
        char tersYon = (yon == 'U') ? 'D' : (yon == 'D') ? 'U' : (yon == 'R') ? 'L' : 'R';
        komutuCalistir(parcalar[0] + " " + parcalar[1] + " " + tersYon);
    }

    // Kup cozuldu mu kontrol eder
    @Override
    public boolean cozulduMu() {
        for (int y = 0; y < YUZ_SAYISI; y++) {
            char referans = matris[y][0][0];
            for (int i = 0; i < BOYUT; i++) {
                for (int j = 0; j < BOYUT; j++) {
                    if (matris[y][i][j] != referans) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    // Komut formatini dogrular
    private String dogrulaVeDuzenle(String girdi) {
        if (girdi == null || girdi.trim().isEmpty()) {
            throw new GecersizHamleException("Hamle komutu bos olamaz! Ornek: 2 3 U");
        }
        String[] parcalar = girdi.trim().toUpperCase().split("\\s+");
        if (parcalar.length != 3) {
            throw new GecersizHamleException("Hatali format! [Yuz] [Dilim] [Yon] seklinde girin (Orn: 2 3 U)");
        }

        int yuz, dilim;
        try {
            yuz = Integer.parseInt(parcalar[0]);
            dilim = Integer.parseInt(parcalar[1]);
        } catch (NumberFormatException e) {
            throw new GecersizHamleException("Yuz ve dilim 1-6 arasi rakam olmalidir!");
        }

        if (yuz < 1 || yuz > 6 || dilim < 1 || dilim > 6) {
            throw new GecersizHamleException("Yuz ve dilim 1 ile 6 arasinda olmalidir!");
        }

        String yonStr = parcalar[2];
        if (yonStr.length() != 1) {
            throw new GecersizHamleException("Yon tek harf olmalidir (U, D, R, L)!");
        }
        char yon = yonStr.charAt(0);

        if (dilim <= 3 && yon != 'U' && yon != 'D') {
            throw new GecersizHamleException("Sutun seciminde (1-3) yon sadece U (Yukari) veya D (Asagi) olabilir!");
        }
        if (dilim >= 4 && yon != 'R' && yon != 'L') {
            throw new GecersizHamleException("Satir seciminde (4-6) yon sadece R (Sag) veya L (Sol) olabilir!");
        }

        return yuz + " " + dilim + " " + yon;
    }

    // Komutu ilgili dondurme metoduna iletir
    private void komutuCalistir(String komut) {
        String[] p = komut.split(" ");
        int yuz = Integer.parseInt(p[0]);
        int dilim = Integer.parseInt(p[1]);
        char yon = p[2].charAt(0);

        if (dilim <= 3) {
            int sutun = dilim - 1;
            sutunDondur(yuz, sutun, yon == 'U');
        } else {
            int satir = dilim - 4;
            satirDondur(yuz, satir, yon == 'R');
        }
    }

    // Dikey sutun dondurme islemi
    private void sutunDondur(int yuz, int col, boolean yukariMi) {
        int tekrar = yukariMi ? 1 : 3;
        for (int t = 0; t < tekrar; t++) {
            switch (yuz) {
                case 3:
                    kaydirOnDikey(col);
                    if (col == 0) yuzuSaatYonuTersiCevir(1);
                    if (col == 2) yuzuSaatYonundeCevir(3);
                    break;
                case 5:
                    sutunDondur(3, 2 - col, !yukariMi);
                    return;
                case 1:
                case 6:
                    sutunDondur(3, col, yukariMi);
                    return;
                case 2:
                    kaydirSolDikey(col);
                    if (col == 0) yuzuSaatYonuTersiCevir(4);
                    if (col == 2) yuzuSaatYonundeCevir(2);
                    break;
                case 4:
                    sutunDondur(2, 2 - col, !yukariMi);
                    return;
            }
        }
    }

    // Yatay satir dondurme islemi
    private void satirDondur(int yuz, int row, boolean sagaMi) {
        int tekrar = sagaMi ? 1 : 3;
        for (int t = 0; t < tekrar; t++) {
            switch (yuz) {
                case 2: case 3: case 4: case 5:
                    char[] gecici = matris[4][row].clone();
                    matris[4][row] = matris[3][row].clone();
                    matris[3][row] = matris[2][row].clone();
                    matris[2][row] = matris[1][row].clone();
                    matris[1][row] = gecici;
                    if (row == 0) yuzuSaatYonuTersiCevir(0);
                    if (row == 2) yuzuSaatYonundeCevir(5);
                    break;
                case 1:
                    kaydirUstYatay(row);
                    if (row == 0) yuzuSaatYonuTersiCevir(4);
                    if (row == 2) yuzuSaatYonundeCevir(2);
                    break;
                case 6:
                    satirDondur(1, 2 - row, !sagaMi);
                    return;
            }
        }
    }

    // On dikey halkayi kaydirir
    private void kaydirOnDikey(int col) {
        int arkaCol = 2 - col;
        char[] temp = {matris[0][0][col], matris[0][1][col], matris[0][2][col]};
        for (int i = 0; i < 3; i++) matris[0][i][col] = matris[2][i][col];
        for (int i = 0; i < 3; i++) matris[2][i][col] = matris[5][i][col];
        for (int i = 0; i < 3; i++) matris[5][i][col] = matris[4][2 - i][arkaCol];
        for (int i = 0; i < 3; i++) matris[4][2 - i][arkaCol] = temp[i];
    }

    // Sol dikey halkayi kaydirir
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

    // Ust yatay halkayi kaydirir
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

    // Yuzu saat yonunde 90 derece cevirir
    private void yuzuSaatYonundeCevir(int idx) {
        char[][] yeni = new char[BOYUT][BOYUT];
        for (int i = 0; i < BOYUT; i++)
            for (int j = 0; j < BOYUT; j++)
                yeni[j][BOYUT - 1 - i] = matris[idx][i][j];
        matris[idx] = yeni;
    }

    // Yuzu saat yonunun tersine cevirir
    private void yuzuSaatYonuTersiCevir(int idx) {
        for (int k = 0; k < 3; k++) yuzuSaatYonundeCevir(idx);
    }

    // Getter metotlari
    public char[][][] getMatris() { return matris; }
    public List<String> getHamleGecmisi() { return new ArrayList<>(hamleGecmisi); }

    // Nesne ozetini dondurur
    @Override
    public String toString() {
        return "AkilKupu{cozulduMu=" + cozulduMu() + ", hamleSayisi=" + hamleGecmisi.size() + "}";
    }
}