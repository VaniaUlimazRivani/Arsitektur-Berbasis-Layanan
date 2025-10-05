package com.vania.produk.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vania.produk.model.Product;
import com.vania.produk.service.ProductService;

@RestController
@RequestMapping("/api/produk")
public class ProductController {

    @Autowired
    private ProductService productService;

    // GET semua produk
    @GetMapping
    public List<Product> getAllProduks() {
        return productService.getAllProducts();
    }

    // GET produk berdasarkan ID
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProdukById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        return product != null ? ResponseEntity.ok(product) : ResponseEntity.notFound().build();
    }

    // POST buat produk baru
    @PostMapping
    public Product createProduk(@RequestBody Product product) {
        return productService.createProduct(product);
    }

    // PUT update produk
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduk(@PathVariable Long id, @RequestBody Product productDetails) {
        Product updatedProduct = productService.updateProduct(id, productDetails);
        return updatedProduct != null ? ResponseEntity.ok(updatedProduct) : ResponseEntity.notFound().build();
    }

    // DELETE hapus produk
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduk(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok().build();
    }
}

