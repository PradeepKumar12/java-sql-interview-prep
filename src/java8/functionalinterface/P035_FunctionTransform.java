package java8.functionalinterface;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;

/*
 * Problem: Transform a collection with Function without using streams.
 * Approach: Apply the function in a loop; use andThen/compose for normalization.
 * Time: O(n) assuming constant-time transformations; space: O(n) for output.
 */
public class P035_FunctionTransform {
    private P035_FunctionTransform() {
    }

    private static <T, R> List<R> transform(List<T> values, Function<? super T, ? extends R> function) {
        Objects.requireNonNull(function, "function");
        List<R> result = new ArrayList<R>();
        if (values == null) {
            return result;
        }
        for (T value : values) {
            result.add(function.apply(value));
        }
        return result;
    }

    public static void main(String[] args) {
        List<String> names = new ArrayList<String>(
                Arrays.asList("  ravi ", "Anita", "Anita", null));
        List<String> original = new ArrayList<String>(names);

        Function<String, String> trim = value -> value == null ? null : value.trim();
        Function<String, String> uppercase =
                value -> value == null ? null : value.toUpperCase(Locale.ROOT);
        Function<String, String> trimThenUppercase = trim.andThen(uppercase);
        Function<String, String> uppercaseAfterTrim = uppercase.compose(trim);
        List<String> transformed = transform(names, trimThenUppercase);

        if (!transformed.equals(Arrays.asList("RAVI", "ANITA", "ANITA", null))
                || !names.equals(original)) {
            throw new AssertionError("Transformation output or input-preservation check failed");
        }
        List<Integer> lengths = transform(names,
                trimThenUppercase.andThen(value -> value == null ? null : value.length()));
        if (!lengths.equals(Arrays.asList(4, 5, 5, null))
                || !"RAVI".equals(uppercaseAfterTrim.apply(" ravi "))) {
            throw new AssertionError("Function composition check failed");
        }
        if (!transform(null, trimThenUppercase).isEmpty()
                || !transform(Collections.<String>emptyList(), trimThenUppercase).isEmpty()) {
            throw new AssertionError("Null or empty input should produce an empty result");
        }

        System.out.println("Original names: " + names);
        System.out.println("Trimmed and uppercased (andThen): " + transformed);
        System.out.println("Name lengths: " + lengths);
        System.out.println("compose result for ' ravi ': " + uppercaseAfterTrim.apply(" ravi "));
        System.out.println("Input unchanged; null elements, duplicates, and empty input passed");
    }
}
