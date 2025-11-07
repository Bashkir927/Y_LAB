package com.y_lab.market.storage;

import com.y_lab.market.model.AuditLog;
import com.y_lab.market.model.Product;
import com.y_lab.market.model.User;
import com.y_lab.market.repository.AuditLogRepository;
import com.y_lab.market.repository.ProductRepository;
import com.y_lab.market.repository.UserRepository;
import com.y_lab.market.repository.CategoryRepository;
import com.y_lab.market.model.Category;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

/**
 * Простое файловое хранилище в TSV (tab-separated) формате.
 */
public class FileStorageService implements StorageService {

    private final Path baseDir;

    public FileStorageService(Path baseDir) {
        this.baseDir = baseDir;
    }

    @Override
    public void save(ProductRepository productRepository,
                     UserRepository userRepository,
                     AuditLogRepository auditLogRepository,
                     CategoryRepository categoryRepository) {
        try {
            Files.createDirectories(baseDir);
            writeProducts(productRepository.findAll());
            writeUsers(userRepository.findAll());
            writeAudit(auditLogRepository.findAll());
            writeCategories(categoryRepository.findAll());
        } catch (IOException e) {
            System.out.println("Ошибка сохранения данных: " + e.getMessage());
        }
    }

    @Override
    public void load(ProductRepository productRepository,
                     UserRepository userRepository,
                     AuditLogRepository auditLogRepository,
                     CategoryRepository categoryRepository) {
        readProducts(productRepository);
        readUsers(userRepository);
        readAudit(auditLogRepository);
        readCategories(categoryRepository);
    }

    private void writeProducts(List<Product> products) throws IOException {
        Path file = baseDir.resolve("products.tsv");
        try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (Product p : products) {
                w.write(str(p.getId())); w.write('\t');
                w.write(str(p.getName())); w.write('\t');
                w.write(str(p.getCategory())); w.write('\t');
                w.write(str(p.getBrand())); w.write('\t');
                w.write(p.getPrice() == null ? "" : p.getPrice().toPlainString()); w.write('\t');
                w.write(str(p.getDescription()));
                w.write('\n');
            }
        }
    }

    private void writeUsers(List<User> users) throws IOException {
        Path file = baseDir.resolve("users.tsv");
        try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (User u : users) {
                w.write(str(u.getId())); w.write('\t');
                w.write(str(u.getUsername())); w.write('\t');
                w.write(str(u.getPassword())); w.write('\t');
                w.write(u.getRole() == null ? "" : u.getRole().name());
                w.write('\n');
            }
        }
    }

    private void writeAudit(List<AuditLog> logs) throws IOException {
        Path file = baseDir.resolve("audit.tsv");
        try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (AuditLog a : logs) {
                w.write(str(a.getId())); w.write('\t');
                w.write(str(a.getUserId())); w.write('\t');
                w.write(str(a.getAction())); w.write('\t');
                w.write(a.getTimestamp() == null ? "" : a.getTimestamp().toString());
                w.write('\n');
            }
        }
    }

    private void writeCategories(List<Category> categories) throws IOException {
        Path file = baseDir.resolve("categories.tsv");
        try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (Category c : categories) {
                w.write(str(c.getId())); w.write('\t');
                w.write(str(c.getName())); w.write('\t');
                w.write(str(c.getParentCategoryId()));
                w.write('\n');
            }
        }
    }

    private void readProducts(ProductRepository productRepository) {
        Path file = baseDir.resolve("products.tsv");
        if (!Files.exists(file)) return;
        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] parts = line.split("\t", -1);
                if (parts.length < 6) continue;
                Long id = parseLong(parts[0]);
                String name = emptyToNull(parts[1]);
                String category = emptyToNull(parts[2]);
                String brand = emptyToNull(parts[3]);
                String priceStr = emptyToNull(parts[4]);
                java.math.BigDecimal price = priceStr == null ? null : new java.math.BigDecimal(priceStr);
                String description = emptyToNull(parts[5]);
                Product p = new Product(id, name, category, brand, price, description);
                productRepository.save(p);
            }
        } catch (IOException e) {
            System.out.println("Ошибка загрузки products.tsv: " + e.getMessage());
        }
    }

    private void readUsers(UserRepository userRepository) {
        Path file = baseDir.resolve("users.tsv");
        if (!Files.exists(file)) return;
        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] parts = line.split("\t", -1);
                if (parts.length < 4) continue;
                Long id = parseLong(parts[0]);
                String username = emptyToNull(parts[1]);
                String password = emptyToNull(parts[2]);
                String roleStr = emptyToNull(parts[3]);
                User.Role role = roleStr == null ? User.Role.USER : User.Role.valueOf(roleStr);
                User u = new User(id, username, password, role);
                userRepository.save(u);
            }
        } catch (IOException e) {
            System.out.println("Ошибка загрузки users.tsv: " + e.getMessage());
        }
    }

    private void readAudit(AuditLogRepository auditLogRepository) {
        Path file = baseDir.resolve("audit.tsv");
        if (!Files.exists(file)) return;
        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] parts = line.split("\t", -1);
                if (parts.length < 4) continue;
                Long id = parseLong(parts[0]);
                Long userId = parseLong(parts[1]);
                String action = emptyToNull(parts[2]);
                String ts = emptyToNull(parts[3]);
                Instant instant = ts == null ? Instant.now() : Instant.parse(ts);
                AuditLog log = new AuditLog(id, userId, action, instant);
                auditLogRepository.save(log);
            }
        } catch (IOException e) {
            System.out.println("Ошибка загрузки audit.tsv: " + e.getMessage());
        }
    }

    private void readCategories(CategoryRepository categoryRepository) {
        Path file = baseDir.resolve("categories.tsv");
        if (!Files.exists(file)) return;
        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] parts = line.split("\t", -1);
                if (parts.length < 3) continue;
                Long id = parseLong(parts[0]);
                String name = emptyToNull(parts[1]);
                Long parentId = parseLong(parts[2]);
                Category c = new Category(id, name, parentId);
                categoryRepository.save(c);
            }
        } catch (IOException e) {
            System.out.println("Ошибка загрузки categories.tsv: " + e.getMessage());
        }
    }

    private String str(Object o) { return o == null ? "" : o.toString().replace('\n', ' '); }
    private String emptyToNull(String s) { return (s == null || s.isEmpty()) ? null : s; }
    private Long parseLong(String s) { return (s == null || s.isEmpty()) ? null : Long.parseLong(s); }
}


