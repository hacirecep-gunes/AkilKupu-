package util;

import model.AkilKupu;

// Akıl küpünü açık şablon düzeninde ve renkli olarak konsola çizen yardımcı sınıf.
public class KupCizici {

    // Konsol ANSI renk kodları
    public static final String SIFIRLA = "\u001B[0m";
    private static final String BEYAZ = "\u001B[97m";
    private static final String SARI = "\u001B[93m";
    private static final String YESIL = "\u001B[92m";
    private static final String KIRMIZI = "\u001B[91m";
    private static final String MAVI = "\u001B[94m";
    private static final String TURUNCU = "\u001B[35m";

    // 1 üstte; 2, 3, 4, 5 yan yana ortada; 6 altta olacak şekilde küpü ekrana basar.
    public static void kupuCiz(AkilKupu kup) {
        char[][][] m = kup.getMatris();

        // 1. Yüz (Üst) çizimi - 3. yüz (ON) ile aynı sütun hizasında
        System.out.println("\n                [1: UST]");
        System.out.println("                  1 2 3");
        for (int i = 0; i < 3; i++) {
            System.out.println("              " + (i + 4) + " [ " + satirMetni(m[0][i]) + "]");
        }

        // 2, 3, 4, 5. Yüzlerin yan yana çizimi
        // trim() baştaki ANSI escape (\u001B) karakterini sildiği için kullanılmadı;
        // satirMetni() sonuna zaten bir boşluk eklediğinden parantez içi "[ " ile dengeleniyor.
        System.out.println("\n  [2: SOL]       [3: ON]      [4: SAG]      [5: ARKA]");
        System.out.println("    1 2 3         1 2 3         1 2 3         1 2 3");
        for (int i = 0; i < 3; i++) {
            int satirNo = i + 4;
            System.out.println(
                    satirNo + " [ " + satirMetni(m[1][i]) + "]   " +
                            satirNo + " [ " + satirMetni(m[2][i]) + "]   " +
                            satirNo + " [ " + satirMetni(m[3][i]) + "]   " +
                            satirNo + " [ " + satirMetni(m[4][i]) + "]"
            );
        }

        // 6. Yüz (Alt) çizimi - 3. yüz (ON) ile aynı sütun hizasında
        System.out.println("\n                [6: ALT]");
        System.out.println("                  1 2 3");
        for (int i = 0; i < 3; i++) {
            System.out.println("              " + (i + 4) + " [ " + satirMetni(m[5][i]) + "]");
        }
        System.out.println();
    }

    // Satırdaki 3 renk harfini renklendirip her birinden sonra bir boşluk ekler.
    private static String satirMetni(char[] satir) {
        StringBuilder sb = new StringBuilder();
        for (char c : satir) {
            sb.append(renklendir(c)).append(" ");
        }
        return sb.toString();
    }

    // Renk harfine karşılık gelen ANSI renk kodunu uygular ve ardından rengi sıfırlar.
    private static String renklendir(char c) {
        switch (c) {
            case 'W': return BEYAZ + c + SIFIRLA;
            case 'Y': return SARI + c + SIFIRLA;
            case 'G': return YESIL + c + SIFIRLA;
            case 'R': return KIRMIZI + c + SIFIRLA;
            case 'B': return MAVI + c + SIFIRLA;
            case 'O': return TURUNCU + c + SIFIRLA;
            default:  return String.valueOf(c);
        }
    }
}
