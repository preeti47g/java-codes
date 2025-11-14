import java.util.LinkedList;

public class ProducerConsumer {
    LinkedList<Integer> list = new LinkedList<>();
    int capacity = 5;

    public void produce() throws InterruptedException {
        int value = 0;
        while (true) {
            synchronized (this) {
                while (list.size() == capacity)
                    wait();

                System.out.println("Producer produced: " + value);
                list.add(value++);

                notify();
                Thread.sleep(500);
            }
        }
    }

    public void consume() throws InterruptedException {
        while (true) {
            synchronized (this) {
                while (list.isEmpty())
                    wait();

                int val = list.removeFirst();
                System.out.println("Consumer consumed: " + val);

                notify();
                Thread.sleep(500);
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        ProducerConsumer pc = new ProducerConsumer();

        Thread t1 = new Thread(() -> {
            try { pc.produce(); } catch (Exception e) {}
        });

        Thread t2 = new Thread(() -> {
            try { pc.consume(); } catch (Exception e) {}
        });

        t1.start();
        t2.start();
    }
}
