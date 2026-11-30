package com.unitrack.service;
import com.unitrack.model.Person;
import com.unitrack.exception.*;
import java.util.*;

public class Registry<T extends Person> {
    private final Map<String,T> items = new LinkedHashMap<>();
    private final String label;
    public Registry(String label) { this.label = label; }
    public void add(T item) throws UniTrackException {
        if (items.containsKey(item.getId())) throw new UniTrackException(label + " already exists: " + item.getId());
        items.put(item.getId(), item);
    }
    public T find(String id) throws NotFoundException {
        T item = items.get(id.trim().toUpperCase());
        if (item == null) throw new NotFoundException(label + " not found: " + id);
        return item;
    }
    public void updateId(String oldId, String newId) throws UniTrackException {
        T item = find(oldId);
        if (newId == null || newId.isBlank()) throw new UniTrackException("New ID is required.");
        String key = newId.trim().toUpperCase();
        if (items.containsKey(key)) throw new UniTrackException(label + " ID already exists: " + key);
        items.remove(item.getId());
        item.changeId(key);
        items.put(key, item);
    }
    public Collection<T> all() { return Collections.unmodifiableCollection(items.values()); }
}
