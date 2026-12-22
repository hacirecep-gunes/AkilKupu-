package model;

import exception.GecersizHamleException;

// Oyuncu sınıfından türeyen ve kaydedilebilir özellik taşıyan turnuva oyuncusu sınıfı.
public class TurnuvaOyuncusu extends Oyuncu implements Kaydedilebilir {
    private String kulupAdi;
    private double bonusCarpani;

    // Kulüp adını doğrulayarak atar ve varsayılan %25 turnuva bonusu tanımlar.
    public TurnuvaOyuncusu(String kullaniciAdi, String kulupAdi) {
        super(kullaniciAdi);
        setKulupAdi(kulupAdi);
        setBonusCarpani(1.25);
    }

    // Üst sınıfın temel puanına turnuva bonusunu uygular ve en iyi puanı bonuslu değere göre günceller.
    @Override
    public double puanHesapla(int hamleSayisi, long sureSaniye) {
        double temelPuan = super.puanHesapla(hamleSayisi, sureSaniye);
        double toplam = Math.round(temelPuan * bonusCarpani * 100.0) / 100.0;
        if (toplam > getEnIyiPuan()) {
            setEnIyiPuan(toplam);
        }
        return toplam;
    }

    @Override
    public String seviyeUnvaniGetir() {
        return "Turnuva Oyuncusu - " + kulupAdi;
    }

    public String getKulupAdi() { return kulupAdi; }

    // Kulüp adının boş veya null olmasını engeller.
    public void setKulupAdi(String kulupAdi) {
        if (kulupAdi == null || kulupAdi.trim().isEmpty()) {
            throw new GecersizHamleException("Kulup adi bos olamaz.");
        }
        this.kulupAdi = kulupAdi.trim();
    }

    public double getBonusCarpani() { return bonusCarpani; }

    // NaN, sonsuz veya aralık dışı (1.0 - 3.0) çarpan atanmasını engeller.
    public void setBonusCarpani(double bonusCarpani) {
        if (!Double.isFinite(bonusCarpani) || bonusCarpani < 1.0 || bonusCarpani > 3.0) {
            throw new GecersizHamleException("Gecersiz bonus carpani.");
        }
        this.bonusCarpani = bonusCarpani;
    }

    // Oyuncu bilgilerini dosyaya yazılmaya uygun noktalı virgüllü formata çevirir.
    @Override
    public String dosyaFormatinaCevir() {
        return getKullaniciAdi() + ";" + kulupAdi + ";" + bonusCarpani;
    }

    // Konsolda gösterilecek kısa özet metnini döndürür.
    @Override
    public String kayitOzetiGetir() {
        return getKullaniciAdi() + " (" + kulupAdi + ") - Carpan: " + bonusCarpani;
    }

    // Kaydın geçerli bir kulüp adına sahip olup olmadığını kontrol eder.
    @Override
    public boolean gecerliKayitMi() {
        return kulupAdi != null && !kulupAdi.isEmpty();
    }

    @Override
    public String toString() {
        return super.toString() + " | Kulup: " + kulupAdi;
    }
}
