package exception;

// Geçersiz küp hamlesi girildiğinde fırlatılan özel hata sınıfı
public class GecersizHamleException extends RuntimeException {
    // Hata mesajı ile exception nesnesi oluşturur
    public GecersizHamleException(String mesaj) {
        super(mesaj);
    }
}