package com.example.ecsite;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // 商品一覧を取得
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    // 商品IDから商品を取得
    public Product findById(Long id) {
        return productRepository.findById(id).orElse(null);
    }
}
