package depo;
import model.*;
import java.util.List;
import java.io.IOException;
public interface KitapDeposu {
    void kitaplariKaydet(List<Kitap> kitaplar) throws IOException;
    List<Kitap> kitaplariYukle() throws IOException;
    void oturumlariKaydet(List<OkumaOturumu> oturumlar) throws IOException;
    List<OkumaOturumu> oturumlariYukle() throws IOException;
}
