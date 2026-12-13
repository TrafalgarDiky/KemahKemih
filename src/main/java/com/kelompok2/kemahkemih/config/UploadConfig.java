package com.kelompok2.kemahkemih.config;

import com.kelompok2.kemahkemih.service.FotoService;
import jakarta.servlet.MultipartConfigElement;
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
    // supaya pengguna mendapat pesan yang jelas, bukan halaman error
    @Bean
    public MultipartConfigElement multipartConfigElement() {
        long sepuluhMb = 10L * 1024 * 1024;
        return new MultipartConfigElement(null, sepuluhMb, sepuluhMb + 1024 * 1024, 0);
    }
}
