package java8.withoutstream.intermediate;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/*
 * Problem: Maintain a type-safe in-memory entity repository.
 * Approach: Encapsulate a HashMap and validate entity and extracted identifier values.
 * Time: O(1) expected time for save, lookup, and delete.
 * Space: O(n) for repository entries.
 */
public class P118_TypedInMemoryRepository {
    public static class InMemoryRepository<T, ID> {
        private final Map<ID, T> entities;
        private final Function<? super T, ? extends ID> identifierExtractor;

        public InMemoryRepository(
                Function<? super T, ? extends ID> identifierExtractor) {
            if (identifierExtractor == null) {
                throw new IllegalArgumentException("Identifier extractor must not be null");
            }
            this.identifierExtractor = identifierExtractor;
            this.entities = new HashMap<ID, T>();
        }

        public T save(T entity) {
            if (entity == null) {
                throw new IllegalArgumentException("Entity must not be null");
            }
            ID identifier = identifierExtractor.apply(entity);
            if (identifier == null) {
                throw new IllegalArgumentException("Identifier must not be null");
            }
            entities.put(identifier, entity);
            return entity;
        }

        public Optional<T> find(ID identifier) {
            validateIdentifier(identifier);
            return Optional.ofNullable(entities.get(identifier));
        }

        public Optional<T> findById(ID identifier) {
            return find(identifier);
        }

        public boolean delete(ID identifier) {
            validateIdentifier(identifier);
            return entities.remove(identifier) != null;
        }

        public Map<ID, T> snapshot() {
            return Collections.unmodifiableMap(
                    new HashMap<ID, T>(entities));
        }

        private void validateIdentifier(ID identifier) {
            if (identifier == null) {
                throw new IllegalArgumentException("Identifier must not be null");
            }
        }
    }

    private static class Customer {
        private final long id;
        private final String name;

        private Customer(long id, String name) {
            this.id = id;
            this.name = name;
        }

        private long getId() {
            return id;
        }

        @Override
        public String toString() {
            return "Customer{id=" + id + ", name='" + name + "'}";
        }
    }

    public static void main(String[] args) {
        InMemoryRepository<Customer, Long> repository =
                new InMemoryRepository<Customer, Long>(
                        new Function<Customer, Long>() {
                            @Override
                            public Long apply(Customer customer) {
                                return Long.valueOf(customer.getId());
                            }
                        });
        Customer original = new Customer(7L, "Asha");
        Customer replacement = new Customer(7L, "Ravi");
        repository.save(original);
        if (!repository.find(Long.valueOf(7L)).isPresent()
                || repository.find(Long.valueOf(7L)).get() != original) {
            throw new AssertionError("Initial lookup mismatch");
        }
        repository.save(replacement);
        if (!repository.findById(Long.valueOf(7L)).isPresent()
                || repository.findById(Long.valueOf(7L)).get() != replacement
                || repository.snapshot().size() != 1) {
            throw new AssertionError("Replacement or snapshot mismatch");
        }
        Map<Long, Customer> snapshot = repository.snapshot();
        try {
            snapshot.put(Long.valueOf(8L), new Customer(8L, "Other"));
            throw new AssertionError("Snapshot should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // Expected.
        }
        if (!repository.delete(Long.valueOf(7L))
                || repository.find(Long.valueOf(7L)).isPresent()
                || repository.delete(Long.valueOf(7L))) {
            throw new AssertionError("Delete behavior mismatch");
        }
        try {
            repository.save(null);
            throw new AssertionError("Null entity should be rejected");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
        try {
            repository.find(null);
            throw new AssertionError("Null lookup identifier should be rejected");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
        try {
            new InMemoryRepository<Customer, Long>(null);
            throw new AssertionError("Null extractor should be rejected");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }

        System.out.println("Saved and replaced: " + replacement);
        System.out.println("Lookup, delete, snapshot immutability, and null rejection cases passed");
    }
}
