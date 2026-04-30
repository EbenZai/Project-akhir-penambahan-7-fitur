package com.example.productcrud.service;

import com.example.productcrud.model.Category;
import com.example.productcrud.model.Product;
import com.example.productcrud.model.User;
import com.example.productcrud.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> findAllByOwner(User owner) {
        return productRepository.findByOwner(owner);
    }

    public Page<Product> findByOwnerWithFilter(User owner, String keyword,
                                               Category category, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return productRepository.findByOwnerWithFilter(owner, keyword, category, pageable);
    }

    public Optional<Product> findByIdAndOwner(Long id, User owner) {
        return productRepository.findByIdAndOwner(id, owner);
    }

    public Product save(Product product) {
        return productRepository.save(product);
    }

    public void deleteByIdAndOwner(Long id, User owner) {
        productRepository.findByIdAndOwner(id, owner)
                .ifPresent(productRepository::delete);
    }

    public long countActive(User owner) {
        return productRepository.countByOwnerAndActive(owner, true);
    }

    public long countInactive(User owner) {
        return productRepository.countByOwnerAndActive(owner, false);
    }

    public List<Product> findLowStock(User owner) {
        return productRepository.findLowStockByOwner(owner);
    }

    public Long sumInventoryValue(User owner) {
        Long val = productRepository.sumInventoryValueByOwner(owner);
        return val != null ? val : 0L;
    }
}