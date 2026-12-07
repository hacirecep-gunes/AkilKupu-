package model;

// Hamle yapılabilen ve çözüm durumu kontrol edilen yapılar için arayüz
public interface HamleYapilabilir {
    void hamleYap(String hamleNotasyonu); // Verilen koda göre hamle uygular
    void hamleyiGeriAl(); // Son hamleyi geri alır
    boolean cozulduMu(); // Küpün çözülüp çözülmediğini kontrol eder
}