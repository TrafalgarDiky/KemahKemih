package com.kelompok2.kemahkemih.config;

import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DatabaseConfig {

    // database bawaan XAMPP adalah MariaDB, tapi karena alamatnya jdbc:mysql Hibernate mengiranya MySQL.
    // akibatnya perintah pengunci stok ditulis "for update of ..." yang tidak dikenal MariaDB
    @Bean
    public HibernatePropertiesCustomizer jenisDatabase() {
        return properti -> properti.put("hibernate.dialect", "org.hibernate.dialect.MariaDBDialect");
    }
}
