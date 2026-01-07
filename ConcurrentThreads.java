/*
This program is designed to create two threads to act as counters.
One thread should count up to 20. Once thread one reaches 20,
A second thread should be used to count down to 0.
*/

public class ConcurrentThreads {
    // The shared counter variable. 'volatile' prevents JVM from caching variable in a CPU register or local memory
    // Ensures visibility of variable
    private volatile int counter = 0;
    // An object used for synchronization (Java does not cotain mutexes).
    private final Object lock = new Object();
    // A flag to signal the countdown thread when count-up is complete.
    private volatile boolean countUpFinished = false;

    public static void main(String[] args) {
        ConcurrentThreads program = new ConcurrentThreads();
        program.countingProcedure();
    }

    public void countingProcedure() {
        // Thread 1: Counts up to 20
        Thread countUp = new Thread(new Runnable() {
            @Override
            public void run() {
                synchronized (lock) {
                    System.out.println("Count Up from 0 started.");
                    for (int i = 1; i <= 20; i++) {
                        counter = i;
                        System.out.println("Up Counter: " + counter);
                    }
                    countUpFinished = true;
                    System.out.println("Count Up finished. Notifying Count Down.");
                    // Notify the waiting countdown thread to start.
                    lock.notify();
                }
            }
        });

        // Thread 2: Counts down to 0
        Thread countDown = new Thread(new Runnable() {
            @Override
            public void run() {
                synchronized (lock) {
                    // Wait until the count-up thread signals completion
                    while (!countUpFinished) {
                        try {
                            System.out.println("Count Down waiting for Count Up to finish...");
                            // Release the lock and wait for a notification.
                            lock.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            System.err.println("Count Down was interrupted.");
                        }
                    }

                    System.out.println("Count Down from 20 started.");
                    // Start counting down from the final value of 'counter' (which is 20)
                    for (int i = counter; i >= 0; i--) {
                        counter = i;
                        System.out.println("Down Counter: " + counter);
                    }
                    System.out.println("Count Down finished.");
                }
            }
        });

        // Start both threads
        countUp.start();
        countDown.start();

        // Join threads in main to ensure both threads complete before final message
        try {
            countUp.join();
            countDown.join();
        } catch (InterruptedException e) {
            System.err.println("Main thread was interrupted.");
        }
        System.out.println("Both threads are complete.");
    }
}