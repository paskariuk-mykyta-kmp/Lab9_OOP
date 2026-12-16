package service;

import entity.Employee;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class RaceConditionDemoService {

    private int unsafeCounter;
    private int synchronizedCounter;
    private final Object lock = new Object();

    public int countUnsafe(List<Employee> employees, int minYears) throws InterruptedException {
        unsafeCounter = 0;
        int threadCount = Runtime.getRuntime().availableProcessors();
        int total = employees.size();
        int chunkSize = total / threadCount;
        Thread[] threads = new Thread[threadCount];

        for (int i = 0; i < threadCount; i++) {
            final int start = i * chunkSize;
            final int end = (i == threadCount - 1) ? total : start + chunkSize;

            threads[i] = new Thread(new Runnable() {
                @Override
                public void run() {
                    for (int j = start; j < end; j++) {
                        if (employees.get(j).getExperienceYears() > minYears) {
                            int current = unsafeCounter;
                            unsafeCounter = current + 1;
                        }
                    }
                }
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }
        return unsafeCounter;
    }

    public int countWithSynchronized(List<Employee> employees, int minYears) throws InterruptedException {
        synchronizedCounter = 0;
        int threadCount = Runtime.getRuntime().availableProcessors();
        int total = employees.size();
        int chunkSize = total / threadCount;
        Thread[] threads = new Thread[threadCount];

        for (int i = 0; i < threadCount; i++) {
            final int start = i * chunkSize;
            final int end = (i == threadCount - 1) ? total : start + chunkSize;

            threads[i] = new Thread(new Runnable() {
                @Override
                public void run() {
                    for (int j = start; j < end; j++) {
                        if (employees.get(j).getExperienceYears() > minYears) {
                            synchronized (lock) {
                                synchronizedCounter++;
                            }
                        }
                    }
                }
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }
        return synchronizedCounter;
    }

    public int countWithAtomicInteger(List<Employee> employees, int minYears) throws InterruptedException {
        AtomicInteger atomicCounter = new AtomicInteger(0);
        int threadCount = Runtime.getRuntime().availableProcessors();
        int total = employees.size();
        int chunkSize = total / threadCount;
        Thread[] threads = new Thread[threadCount];

        for (int i = 0; i < threadCount; i++) {
            final int start = i * chunkSize;
            final int end = (i == threadCount - 1) ? total : start + chunkSize;

            threads[i] = new Thread(new Runnable() {
                @Override
                public void run() {
                    for (int j = start; j < end; j++) {
                        if (employees.get(j).getExperienceYears() > minYears) {
                            atomicCounter.incrementAndGet();
                        }
                    }
                }
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }
        return atomicCounter.get();
    }

}