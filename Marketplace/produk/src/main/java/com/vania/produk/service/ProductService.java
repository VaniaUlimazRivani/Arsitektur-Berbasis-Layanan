package com.vania.produk.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vania.produk.model.Product;
import com.vania.produk.repository.ProductRepository;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    // Ambil semua produk
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Ambil produk berdasarkan ID
    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    // Simpan produk baru
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    // Hapus produk berdasarkan ID
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    // Update produk
    public Product updateProduct(Long id, Product productDetails) {
        Product product = productRepository.findById(id).orElse(null);
        if (product != null) {
            product.setNama(productDetails.getNama());
            product.setSatuan(productDetails.getSatuan());
            product.setHarga(productDetails.getHarga());
            return productRepository.save(product);
        }
        return null;
    }
}
