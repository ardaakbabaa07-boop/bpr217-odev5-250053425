package depo;
import model.*;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;
public class CsvKitapDeposu implements KitapDeposu {
    private final Path kitapYolu = Path.of("veri", "kitaplar.csv");
    private final Path oturumYolu = Path.of("veri", "oturumlar.csv");
    private int atlananSatirSayisi;
    public int getAtlananSatirSayisi() { return atlananSatirSayisi; }
    public void kitaplariKaydet(List<Kitap> kitaplar) throws IOException {
        yaz(kitapYolu, "kitapKodu;baslik;yazar;tur;sayfaSayisi;durum;puan", kitaplar, Kitap::csvSatirinaCevir);
    }
    public void oturumlariKaydet(List<OkumaOturumu> oturumlar) throws IOException {
        yaz(oturumYolu, "kitapKodu;tarih;okunanSayfa", oturumlar, OkumaOturumu::csvSatirinaCevir);
    }
    private <T> void yaz(Path yol, String baslik, List<T> liste, Function<T, String> cevirici) throws IOException {
        Files.createDirectories(yol.getParent());
        try (BufferedWriter yazici = Files.newBufferedWriter(yol, StandardCharsets.UTF_8)) {
            yazici.write(baslik);
            yazici.newLine();
            for (T eleman : liste) { yazici.write(cevirici.apply(eleman)); yazici.newLine(); }
        }
    }
    public List<Kitap> kitaplariYukle() throws IOException {
        atlananSatirSayisi = 0;
        return oku(kitapYolu, Kitap::csvSatirindanOlustur);
    }
    public List<OkumaOturumu> oturumlariYukle() throws IOException {
        return oku(oturumYolu, OkumaOturumu::csvSatirindanOlustur);
    }
    private <T> List<T> oku(Path yol, Function<String, T> cevirici) throws IOException {
        List<T> sonuc = new ArrayList<>();
        if (!Files.exists(yol)) return sonuc;
        int satirNo = 1, atlanan = 0;
        try (BufferedReader okuyucu = Files.newBufferedReader(yol, StandardCharsets.UTF_8)) {
            okuyucu.readLine();
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                satirNo++;
                try { sonuc.add(cevirici.apply(satir)); }
                catch (IllegalArgumentException hata) {
                    atlanan++;
                    System.out.println(yol.getFileName() + " " + satirNo + ". satır atlandı: " + hata.getMessage());
                }
            }
        }
        atlananSatirSayisi += atlanan;
        System.out.println(yol.getFileName() + ": " + sonuc.size() + " yüklendi, " + atlanan + " atlandı.");
        return sonuc;
    }
}
