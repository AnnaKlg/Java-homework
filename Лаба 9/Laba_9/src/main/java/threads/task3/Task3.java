package threads.task3;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Task3 {
    public static void main(String[] args) throws InterruptedException {
        ShoeWarehouseExecutor warehouse = new ShoeWarehouseExecutor();
        ExecutorService sender_pool = Executors.newFixedThreadPool(2);
        int n = 10;

        for (int i = 1; i <= n; i++) {
            final int id = i;
            sender_pool.submit(() -> {
                warehouse.receive_order(new Order(id, "nike", 2));
                return null;
            });
        }

        sender_pool.shutdown();
        sender_pool.awaitTermination(5, TimeUnit.SECONDS);

        warehouse.close();
        System.out.println("все пулы завершили работу!");
    }
}
