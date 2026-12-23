package service;

import model.Kaydedilebilir;
import java.util.ArrayList;
import java.util.List;

// Kaydedilebilir arayüzünü uygulayan nesneleri bellekte thread güvenli şekilde tutan generic depo sınıfı.
public class VeriDeposu<T extends Kaydedilebilir> {
    private final List<T> kayitlar;

    public VeriDeposu() {
        this.kayitlar = new ArrayList<>();
    }

    // Boş olmayan ve geçerlilik kontrolünden geçen kayıtları listeye ekler.
    public synchronized void ekle(T eleman) {
        if (eleman != null && eleman.gecerliKayitMi()) {
            kayitlar.add(eleman);
        }
    }

    // Belirtilen kaydı listeden çıkarır.
    public synchronized boolean sil(T eleman) {
        return kayitlar.remove(eleman);
    }

    // Son eklenen kaydı tek adımda silip döndürür; liste boşsa null döner.
    // Kontrol ve silme aynı kilit içinde yapıldığı için araya başka thread giremez.
    public synchronized T sonElemaniSil() {
        if (kayitlar.isEmpty()) {
            return null;
        }
        return kayitlar.remove(kayitlar.size() - 1);
    }

    // Dışarıdan doğrudan listeye müdahale edilmemesi ve thread çakışması olmaması için kopya döndürür.
    public synchronized List<T> tumunuGetir() {
        return new ArrayList<>(kayitlar);
    }

    // Depodaki toplam kayıt sayısını döndürür.
    public synchronized int kayitSayisi() {
        return kayitlar.size();
    }

    // Depodaki tüm kayıtları temizler.
    public synchronized void temizle() {
        kayitlar.clear();
    }
}
