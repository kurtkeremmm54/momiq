CREATE TABLE `bebek_gelisimleri` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `anne_degisimleri` varchar(1000) NOT NULL,
  `benzetme` varchar(60) DEFAULT NULL,
  `boy_cm` decimal(4,1) DEFAULT NULL,
  `gelisim` varchar(1000) NOT NULL,
  `hafta` int NOT NULL,
  `hazirlik` varchar(1000) NOT NULL,
  `inceleyen_uzman_rolu` varchar(100) DEFAULT NULL,
  `kaynak_adi` varchar(200) NOT NULL,
  `kaynak_adresi` varchar(300) NOT NULL,
  `son_gozden_gecirme` date NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK18xkb4un9a761f42huisqrt5s` (`hafta`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE `bildirim_ayarlari` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `bildirimler_acik` bit(1) NOT NULL,
  `gunluk_hatirlatma` bit(1) NOT NULL,
  `gunluk_saat` time NOT NULL,
  `haftalik_ozet` bit(1) NOT NULL,
  `randevu_hatirlatma` bit(1) NOT NULL,
  `sessiz_baslangic` time NOT NULL,
  `sessiz_bitis` time NOT NULL,
  `son_bildirilen_hafta` int DEFAULT NULL,
  `son_gunluk_bildirim` date DEFAULT NULL,
  `susturma_bitis` datetime(6) DEFAULT NULL,
  `kullanici_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK3c0iwacygbe4k13xju4qxfxh6` (`kullanici_id`),
  CONSTRAINT `FKonqeuo2s8ci81krt2uk4wd7hl` FOREIGN KEY (`kullanici_id`) REFERENCES `kullanicilar` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE `gebelik_bilgileri` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `durum` enum('ARA_VERILDI','DEVAM_EDIYOR','DOGUM_YAPTI','SONA_ERDI') NOT NULL,
  `durum_tarihi` date DEFAULT NULL,
  `saglik_ekibi_telefonu` varchar(20) DEFAULT NULL,
  `tahmini_dogum_tarihi` date NOT NULL,
  `kullanici_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKsbjnjobjd3e1bar7m6t1ng79t` (`kullanici_id`),
  CONSTRAINT `FK9vjudctvc7leat8vvq1cnqht1` FOREIGN KEY (`kullanici_id`) REFERENCES `kullanicilar` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE `gunluk_durumlar` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `aciklama` text,
  `belirtiler` text,
  `ruh_hali` enum('DALGALI','HUZURLU','KAYGILI','MUTLU','UZGUN','YORGUN') DEFAULT NULL,
  `tarih` date NOT NULL,
  `kullanici_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKhfaupf3dpg1531708eekwgflc` (`kullanici_id`,`tarih`),
  CONSTRAINT `FK8dcbbltcmorvbmwakb3wod7gp` FOREIGN KEY (`kullanici_id`) REFERENCES `kullanicilar` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE `kilo_kayitlari` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `aciklama` text,
  `kilo` decimal(5,2) NOT NULL,
  `tarih` date NOT NULL,
  `kullanici_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK6s86djnx5c4h4wmywonr5exfb` (`kullanici_id`),
  CONSTRAINT `FK6s86djnx5c4h4wmywonr5exfb` FOREIGN KEY (`kullanici_id`) REFERENCES `kullanicilar` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE `kisisel_notlar` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `baslik` text,
  `guncellenme` datetime(6) NOT NULL,
  `metin` text,
  `kullanici_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK68h1w4tgg0asr608gcp6f3xi7` (`kullanici_id`),
  CONSTRAINT `FK68h1w4tgg0asr608gcp6f3xi7` FOREIGN KEY (`kullanici_id`) REFERENCES `kullanicilar` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE `kontrol_listeleri` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `metin` text,
  `tamamlandi` bit(1) NOT NULL,
  `tur` enum('DOGUM_PLANI','DOKTOR_SORULARI','HASTANE_CANTASI') NOT NULL,
  `kullanici_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKes9dgd24w51nsqw3wt0gp0gs6` (`kullanici_id`),
  CONSTRAINT `FKes9dgd24w51nsqw3wt0gp0gs6` FOREIGN KEY (`kullanici_id`) REFERENCES `kullanicilar` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE `kullanicilar` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `ad` varchar(60) NOT NULL,
  `animasyon_kapali` bit(1) NOT NULL,
  `buyuk_yazi` bit(1) NOT NULL,
  `demo` bit(1) NOT NULL,
  `dil` varchar(5) NOT NULL,
  `eposta` varchar(120) NOT NULL,
  `kayit_tarihi` datetime(6) NOT NULL,
  `kilo_birimi` enum('KG','LB') NOT NULL,
  `sade_gorunum` bit(1) NOT NULL,
  `sifre` varchar(100) NOT NULL,
  `yapay_zeka_onayi` bit(1) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKfvcaxr8abddlydga6c4wa16nt` (`eposta`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE `paylasim_izinleri` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `davet_kodu` varchar(12) DEFAULT NULL,
  `etiket` varchar(60) NOT NULL,
  `hafta_paylas` bit(1) NOT NULL,
  `kilo_paylas` bit(1) NOT NULL,
  `kod_son_tarihi` datetime(6) DEFAULT NULL,
  `not_paylas` bit(1) NOT NULL,
  `randevu_paylas` bit(1) NOT NULL,
  `izleyici_id` bigint DEFAULT NULL,
  `sahip_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6ojhx3b3qbo833qivxy4rufep` (`davet_kodu`),
  KEY `FK51p45d0isd0fa2lkl6cvx18te` (`izleyici_id`),
  KEY `FK6fo7syvru7wv19imth2plx9u7` (`sahip_id`),
  CONSTRAINT `FK51p45d0isd0fa2lkl6cvx18te` FOREIGN KEY (`izleyici_id`) REFERENCES `kullanicilar` (`id`) ON DELETE CASCADE,
  CONSTRAINT `FK6fo7syvru7wv19imth2plx9u7` FOREIGN KEY (`sahip_id`) REFERENCES `kullanicilar` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE `randevular` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `aciklama` text,
  `baslik` varchar(120) NOT NULL,
  `hatirlatildi` bit(1) NOT NULL,
  `hatirlatma_dakika` int DEFAULT NULL,
  `tarih_saat` datetime(6) NOT NULL,
  `tur` enum('DIGER','DOKTOR','EBE') NOT NULL,
  `yer` varchar(150) DEFAULT NULL,
  `kullanici_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKub2u2qo2od6q44rge21djesy` (`kullanici_id`),
  CONSTRAINT `FKub2u2qo2od6q44rge21djesy` FOREIGN KEY (`kullanici_id`) REFERENCES `kullanicilar` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE `saglik_icerikleri` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `anahtar_kelimeler` varchar(500) NOT NULL,
  `baslik` varchar(120) NOT NULL,
  `inceleyen_uzman_rolu` varchar(100) DEFAULT NULL,
  `kaynak_adi` varchar(200) NOT NULL,
  `kaynak_adresi` varchar(300) NOT NULL,
  `metin` varchar(2000) NOT NULL,
  `son_gozden_gecirme` date NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKiyxsx5ci2uixmoqte8exb2bo7` (`baslik`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE `siparis_urunleri` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `adet` int NOT NULL,
  `birim_fiyat` decimal(10,2) NOT NULL,
  `urun_adi` varchar(100) NOT NULL,
  `siparis_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK3kepjwvxx4cwbdfbmbgpiq5mx` (`siparis_id`),
  CONSTRAINT `FK3kepjwvxx4cwbdfbmbgpiq5mx` FOREIGN KEY (`siparis_id`) REFERENCES `siparisler` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE `siparisler` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `durum` enum('BASARILI','BASARISIZ','BEKLIYOR') NOT NULL,
  `iyzico_no` varchar(50) DEFAULT NULL,
  `olusturma` datetime(6) NOT NULL,
  `premium_bitis` datetime(6) DEFAULT NULL,
  `token` varchar(100) DEFAULT NULL,
  `toplam_tutar` decimal(10,2) NOT NULL,
  `kullanici_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKde5pwpw66vihnb9d8gdali84b` (`token`),
  KEY `FKkhy8r92cpdo6tnw3crupugkkh` (`kullanici_id`),
  CONSTRAINT `FKkhy8r92cpdo6tnw3crupugkkh` FOREIGN KEY (`kullanici_id`) REFERENCES `kullanicilar` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE `tekme_kayitlari` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `tur` enum('DONME','KIPIRTI','TEKME') NOT NULL,
  `zaman` datetime(6) NOT NULL,
  `oturum_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKqk3fcvs1jqdo2a84fqxbj8k1t` (`oturum_id`),
  CONSTRAINT `FKqk3fcvs1jqdo2a84fqxbj8k1t` FOREIGN KEY (`oturum_id`) REFERENCES `tekme_oturumlari` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE `tekme_oturumlari` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `baslangic` datetime(6) NOT NULL,
  `bitis` datetime(6) DEFAULT NULL,
  `kullanici_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK2rwos5w38l5uuqlkcs1i02rpc` (`kullanici_id`),
  CONSTRAINT `FK2rwos5w38l5uuqlkcs1i02rpc` FOREIGN KEY (`kullanici_id`) REFERENCES `kullanicilar` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
