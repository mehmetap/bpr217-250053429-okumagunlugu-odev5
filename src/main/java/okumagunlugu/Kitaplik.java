package okumagunlugu;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Predicate;

public class Kitaplik {
    private final List<Kitap> kitaplar;
    private final List<OkumaOturumu> oturumlar;

    public Kitaplik(List<Kitap> kitaplar, List<OkumaOturumu> oturumlar) {
        this.kitaplar = new ArrayList<>(kitaplar);
        this.oturumlar = new ArrayList<>(oturumlar);
    }

    public void kitapEkle(Kitap kitap) {
        if (kitap == null) {
            throw new IllegalArgumentException("Kitap boş olamaz.");
        }
        for (Kitap mevcutKitap : kitaplar) {
            if (mevcutKitap.getKitapKodu().equals(kitap.getKitapKodu())) {
                throw new IllegalArgumentException("Bu kitap kodu zaten kullanılıyor.");
            }
        }
        kitaplar.add(kitap);
    }

    public List<Kitap> filtrele(Predicate<Kitap> kosul) {
        List<Kitap> sonuc = new ArrayList<>();
        for (Kitap kitap : kitaplar) {
            if (kosul.test(kitap)) {
                sonuc.add(kitap);
            }
        }
        return sonuc;
    }

    public List<Kitap> sirala(java.util.Comparator<Kitap> siralama) {
        List<Kitap> sonuc = new ArrayList<>(kitaplar);
        sonuc.sort(siralama);
        return sonuc;
    }

    public void oturumEkle(String kitapKodu, LocalDate tarih, int okunanSayfa) {
        Kitap kitap = kitapBul(kitapKodu);
        if (kitap == null) {
            throw new IllegalArgumentException("Bu kitap koduyla eşleşen kitap bulunamadı.");
        }
        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("Okunan sayfa sayısı sıfırdan büyük olmalıdır.");
        }
        if (kitap.getDurum() == OkumaDurumu.BITTI) {
            throw new IllegalArgumentException("Bitmiş kitaba yeni okuma oturumu eklenemez.");
        }

        long toplamOkunan = okunanSayfa;
        for (OkumaOturumu oturum : oturumlar) {
            if (oturum.kitapKodu().equals(kitapKodu)) {
                toplamOkunan += oturum.okunanSayfa();
            }
        }
        if (toplamOkunan > kitap.getSayfaSayisi()) {
            throw new IllegalArgumentException("Toplam okunan sayfa, kitabın sayfa sayısını aşamaz.");
        }

        oturumlar.add(new OkumaOturumu(kitapKodu, tarih, okunanSayfa));
        if (toplamOkunan == kitap.getSayfaSayisi()) {
            kitap.durumDegistir(OkumaDurumu.BITTI);
        } else {
            kitap.durumDegistir(OkumaDurumu.OKUNUYOR);
        }
    }

    public void kitapSil(String kitapKodu) {
        Kitap kitap = kitapBul(kitapKodu);
        if (kitap == null) {
            throw new IllegalArgumentException("Bu kitap koduyla eşleşen kitap bulunamadı.");
        }
        kitaplar.removeIf(kitapKaydi -> kitapKaydi.getKitapKodu().equals(kitapKodu));
        oturumlar.removeIf(oturum -> oturum.kitapKodu().equals(kitapKodu));
    }

    public Map<Tur, Integer> turBazindaOkunanSayfa() {
        Map<Tur, Integer> toplamlar = new HashMap<>();
        for (OkumaOturumu oturum : oturumlar) {
            Kitap kitap = kitapBul(oturum.kitapKodu());
            if (kitap != null) {
                toplamlar.merge(kitap.getTur(), oturum.okunanSayfa(), Integer::sum);
            }
        }
        return toplamlar;
    }

    public Map<String, List<OkumaOturumu>> kitapBazindaOturumlar() {
        Map<String, List<OkumaOturumu>> gruplar = new HashMap<>();
        for (OkumaOturumu oturum : oturumlar) {
            gruplar.computeIfAbsent(oturum.kitapKodu(), kod -> new ArrayList<>()).add(oturum);
        }
        return gruplar;
    }

    public void puanVer(String kitapKodu, int puan) {
        Kitap kitap = kitapBul(kitapKodu);
        if (kitap == null) {
            throw new IllegalArgumentException("Bu kitap koduyla eşleşen kitap bulunamadı.");
        }
        if (kitap.getDurum() != OkumaDurumu.BITTI) {
            throw new IllegalStateException("Yalnızca bitmiş kitaplara puan verilebilir.");
        }
        kitap.puanDegistir(puan);
    }

    public List<Kitap> getKitaplar() {
        return new ArrayList<>(kitaplar);
    }

    public List<OkumaOturumu> getOturumlar() {
        return new ArrayList<>(oturumlar);
    }

    public Optional<Kitap> enCokSayfaOkunanKitap() {
        Map<String, List<OkumaOturumu>> gruplar = kitapBazindaOturumlar();
        Kitap enCokOkunan = null;
        long enYuksekToplam = -1;
        for (Map.Entry<String, List<OkumaOturumu>> grup : gruplar.entrySet()) {
            Kitap kitap = kitapBul(grup.getKey());
            if (kitap == null) {
                continue;
            }
            long toplam = 0;
            for (OkumaOturumu oturum : grup.getValue()) {
                toplam += oturum.okunanSayfa();
            }
            if (toplam > enYuksekToplam) {
                enYuksekToplam = toplam;
                enCokOkunan = kitap;
            }
        }
        return Optional.ofNullable(enCokOkunan);
    }

    public OptionalDouble ortalamaPuan() {
        int puanToplami = 0;
        int puanlananKitapSayisi = 0;
        for (Kitap kitap : kitaplar) {
            if (kitap.getDurum() == OkumaDurumu.BITTI && kitap.getPuan() > 0) {
                puanToplami += kitap.getPuan();
                puanlananKitapSayisi++;
            }
        }
        if (puanlananKitapSayisi == 0) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of((double) puanToplami / puanlananKitapSayisi);
    }

    private Kitap kitapBul(String kitapKodu) {
        for (Kitap kitap : kitaplar) {
            if (kitap.getKitapKodu().equals(kitapKodu)) {
                return kitap;
            }
        }
        return null;
    }
}
