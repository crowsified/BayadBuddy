package bayadbuddy.service;

import java.util.ArrayList;
import java.util.List;

public class InMemoryRepository<T> implements Repository<T> {
    private final List<T> items = new ArrayList<>();
    @Override public List<T> findAll() { return items; }
    @Override public void save(T item) { items.add(item); }
}
