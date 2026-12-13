package threads.task2;

public class Task2 {
    public static void main(String[] args) throws InterruptedException {
        ShoeWarehouse warehouse = new ShoeWarehouse();
        int n = 10;

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= n; i++) {
                    warehouse.receive_order(new Order(i, "nike", 2));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Runnable consumer_job = () -> {
            try {
                for (int i = 0; i < 5; i++) {
                    warehouse.fulfill_order();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        Thread consumer1 = new Thread(consumer_job);
        Thread consumer2 = new Thread(consumer_job);

        producer.start();
        consumer1.start();
        consumer2.start();

        producer.join();
        consumer1.join();
        consumer2.join();
        System.out.println("все 10 заказов обработаны!");
    }
}
