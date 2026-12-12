package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.model.Akun;
import com.kelompok2.kemahkemih.repository.AkunRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AkunUserDetailsService implements UserDetailsService {

    private final AkunRepository akunRepository;

    public AkunUserDetailsService(AkunRepository akunRepository) {
        this.akunRepository = akunRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Akun akun = akunRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Username tidak ditemukan: " + username));

        return User.withUsername(akun.getUsername())
                .password(akun.getPassword())                    // sudah hash BCrypt
                .roles(akun.getRole())                           // PEMILIK -> ROLE_PEMILIK
                .disabled(!"Aktif".equals(akun.getStatusAkun())) // akun Nonaktif tidak bisa login
                .build();
    }
}