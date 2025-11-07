package com.y_lab.market.service;

import com.y_lab.market.model.Product;

import java.math.BigDecimal;
import java.util.List;

/**
 * Сервис поиска и фильтрации товаров.
 */
public interface SearchService {

    /**
     * Ищет товары по категории (без учета регистра).
     */
    List<Product> findByCategory(String category);

    /**
     * Ищет товары по бренду (без учета регистра).
     */
    List<Product> findByBrand(String brand);

    /**
     * Ищет товары по диапазону цен (границы могут быть null).
     */
    List<Product> findByPriceRange(BigDecimal min, BigDecimal max);

    /**
     * Ищет товары по вхождению текста в названии (без учета регистра).
     */
    List<Product> findByNameContains(String text);
}



