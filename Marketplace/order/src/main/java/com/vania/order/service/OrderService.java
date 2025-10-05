package com.vania.order.service;

import com.vania.order.model.Order;
import com.vania.order.repository.OrderRepository;
import com.vania.order.VO.Pelanggan;
import com.vania.order.VO.Product;
import com.vania.order.VO.ResponeTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private DiscoveryClient discoveryClient;

    @Autowired
    private RestTemplate restTemplate;

    public List<Order> getAllOrder() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    public Order createOrder(Order order) {
        order.setTanggal(LocalDateTime.now());
        return orderRepository.save(order);
    }

    public Order updateOrder(Long id, Order orderDetails) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order != null) {
            order.setProductId(orderDetails.getProductId());
            order.setPelangganId(orderDetails.getPelangganId());
            order.setJumlah(orderDetails.getJumlah());
            order.setTanggal(orderDetails.getTanggal());
            order.setStatus(orderDetails.getStatus());
            order.setTotal(orderDetails.getTotal());
            return orderRepository.save(order);
        }
        return null;
    }

    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }

    public List<ResponeTemplate> getOrderWithProdukById(Long id) {
        List<ResponeTemplate> responseList = new ArrayList<>();
        Order order = getOrderById(id);
        if (order == null) {
            return responseList;
        }

        // Ambil data produk dari service Produk
        Product produk = restTemplate.getForObject(
                "http://PRODUK-SERVICE/api/produk/" + order.getProductId(),
                Product.class
        );

        // Ambil data pelanggan dari service Pelanggan
        Pelanggan pelanggan = restTemplate.getForObject(
                "http://PELANGGAN-SERVICE/api/pelanggan/" + order.getPelangganId(),
                Pelanggan.class
        );

        ResponeTemplate vo = new ResponeTemplate();
        vo.setOrder(order);
        vo.setProduk(produk);
        vo.setPelanggan(pelanggan);
        responseList.add(vo);

        return responseList;
    }
}
