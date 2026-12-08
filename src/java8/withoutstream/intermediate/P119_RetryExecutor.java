package java8.withoutstream.intermediate;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Predicate;

/**
 * Problem: Execute a Callable with a bounded number of retryable attempts.
 * Approach: Catch checked exceptions, classify them, preserve interrupted status,
 * and chain earlier failures as suppressed exceptions on exhaustion.
 * Time: O(a), where a is the configured attempt count. Space: O(a) for suppressed failures.
 */
public class P119_RetryExecutor {
    public static class RetryExhaustedException extends Exception {
        private static final long serialVersionUID = 1L;

        public RetryExhaustedException(Exception finalFailure) {
            super("Retry attempts exhausted", finalFailure);
        }
    }

    public static <T> T execute(Callable<T> callable, int maxAttempts,
                                Predicate<Exception> retryablePredicate) throws Exception {
        if (callable == null) {
            throw new IllegalArgumentException("callable must not be null");
        }
        if (retryablePredicate == null) {
            throw new IllegalArgumentException("retryablePredicate must not be null");
        }
        if (maxAttempts <= 0) {
            throw new IllegalArgumentException("maxAttempts must be positive");
        }

        // Allocate backing storage only after a retryable failure occurs.
        List<Exception> earlierFailures = new ArrayList<Exception>();

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return callable.call();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw exception;
            } catch (Exception exception) {
                if (!retryablePredicate.test(exception)) {
                    throw exception;
                }
                if (attempt == maxAttempts) {
                    RetryExhaustedException exhausted =
                            new RetryExhaustedException(exception);
                    for (Exception earlierFailure : earlierFailures) {
                        exhausted.addSuppressed(earlierFailure);
                    }
                    throw exhausted;
                }
                earlierFailures.add(exception);
            }
        }

        throw new AssertionError("unreachable");
    }

    public static void main(String[] args) throws Exception {
        int[] calls = {0};
        String value = execute(new Callable<String>() {
            @Override
            public String call() {
                calls[0]++;
                if (calls[0] < 3) {
                    throw new IllegalStateException("failure-" + calls[0]);
                }
                return "ok";
            }
        }, 3, new Predicate<Exception>() {
            @Override
            public boolean test(Exception exception) {
                return exception instanceof IllegalStateException;
            }
        });
        System.out.println("Retry success: " + value);

        String immediateValue = execute(new Callable<String>() {
            @Override
            public String call() {
                return "ok";
            }
        }, Integer.MAX_VALUE, new Predicate<Exception>() {
            @Override
            public boolean test(Exception exception) {
                return true;
            }
        });
        System.out.println("Large max attempts immediate success: " + immediateValue);

        final int[] exhaustionCalls = {0};
        try {
            execute(new Callable<String>() {
                @Override
                public String call() {
                    exhaustionCalls[0]++;
                    throw new IllegalStateException("failure-" + exhaustionCalls[0]);
                }
            }, 3, new Predicate<Exception>() {
                @Override
                public boolean test(Exception exception) {
                    return true;
                }
            });
        } catch (RetryExhaustedException exception) {
            System.out.println("Retry exhaustion cause: " +
                    exception.getCause().getMessage());
            Throwable[] earlierFailures = exception.getSuppressed();
            if (earlierFailures.length != 2 ||
                    !"failure-1".equals(earlierFailures[0].getMessage()) ||
                    !"failure-2".equals(earlierFailures[1].getMessage())) {
                throw new AssertionError("Earlier failures must be suppressed in attempt order");
            }
            System.out.println("Retry exhaustion suppressed in order: " +
                    earlierFailures[0].getMessage() + ", " +
                    earlierFailures[1].getMessage());
        }

        try {
            execute(new Callable<String>() {
                @Override
                public String call() throws InterruptedException {
                    throw new InterruptedException("stop");
                }
            }, 3, new Predicate<Exception>() {
                @Override
                public boolean test(Exception exception) {
                    return true;
                }
            });
        } catch (InterruptedException exception) {
            System.out.println("Interrupted: " + exception.getMessage() +
                    ", flag restored=" + Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }
}
