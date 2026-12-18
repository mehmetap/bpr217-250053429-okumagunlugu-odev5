package okumagunlugu;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalDouble;

public class Main {
    private static final BufferedReader GIRDİ = new BufferedReader(new InputStreamReader(System.in));

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("BPR217 Ödev 5 | mehmetcan sütsatan | Öğrenci No 250053429.");

        KitapDeposu depo = new CsvKitapDeposu();
        Kitaplik kitaplik;
        try {
            kitaplik = new Kitaplik(depo.kitaplariYukle(), depo.oturumlariYukle());
        } catch (IOException exception) {
            System.out.println("Veriler yüklenemedi: " + exception.getMessage());
            return;
        }

        boolean devam = true;
        while (devam) {
            menuYaz();
            try {
                int secim = sayiOku("Seçiminiz: ");
                switch (secim) {
                    case 1 -> kitapEkle(kitaplik);
                    case 2 -> kitaplariListele(kitaplik);
                    case 3 -> kitaplariFiltrele(kitaplik);
                    case 4 -> oturumEkle(kitaplik);
                    case 5 -> puanVer(kitaplik);
                    case 6 -> istatistikleriYaz(kitaplik);
                    case 7 -> kitapSil(kitaplik);
                    case 8 -> verileriKaydet(depo, kitaplik);
                    case 0 -> {
                        verileriKaydet(depo, kitaplik);
                        System.out.println("Veriler kaydedildi. Görüşmek üzere.");
                        devam = false;
                    }
                    default -> System.out.println("Menüde olmayan bir seçim yaptınız.");
                }
            } catch (GirdiBittiException exception) {
                System.out.println("Girdi sonlandı; veriler kaydediliyor.");
                try {
                    verileriKaydet(depo, kitaplik);
                } catch (IOException kaydetmeHatasi) {
                    System.out.println("Veriler kaydedilemedi: " + kaydetmeHatasi.getMessage());
                }
                devam = false;
            } catch (IOException exception) {
                System.out.println("Dosya işlemi başarısız: " + exception.getMessage());
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Hata: " + exception.getMessage());
            }
        }
    }

    private static void menuYaz() {
        System.out.println("""

                1) Kitap ekle
                2) Kitapları listele
                3) Kitapları filtrele
                4) Okuma oturumu ekle
                5) Puan ver
                6) İstatistikler
                7) Kitap sil
                8) Kaydet
                0) Kaydet ve çık
                """);
    }

    private static void kitapEkle(Kitaplik kitaplik) throws IOException {
        String kitapKodu = metinOku("Kitap kodu (KT-000): ");
        String baslik = metinOku("Başlık: ");
        String yazar = metinOku("Yazar: ");
        Tur tur = turSec();
        int sayfaSayisi = sayiOku("Sayfa sayısı (1-3000): ");
        kitaplik.kitapEkle(new Kitap(kitapKodu, baslik, yazar, tur, sayfaSayisi));
        System.out.println("Kitap eklendi.");
    }

    private static void kitaplariListele(Kitaplik kitaplik) throws IOException {
        System.out.println("Sıralama: 1) Başlığa göre  2) Türe, sonra başlığa göre  3) Sayfa sayısı (azalan)");
        int secim = sayiOku("Seçiminiz: ");
        List<Kitap> kitaplar;
        switch (secim) {
            case 1 -> kitaplar = kitaplik.sirala(Comparator.comparing(Kitap::getBaslik));
            case 2 -> kitaplar = kitaplik.sirala(
                    Comparator.comparing(Kitap::getTur).thenComparing(Kitap::getBaslik));
            case 3 -> kitaplar = kitaplik.sirala(
                    Comparator.comparing(Kitap::getSayfaSayisi).reversed());
            default -> throw new IllegalArgumentException("Sıralama seçimi 1, 2 veya 3 olmalıdır.");
        }
        kitaplariYaz(kitaplar);
    }

    private static void kitaplariFiltrele(Kitaplik kitaplik) throws IOException {
        System.out.println("Filtre: 1) Bitenler  2) 300 sayfadan uzunlar  3) Türe göre  4) Yazara göre");
        int secim = sayiOku("Seçiminiz: ");
        List<Kitap> kitaplar;
        switch (secim) {
            case 1 -> kitaplar = kitaplik.filtrele(kitap -> kitap.getDurum() == OkumaDurumu.BITTI);
            case 2 -> kitaplar = kitaplik.filtrele(kitap -> kitap.getSayfaSayisi() > 300);
            case 3 -> {
                Tur tur = turSec();
                kitaplar = kitaplik.filtrele(kitap -> kitap.getTur() == tur);
            }
            case 4 -> {
                String aranan = metinOku("Yazar adında aranacak metin: ")
                        .toLowerCase(Locale.forLanguageTag("tr-TR"));
                kitaplar = kitaplik.filtrele(kitap ->
                        kitap.getYazar().toLowerCase(Locale.forLanguageTag("tr-TR")).contains(aranan));
            }
            default -> throw new IllegalArgumentException("Filtre seçimi 1 ile 4 arasında olmalıdır.");
        }
        kitaplariYaz(kitaplar);
    }

    private static void oturumEkle(Kitaplik kitaplik) throws IOException {
        String kitapKodu = metinOku("Kitap kodu: ");
        String tarihMetni = metinOku("Tarih (yyyy-aa-gg, boş = bugün): ");
        LocalDate tarih;
        try {
            tarih = tarihMetni.isBlank() ? LocalDate.now() : LocalDate.parse(tarihMetni);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Tarih yyyy-aa-gg biçiminde geçerli bir tarih olmalıdır.");
        }
        int okunanSayfa = sayiOku("Okunan sayfa: ");
        kitaplik.oturumEkle(kitapKodu, tarih, okunanSayfa);
        System.out.println("Okuma oturumu eklendi.");
    }

    private static void puanVer(Kitaplik kitaplik) throws IOException {
        String kitapKodu = metinOku("Kitap kodu: ");
        int puan = sayiOku("Puan (1-5): ");
        kitaplik.puanVer(kitapKodu, puan);
        System.out.println("Puan kaydedildi.");
    }

    private static void istatistikleriYaz(Kitaplik kitaplik) {
        List<Kitap> kitaplar = kitaplik.getKitaplar();
        System.out.println("Toplam kitap sayısı: " + kitaplar.size());
        for (OkumaDurumu durum : OkumaDurumu.values()) {
            int adet = kitaplik.filtrele(kitap -> kitap.getDurum() == durum).size();
            System.out.println(durum + ": " + adet);
        }

        Map<Tur, Integer> turToplamlari = kitaplik.turBazindaOkunanSayfa();
        if (turToplamlari.isEmpty()) {
            System.out.println("Tür bazında okunmuş sayfa yok.");
        } else {
            System.out.println("Tür bazında okunan sayfa:");
            turToplamlari.forEach((tur, sayfa) ->
                    System.out.println("  " + tur.getGorunenAd() + ": " + sayfa));
        }

        if (kitaplik.getOturumlar().isEmpty()) {
            System.out.println("Henüz okuma oturumu yok.");
        } else {
            kitaplik.enCokSayfaOkunanKitap().ifPresentOrElse(
                    kitap -> System.out.println("Oturumlarda en çok sayfa okunan kitap: "
                            + kitap.getBaslik() + " (" + kitap.getKitapKodu() + ")"),
                    () -> System.out.println("Oturumlarla eşleşen kitap bulunamadı.")
            );
        }

        OptionalDouble ortalamaPuan = kitaplik.ortalamaPuan();
        if (ortalamaPuan.isPresent()) {
            System.out.printf(Locale.forLanguageTag("tr-TR"), "Ortalama puan: %.2f%n", ortalamaPuan.getAsDouble());
        } else {
            System.out.println("Ortalama puan için puanlanmış bitmiş kitap yok.");
        }
    }

    private static void kitapSil(Kitaplik kitaplik) throws IOException {
        String kitapKodu = metinOku("Silinecek kitap kodu: ");
        kitaplik.kitapSil(kitapKodu);
        System.out.println("Kitap ve ona ait oturumlar silindi.");
    }

    private static void verileriKaydet(KitapDeposu depo, Kitaplik kitaplik) throws IOException {
        depo.kitaplariKaydet(kitaplik.getKitaplar());
        depo.oturumlariKaydet(kitaplik.getOturumlar());
        System.out.println("Veriler kaydedildi.");
    }

    private static Tur turSec() throws IOException {
        Tur[] turler = Tur.values();
        for (int indeks = 0; indeks < turler.length; indeks++) {
            System.out.println((indeks + 1) + ") " + turler[indeks].getGorunenAd());
        }
        int secim = sayiOku("Tür seçimi: ");
        if (secim < 1 || secim > turler.length) {
            throw new IllegalArgumentException("Geçersiz tür seçimi.");
        }
        return turler[secim - 1];
    }

    private static void kitaplariYaz(List<Kitap> kitaplar) {
        if (kitaplar.isEmpty()) {
            System.out.println("Gösterilecek kitap bulunamadı.");
            return;
        }
        kitaplar.forEach(kitap -> System.out.printf(
                "%s | %s | %s | %s | %d sayfa | %s | Puan: %d%n",
                kitap.getKitapKodu(),
                kitap.getBaslik(),
                kitap.getYazar(),
                kitap.getTur().getGorunenAd(),
                kitap.getSayfaSayisi(),
                kitap.getDurum(),
                kitap.getPuan()
        ));
    }

    private static int sayiOku(String istem) throws IOException {
        String metin = metinOku(istem);
        try {
            return Integer.parseInt(metin);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Lütfen sayı girin.");
        }
    }

    private static String metinOku(String istem) throws IOException {
        System.out.print(istem);
        String metin = GIRDİ.readLine();
        if (metin == null) {
            throw new GirdiBittiException();
        }
        return metin;
    }

    private static class GirdiBittiException extends RuntimeException {
    }
}
