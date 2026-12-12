package storage;

import interfaces.Identifiable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Generic repository demonstrating Module 7: Introductory Generics in Java.
 * Manages an in-memory collection of any entity type T that implements Identifiable.
 *
 * @param <T> Entity type extending Identifiable
 */
public class GenericFileRepository<T extends Identifiable> {

    // Internal storage backed by ConcurrentHashMap for thread-safe access
    protected final Map<String, T> storageMap;

    public GenericFileRepository() {
        this.storageMap = new ConcurrentHashMap<>();
    }

    /**
     * Saves or updates an entity.
     * @param entity the item to persist
     * @return saved entity
     */
    public synchronized T save(T entity) {
        if (entity != null && entity.getId() != null) {
            storageMap.put(entity.getId(), entity);
        }
        return entity;
    }

    /**
     * Finds entity by unique ID.
     */
    public Optional<T> findById(String id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(storageMap.get(id));
    }

    /**
     * Checks if an ID exists.
     */
    public boolean existsById(String id) {
        return id != null && storageMap.containsKey(id);
    }

    /**
     * Returns an unmodifiable list of all stored entities.
     * Demonstrates Collections utility methods.
     */
    public List<T> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(storageMap.values()));
    }

    /**
     * Deletes an entity by ID.
     */
    public synchronized boolean deleteById(String id) {
        if (id != null && storageMap.containsKey(id)) {
            storageMap.remove(id);
            return true;
        }
        return false;
    }

    /**
     * Returns total count of entities.
     */
    public int count() {
        return storageMap.size();
    }

    /**
     * Clears all entities in the repository.
     */
    public synchronized void clear() {
        storageMap.clear();
    }

    /**
     * Filters entities matching a generic predicate.
     * Demonstrates Functional Interfaces and Streams with Generics.
     */
    public List<T> findByPredicate(Predicate<T> predicate) {
        return storageMap.values().stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }
}
