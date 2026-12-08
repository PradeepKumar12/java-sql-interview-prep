package java8.corejava;

import java.util.Optional;

/*
 * Problem: Enforce order lifecycle transitions and state-specific cancellation behavior.
 * Approach: Store explicit external codes and encode each state's transitions and cancellation policy in the enum.
 * Time: O(1) for transition lookup in this fixed state set.
 * Space: O(1) state per order.
 */
public class P028_OrderStateMachine {
    public enum OrderState {
        NEW("order.new", "Order created") {
            @Override
            Optional<OrderState> nextFrom(String event) {
                return "PAYMENT_CONFIRMED".equals(event)
                        ? Optional.of(PAID) : Optional.<OrderState>empty();
            }

            @Override
            boolean canCancel() {
                return true;
            }
        },
        PAID("order.paid", "Payment received") {
            @Override
            Optional<OrderState> nextFrom(String event) {
                return "SHIPMENT_DISPATCHED".equals(event)
                        ? Optional.of(SHIPPED) : Optional.<OrderState>empty();
            }

            @Override
            boolean canCancel() {
                return true;
            }
        },
        SHIPPED("order.shipped", "Order dispatched") {
            @Override
            Optional<OrderState> nextFrom(String event) {
                return "DELIVERY_CONFIRMED".equals(event)
                        ? Optional.of(DELIVERED) : Optional.<OrderState>empty();
            }

            @Override
            boolean canCancel() {
                return false;
            }
        },
        DELIVERED("order.delivered", "Order delivered") {
            @Override
            Optional<OrderState> nextFrom(String event) {
                return Optional.empty();
            }

            @Override
            boolean canCancel() {
                return false;
            }
        },
        CANCELLED("order.cancelled", "Order cancelled") {
            @Override
            Optional<OrderState> nextFrom(String event) {
                return Optional.empty();
            }

            @Override
            boolean canCancel() {
                return false;
            }
        };

        private final String code;
        private final String description;

        OrderState(String code, String description) {
            this.code = code;
            this.description = description;
        }

        abstract Optional<OrderState> nextFrom(String event);

        abstract boolean canCancel();

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }

        public Optional<OrderState> nextFromEvent(String event) {
            return nextFrom(event);
        }

        public static Optional<OrderState> fromCode(String code) {
            if (code == null) {
                return Optional.empty();
            }
            for (OrderState state : values()) {
                if (state.code.equals(code)) {
                    return Optional.of(state);
                }
            }
            return Optional.empty();
        }
    }

    public static final class Order {
        private OrderState state;

        public Order(OrderState initialState) {
            if (initialState == null) {
                throw new IllegalArgumentException("Initial state must not be null");
            }
            this.state = initialState;
        }

        public OrderState getState() {
            return state;
        }

        public String getStateCode() {
            return state.getCode();
        }

        public boolean apply(String event) {
            Optional<OrderState> next = state.nextFromEvent(event);
            if (!next.isPresent()) {
                return false;
            }
            state = next.get();
            return true;
        }

        public boolean cancel() {
            if (!state.canCancel()) {
                return false;
            }
            state = OrderState.CANCELLED;
            return true;
        }
    }

    public static void main(String[] args) {
        Order order = new Order(OrderState.NEW);
        if (!order.apply("PAYMENT_CONFIRMED") || order.getState() != OrderState.PAID) {
            throw new AssertionError("Payment transition failed");
        }
        if (order.apply("PAYMENT_CONFIRMED")) {
            throw new AssertionError("Repeated payment event must be rejected");
        }
        if (!order.apply("SHIPMENT_DISPATCHED") || order.getState() != OrderState.SHIPPED) {
            throw new AssertionError("Repeated or valid shipment transition handling failed");
        }
        if (order.cancel() || order.getState() != OrderState.SHIPPED
                || !order.apply("DELIVERY_CONFIRMED")
                || order.getState() != OrderState.DELIVERED
                || order.apply("ANY_EVENT") || order.cancel()) {
            throw new AssertionError("Shipped/delivered state rules failed");
        }

        Order cancellable = new Order(OrderState.NEW);
        if (!cancellable.cancel() || cancellable.getState() != OrderState.CANCELLED
                || cancellable.cancel()) {
            throw new AssertionError("Cancellation rules failed");
        }
        if (OrderState.fromCode("order.paid").orElse(null) != OrderState.PAID
                || OrderState.fromCode("PAID").isPresent()
                || OrderState.fromCode(null).isPresent()
                || OrderState.NEW.nextFromEvent(null).isPresent()) {
            throw new AssertionError("External-code/event validation failed");
        }
        try {
            new Order(null);
            throw new AssertionError("Null initial state must be rejected");
        } catch (IllegalArgumentException expected) {
            // An order cannot begin in an undefined state.
        }

        if (!"order.delivered".equals(order.getStateCode())) {
            throw new AssertionError("Order must expose a stable external state code");
        }
        System.out.println("Order lifecycle: order.new -> order.paid -> order.shipped -> "
                + order.getStateCode());
        System.out.println("Cancellation, invalid/repeated events, terminal state, and external-code checks passed");
    }
}
