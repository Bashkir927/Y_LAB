package com.y_lab.market.service.impl;

import com.y_lab.market.cache.CacheService;
import com.y_lab.market.model.Product;
import com.y_lab.market.repository.ProductRepository;
import com.y_lab.market.service.ProductService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Реализация {@link ProductService} с кэшированием обращений по id.
 */
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CacheService<Long, Product> productCache;

    /**
     * @param productRepository репозиторий товаров
     * @param productCache кэш товаров по id
     */
    public ProductServiceImpl(ProductRepository productRepository, CacheService<Long, Product> productCache) {
        this.productRepository = Objects.requireNonNull(productRepository);
        this.productCache = Objects.requireNonNull(productCache);
    }

    @Override
    public Product create(String name, String category, String brand, BigDecimal price, String description) {
        Product product = new Product(null, name, category, brand, price, description);
        Product saved = productRepository.save(product);
        productCache.put(saved.getId(), saved);
        return saved;
    }

    @Override
    public Product getById(Long id) {
        Product cached = productCache.get(id);
        if (cached != null) {
            return cached;
        }
        Product fromRepo = productRepository.findById(id);
        productCache.put(id, fromRepo);
        return fromRepo;
    }

    @Override
    public List<Product> getAll() {
        return productRepository.findAll();
    }

    @Override
    public Product update(Long id, String name, String category, String brand, BigDecimal price, String description) {
        Product existing = productRepository.findById(id);
        existing.setName(name);
        existing.setCategory(category);
        existing.setBrand(brand);
        existing.setPrice(price);
        existing.setDescription(description);
        Product saved = productRepository.save(existing);
        productCache.put(saved.getId(), saved);
        return saved;
    }

    @Override
    public void delete(Long id) {
        productRepository.deleteById(id);
        productCache.invalidate(id);
    }
}


