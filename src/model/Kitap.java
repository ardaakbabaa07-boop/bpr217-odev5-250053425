package model;
public class Kitap {
    private final String kitapKodu, baslik, yazar;
    private final Tur tur;
    private final int sayfaSayisi;
    private OkumaDurumu durum;
    private int puan;
    public Kitap(String kitapKodu, String baslik, String yazar, Tur tur, int sayfaSayisi) {
        this(kitapKodu, baslik, yazar, tur, sayfaSayisi, OkumaDurumu.OKUNACAK, 0);
    }
    public Kitap(String kitapKodu, String baslik, String yazar, Tur tur, int sayfaSayisi, OkumaDurumu durum, int puan) {
        if (kitapKodu == null || !kitapKodu.matches("KT-[0-9]{3}"))
            throw new IllegalArgumentException("Kitap kodu KT- ve üç rakam olmalı.");
        this.baslik = metinDogrula(baslik, "Başlık");
        this.yazar = metinDogrula(yazar, "Yazar");
        if (tur == null || durum == null) throw new IllegalArgumentException("Tür ve durum zorunlu.");
        if (sayfaSayisi < 1 || sayfaSayisi > 3000) throw new IllegalArgumentException("Sayfa sayısı 1-3000 olmalı.");
        if (puan < 0 || puan > 5 || (puan != 0 && durum != OkumaDurumu.BITTI))
            throw new IllegalArgumentException("Geçersiz puan veya okuma durumu.");
        this.kitapKodu = kitapKodu;
        this.tur = tur;
        this.sayfaSayisi = sayfaSayisi;
        this.durum = durum;
        this.puan = puan;
    }
    private String metinDogrula(String metin, String alan) {
        if (metin == null || metin.isBlank() || metin.contains(";") || metin.contains("\n") || metin.contains("\r"))
            throw new IllegalArgumentException(alan + " boş olamaz, ayıraç veya satır sonu içeremez.");
        return metin.trim();
    }
    public String getKitapKodu() { return kitapKodu; }
    public String getBaslik() { return baslik; }
    public String getYazar() { return yazar; }
    public Tur getTur() { return tur; }
    public int getSayfaSayisi() { return sayfaSayisi; }
    public OkumaDurumu getDurum() { return durum; }
    public int getPuan() { return puan; }
    public void durumGuncelle(OkumaDurumu yeniDurum) {
        if (yeniDurum == null || (puan > 0 && yeniDurum != OkumaDurumu.BITTI))
            throw new IllegalArgumentException("Geçersiz durum.");
        durum = yeniDurum;
    }
    public void puanVer(int yeniPuan) {
        if (durum != OkumaDurumu.BITTI) throw new IllegalStateException("Yalnızca bitmiş kitaba puan verilir.");
        if (yeniPuan < 1 || yeniPuan > 5) throw new IllegalArgumentException("Puan 1-5 arasında olmalı.");
        puan = yeniPuan;
    }
    public String csvSatirinaCevir() {
        return kitapKodu + ";" + baslik + ";" + yazar + ";" + tur.name() + ";" + sayfaSayisi + ";" + durum.name() + ";" + puan;
    }
    public static Kitap csvSatirindanOlustur(String satir) {
        String[] parcalar = satir.split(";", -1);
        if (parcalar.length != 7) throw new IllegalArgumentException("Eksik veya fazla alan.");
        int sayfa, puan;
        try { sayfa = Integer.parseInt(parcalar[4]); }
        catch (NumberFormatException hata) { throw new IllegalArgumentException("Sayfa sayısı sayı değil."); }
        try { puan = Integer.parseInt(parcalar[6]); }
        catch (NumberFormatException hata) { throw new IllegalArgumentException("Puan sayı değil."); }
        Tur tur;
        OkumaDurumu durum;
        try { tur = Tur.valueOf(parcalar[3]); durum = OkumaDurumu.valueOf(parcalar[5]); }
        catch (IllegalArgumentException hata) { throw new IllegalArgumentException("Bilinmeyen tür veya durum."); }
        return new Kitap(parcalar[0], parcalar[1], parcalar[2], tur, sayfa, durum, puan);
    }
    @Override public String toString() {
        return kitapKodu + " | " + baslik + " | " + yazar + " | " + tur + " | " + sayfaSayisi + " | " + durum + " | " + puan;
    }
}
