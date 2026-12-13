package com.kelompok2.kemahkemih.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.web.SecurityFilterChain;
import java.io.IOException;
import java.util.Set;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // halaman publik: boleh dibuka tanpa login
                .requestMatchers("/", "/login", "/daftar", "/katalog/**", "/akses-ditolak",
                                 "/css/**", "/js/**", "/img/**", "/fonts/**", "/uploads/**").permitAll()
                // hak akses per role
                .requestMatchers("/pemilik/**").hasRole("PEMILIK")
                .requestMatchers("/staff/**").hasAnyRole("PEMILIK", "KARYAWAN")
                .requestMatchers("/pelanggan/**").hasRole("PELANGGAN")
                // selain itu wajib login
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")                     // pakai halaman login buatan kita
                .successHandler(this::arahkanSesuaiRole) // setelah login, arahkan sesuai role
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .exceptionHandling(ex -> ex.accessDeniedPage("/akses-ditolak"));

        return http.build();
    }

    // pelanggan -> beranda pelanggan, pemilik & karyawan -> dashboard staff
    private void arahkanSesuaiRole(HttpServletRequest request, HttpServletResponse response,
                                   Authentication authentication) throws IOException {
        Set<String> roles = AuthorityUtils.authorityListToSet(authentication.getAuthorities());
        if (roles.contains("ROLE_PELANGGAN")) {
            response.sendRedirect("/pelanggan/beranda");
        } else {
            response.sendRedirect("/staff/dashboard");
        }
    }
}