package com.vania.peminjaman.dto;

import com.vania.peminjaman.model.Peminjaman;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.temporal.ChronoUnit;

@Data
@NoArgsConstructor
public class PeminjamanDto {
    private Peminjaman peminjaman;
    private Double denda;

    public PeminjamanDto(Peminjaman peminjaman) {
        this.peminjaman = peminjaman;
        this.denda = calculateDenda();
    }

    private Double calculateDenda() {
        if (peminjaman.getTanggalDikembalikan() != null && peminjaman.getTanggalBatas() != null) {
            if (peminjaman.getTanggalDikembalikan().isAfter(peminjaman.getTanggalBatas())) {
                long daysOverdue = ChronoUnit.DAYS.between(
                    peminjaman.getTanggalBatas(),
                    peminjaman.getTanggalDikembalikan()
                );
                return daysOverdue * 1000.0;
            }
        }
        return 0.0;
    }
}
