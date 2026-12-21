package servis;
import model.*;
import depo.KitapDeposu;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Predicate;
public class Kitaplik {
    private final List<Kitap> kitaplar = new ArrayList<>();
    private final List<OkumaOturumu> oturumlar = new ArrayList<>();
    public void yukle(KitapDeposu depo) throws IOException {
        List<Kitap> yeniKitaplar = depo.kitaplariYukle();
        List<OkumaOturumu> yeniOturumlar = depo.oturumlariYukle();
        kitaplar.clear();
        kitaplar.addAll(yeniKitaplar);
        oturumlar.clear();
        oturumlar.addAll(yeniOturumlar);
    }
    public void kaydet(KitapDeposu depo) throws IOException {
        depo.kitaplariKaydet(kitaplar);
        depo.oturumlariKaydet(oturumlar);
    }
    public List<Kitap> getKitaplar() { return new ArrayList<>(kitaplar); }
    public List<OkumaOturumu> getOturumlar() { return new ArrayList<>(oturumlar); }
    private Kitap kitapBul(String kitapKodu) {
        for (Kitap kitap : kitaplar)
            if (kitap.getKitapKodu().equals(kitapKodu)) return kitap;
        throw new IllegalArgumentException("Kitap bulunamadı: " + kitapKodu);
    }
    public void kitapEkle(Kitap kitap) {
        for (Kitap kayitli : kitaplar)
            if (kayitli.getKitapKodu().equals(kitap.getKitapKodu()))
                throw new IllegalArgumentException("Kitap kodu zaten var.");
        kitaplar.add(kitap);
    }
    public List<Kitap> filtrele(Predicate<Kitap> kosul) {
        List<Kitap> sonuc = new ArrayList<>();
        for (Kitap kitap : kitaplar) if (kosul.test(kitap)) sonuc.add(kitap);
        return sonuc;
    }
    public List<Kitap> sirala(Comparator<Kitap> siralama) {
        List<Kitap> kopya = getKitaplar();
        kopya.sort(siralama);
        return kopya;
    }
    public int toplamOkunanSayfa(String kitapKodu) {
        int toplam = 0;
        for (OkumaOturumu oturum : oturumlar)
            if (oturum.kitapKodu().equals(kitapKodu)) toplam += oturum.okunanSayfa();
        return toplam;
    }
    public int toplamOkunanSayfa() {
        int toplam = 0;
        for (OkumaOturumu oturum : oturumlar) toplam += oturum.okunanSayfa();
        return toplam;
    }
    public void oturumEkle(String kitapKodu, LocalDate tarih, int okunanSayfa) {
        Kitap kitap = kitapBul(kitapKodu);
        if (kitap.getDurum() == OkumaDurumu.BITTI) throw new IllegalArgumentException("Bitmiş kitaba oturum eklenemez.");
        if (okunanSayfa <= 0 || okunanSayfa > kitap.getSayfaSayisi() - toplamOkunanSayfa(kitapKodu))
            throw new IllegalArgumentException("Okunan sayfa geçersiz veya kitap sınırını aşıyor.");
        OkumaOturumu oturum = new OkumaOturumu(kitapKodu, tarih, okunanSayfa);
        oturumlar.add(oturum);
        kitap.durumGuncelle(toplamOkunanSayfa(kitapKodu) == kitap.getSayfaSayisi() ? OkumaDurumu.BITTI : OkumaDurumu.OKUNUYOR);
    }
    public void kitapSil(String kitapKodu) {
        kitapBul(kitapKodu);
        kitaplar.removeIf(kitap -> kitap.getKitapKodu().equals(kitapKodu));
        oturumlar.removeIf(oturum -> oturum.kitapKodu().equals(kitapKodu));
    }
    public Map<Tur, Integer> turBazindaOkunanSayfa() {
        Map<Tur, Integer> toplamlar = new EnumMap<>(Tur.class);
        for (Tur tur : Tur.values()) toplamlar.put(tur, 0);
        for (OkumaOturumu oturum : oturumlar) {
            for (Kitap kitap : kitaplar)
                if (kitap.getKitapKodu().equals(oturum.kitapKodu()))
                    toplamlar.merge(kitap.getTur(), oturum.okunanSayfa(), Integer::sum);
        }
        return toplamlar;
    }
    public Map<String, List<OkumaOturumu>> kitapBazindaOturumlar() {
        Map<String, List<OkumaOturumu>> gruplar = new HashMap<>();
        for (OkumaOturumu oturum : oturumlar)
            gruplar.computeIfAbsent(oturum.kitapKodu(), kitapKodu -> new ArrayList<>()).add(oturum);
        return gruplar;
    }
    public void puanVer(String kitapKodu, int puan) { kitapBul(kitapKodu).puanVer(puan); }
}
