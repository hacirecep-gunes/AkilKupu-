package exception;

// Dosya okuma ve yazma hatalarını yöneten özel exception sınıfı
public class DosyaIslemException extends Exception {
    // Hata mesajı ile exception nesnesi oluşturur
    public DosyaIslemException(String mesaj) {
        super(mesaj);
    }
}