package threads.task1;

public class Task1 {
    static class even_thread extends Thread {
        @Override
        public void run() {
            for (int i = 2; i <= 10; i += 2) {
                System.out.println("чётный: " + i);
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread t1 = new even_thread();

        Runnable odd_task = () -> {
            for (int i = 1; i <= 9; i += 2) {
                System.out.println("нечётный: " + i);
            }
        };
        Thread t2 = new Thread(odd_task);

        t1.start();
        t2.start();

        t1.join();
        t2.join();
        System.out.println("готово!");
    }
}
