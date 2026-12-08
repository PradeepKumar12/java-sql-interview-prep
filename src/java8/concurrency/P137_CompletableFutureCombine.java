package java8.concurrency;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/*
 * Problem: Calculate payable amount from two independent asynchronous values.
 * Approach: Combine stages with thenCombine and convert exceptional completion to a message.
 * Time: O(1) combination work; the independent stages run concurrently. Space: O(1) stages.
 */
public final class P137_CompletableFutureCombine {
    private P137_CompletableFutureCombine() {
    }

    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            CompletableFuture<BigDecimal> total =
                    CompletableFuture.supplyAsync(new java.util.function.Supplier<BigDecimal>() {
                        @Override
                        public BigDecimal get() {
                            return new BigDecimal("2000");
                        }
                    }, executor);
            CompletableFuture<BigDecimal> discount =
                    CompletableFuture.supplyAsync(new java.util.function.Supplier<BigDecimal>() {
                        @Override
                        public BigDecimal get() {
                            return new BigDecimal("10");
                        }
                    }, executor);

            CompletableFuture<String> successfulCalculation =
                    combine(total, discount).handle((amount, failure) -> {
                        if (failure != null) {
                            return "Failure outcome: " + describeFailure(failure);
                        }
                        return "Payable amount: " + amount.stripTrailingZeros().toPlainString();
                    });
            System.out.println(awaitResult(successfulCalculation));

            CompletableFuture<BigDecimal> failedDiscount =
                    CompletableFuture.supplyAsync(
                            new java.util.function.Supplier<BigDecimal>() {
                                @Override
                                public BigDecimal get() {
                                    throw new IllegalStateException(
                                            "Customer discount lookup failed");
                                }
                            }, executor);
            CompletableFuture<String> failedCalculation =
                    combine(total, failedDiscount).handle((amount, failure) -> {
                        if (failure != null) {
                            return "Failure outcome: " + describeFailure(failure);
                        }
                        return "Payable amount: " + amount.stripTrailingZeros().toPlainString();
                    });
            System.out.println(awaitResult(failedCalculation));
        } finally {
            shutdownAndAwait(executor);
        }
    }

    private static CompletableFuture<BigDecimal> combine(
            CompletableFuture<BigDecimal> total, CompletableFuture<BigDecimal> discountPercent) {
        return total.thenCombine(discountPercent, (amount, discount) -> {
            if (amount == null || discount == null) {
                throw new IllegalArgumentException("Order values must not be null");
            }
            if (amount.signum() < 0 || discount.signum() < 0
                    || discount.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("Invalid order total or discount");
            }
            BigDecimal payablePercent = new BigDecimal("100").subtract(discount);
            return amount.multiply(payablePercent).divide(new BigDecimal("100"));
        });
    }

    private static String awaitResult(CompletableFuture<String> result) {
        try {
            return result.get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return "Failure outcome: calculation interrupted";
        } catch (ExecutionException exception) {
            return "Failure outcome: " + describeFailure(exception);
        }
    }

    private static String describeFailure(Throwable failure) {
        Throwable cause = failure;
        while (cause.getCause() != null
                && (cause instanceof java.util.concurrent.CompletionException
                || cause instanceof ExecutionException)) {
            cause = cause.getCause();
        }
        String message = cause.getMessage();
        return message == null ? cause.getClass().getSimpleName() : message;
    }

    private static void shutdownAndAwait(ExecutorService executor) {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    System.err.println("Executor did not terminate within the cleanup timeout");
                }
            }
        } catch (InterruptedException exception) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
