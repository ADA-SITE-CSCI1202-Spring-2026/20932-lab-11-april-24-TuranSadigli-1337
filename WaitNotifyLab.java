import java.util.LinkedList;
import java.util.Queue;

class SharedResource {
    private int value;
    private boolean bChanged = false;
    private boolean producerTurn = true;

    public synchronized int get() throws InterruptedException {
        while (!bChanged) {
            System.out.println(Thread.currentThread().getName() + " is waiting for data...");
            wait();
        }

        System.out.println(Thread.currentThread().getName() + " consumed: " + value);
        bChanged = false;
        producerTurn = true;
        notify();

        return value;
    }

    public synchronized void set(int value) {
        while (bChanged || !producerTurn) {
            try {
                if (bChanged) {
                    System.out.println(Thread.currentThread().getName() + " is waiting for consumer...");
                } else if (!producerTurn) {
                    System.out.println(Thread.currentThread().getName() + " is waiting for its turn...");
                }
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        this.value = value;
        bChanged = true;
        producerTurn = false;
        System.out.println(Thread.currentThread().getName() + " produced: " + value);
        notify();
    }
}

class Producer implements Runnable {
    private final SharedResource resource;
    private final int iterations;

    public Producer(SharedResource resource, int iterations) {
        this.resource = resource;
        this.iterations = iterations;
    }

    @Override
    public void run() {
        for (int i = 1; i <= iterations; i++) {
            resource.set(i);
        }
    }
}

class Consumer implements Runnable {
    private final SharedResource resource;
    private final int iterations;

    public Consumer(SharedResource resource, int iterations) {
        this.resource = resource;
        this.iterations = iterations;
    }

    @Override
    public void run() {
        for (int i = 1; i <= iterations; i++) {
            try {
                int value = resource.get();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

public class WaitNotifyLab {
    public static void main(String[] args) {
        SharedResource resource = new SharedResource();
        int iterations = 5;

        Thread producer = new Thread(new Producer(resource, iterations), "Producer-Thread");
        Thread consumer = new Thread(new Consumer(resource, iterations), "Consumer-Thread");

        System.out.println("Starting Producer-Consumer demonstration\n");

        consumer.start();
        producer.start();

        try {
            producer.join();
            consumer.join();
        }

        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\nProducer-Consumer demonstration completed");
    }
}