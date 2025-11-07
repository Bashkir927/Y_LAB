package com.y_lab.market.metrics;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Простейшая метрика действий пользователя.
 */
public class MetricsService {

    private final AtomicLong logins = new AtomicLong();
    private final AtomicLong productAdds = new AtomicLong();
    private final AtomicLong productUpdates = new AtomicLong();
    private final AtomicLong productDeletes = new AtomicLong();
    private final AtomicLong searches = new AtomicLong();

    public void incLogin() { logins.incrementAndGet(); }
    public void incAdd() { productAdds.incrementAndGet(); }
    public void incUpdate() { productUpdates.incrementAndGet(); }
    public void incDelete() { productDeletes.incrementAndGet(); }
    public void incSearch() { searches.incrementAndGet(); }

    public String snapshot() {
        return "Логины=" + logins.get() +
                ", Добавления товаров=" + productAdds.get() +
                ", Обновления товаров=" + productUpdates.get() +
                ", Удаления товаров=" + productDeletes.get() +
                ", Поиски=" + searches.get();
    }
}






