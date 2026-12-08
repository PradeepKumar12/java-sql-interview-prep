// Problem: Run simulated loan checks concurrently with virtual threads.
// Approach: Submit one virtual-thread task per loan id and collect Future results in submission order.
// Time: O(n) submission and collection. Space: O(n) for futures and results.
package java21.virtualthreads;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Demonstrates Java 21 virtual threads and ordered Future collection.
 */
public class P001_VirtualThreadLoanTasks {

    public static List<String> runLoanChecks(List<String> loanIds) throws InterruptedException {
        if (loanIds == null) {
            throw new IllegalArgumentException("loan id list must not be null");
        }
        if (loanIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Future<String>> futures = new ArrayList<>();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < loanIds.size(); i++) {
                final String loanId = loanIds.get(i);
                final int submissionIndex = i;
                if (loanId == null || loanId.trim().isEmpty()) {
                    throw new IllegalArgumentException("loan id must not be blank");
                }

                Callable<String> task = () -> {
                    Thread.sleep(20L + submissionIndex * 5L);
                    String status = submissionIndex % 2 == 0 ? "APPROVED" : "DECLINED";
                    return loanId.trim() + " -> " + status;
                };
                futures.add(executor.submit(task));
            }

            List<String> results = new ArrayList<>();
            try {
                for (Future<String> future : futures) {
                    results.add(future.get());
                }
                return results;
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw exception;
            } catch (ExecutionException exception) {
                throw new IllegalStateException("loan check failed", exception);
            }
        }
    }

    private static void printResults(List<String> results) {
        if (results.isEmpty()) {
            System.out.println("No loan checks to run");
            return;
        }
        for (String result : results) {
            System.out.println(result);
        }
    }

    public static void main(String[] args) {
        List<String> loanIds = new ArrayList<>();
        for (int i = 100; i <= 105; i++) {
            loanIds.add("L-" + i);
        }

        try {
            printResults(runLoanChecks(loanIds));
            printResults(runLoanChecks(Collections.<String>emptyList()));
            printResults(runLoanChecks(java.util.Arrays.asList("L-DUP", "L-DUP")));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.out.println("Loan checks interrupted");
        }
    }
}
