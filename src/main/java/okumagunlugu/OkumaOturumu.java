package okumagunlugu;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public record OkumaOturumu(String kitapKodu, LocalDate tarih, int okunanSayfa) {
    public OkumaOturumu {
        if (kitapKodu == null || kitapKodu.isBlank()) {
            throw new IllegalArgumentException("Kitap kodu boş olamaz.");
        }
        if (tarih == null) {
            throw new IllegalArgumentException("Oturum tarihi boş olamaz.");
        }
        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("Okunan sayfa sayısı sıfırdan büyük olmalıdır.");
        }
    }

    public String csvSatirinaCevir() {
        return kitapKodu + ";" + tarih + ";" + okunanSayfa;
    }

    public static OkumaOturumu csvSatirindanOlustur(String satir) {
        if (satir == null) {
            throw new IllegalArgumentException("Bozuk oturum satırı: satır boş.");
        }
        String[] alanlar = satir.split(";", -1);
        if (alanlar.length != 3) {
            throw new IllegalArgumentException("Bozuk oturum satırı: 3 alan bekleniyor.");
        }
        try {
            int okunanSayfa;
            try {
                okunanSayfa = Integer.parseInt(alanlar[2]);
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Okunan sayfa sayısı sayı değil.", exception);
            }
            return new OkumaOturumu(
                    alanlar[0],
                    LocalDate.parse(alanlar[1]),
                    okunanSayfa
            );
        } catch (DateTimeParseException | NumberFormatException exception) {
            throw new IllegalArgumentException("Bozuk oturum satırı: " + exception.getMessage(), exception);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Bozuk oturum satırı: " + exception.getMessage(), exception);
        }
    }
}
