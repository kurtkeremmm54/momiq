package com.momiq.ayar;

import com.momiq.depo.BebekGelisimDeposu;
import com.momiq.depo.SaglikIcerigiDeposu;
import com.momiq.model.BebekGelisim;
import com.momiq.model.SaglikIcerigi;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/**
 * Sağlık içeriklerini açılışta JSON dosyalarından veritabanına aktarır.
 * İçerik değiştirmek için yalnızca resources/icerik klasöründeki dosyaları düzenlemek yeterlidir.
 */
@Component
public class IcerikYukleyici implements ApplicationRunner {

    private final BebekGelisimDeposu gelisimDeposu;
    private final SaglikIcerigiDeposu icerikDeposu;
    private final JsonMapper json;

    public IcerikYukleyici(BebekGelisimDeposu gelisimDeposu, SaglikIcerigiDeposu icerikDeposu, JsonMapper json) {
        this.gelisimDeposu = gelisimDeposu;
        this.icerikDeposu = icerikDeposu;
        this.json = json;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments degiskenler) throws IOException {
        gelisimDeposu.deleteAllInBatch();
        gelisimDeposu.saveAll(List.of(oku("bebek-gelisimleri.json", BebekGelisim[].class)));
        icerikDeposu.deleteAllInBatch();
        icerikDeposu.saveAll(List.of(oku("saglik-icerikleri.json", SaglikIcerigi[].class)));
    }

    private <T> T oku(String dosya, Class<T> tur) throws IOException {
        try (InputStream girdi = new ClassPathResource("icerik/" + dosya).getInputStream()) {
            return json.readValue(girdi, tur);
        }
    }
}
