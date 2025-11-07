package com.y_lab.market.storage;

import com.y_lab.market.repository.AuditLogRepository;
import com.y_lab.market.repository.ProductRepository;
import com.y_lab.market.repository.UserRepository;
import com.y_lab.market.repository.CategoryRepository;

/**
 * Интерфейс сохранения и загрузки данных приложения.
 */
public interface StorageService {

    void save(ProductRepository productRepository,
              UserRepository userRepository,
              AuditLogRepository auditLogRepository,
              CategoryRepository categoryRepository);

    void load(ProductRepository productRepository,
              UserRepository userRepository,
              AuditLogRepository auditLogRepository,
              CategoryRepository categoryRepository);
}


