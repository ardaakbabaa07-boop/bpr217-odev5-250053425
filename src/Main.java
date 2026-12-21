import model.*;
import depo.*;
import servis.Kitaplik;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

public class Main {
    private final Scanner girdi = new Scanner(System.in);
    private final Kitaplik kitaplik = new Kitaplik();
    private final CsvKitapDeposu depo = new CsvKitapDeposu();
    public static void main(String[] args) {
        System.out.println("BPR217 Ödev 5 | Arda Akbaba | 250053425");
        new Main().calistir();
    }
    private void calistir() {
        try { kitaplik.yukle(depo); }
        catch (IOException hata) { System.out.println("Yükleme hatası: " + hata.getMessage()); return; }
        while (true) {
            System.out.println("\n1) Kitap ekle  2) Listele  3) Filtrele  4) Oturum ekle\n5) Puan ver  6) İstatistikler  7) Sil  8) Kaydet  0) Kaydet ve çık");
            if (!girdi.hasNextLine()) return;
            try {
                switch (oku("Seçim")) {
                    case "1" -> kitapEkle();
                    case "2" -> listele();
                    case "3" -> filtrele();
                    case "4" -> {
                        String kod = oku("Kitap kodu");
                        String tarih = oku("Tarih (yyyy-aa-gg, boşsa bugün)");
                        kitaplik.oturumEkle(kod, tarih.isBlank() ? LocalDate.now() : LocalDate.parse(tarih), sayiOku("Okunan sayfa"));
                    }
                    case "5" -> kitaplik.puanVer(oku("Kitap kodu"), sayiOku("Puan"));
                    case "6" -> istatistikler();
                    case "7" -> kitaplik.kitapSil(oku("Kitap kodu"));
                    case "8" -> kaydet();
                    case "0" -> { kaydet(); return; }
                    default -> System.out.println("Geçersiz menü seçimi.");
                }
            } catch (IOException | RuntimeException hata) {
                System.out.println("Hata: " + hata.getMessage());
            }
        }
    }
    private String oku(String mesaj) {
        System.out.print(mesaj + ": ");
        return girdi.nextLine().trim();
    }
    private int sayiOku(String mesaj) {
        try { return Integer.parseInt(oku(mesaj)); }
        catch (NumberFormatException hata) { throw new IllegalArgumentException("Sayı giriniz."); }
    }
    private Tur turOku() {
        System.out.println(Arrays.toString(Tur.values()));
        System.out.println("Tür kodları: ROMAN BILIM TARIH KISISEL_GELISIM DIGER");
        return Tur.valueOf(oku("Tür").toUpperCase(Locale.ROOT));
    }
    private void kitapEkle() {
        Kitap kitap = new Kitap(oku("Kod"), oku("Başlık"), oku("Yazar"), turOku(), sayiOku("Sayfa"));
        kitaplik.kitapEkle(kitap);
        System.out.println("Kitap eklendi.");
    }
    private void listele() {
        String secim = oku("1 Başlık / 2 Tür+başlık / 3 Sayfa azalan");
        Comparator<Kitap> siralama = switch (secim) {
            case "1" -> Comparator.comparing(Kitap::getBaslik);
            case "2" -> Comparator.comparing(Kitap::getTur).thenComparing(Kitap::getBaslik);
            case "3" -> Comparator.comparingInt(Kitap::getSayfaSayisi).reversed();
            default -> throw new IllegalArgumentException("Geçersiz sıralama.");
        };
        kitaplik.sirala(siralama).forEach(System.out::println);
    }
    private void filtrele() {
        List<Kitap> sonuc = switch (oku("1 Bitenler / 2 >300 sayfa / 3 Tür / 4 Yazar")) {
            case "1" -> kitaplik.filtrele(kitap -> kitap.getDurum() == OkumaDurumu.BITTI);
            case "2" -> kitaplik.filtrele(kitap -> kitap.getSayfaSayisi() > 300);
            case "3" -> {
                Tur secilenTur = turOku();
                yield kitaplik.filtrele(kitap -> kitap.getTur() == secilenTur);
            }
            case "4" -> {
                String arama = oku("Yazar").toLowerCase(Locale.ROOT);
                yield kitaplik.filtrele(kitap -> kitap.getYazar().toLowerCase(Locale.ROOT).contains(arama));
            }
            default -> throw new IllegalArgumentException("Geçersiz filtre.");
        };
        if (sonuc.isEmpty()) System.out.println("Sonuç yok.");
        sonuc.forEach(System.out::println);
    }
    private void istatistikler() {
        System.out.println("Toplam kitap: " + kitaplik.getKitaplar().size());
        for (OkumaDurumu durum : OkumaDurumu.values())
            System.out.println(durum + ": " + kitaplik.filtrele(kitap -> kitap.getDurum() == durum).size());
        kitaplik.turBazindaOkunanSayfa().forEach((tur, sayfa) -> System.out.println(tur + ": " + sayfa + " sayfa"));
        Kitap enCokOkunan = null;
        int enCokSayfa = 0, puanToplami = 0, puanliSayisi = 0;
        for (Kitap kitap : kitaplik.getKitaplar()) {
            int sayfa = kitaplik.toplamOkunanSayfa(kitap.getKitapKodu());
            if (sayfa > enCokSayfa) { enCokSayfa = sayfa; enCokOkunan = kitap; }
            if (kitap.getDurum() == OkumaDurumu.BITTI && kitap.getPuan() > 0) {
                puanToplami += kitap.getPuan(); puanliSayisi++;
            }
        }
        System.out.println(enCokOkunan == null ? "Henüz oturum yok." : "En çok okunan: " + enCokOkunan.getBaslik() + " (" + enCokSayfa + " sayfa)");
        System.out.println(puanliSayisi == 0 ? "Henüz puan yok." : "Ortalama puan: " + (double) puanToplami / puanliSayisi);
    }
    private void kaydet() throws IOException {
        kitaplik.kaydet(depo);
        System.out.println("Veriler kaydedildi.");
    }
}
