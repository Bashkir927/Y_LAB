package com.y_lab.market.service.impl;

import com.y_lab.market.model.Product;
import com.y_lab.market.repository.ProductRepository;
import com.y_lab.market.service.SearchService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Реализация {@link SearchService} на коллекциях в памяти.
 */
public class SearchServiceImpl implements SearchService {

    private final ProductRepository productRepository;

    public SearchServiceImpl(ProductRepository productRepository) {
        this.productRepository = Objects.requireNonNull(productRepository);
    }

    @Override
    public List<Product> findByCategory(String category) {
        return productRepository.findAll().stream()
                .filter(p -> p.getCategory() != null && p.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> findByBrand(String brand) {
        return productRepository.findAll().stream()
                .filter(p -> p.getBrand() != null && p.getBrand().equalsIgnoreCase(brand))
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> findByPriceRange(BigDecimal min, BigDecimal max) {
        return productRepository.findAll().stream()
                .filter(p -> p.getPrice() != null)
                .filter(p -> (min == null || p.getPrice().compareTo(min) >= 0)
                        && (max == null || p.getPrice().compareTo(max) <= 0))
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> findByNameContains(String text) {
        if (text == null || text.isEmpty()) {
            return productRepository.findAll();
        }
        String needle = text.toLowerCase(Locale.ROOT);
        return productRepository.findAll().stream()
                .filter(p -> p.getName() != null && p.getName().toLowerCase(Locale.ROOT).contains(needle))
                .collect(Collectors.toList());
    }
}



