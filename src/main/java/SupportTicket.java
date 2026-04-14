import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.LinkedBlockingQueue;

public record SupportTicket(long id, String customer, String topic) {
    public static final SupportTicket POISON_PILL = new SupportTicket(-1, "Costomer", "STOP");
}

class TicketProducer implements Runnable {
    private final BlockingQueue<SupportTicket> queue;
    private final int numConsumers;

    public TicketProducer(BlockingQueue<SupportTicket> queue, int numConsumers) {
        this.queue = queue;
        this.numConsumers = numConsumers;
    }

    @Override
    public void run() {
        try {
            String[] topics = {"Billing", "Technical", "General"};
            for (int i = 1; i <= 10; i++) {
                String topic = topics[i % topics.length];
                SupportTicket ticket = new SupportTicket(i, "Клієнт" + i, topic);
                queue.put(ticket);
            }

            for (int i = 0; i < numConsumers; i++) {
                queue.put(SupportTicket.POISON_PILL);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

class TicketConsumer implements Runnable {
    private final BlockingQueue<SupportTicket> queue;
    private final ConcurrentMap<String, Integer> stats;

    public TicketConsumer(BlockingQueue<SupportTicket> queue, ConcurrentMap<String, Integer> stats) {
        this.queue = queue;
        this.stats = stats;
    }

    @Override
    public void run() {
        try {
            while (true) {
                SupportTicket ticket = queue.take();
                if (ticket == SupportTicket.POISON_PILL) {
                    break;
                }
                stats.merge(ticket.topic(), 1, Integer::sum);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}