package java8.concurrency;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/*
 * Problem: Process every order through a bounded producer-consumer queue.
 * Approach: Use blocking put/take and one typed poison message per consumer.
 * Time: O(n) processing. Space: O(capacity) queue storage plus O(n) results.
 */
public final class P138_ProducerConsumer {
    private static final int CONSUMER_COUNT = 2;
    private static final QueueMessage POISON = new QueueMessage(null, true);

    private P138_ProducerConsumer() {
    }

    public static void main(String[] args) {
        final BlockingQueue<QueueMessage> queue = new ArrayBlockingQueue<QueueMessage>(3);
        final AtomicBoolean interrupted = new AtomicBoolean(false);
        ExecutorService executor = Executors.newFixedThreadPool(CONSUMER_COUNT + 1);
        List<Future<List<Integer>>> consumers = new ArrayList<Future<List<Integer>>>();
        List<Integer> processedOrders = new ArrayList<Integer>();

        try {
            for (int consumerNumber = 1; consumerNumber <= CONSUMER_COUNT; consumerNumber++) {
                consumers.add(executor.submit(consumer(queue)));
            }
            Future<?> producer = executor.submit(producer(queue));

            try {
                getUninterruptibly(producer, interrupted);
            } catch (ExecutionException exception) {
                System.out.println("Producer failure: " + describeFailure(exception));
            } catch (CancellationException exception) {
                System.out.println("Producer failure: cancelled");
            }

            // The producer has stopped, so FIFO sentinels follow every queued order.
            for (int index = 0; index < CONSUMER_COUNT; index++) {
                putUninterruptibly(queue, POISON, interrupted);
            }

            for (Future<List<Integer>> consumer : consumers) {
                try {
                    processedOrders.addAll(getUninterruptibly(consumer, interrupted));
                } catch (ExecutionException exception) {
                    System.out.println("Consumer failure: " + describeFailure(exception));
                } catch (CancellationException exception) {
                    System.out.println("Consumer failure: cancelled");
                }
            }

            Collections.sort(processedOrders);
            System.out.println("Processed order IDs: " + processedOrders);
            System.out.println("Orders processed exactly once: " + containsAllOrders(processedOrders));
            System.out.println("Consumers exited: " + CONSUMER_COUNT);
        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                    if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                        System.err.println("Executor did not terminate within the cleanup timeout");
                    }
                }
            } catch (InterruptedException exception) {
                interrupted.set(true);
                executor.shutdownNow();
            }
            if (interrupted.get()) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static Callable<Void> producer(final BlockingQueue<QueueMessage> queue) {
        return new Callable<Void>() {
            @Override
            public Void call() throws InterruptedException {
                for (int orderId = 1; orderId <= 6; orderId++) {
                    queue.put(new QueueMessage(orderId, false));
                }
                return null;
            }
        };
    }

    private static Callable<List<Integer>> consumer(final BlockingQueue<QueueMessage> queue) {
        return new Callable<List<Integer>>() {
            @Override
            public List<Integer> call() throws InterruptedException {
                List<Integer> orders = new ArrayList<Integer>();
                while (true) {
                    QueueMessage message = queue.take();
                    if (message.poison) {
                        return orders;
                    }
                    orders.add(message.orderId);
                }
            }
        };
    }

    private static <T> T getUninterruptibly(Future<T> future, AtomicBoolean interrupted)
            throws ExecutionException, CancellationException {
        while (true) {
            try {
                return future.get();
            } catch (InterruptedException exception) {
                interrupted.set(true);
            }
        }
    }

    private static void putUninterruptibly(
            BlockingQueue<QueueMessage> queue, QueueMessage message, AtomicBoolean interrupted) {
        while (true) {
            try {
                queue.put(message);
                return;
            } catch (InterruptedException exception) {
                interrupted.set(true);
            }
        }
    }

    private static boolean containsAllOrders(List<Integer> orders) {
        if (orders.size() != 6) {
            return false;
        }
        for (int index = 0; index < 6; index++) {
            if (orders.get(index) != index + 1) {
                return false;
            }
        }
        return true;
    }

    private static String describeFailure(ExecutionException exception) {
        Throwable cause = exception.getCause();
        if (cause == null || cause.getMessage() == null) {
            return "Unknown task failure";
        }
        return cause.getMessage();
    }

    private static final class QueueMessage {
        private final Integer orderId;
        private final boolean poison;

        private QueueMessage(Integer orderId, boolean poison) {
            this.orderId = orderId;
            this.poison = poison;
        }
    }
}
