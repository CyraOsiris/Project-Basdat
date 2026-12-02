package com.sistem.inventaris.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class PetugasWebConfig implements WebMvcConfigurer {

    private final PetugasAuthInterceptor petugasAuthInterceptor;

    public PetugasWebConfig(PetugasAuthInterceptor petugasAuthInterceptor) {
        this.petugasAuthInterceptor = petugasAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(petugasAuthInterceptor)
                .addPathPatterns("/petugas", "/petugas/**")
                .excludePathPatterns(
                        "/petugas/login",
                        "/petugas/login/proses",
                        "/petugas/logout"
                );

        registry.addInterceptor(petugasAuthInterceptor)
                .addPathPatterns(
                        "/barang/tambah",
                        "/barang/edit/**",
                        "/barang/simpan",
                        "/barang/hapus/**",
                        "/api/pengembalian/**",
                        "/api/denda/**"
                );
    }
}
