package java8.concurrency;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/*
 * Problem: Run a bounded set of invoice tasks and report each result or failure.
 * Approach: Submit Callables to a fixed pool and retrieve each Future independently.
 * Time: O(n) submissions/results plus task execution. Space: O(n) futures/results.
 */
public final class P136_ExecutorServiceTasks {
    private P136_ExecutorServiceTasks() {
    }

    public static void main(String[] args) {
        List<Callable<String>> tasks = Arrays.<Callable<String>>asList(
                new Callable<String>() {
                    @Override
                    public String call() {
                        return "I-101=" + calculateInvoiceAmount();
                    }
                },
                new Callable<String>() {
                    @Override
                    public String call() {
                        throw new IllegalArgumentException("Invalid invoice");
                    }
                });

        ExecutorService executor = Executors.newFixedThreadPool(2);
        List<Future<String>> futures = new ArrayList<Future<String>>();
        try {
            for (Callable<String> task : tasks) {
                futures.add(executor.submit(task));
            }

            for (int index = 0; index < futures.size(); index++) {
                String invoiceId = index == 0 ? "I-101" : "I-202";
                try {
                    System.out.println(futures.get(index).get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    System.out.println(invoiceId + "=interrupted");
                    break;
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    String message = cause == null ? "Unknown task failure" : cause.getMessage();
                    System.out.println(invoiceId + "=failed: " + message);
                } catch (CancellationException exception) {
                    System.out.println(invoiceId + "=cancelled");
                }
            }
        } finally {
            shutdownAndAwait(executor);
        }
    }

    private static int calculateInvoiceAmount() {
        return 1250;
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
