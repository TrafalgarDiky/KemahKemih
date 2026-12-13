package com.kelompok2.kemahkemih.config;

import com.kelompok2.kemahkemih.model.Akun;
import com.kelompok2.kemahkemih.repository.AkunRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// Status akun hanya dicek Spring Security saat login. Class ini mengeceknya di setiap halaman,
// jadi akun yang baru dinonaktifkan atau dihapus langsung dikeluarkan walaupun masih login
@Component
public class CekAkunAktif implements HandlerInterceptor, WebMvcConfigurer {

    private final AkunRepository akunRepository;

    public CekAkunAktif(AkunRepository akunRepository) {
        this.akunRepository = akunRepository;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).addPathPatterns("/staff/**", "/pemilik/**", "/pelanggan/**", "/akun/**");
    }

    // dijalankan sebelum controller. hasil false = permintaan dihentikan di sini
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (request.getUserPrincipal() == null) return true;

        boolean aktif = akunRepository.findByUsername(request.getUserPrincipal().getName())
                .map(Akun::getStatusAkun)
                .filter("Aktif"::equals)
                .isPresent();
        if (aktif) return true;

        request.logout();
        response.sendRedirect(request.getContextPath() + "/?keluar");
        return false;
    }
}
