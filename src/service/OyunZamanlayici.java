package service;

import model.SureliOyun;

// Sureli oyun modunda arka planda saniye sayan thread sinifi
public class OyunZamanlayici extends Thread {
    private final SureliOyun oyun;
    private volatile boolean calisiyor;

    public OyunZamanlayici(SureliOyun oyun) {
        this.oyun = oyun;
        this.calisiyor = true;
        // Ana program kapandiginda thread'in arka planda acik kalmamasi icin
        setDaemon(true);
    }

    // Her saniye surenin dolup dolmadigini kontrol eder
    @Override
    public void run() {
        while (calisiyor && !oyun.isTamamlandiMi()) {
            try {
                Thread.sleep(1000);
                if (oyun.sureDolduMu()) {
                    calisiyor = false;
                    System.out.println("\n[UYARI] Sure doldu! Enter'a basarak sonucu gorebilirsiniz.");
                }
            } catch (InterruptedException e) {
                calisiyor = false;
            }
        }
    }

    // Oyun erken biterse veya cikis yapilirsa sayaci durdurur
    public void durdur() {
        this.calisiyor = false;
        this.interrupt();
    }
}
