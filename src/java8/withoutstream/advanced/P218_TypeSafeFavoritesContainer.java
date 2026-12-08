package java8.withoutstream.advanced;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Problem: Store one favorite value per runtime class token without raw types.
 * Approach: Use a Map keyed by Class<?> and validate every value with Class.cast.
 * Time: O(1) expected time per put/get/remove. Space: O(k) for k class tokens.
 */
public class P218_TypeSafeFavoritesContainer {
    public static class FavoritesContainer {
        private final Map<Class<?>, Object> favorites =
                new HashMap<Class<?>, Object>();

        public <T> void put(Class<T> type, T value) {
            if (type == null) {
                throw new IllegalArgumentException("type must not be null");
            }
            if (value == null) {
                throw new IllegalArgumentException("value must not be null");
            }

            // Class.cast provides runtime validation at the heterogeneous boundary.
            type.cast(value);
            favorites.put(type, value);
        }

        public <T> Optional<T> get(Class<T> type) {
            if (type == null) {
                throw new IllegalArgumentException("type must not be null");
            }
            Object value = favorites.get(type);
            if (value == null) {
                return Optional.empty();
            }
            return Optional.of(type.cast(value));
        }

        public <T> Optional<T> remove(Class<T> type) {
            if (type == null) {
                throw new IllegalArgumentException("type must not be null");
            }
            Object value = favorites.remove(type);
            if (value == null) {
                return Optional.empty();
            }
            return Optional.of(type.cast(value));
        }

        public int size() {
            return favorites.size();
        }

        public void clear() {
            favorites.clear();
        }
    }

    // Descriptive alias for callers that prefer the class name used by the prompt.
    public static class TypeSafeFavoritesContainer extends FavoritesContainer {
    }

    public static void main(String[] args) throws Exception {
        FavoritesContainer favorites = new FavoritesContainer();
        favorites.put(Integer.class, 42);
        favorites.put(String.class, "java");

        Optional<Integer> integerFavorite = favorites.get(Integer.class);
        Optional<String> stringFavorite = favorites.get(String.class);
        System.out.println("Favorites: " +
                integerFavorite.orElse(null) + ", " +
                stringFavorite.orElse(null));

        favorites.put(Integer.class, 100);
        System.out.println("Replacement: " +
                favorites.get(Integer.class).orElse(null));
        System.out.println("Missing: " +
                favorites.get(Long.class).isPresent());

        try {
            favorites.put(null, "invalid");
            throw new AssertionError("Null key must be rejected");
        } catch (IllegalArgumentException exception) {
            System.out.println("Null key: PASSED");
        }

        try {
            favorites.put(String.class, null);
            throw new AssertionError("Null value must be rejected");
        } catch (IllegalArgumentException exception) {
            System.out.println("Null value: PASSED");
        }

        // Reflection is used only to demonstrate a runtime misuse of the generic API.
        try {
            Method putMethod = FavoritesContainer.class.getMethod(
                    "put", Class.class, Object.class);
            putMethod.invoke(favorites, Integer.class, "not-an-integer");
            throw new AssertionError("Inconsistent value must be rejected");
        } catch (InvocationTargetException exception) {
            if (!(exception.getCause() instanceof ClassCastException)) {
                throw exception;
            }
            System.out.println("Raw mismatch: PASSED");
        }

        Optional<Integer> removed = favorites.remove(Integer.class);
        System.out.println("Removed: " + removed.orElse(null) +
                ", remaining=" + favorites.size());
    }
}
