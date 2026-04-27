package com.arthas.demo.performance;

import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;

@Component
public class DeadlockTask {

    private final Object lock1 = new Object();
    private final Object lock2 = new Object();

    public void startDeadlock() {
        Thread thread1 = new Thread(() -> {
            synchronized (lock1) {
                System.out.println("Thread 1: Holding lock 1...");
                try {
                    Thread.sleep(10000);
                } catch (InterruptedException e) {}
                System.out.println("Thread 1: Waiting for lock 2...");
                synchronized (lock2) {
                    System.out.println("Thread 1: Acquired lock 2!");
                }
            }
        }, "Deadlock-Thread-1");

        Thread thread2 = new Thread(() -> {
            synchronized (lock2) {
                System.out.println("Thread 2: Holding lock 2...");
                try {
                    Thread.sleep(10000);
                } catch (InterruptedException e) {}
                System.out.println("Thread 2: Waiting for lock 1...");
                synchronized (lock1) {
                    System.out.println("Thread 2: Acquired lock 1!");
                }
            }
        }, "Deadlock-Thread-2");

        thread1.start();
        thread2.start();
    }

    public String checkDeadlock() {
        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        long[] deadlockedThreads = threadMXBean.findDeadlockedThreads();
        if (deadlockedThreads != null && deadlockedThreads.length > 0) {
            return "DEADLOCK DETECTED! Deadlocked threads: " + deadlockedThreads.length;
        }
        return "No deadlock detected";
    }

    public String getThreadInfo() {
        StringBuilder sb = new StringBuilder();
        for (Thread thread : Thread.getAllStackTraces().keySet()) {
            sb.append("Thread: ").append(thread.getName())
              .append(" State: ").append(thread.getState())
              .append(" Daemon: ").append(thread.isDaemon())
              .append("\n");
        }
        return sb.toString();
    }
}
