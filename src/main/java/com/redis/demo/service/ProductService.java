package com.redis.demo.service;

import com.redis.demo.dto.ProductDTO;
import com.redis.demo.entity.ProductEntity;
import com.redis.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    private void simulateSlowDbCall(){
        try{
            Thread.sleep(500);
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }
    public ProductDTO createProduct(ProductDTO productDTO) {
        ProductEntity productEntity = new ProductEntity();
        productEntity.setName(productDTO.name());
        productEntity.setPrice(productDTO.price());
        productRepository.save(productEntity);
        return productDTO;
    }
    public List<ProductDTO> getAllProducts() {
        List<ProductEntity> list =  productRepository.findAll();
        return list.stream().map(this::toDTO).toList();
    }

    @Cacheable(value = "PRODUCT_CACHE", key = "#id")
    public ProductDTO getProductById(Long id) {
        simulateSlowDbCall();
        ProductEntity product = productRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Product not found"));
        return toDTO(product);

    }

    @CachePut(value = "PRODUCT_CACHE", key = "#id")
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        ProductEntity product = productRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Product not found"));
        product.setName(productDTO.name());
        product.setPrice(productDTO.price());
        product =  productRepository.save(product);
        return toDTO(product);
    }

    @CacheEvict(value = "PRODUCT_CACHE", key = "#id")
    public void deleteProductById(Long id) {
        ProductEntity product = productRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Product not found"));
        productRepository.delete(product);
    }

    public ProductDTO toDTO(ProductEntity productEntity) {
        return new ProductDTO(productEntity.getId(), productEntity.getName(), productEntity.getPrice());
    }


}
