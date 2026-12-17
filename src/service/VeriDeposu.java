package service;

import model.Kaydedilebilir;
import java.util.ArrayList;
import java.util.List;

// Kaydedilebilir arayuzunu uygulayan nesneleri bellekte tutan generic depo sinifi
public class VeriDeposu<T extends Kaydedilebilir> {
    // Kayitlarin tutuldugu ana liste
    private final List<T> kayitlar;
    public VeriDeposu() {
        this.kayitlar = new ArrayList<>();
    }

    // Bos olmayan ve format kontrolunden gecen kayitlari listeye ekler
    public void ekle(T eleman) {
        if (eleman != null && eleman.gecerliKayitMi()) {
            kayitlar.add(eleman);
        }
    }

    // Belirtilen kaydi listeden cikarir
    public boolean sil(T eleman) {
        return kayitlar.remove(eleman);
    }

    // Orijinal listeyi disaridan degisime karsi korumak icin kopyasini dondurur
    public List<T> tumunuGetir() {
        return new ArrayList<>(kayitlar);
    }

    public int kayitSayisi() {
        return kayitlar.size();
    }

    public void temizle() {
        kayitlar.clear();
    }
}
