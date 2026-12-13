package com.kelompok2.kemahkemih.config;

import org.hibernate.dialect.MariaDBDialect;
import org.hibernate.engine.jdbc.dialect.spi.DialectResolutionInfo;

// XAMPP membawa MariaDB 10.4, yang belum mengenal perintah "alter table if exists ..." (baru ada di 10.5).
// tanpa pengaturan ini, kolom baru di class model tidak pernah ditambahkan ke tabelnya
public class DialekXampp extends MariaDBDialect {

    public DialekXampp(DialectResolutionInfo info) {
        super(info);
    }

    @Override
    public boolean supportsIfExistsAfterAlterTable() {
        return false;
    }
}
