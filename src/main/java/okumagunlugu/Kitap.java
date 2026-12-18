package okumagunlugu;

public class Kitap {
    private final String kitapKodu;
    private final String baslik;
    private final String yazar;
    private final Tur tur;
    private final int sayfaSayisi;
    private OkumaDurumu durum;
    private int puan;

    public Kitap(String kitapKodu, String baslik, String yazar, Tur tur, int sayfaSayisi) {
        this(kitapKodu, baslik, yazar, tur, sayfaSayisi, OkumaDurumu.OKUNACAK, 0);
    }

    public Kitap(String kitapKodu, String baslik, String yazar, Tur tur, int sayfaSayisi,
                 OkumaDurumu durum, int puan) {
        if (kitapKodu == null || !kitapKodu.matches("KT-\\d{3}")) {
            throw new IllegalArgumentException("Kitap kodu KT- ve üç rakam biçiminde olmalıdır (ör. KT-007).");
        }
        this.kitapKodu = kitapKodu;
        this.baslik = metniDogrula(baslik, "Başlık");
        this.yazar = metniDogrula(yazar, "Yazar");
        if (tur == null) {
            throw new IllegalArgumentException("Tür boş olamaz.");
        }
        this.tur = tur;
        if (sayfaSayisi < 1 || sayfaSayisi > 3000) {
            throw new IllegalArgumentException("Sayfa sayısı 1 ile 3000 arasında olmalıdır.");
        }
        this.sayfaSayisi = sayfaSayisi;
        if (durum == null) {
            throw new IllegalArgumentException("Okuma durumu boş olamaz.");
        }
        this.durum = durum;
        puaniDogrula(puan, durum);
        this.puan = puan;
    }

    private static String metniDogrula(String metin, String alan) {
        if (metin == null) {
            throw new IllegalArgumentException(alan + " boş olamaz.");
        }
        String kirpilmisMetin = metin.trim();
        if (kirpilmisMetin.isBlank()) {
            throw new IllegalArgumentException(alan + " boş olamaz.");
        }
        if (kirpilmisMetin.contains(";")) {
            throw new IllegalArgumentException(alan + " noktalı virgül içeremez.");
        }
        return kirpilmisMetin;
    }

    private static void puaniDogrula(int puan, OkumaDurumu durum) {
        if (puan < 0 || puan > 5) {
            throw new IllegalArgumentException("Puan 0 veya 1 ile 5 arasında olmalıdır.");
        }
        if (puan > 0 && durum != OkumaDurumu.BITTI) {
            throw new IllegalArgumentException("Yalnızca biten kitaplara puan verilebilir.");
        }
    }

    public String getKitapKodu() {
        return kitapKodu;
    }

    public String getBaslik() {
        return baslik;
    }

    public String getYazar() {
        return yazar;
    }

    public Tur getTur() {
        return tur;
    }

    public int getSayfaSayisi() {
        return sayfaSayisi;
    }

    public OkumaDurumu getDurum() {
        return durum;
    }

    public int getPuan() {
        return puan;
    }

    void durumDegistir(OkumaDurumu yeniDurum) {
        if (yeniDurum == null) {
            throw new IllegalArgumentException("Okuma durumu boş olamaz.");
        }
        if (puan > 0 && yeniDurum != OkumaDurumu.BITTI) {
            throw new IllegalStateException("Puan verilmiş kitabın durumu BITTI olmalıdır.");
        }
        durum = yeniDurum;
    }

    void puanDegistir(int yeniPuan) {
        puaniDogrula(yeniPuan, durum);
        puan = yeniPuan;
    }

    public String csvSatirinaCevir() {
        return kitapKodu + ";" + baslik + ";" + yazar + ";" + tur.name() + ";"
                + sayfaSayisi + ";" + durum.name() + ";" + puan;
    }

    public static Kitap csvSatirindanOlustur(String satir) {
        if (satir == null) {
            throw new IllegalArgumentException("Bozuk kitap satırı: satır boş.");
        }
        String[] alanlar = satir.split(";", -1);
        if (alanlar.length != 7) {
            throw new IllegalArgumentException("Bozuk kitap satırı: 7 alan bekleniyor.");
        }
        try {
            int sayfaSayisi;
            int puan;
            try {
                sayfaSayisi = Integer.parseInt(alanlar[4]);
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Sayfa sayısı sayı değil.", exception);
            }
            try {
                puan = Integer.parseInt(alanlar[6]);
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Puan sayı değil.", exception);
            }
            return new Kitap(
                    alanlar[0],
                    alanlar[1],
                    alanlar[2],
                    Tur.valueOf(alanlar[3]),
                    sayfaSayisi,
                    OkumaDurumu.valueOf(alanlar[5]),
                    puan
            );
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Bozuk kitap satırı: " + exception.getMessage(), exception);
        }
    }
}
