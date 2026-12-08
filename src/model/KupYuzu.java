package model;

// Küpün 6 yüzünün numarasını, dizideki sırasını ve rengini sabit tutan enum yapısı
public enum KupYuzu {
    UST(1, 0, 'W', "Ust (1)"),   // 1. yüz (Üst) -> matris[0], başlangıç rengi Beyaz (W)
    SOL(2, 1, 'O', "Sol (2)"),   // 2. yüz (Sol) -> matris[1], başlangıç rengi Turuncu (O)
    ON(3, 2, 'G', "On (3)"),     // 3. yüz (Ön)  -> matris[2], başlangıç rengi Yeşil (G)
    SAG(4, 3, 'R', "Sag (4)"),   // 4. yüz (Sağ) -> matris[3], başlangıç rengi Kırmızı (R)
    ARKA(5, 4, 'B', "Arka (5)"), // 5. yüz (Arka)-> matris[4], başlangıç rengi Mavi (B)
    ALT(6, 5, 'Y', "Alt (6)");   // 6. yüz (Alt) -> matris[5], başlangıç rengi Sarı (Y)

    // "enum KupYuzu" için kullanılan sabitler
    private final int yuzNo;
    private final int indeks;
    private final char renkKodu;
    private final String aciklama;

    // Yukarıdaki sabitlerin parantez içindeki değerlerini değişkenlere aktaran yapıcı metot
    KupYuzu(int yuzNo, int indeks, char renkKodu, String aciklama) {
        this.yuzNo = yuzNo;
        this.indeks = indeks;
        this.renkKodu = renkKodu;
        this.aciklama = aciklama;
    }

    // Dışarıdaki sınıfların bu sabit bilgileri okuyabilmesi için getter metotları
    public int getYuzNo() { return yuzNo; }
    public int getIndeks() { return indeks; }
    public char getRenkKodu() { return renkKodu; }
    public String getAciklama() { return aciklama; }
}