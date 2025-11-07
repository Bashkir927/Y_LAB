package com.y_lab.market.service;

import com.y_lab.market.model.Product;

import java.math.BigDecimal;
import java.util.List;

/**
 * Сервис управления товарами: создание, чтение, обновление и удаление.
 */
public interface ProductService {

    /**
     * Создает новый товар.
     */
    Product create(String name, String category, String brand, BigDecimal price, String description);

    /**
     * Возвращает товар по идентификатору.
     */
    Product getById(Long id);

    /**
     * Возвращает список всех товаров.
     */
    List<Product> getAll();

    /**
     * Обновляет существующий товар.
     */
    Product update(Long id, String name, String category, String brand, BigDecimal price, String description);

    /**
     * Удаляет товар по идентификатору.
     */
    void delete(Long id);
}


