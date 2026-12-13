package threads.task2;

import java.util.LinkedList;
import java.util.List;

public class ShoeWarehouse {
    public static final List<String> shoe_types = List.of("nike", "adidas", "puma");
    private final List<Order> orders = new LinkedList<>();
    private final int max_size = 3;

    public synchronized void receive_order(Order order) throws InterruptedException {
        while (orders.size() >= max_size) {
            wait();
        }
        orders.add(order);
        System.out.println("+ приняли заказ №" + order.id());
        notifyAll();
    }

    public synchronized Order fulfill_order() throws InterruptedException {
        while (orders.isEmpty()) {
            wait();
        }
        Order order = orders.remove(0);
        System.out.println("- выдали заказ №" + order.id());
        notifyAll();
        return order;
    }
}
