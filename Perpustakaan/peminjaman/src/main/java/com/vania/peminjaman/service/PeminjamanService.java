package com.vania.peminjaman.service;

import com.vania.peminjaman.dto.PeminjamanDto;
import com.vania.peminjaman.dto.PeminjamanMessage;
import com.vania.peminjaman.model.Peminjaman;
import com.vania.peminjaman.repository.PeminjamanRepository;
import com.vania.peminjaman.VO.Anggota;
import com.vania.peminjaman.VO.Buku;
import com.vania.peminjaman.VO.Pengembalian;
import com.vania.peminjaman.VO.ResponseTemplateVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class PeminjamanService {

    @Autowired
    private PeminjamanRepository peminjamanRepository;

    @Autowired
    private DiscoveryClient discoveryClient;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private PeminjamanProducerService peminjamanProducerService;

    public List<Peminjaman> getAllPeminjaman() {
        return peminjamanRepository.findAll();
    }

    public Peminjaman getPeminjamanById(Long id) {
        return peminjamanRepository.findById(id).orElse(null);
    }

    public Peminjaman createPeminjaman(Peminjaman peminjaman) {
        Peminjaman savedPeminjaman = peminjamanRepository.save(peminjaman);

        // Kirim notifikasi ke RabbitMQ
        PeminjamanMessage message = new PeminjamanMessage(
            savedPeminjaman.getId(),
            savedPeminjaman.getAnggotaId(),
            savedPeminjaman.getBukuId()
        );
        peminjamanProducerService.sendPeminjamanNotification(message);

        return savedPeminjaman;
    }

    public Peminjaman updatePeminjaman(Long id, Peminjaman peminjamanDetails) {
        Peminjaman peminjaman = peminjamanRepository.findById(id).orElse(null);
        if (peminjaman != null) {
            peminjaman.setTanggalPinjam(peminjamanDetails.getTanggalPinjam());
            peminjaman.setTanggalDikembalikan(peminjamanDetails.getTanggalDikembalikan());
            peminjaman.setTanggalBatas(peminjamanDetails.getTanggalBatas());
            peminjaman.setAnggotaId(peminjamanDetails.getAnggotaId());
            peminjaman.setBukuId(peminjamanDetails.getBukuId());
            return peminjamanRepository.save(peminjaman);
        }
        return null;
    }

    public void deletePeminjaman(Long id) {
        peminjamanRepository.deleteById(id);
    }

    public List<ResponseTemplateVO> getPeminjamanWithDetailById(Long id) {
        List<ResponseTemplateVO> responseList = new ArrayList<>();
        Peminjaman peminjaman = getPeminjamanById(id);
        if (peminjaman == null) {
            return responseList;
        }

        // Panggil BUKU-SERVICE
        Buku buku = restTemplate.getForObject(
            "http://BUKU-SERVICE/api/buku/" + peminjaman.getBukuId(),
            Buku.class
        );

        // Panggil ANGGOTA-SERVICE
        Anggota anggota = restTemplate.getForObject(
            "http://ANGGOTA-SERVICE/api/anggota/" + peminjaman.getAnggotaId(),
            Anggota.class
        );

        // Panggil PENGEMBALIAN-SERVICE
        Pengembalian pengembalian = restTemplate.getForObject(
            "http://PENGEMBALIAN-SERVICE/api/pengembalian/" + id,
            Pengembalian.class
        );

        if (pengembalian != null && pengembalian.getTanggalDikembalikan() != null
            && peminjaman.getTanggalBatas() != null) {
            peminjaman.setTanggalDikembalikan(pengembalian.getTanggalDikembalikan());

            // Hitung denda keterlambatan
            if (pengembalian.getTanggalDikembalikan().isAfter(peminjaman.getTanggalBatas())) {
                long daysOverdue = ChronoUnit.DAYS.between(
                    peminjaman.getTanggalBatas(),
                    pengembalian.getTanggalDikembalikan()
                );
                pengembalian.setTerlambat((int) daysOverdue);
                pengembalian.setDenda(daysOverdue * 1000.0);
            } else {
                pengembalian.setTerlambat(0);
                pengembalian.setDenda(0.0);
            }
        }

        ResponseTemplateVO vo = new ResponseTemplateVO();
        vo.setPeminjaman(peminjaman);
        vo.setBuku(buku);
        vo.setAnggota(anggota);
        vo.setPengembalian(pengembalian);

        responseList.add(vo);
        return responseList;
    }

    public PeminjamanDto getPeminjamanWithDenda(Long id) {
        Peminjaman peminjaman = getPeminjamanById(id);
        if (peminjaman == null) {
            return null;
        }
        return new PeminjamanDto(peminjaman);
    }
}
