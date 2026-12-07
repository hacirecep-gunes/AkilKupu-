package model;

// Karıştırılabilen ve sıfırlanabilen nesneler için arayüz
public interface Karistirilabilir {
    void karistir(int hamleSayisi); // Küpü rastgele karıştırır
    void sifirla(); // Küpü başlangıç konumuna getirir
    String sonKaristirmaAlgoritmasiniGetir(); // Uygulanan karıştırma hamlelerini döndürür
}