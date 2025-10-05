package com.vania.peminjaman.VO;

import com.vania.peminjaman.model.Peminjaman;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResponseTemplateVO {
    private Peminjaman peminjaman;
    private Buku buku;
    private Anggota anggota;
    private Pengembalian pengembalian;
}
