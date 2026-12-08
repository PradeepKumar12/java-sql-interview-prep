package java8.lambda;

import java.io.IOException;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/*
 * Problem: Contrast a side-effecting Runnable with a value-returning Callable.
 * Approach: Submit both to one executor and use Future.get to observe completion/results.
 * Time: O(1) task work; space: O(1) beyond executor bookkeeping.
 */
public class P032_RunnableAndCallable {
    private P032_RunnableAndCallable() {
    }

    public static void main(String[] args) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            Future<?> runnableResult = executor.submit(
                    () -> System.out.println("Runnable: task executed"));
            runnableResult.get();

            Callable<Integer> addition = () -> 10 + 32;
            Future<Integer> callableResult = executor.submit(addition);
            System.out.println("Callable result: " + callableResult.get());

            Future<String> nullResult = executor.submit(() -> null);
            System.out.println("Callable null result: " + nullResult.get());

            Future<Integer> failedTask = executor.submit(() -> {
                throw new IOException("sample checked failure");
            });
            try {
                failedTask.get();
                throw new AssertionError("Expected the callable failure to be reported");
            } catch (ExecutionException expected) {
                System.out.println("Callable failure: "
                        + expected.getCause().getClass().getSimpleName()
                        + " - " + expected.getCause().getMessage());
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            System.out.println("Interrupted while waiting; interrupt status restored");
        } catch (ExecutionException failure) {
            throw new IllegalStateException("A submitted task failed unexpectedly", failure);
        } finally {
            executor.shutdownNow();
        }
    }
}
