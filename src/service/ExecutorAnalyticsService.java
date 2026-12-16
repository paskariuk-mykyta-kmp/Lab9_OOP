package service;

import entity.Employee;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class ExecutorAnalyticsService {

    private final int threadCount;

    public ExecutorAnalyticsService() {
        this.threadCount = Runtime.getRuntime().availableProcessors();
    }

    public double calculateAverageSalaryForPeriod(List<Employee> employees, LocalDate from, LocalDate to)
            throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            int total = employees.size();
            int chunkSize = total / threadCount;
            List<Future<double[]>> futures = new ArrayList<>();

            for (int i = 0; i < threadCount; i++) {
                final int start = i * chunkSize;
                final int end = (i == threadCount - 1) ? total : start + chunkSize;

                Callable<double[]> task = new Callable<double[]>() {
                    @Override
                    public double[] call() {
                        double localSum = 0;
                        int localCount = 0;
                        for (int j = start; j < end; j++) {
                            Employee emp = employees.get(j);
                            LocalDate date = emp.getWorkDate();
                            if (!date.isBefore(from) && !date.isAfter(to)) {
                                localSum += emp.getSalary();
                                localCount++;
                            }
                        }
                        return new double[]{localSum, localCount};
                    }
                };

                futures.add(executor.submit(task));
            }

            double totalSum = 0;
            double totalCount = 0;
            for (Future<double[]> future : futures) {
                double[] result = future.get();
                totalSum += result[0];
                totalCount += result[1];
            }

            return totalCount == 0 ? 0 : totalSum / totalCount;
        } finally {
            shutdownExecutor(executor);
        }
    }

    public int countByEducation(List<Employee> employees, String education)
            throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            int total = employees.size();
            int chunkSize = total / threadCount;
            List<Future<Integer>> futures = new ArrayList<>();

            for (int i = 0; i < threadCount; i++) {
                final int start = i * chunkSize;
                final int end = (i == threadCount - 1) ? total : start + chunkSize;

                Callable<Integer> task = new Callable<Integer>() {
                    @Override
                    public Integer call() {
                        int localCount = 0;
                        for (int j = start; j < end; j++) {
                            if (employees.get(j).getEducation().equals(education)) {
                                localCount++;
                            }
                        }
                        return localCount;
                    }
                };

                futures.add(executor.submit(task));
            }

            int totalCount = 0;
            for (Future<Integer> future : futures) {
                totalCount += future.get();
            }

            return totalCount;
        } finally {
            shutdownExecutor(executor);
        }
    }

    public long calculateTotalHoursForPeriod(List<Employee> employees, LocalDate from, LocalDate to)
            throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            int total = employees.size();
            int chunkSize = total / threadCount;
            List<Future<Long>> futures = new ArrayList<>();

            for (int i = 0; i < threadCount; i++) {
                final int start = i * chunkSize;
                final int end = (i == threadCount - 1) ? total : start + chunkSize;

                Callable<Long> task = new Callable<Long>() {
                    @Override
                    public Long call() {
                        long localHours = 0;
                        for (int j = start; j < end; j++) {
                            Employee emp = employees.get(j);
                            LocalDate date = emp.getWorkDate();
                            if (!date.isBefore(from) && !date.isAfter(to)) {
                                localHours += emp.getWorkedHours();
                            }
                        }
                        return localHours;
                    }
                };

                futures.add(executor.submit(task));
            }

            long totalHours = 0;
            for (Future<Long> future : futures) {
                totalHours += future.get();
            }

            return totalHours;
        } finally {
            shutdownExecutor(executor);
        }
    }

    private void shutdownExecutor(ExecutorService executor) {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(1, TimeUnit.MINUTES)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

}