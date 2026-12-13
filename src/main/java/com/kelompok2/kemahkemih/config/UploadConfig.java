package com.kelompok2.kemahkemih.config;

import com.kelompok2.kemahkemih.service.FotoService;
import jakarta.servlet.MultipartConfigElement;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class UploadConfig implements WebMvcConfigurer {

    // alamat /uploads/namafile.jpg mengambil file dari folder uploads/ di komputer
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + FotoService.FOLDER.toString().replace('\\', '/') + "/");
    }

    // batas server dibuat 10 MB (bawaan Spring 1 MB), batas 2 MB dicek di FotoService
    // supaya pengguna mendapat pesan yang jelas, bukan halaman error.
    // total satu kiriman 100 MB, karena form komplain bisa berisi foto untuk banyak barang
    @Bean
    public MultipartConfigElement multipartConfigElement() {
        long sepuluhMb = 10L * 1024 * 1024;
        return new MultipartConfigElement(null, sepuluhMb, 10 * sepuluhMb, 0);
    }

    // Tomcat membatasi 50 isian per kiriman, terlalu sedikit untuk komplain banyak barang (3 isian per barang)
    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> batasIsianUpload() {
        return tomcat -> tomcat.addConnectorCustomizers(konektor -> konektor.setMaxPartCount(300));
    }
}
