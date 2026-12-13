package threads.task3;

import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ShoeWarehouseExecutor {
    public static final List<String> shoe_types = List.of("nike", "adidas", "puma");
    private final List<Order> orders = new LinkedList<>();
    private final int max_size = 3;
    private final ExecutorService pool = Executors.newFixedThreadPool(2);

    public synchronized void receive_order(Order order) throws InterruptedException {
        while (orders.size() >= max_size) {
            wait();
        }
        orders.add(order);
        System.out.println("+ приняли (pool) заказ №" + order.id());
        notifyAll();

        pool.submit(() -> {
            fulfill_order();
            return null;
        });
    }

    public synchronized Order fulfill_order() throws InterruptedException {
        while (orders.isEmpty()) {
            wait();
        }
        Order order = orders.remove(0);
        System.out.println("- выдали (pool) заказ №" + order.id());
        notifyAll();
        return order;
    }

    public void close() throws InterruptedException {
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);
    }
}
