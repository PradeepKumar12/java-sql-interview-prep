package java8.withoutstream.advanced;

/**
 * Problem: Implement a fixed-capacity thread-safe blocking FIFO queue.
 * Approach: Guard a ring buffer with one lock and separate full/empty conditions;
 * wait in loops and use notifyAll so every producer or consumer rechecks state.
 * Time: O(1) per put/take. Space: O(capacity).
 */
public class P215_BoundedBlockingQueue {
    public static class BoundedBlockingQueue<T> {
        private final Object[] elements;
        private final Object monitor = new Object();
        private int head;
        private int tail;
        private int size;

        public BoundedBlockingQueue(int capacity) {
            if (capacity <= 0) {
                throw new IllegalArgumentException("capacity must be positive");
            }
            elements = new Object[capacity];
        }

        public void put(T element) throws InterruptedException {
            if (element == null) {
                throw new IllegalArgumentException("null elements are not allowed");
            }
            synchronized (monitor) {
                while (size == elements.length) {
                    monitor.wait();
                }
                elements[tail] = element;
                tail = (tail + 1) % elements.length;
                size++;
                monitor.notifyAll();
            }
        }

        @SuppressWarnings("unchecked")
        public T take() throws InterruptedException {
            synchronized (monitor) {
                while (size == 0) {
                    monitor.wait();
                }
                T element = (T) elements[head];
                elements[head] = null;
                head = (head + 1) % elements.length;
                size--;
                monitor.notifyAll();
                return element;
            }
        }

        public synchronized int size() {
            synchronized (monitor) {
                return size;
            }
        }
    }

    public static void main(String[] args) throws Exception {
        final BoundedBlockingQueue<String> queue =
                new BoundedBlockingQueue<String>(2);
        queue.put("A");
        queue.put("B");
        String first = queue.take();

        final Thread producer = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    queue.put("C");
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        producer.start();
        producer.join();

        String second = queue.take();
        String third = queue.take();
        System.out.println("FIFO: " + first + "," + second + "," + third);

        final BoundedBlockingQueue<String> blocked =
                new BoundedBlockingQueue<String>(1);
        Thread consumer = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String item = blocked.take();
                    System.out.println("Blocked take delivered: " + item);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        consumer.start();
        blocked.put("X");
        consumer.join();

        try {
            queue.put(null);
            System.out.println("Null rejection: FAILED");
        } catch (IllegalArgumentException exception) {
            System.out.println("Null rejection: PASSED");
        }
    }
}
