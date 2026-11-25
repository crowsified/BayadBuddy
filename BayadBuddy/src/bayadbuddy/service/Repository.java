package bayadbuddy.service;

import java.util.List;

/** Storage abstraction. Swap InMemoryRepository for a JSON/CSV file repository later (TODO). */
public interface Repository<T> {
    List<T> findAll();
    void save(T item);
}
