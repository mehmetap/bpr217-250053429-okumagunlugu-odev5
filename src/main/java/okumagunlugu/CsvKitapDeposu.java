package okumagunlugu;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvKitapDeposu implements KitapDeposu {
    private static final Path KITAPLAR_YOLU = Path.of("veri", "kitaplar.csv");
    private static final Path OTURUMLAR_YOLU = Path.of("veri", "oturumlar.csv");
    private static final String KITAPLAR_BASLIGI =
            "kitapKodu;baslik;yazar;tur;sayfaSayisi;durum;puan";
    private static final String OTURUMLAR_BASLIGI = "kitapKodu;tarih;okunanSayfa";

    @Override
    public void kitaplariKaydet(List<Kitap> kitaplar) throws IOException {
        dosyayiKaydet(KITAPLAR_YOLU, KITAPLAR_BASLIGI, kitaplar);
    }

    @Override
    public List<Kitap> kitaplariYukle() throws IOException {
        List<Kitap> kitaplar = new ArrayList<>();
        int atlananSatir = 0;
        int satirNumarasi = 0;
        if (Files.exists(KITAPLAR_YOLU)) {
            try (BufferedReader okuyucu = Files.newBufferedReader(KITAPLAR_YOLU, StandardCharsets.UTF_8)) {
                String satir;
                while ((satir = okuyucu.readLine()) != null) {
                    satirNumarasi++;
                    if (satirNumarasi == 1) {
                        continue;
                    }
                    try {
                        kitaplar.add(Kitap.csvSatirindanOlustur(satir));
                    } catch (IllegalArgumentException exception) {
                        atlananSatir++;
                        System.out.println("kitaplar.csv " + satirNumarasi + ". satır atlandı: "
                                + exception.getMessage());
                    }
                }
            }
        }
        System.out.println("kitaplar.csv: " + kitaplar.size() + " satır yüklendi, "
                + atlananSatir + " satır atlandı.");
        return kitaplar;
    }

    @Override
    public void oturumlariKaydet(List<OkumaOturumu> oturumlar) throws IOException {
        dosyayiKaydet(OTURUMLAR_YOLU, OTURUMLAR_BASLIGI, oturumlar);
    }

    @Override
    public List<OkumaOturumu> oturumlariYukle() throws IOException {
        List<OkumaOturumu> oturumlar = new ArrayList<>();
        int atlananSatir = 0;
        int satirNumarasi = 0;
        if (Files.exists(OTURUMLAR_YOLU)) {
            try (BufferedReader okuyucu = Files.newBufferedReader(OTURUMLAR_YOLU, StandardCharsets.UTF_8)) {
                String satir;
                while ((satir = okuyucu.readLine()) != null) {
                    satirNumarasi++;
                    if (satirNumarasi == 1) {
                        continue;
                    }
                    try {
                        oturumlar.add(OkumaOturumu.csvSatirindanOlustur(satir));
                    } catch (IllegalArgumentException exception) {
                        atlananSatir++;
                        System.out.println("oturumlar.csv " + satirNumarasi + ". satır atlandı: "
                                + exception.getMessage());
                    }
                }
            }
        }
        System.out.println("oturumlar.csv: " + oturumlar.size() + " satır yüklendi, "
                + atlananSatir + " satır atlandı.");
        return oturumlar;
    }

    private static <T> void dosyayiKaydet(Path yol, String baslik, List<T> satirlar) throws IOException {
        Path klasor = yol.getParent();
        if (klasor != null) {
            Files.createDirectories(klasor);
        }
        try (BufferedWriter yazici = Files.newBufferedWriter(yol, StandardCharsets.UTF_8)) {
            yazici.write(baslik);
            yazici.newLine();
            for (T satir : satirlar) {
                String csvSatiri;
                if (satir instanceof Kitap kitap) {
                    csvSatiri = kitap.csvSatirinaCevir();
                } else if (satir instanceof OkumaOturumu oturum) {
                    csvSatiri = oturum.csvSatirinaCevir();
                } else {
                    throw new IllegalArgumentException("Desteklenmeyen CSV satırı.");
                }
                yazici.write(csvSatiri);
                yazici.newLine();
            }
        }
    }
}
