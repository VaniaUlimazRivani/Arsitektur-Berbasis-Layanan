package com.vania.peminjaman.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
public class Peminjaman {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate tanggalPinjam;        // sesuaikan penamaan agar konsisten camelCase
    private LocalDate tanggalDikembalikan;
    private LocalDate tanggalBatas;
    
    private Long anggotaId;
    private Long bukuId;
}
