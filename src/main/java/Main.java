import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.stream.IntStream;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        List<Order> orders = List.of(
                new Order(1, 1000),
                new Order(2, 2000),
                new Order(3, 3000)
        );
        System.out.println("Task1");
        long[] totalCents = new long[1];
        int[] orderMax = new int[1];
        Runnable sumTask = () -> {
            long sum = 0;
            for (Order order : orders) {
                sum += order.totalCents();
            }
            totalCents[0] = sum;
            System.out.println(Thread.currentThread().getName());
        };
        Runnable maxTask = () -> {
            int max = 0;
            for (Order order : orders) {
                if (order.totalCents() > max) {
                    max = order.totalCents();
                }
            }
            orderMax[0] = max;
            System.out.println(Thread.currentThread().getName());
        };
        TaskRunner.runAndWait(List.of(sumTask, maxTask));
        System.out.println("Sum" + totalCents[0]);
        System.out.println("Max" + orderMax[0]);

        System.out.println("Task2");
        Inventory unsafe = new UnsafeInventory(100);
        runTest(unsafe);
        System.out.println("UNSafe Inventory залишок: " + unsafe.available() + " (Очікувалось: 40)\n");
        Inventory safe = new SynchronizedInventory(100);
        runTest(safe);
        System.out.println("Safe Inventory залишок: " + safe.available() + " (Очікувалось: 40)\n");
        System.out.println("Task3");
TransferService transferService = new TransferService();
Account one=new Account(1,1000);
Account two=new Account(2,2000);
transferService.transfer(one,two,new Account(0,500));
System.out.println("Account 1 balance: " + one.getBalance() + " (Очікувалось: 500)");
System.out.println("Account 2 balance: " + two.getBalance() + " (Очікувалось: 2500)");
System.out.println("Task4");
        int numConsumers = 3;
        BlockingQueue<SupportTicket> queue = new LinkedBlockingQueue<>(100);
        ConcurrentMap<String, Integer> stats = new ConcurrentHashMap<>();

        Thread producer = new Thread(new TicketProducer(queue, numConsumers));
        producer.start();

        Thread[] consumers = new Thread[numConsumers];
        for (int i = 0; i < numConsumers; i++) {
            consumers[i] = new Thread(new TicketConsumer(queue, stats));
            consumers[i].start();
        }

        producer.join();
        for (Thread c : consumers) {
            c.join();
        }
        stats.forEach((topic, count) -> System.out.println("- " + topic + ": " + count));
    }
private static void runTest(Inventory inventory) throws InterruptedException {Thread t1 = new Thread(() -> inventory.reserve(60), "Потік-1");
        Thread t2 = new Thread(() -> inventory.reserve(60), "Потік-2");

        t1.start();
        t2.start();

        t1.join();
        t2.join();

    }
}
