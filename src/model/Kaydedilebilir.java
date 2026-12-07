package model;

// Dosyaya kaydedilebilen ve özet bilgisi üreten varlıklar için arayüz
public interface Kaydedilebilir {
    String dosyaFormatinaCevir(); // Veriyi dosya satırı formatına çevirir
    String kayitOzetiGetir(); // Kısa kayıt özetini döndürür
    boolean gecerliKayitMi(); // Kaydın tutarlı olup olmadığını kontrol eder
}