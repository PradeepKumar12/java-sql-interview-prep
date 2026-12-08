package java8.withoutstream.basic;

import java.util.Objects;

/*
 * Problem: Implement an immutable generic Pair with typed accessors and value equality.
 * Approach: Store final components and implement equals/hashCode from both values.
 * Time: O(1).
 * Space: O(1).
 */
public class P021_GenericPair {
    public static final class Pair<K, V> {
        private final K key;
        private final V value;

        public Pair(K key, V value) {
            this.key = key;
            this.value = value;
        }

        public K getKey() {
            return key;
        }

        public V getValue() {
            return value;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (!(object instanceof Pair)) {
                return false;
            }
            Pair<?, ?> that = (Pair<?, ?>) object;
            return Objects.equals(key, that.key) && Objects.equals(value, that.value);
        }

        @Override
        public int hashCode() {
            return Objects.hash(key, value);
        }

        @Override
        public String toString() {
            return "Pair{" + "key=" + key + ", value=" + value + '}';
        }
    }

    public static void main(String[] args) {
        Pair<String, Integer> pair = new Pair<String, Integer>("age", 4);
        Pair<String, Integer> equalPair = new Pair<String, Integer>("age", 4);
        Pair<String, Integer> nullPair = new Pair<String, Integer>(null, null);

        if (!"age".equals(pair.getKey()) || pair.getValue() != 4) {
            throw new AssertionError("Typed accessors failed");
        }
        if (!pair.equals(equalPair) || pair.hashCode() != equalPair.hashCode()) {
            throw new AssertionError("Value equality failed");
        }
        if (pair.equals(new Pair<String, Integer>("age", 5))) {
            throw new AssertionError("Unequal pair matched");
        }
        if (!nullPair.equals(new Pair<String, Integer>(null, null))) {
            throw new AssertionError("Null components failed");
        }

        System.out.println("Pair: " + pair);
        System.out.println("Equality and null-component edge cases passed");
    }
}
