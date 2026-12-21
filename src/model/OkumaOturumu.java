package model;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
public record OkumaOturumu(String kitapKodu, LocalDate tarih, int okunanSayfa) {
    public OkumaOturumu {
        if (kitapKodu == null || !kitapKodu.matches("KT-[0-9]{3}") || tarih == null || okunanSayfa <= 0)
            throw new IllegalArgumentException("Geçersiz oturum bilgisi.");
    }
    public String csvSatirinaCevir() { return kitapKodu + ";" + tarih + ";" + okunanSayfa; }
    public static OkumaOturumu csvSatirindanOlustur(String satir) {
        String[] parcalar = satir.split(";", -1);
        if (parcalar.length != 3) throw new IllegalArgumentException("Oturum alan sayısı geçersiz.");
        try { return new OkumaOturumu(parcalar[0], LocalDate.parse(parcalar[1]), Integer.parseInt(parcalar[2])); }
        catch (DateTimeParseException | NumberFormatException hata) {
            throw new IllegalArgumentException("Oturum tarihi veya sayfa sayısı geçersiz.");
        }
    }
}
