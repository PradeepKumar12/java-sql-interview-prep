// Problem: Generate a readable SQL text block with prepared-statement-style bindings.
// Approach: Store one constant text block and bind input values only in a positional list.
// Time: O(n) for template normalization/output, n = template character count. Space: O(n).
package java17.textblocks;

import java.util.ArrayList;
import java.util.List;

/**
 * Demonstrates text blocks and parameter binding without raw SQL interpolation.
 */
public class P100_ParameterizedOrderQuery {

    private static final String ORDER_SEARCH_TEMPLATE = """
            SELECT o.order_id, o.status
            FROM orders o
            WHERE o.order_id = ? AND o.status = ?
            """;

    public static String normalizedTemplate() {
        return ORDER_SEARCH_TEMPLATE.strip();
    }

    public static List<String> buildBindings(String orderId, String status) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("order id must not be blank");
        }
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("status must not be blank");
        }

        List<String> bindings = new ArrayList<>();
        bindings.add(orderId.trim());
        bindings.add(status.trim());
        return bindings;
    }

    private static void expectIllegalArgument(Runnable operation) {
        try {
            operation.run();
            throw new AssertionError("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Invalid input must never reach the binding list.
        }
    }

    public static void main(String[] args) {
        String orderId = "ORD-42";
        String status = "SHIPPED";
        List<String> bindings = buildBindings(orderId, status);

        System.out.println(normalizedTemplate());
        System.out.println("Bindings: " + bindings);

        expectIllegalArgument(() -> buildBindings("", "SHIPPED"));
        expectIllegalArgument(() -> buildBindings("ORD-42", null));
        List<String> repeated = buildBindings("ORD-42", "ORD-42");
        System.out.println("Repeated-binding edge: " + repeated);
    }
}
