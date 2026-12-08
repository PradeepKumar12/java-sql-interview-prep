package java8.designpatterns;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/*
 * Problem: Provide one lazily initialized singleton safely across threads.
 * Approach: Initialization-on-demand holder; readResolve preserves serialized identity.
 * Time: O(1) instance access. Space: O(1) singleton state plus O(n) concurrent checks.
 */
public final class P139_SingletonPattern implements Serializable {
    private static final long serialVersionUID = 1L;

    private P139_SingletonPattern() {
        // Reflection after initialization cannot create a second normal instance.
        if (Holder.INSTANCE != null) {
            throw new IllegalStateException("Singleton already initialized");
        }
    }

    public static P139_SingletonPattern getInstance() {
        return Holder.INSTANCE;
    }

    private Object readResolve() {
        return getInstance();
    }

    private static final class Holder {
        private static final P139_SingletonPattern INSTANCE = new P139_SingletonPattern();
    }

    public static void main(String[] args) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(8);
        try {
            List<Future<P139_SingletonPattern>> callers =
                    new ArrayList<Future<P139_SingletonPattern>>();
            for (int index = 0; index < 16; index++) {
                callers.add(executor.submit(new Callable<P139_SingletonPattern>() {
                    @Override
                    public P139_SingletonPattern call() {
                        return getInstance();
                    }
                }));
            }

            P139_SingletonPattern firstInstance = callers.get(0).get();
            boolean sameConcurrentInstance = true;
            for (Future<P139_SingletonPattern> caller : callers) {
                if (caller.get() != firstInstance) {
                    sameConcurrentInstance = false;
                }
            }
            System.out.println("Concurrent callers share one instance: " + sameConcurrentInstance);
            System.out.println("Deserialization preserves singleton: "
                    + (deserialize(serialize(firstInstance)) == firstInstance));
            System.out.println("Reflective construction rejected: " + reflectionIsRejected());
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
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    private static byte[] serialize(P139_SingletonPattern instance) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ObjectOutputStream output = new ObjectOutputStream(bytes);
        try {
            output.writeObject(instance);
        } finally {
            output.close();
        }
        return bytes.toByteArray();
    }

    private static P139_SingletonPattern deserialize(byte[] bytes) throws Exception {
        ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes));
        try {
            return (P139_SingletonPattern) input.readObject();
        } finally {
            input.close();
        }
    }

    private static boolean reflectionIsRejected() throws Exception {
        Constructor<P139_SingletonPattern> constructor =
                P139_SingletonPattern.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        try {
            constructor.newInstance();
            return false;
        } catch (InvocationTargetException exception) {
            return exception.getCause() instanceof IllegalStateException;
        }
    }
}
