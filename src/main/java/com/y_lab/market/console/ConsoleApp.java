package com.y_lab.market.console;

import com.y_lab.market.cache.CacheService;
import com.y_lab.market.cache.LruCacheService;
import com.y_lab.market.model.Product;
import com.y_lab.market.model.User;
import com.y_lab.market.repository.AuditLogRepository;
import com.y_lab.market.repository.ProductRepository;
import com.y_lab.market.repository.UserRepository;
import com.y_lab.market.service.AuditService;
import com.y_lab.market.service.ProductService;
import com.y_lab.market.service.SearchService;
import com.y_lab.market.service.UserService;
import com.y_lab.market.service.impl.AuditServiceImpl;
import com.y_lab.market.service.impl.ProductServiceImpl;
import com.y_lab.market.service.impl.SearchServiceImpl;
import com.y_lab.market.service.impl.UserServiceImpl;
import com.y_lab.market.storage.StorageService;
import com.y_lab.market.metrics.MetricsService;
import com.y_lab.market.repository.CategoryRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

/**
 * Консольное приложение для взаимодействия с каталогом товаров:
 * аутентификация, CRUD-операции над товарами, поиск, просмотр аудита.
 */
public class ConsoleApp {

    private final Scanner scanner = new Scanner(System.in);

    private final ProductService productService;
    private final SearchService searchService;
    private final UserService userService;
    private final AuditService auditService;
    private final AuditLogRepository auditLogRepository;
    private final StorageService storageService;
    private final MetricsService metricsService;
    private final ProductRepository productRepositoryRef;
    private final UserRepository userRepositoryRef;
    private final CategoryRepository categoryRepositoryRef;

    private User currentUser;

    /**
     * Создает экземпляр консольного приложения и настраивает сервисы.
     *
     * @param productRepository репозиторий товаров
     * @param userRepository репозиторий пользователей
     * @param auditLogRepository репозиторий записей аудита
     */
    public ConsoleApp(ProductRepository productRepository,
                      UserRepository userRepository,
                      AuditLogRepository auditLogRepository,
                      StorageService storageService,
                      MetricsService metricsService,
                      CategoryRepository categoryRepository) {
        CacheService<Long, Product> productCache = new LruCacheService<>(200);
        this.productService = new ProductServiceImpl(productRepository, productCache);
        this.searchService = new SearchServiceImpl(productRepository);
        this.userService = new UserServiceImpl(userRepository);
        this.auditService = new AuditServiceImpl(auditLogRepository);
        this.auditLogRepository = auditLogRepository;
        this.storageService = storageService;
        this.metricsService = metricsService;
        this.productRepositoryRef = productRepository;
        this.userRepositoryRef = userRepository;
        this.categoryRepositoryRef = categoryRepository;
    }

    /**
     * Запускает основной цикл консольного интерфейса.
     */
    public void run() {
        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    register();
                    break;
                case "2":
                    login();
                    break;
                case "3":
                    listProducts();
                    break;
                case "4":
                    searchProducts();
                    break;
                case "5":
                    addProduct();
                    break;
                case "6":
                    updateProduct();
                    break;
                case "7":
                    deleteProduct();
                    break;
                case "8":
                    viewAudit();
                    break;
                case "9":
                    configureRoles();
                    break;
                case "10":
                    showStats();
                    break;
                case "11":
                    saveNow();
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Неизвестная опция");
            }
        }
        System.out.println("Пока!");
    }

    /**
     * Печатает главное меню.
     */
    private void printMainMenu() {
        System.out.println();
        System.out.println("=== Каталог маркетплейса ===");
        System.out.println("Пользователь: " + (currentUser == null ? "гость" : currentUser.getUsername() + " [" + currentUser.getRole() + "]"));
        System.out.println("1) Регистрация");
        System.out.println("2) Вход");
        System.out.println("3) Список товаров");
        System.out.println("4) Поиск товаров");
        System.out.println("5) Добавить товар (продавец)");
        System.out.println("6) Обновить товар (продавец)");
        System.out.println("7) Удалить товар (продавец)");
        System.out.println("8) Просмотр аудита (админ)");
        System.out.println("9) Настройка ролей (админ)");
        System.out.println("10) Показать статистику");
        System.out.println("11) Сохранить данные сейчас");
        System.out.println("0) Выход");
        System.out.print("> ");
    }

    /**
     * Регистрация нового пользователя с ролью USER.
     */
    private void register() {
        System.out.print("Имя пользователя: ");
        String username = scanner.nextLine();
        System.out.print("Пароль: ");
        String password = scanner.nextLine();
        User user = userService.register(username, password, User.Role.USER);
        auditService.log(user.getId(), "USER_REGISTER");
        System.out.println("Зарегистрирован: " + user.getUsername());
    }

    /**
     * Аутентификация пользователя.
     */
    private void login() {
        System.out.print("Имя пользователя: ");
        String username = scanner.nextLine();
        System.out.print("Пароль: ");
        String password = scanner.nextLine();
        User authenticated = userService.authenticate(username, password);
        if (authenticated == null) {
            System.out.println("Введены неверные данные");
            return;
        }
        currentUser = authenticated;
        auditService.log(currentUser.getId(), "USER_LOGIN");
        if (metricsService != null) { metricsService.incLogin(); }
        System.out.println("Вход выполнен как: " + currentUser.getUsername());
    }

    /**
     * Проверяет, что пользователь аутентифицирован.
     */
    private void ensureAuthenticated() {
        if (currentUser == null) {
            throw new IllegalStateException("Требуется аутентификация");
        }
    }

    /**
     * Проверяет, что текущий пользователь имеет роль ADMIN.
     */
    private void ensureAdmin() {
        ensureAuthenticated();
        if (currentUser.getRole() != User.Role.ADMIN) {
            throw new IllegalStateException("Требуется роль администратора");
        }
    }

    /**
     * Проверяет, что текущий пользователь имеет право управлять товарами (ADMIN или SELLER).
     */
    private void ensureCanManageProducts() {
        ensureAuthenticated();
        if (currentUser.getRole() != User.Role.ADMIN && currentUser.getRole() != User.Role.SELLER) {
            throw new IllegalStateException("Требуется роль администратора или продавца");
        }
    }

    /**
     * Выводит список всех товаров.
     */
    private void listProducts() {
        List<Product> all = productService.getAll();
        if (all.isEmpty()) {
            System.out.println("Товаров нет");
            return;
        }
        for (Product p : all) {
            System.out.println(p);
        }
    }

    /**
     * Меню поиска товаров по разным критериям.
     */
    private void searchProducts() {
        System.out.println("Поиск по: 1) Категория 2) Бренд 3) Диапазон цен 4) Имя содержит");
        System.out.print("> ");
        String opt = scanner.nextLine();
        switch (opt) {
            case "1":
                System.out.print("Категория: ");
                String category = scanner.nextLine();
                printProducts(searchService.findByCategory(category));
                if (metricsService != null) { metricsService.incSearch(); }
                break;
            case "2":
                System.out.print("Бренд: ");
                String brand = scanner.nextLine();
                printProducts(searchService.findByBrand(brand));
                if (metricsService != null) { metricsService.incSearch(); }
                break;
            case "3":
                System.out.print("Минимальная цена (пусто — нет): ");
                String minStr = scanner.nextLine();
                System.out.print("Максимальная цена (пусто — нет): ");
                String maxStr = scanner.nextLine();
                BigDecimal min = minStr.isEmpty() ? null : new BigDecimal(minStr);
                BigDecimal max = maxStr.isEmpty() ? null : new BigDecimal(maxStr);
                printProducts(searchService.findByPriceRange(min, max));
                if (metricsService != null) { metricsService.incSearch(); }
                break;
            case "4":
                System.out.print("Имя содержит: ");
                String text = scanner.nextLine();
                printProducts(searchService.findByNameContains(text));
                if (metricsService != null) { metricsService.incSearch(); }
                break;
            default:
                System.out.println("Неизвестная опция поиска");
        }
    }

    /**
     * Печатает список товаров.
     *
     * @param products список товаров
     */
    private void printProducts(List<Product> products) {
        if (products == null || products.isEmpty()) {
            System.out.println("Товаров нет");
            return;
        }
        for (Product p : products) {
            System.out.println(p);
        }
    }

    /**
     * Добавление товара (ADMIN/SELLER).
     */
    private void addProduct() {
        try {
            ensureCanManageProducts();
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
            return;
        }
        Product form = readProductForm(null);
        if (form == null) { return; }
        Product created = productService.create(form.getName(), form.getCategory(), form.getBrand(), form.getPrice(), form.getDescription());
        auditService.log(currentUser.getId(), "ADD_PRODUCT:" + created.getId());
        if (metricsService != null) { metricsService.incAdd(); }
        System.out.println("Создан id: " + created.getId());
    }

    /**
     * Обновление товара (ADMIN/SELLER).
     */
    private void updateProduct() {
        try {
            ensureCanManageProducts();
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
            return;
        }
        System.out.print("ID товара: ");
        String idStr = scanner.nextLine();
        Long id;
        try {
            id = Long.parseLong(idStr);
        } catch (NumberFormatException e) {
            System.out.println("Некорректный ID");
            return;
        }
        Product existing = productService.getById(id);
        Product form = readProductForm(existing);
        if (form == null) { return; }
        Product saved = productService.update(id, form.getName(), form.getCategory(), form.getBrand(), form.getPrice(), form.getDescription());
        auditService.log(currentUser.getId(), "UPDATE_PRODUCT:" + saved.getId());
        if (metricsService != null) { metricsService.incUpdate(); }
        System.out.println("Обновлён id: " + saved.getId());
    }

    /**
     * Удаление товара (ADMIN/SELLER).
     */
    private void deleteProduct() {
        try {
            ensureCanManageProducts();
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
            return;
        }
        System.out.print("ID товара: ");
        String idStr = scanner.nextLine();
        Long id;
        try {
            id = Long.parseLong(idStr);
        } catch (NumberFormatException e) {
            System.out.println("Некорректный ID");
            return;
        }
        productService.delete(id);
        auditService.log(currentUser.getId(), "DELETE_PRODUCT:" + id);
        if (metricsService != null) { metricsService.incDelete(); }
        System.out.println("Удалён id: " + id);
    }

    /**
     * Просмотр записей аудита (только ADMIN).
     */
    private void viewAudit() {
        try {
            ensureAdmin();
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
            return;
        }
        var logs = auditLogRepository.findAll();
        if (logs.isEmpty()) {
            System.out.println("Записей аудита нет");
            return;
        }
        for (var log : logs) {
            System.out.println(log);
        }
    }

    private void showStats() {
        if (metricsService == null) {
            System.out.println("Статистика недоступна");
            return;
        }
        System.out.println(metricsService.snapshot());
    }

    private void saveNow() {
        if (storageService == null) {
            System.out.println("Сохранение недоступно");
            return;
        }
        storageService.save(productRepositoryRef, userRepositoryRef, auditLogRepository, categoryRepositoryRef);
        System.out.println("Данные сохранены");
    }

    /**
     * Настройка роли пользователя (ADMIN/SELLER/USER), доступно только ADMIN.
     */
    private void configureRoles() {
        try {
            ensureAdmin();
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
            return;
        }
        System.out.print("Имя пользователя: ");
        String username = scanner.nextLine();
        System.out.print("Роль (ADMIN/SELLER/USER): ");
        String roleStr = scanner.nextLine();
        try {
            User.Role role = User.Role.valueOf(roleStr.trim().toUpperCase());
            userService.setRole(username, role);
            System.out.println("Роль пользователя обновлена: " + username + " -> " + role);
        } catch (IllegalArgumentException ex) {
            System.out.println("Некорректная роль. Допустимо: ADMIN, SELLER или USER");
        } catch (RuntimeException ex) {
            System.out.println("Ошибка: " + ex.getMessage());
        }
    }

    /**
     * Читает данные товара из консоли, позволяя оставлять текущее значение.
     *
     * @param base существующий товар (или null)
     * @return заполненный товар (без id)
     */
    private Product readProductForm(Product base) {
        System.out.print("Название" + suffix(base == null ? null : base.getName()) + ": ");
        String name = readOrDefault(scanner.nextLine(), base == null ? null : base.getName());

        System.out.print("Категория" + suffix(base == null ? null : base.getCategory()) + ": ");
        String category = readOrDefault(scanner.nextLine(), base == null ? null : base.getCategory());

        System.out.print("Бренд" + suffix(base == null ? null : base.getBrand()) + ": ");
        String brand = readOrDefault(scanner.nextLine(), base == null ? null : base.getBrand());

        System.out.print("Цена" + suffix(base == null ? null : (base.getPrice() == null ? null : base.getPrice().toPlainString())) + ": ");
        String priceStr = readOrDefault(scanner.nextLine(), base == null || base.getPrice() == null ? null : base.getPrice().toPlainString());
        BigDecimal price = null;
        if (priceStr != null && !priceStr.isEmpty()) {
            try {
                price = new BigDecimal(priceStr);
                if (price.compareTo(BigDecimal.ZERO) < 0) {
                    System.out.println("Цена не может быть отрицательной");
                    return null;
                }
            } catch (NumberFormatException e) {
                System.out.println("Некорректная цена");
                return null;
            }
        }

        System.out.print("Описание" + suffix(base == null ? null : base.getDescription()) + ": ");
        String description = readOrDefault(scanner.nextLine(), base == null ? null : base.getDescription());

        if (name == null || name.trim().isEmpty()) {
            System.out.println("Название не может быть пустым");
            return null;
        }
        Product p = new Product(null, name, category, brand, price, description);
        return p;
    }

    /**
     * Возвращает суффикс с текущим значением для подсказки.
     */
    private String suffix(String current) {
        return current == null ? "" : " [" + current + "]";
    }

    /**
     * Возвращает введенное значение или значение по умолчанию.
     */
    private String readOrDefault(String input, String def) {
        if (input == null || input.isEmpty()) {
            return def;g
        }
        return input;
    }
}


