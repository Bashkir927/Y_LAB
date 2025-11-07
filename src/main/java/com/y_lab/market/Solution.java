package com.y_lab.market;

import com.y_lab.market.repository.ProductRepository;
import com.y_lab.market.repository.impl.InMemoryProductRepository;
import com.y_lab.market.repository.impl.InMemoryUserRepository;
import com.y_lab.market.repository.impl.InMemoryAuditLogRepository;
import com.y_lab.market.repository.impl.InMemoryCategoryRepository;
import com.y_lab.market.repository.UserRepository;
import com.y_lab.market.repository.AuditLogRepository;
import com.y_lab.market.repository.CategoryRepository;
import com.y_lab.market.console.ConsoleApp;
import com.y_lab.market.model.User;
import com.y_lab.market.storage.FileStorageService;
import com.y_lab.market.storage.StorageService;
import com.y_lab.market.metrics.MetricsService;
import java.nio.file.Paths;

/**
 * Точка входа в приложение: настройка репозиториев, создание базового ADMIN,
 * запуск консольного интерфейса.
 */
public class Solution {

    /**
     * Запуск приложения.
     */
    public static void main(String[] args) {
        ProductRepository productRepository = new InMemoryProductRepository();
        UserRepository userRepository = new InMemoryUserRepository();
        AuditLogRepository auditLogRepository = new InMemoryAuditLogRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();

        StorageService storage = new FileStorageService(Paths.get("data"));
        storage.load(productRepository, userRepository, auditLogRepository, categoryRepository);

        boolean hasAdmin = userRepository.findAll().stream().anyMatch(u -> "ADMIN".equals(u.getUsername()));
        if (!hasAdmin) {
            userRepository.save(new User(null, "ADMIN", "ADMIN", User.Role.ADMIN));
        }

        MetricsService metrics = new MetricsService();

        ConsoleApp app = new ConsoleApp(productRepository, userRepository, auditLogRepository, storage, metrics, categoryRepository);
        app.run();

        storage.save(productRepository, userRepository, auditLogRepository, categoryRepository);
    }

}
