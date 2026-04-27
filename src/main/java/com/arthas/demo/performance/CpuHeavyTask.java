package com.arthas.demo.performance;

import org.springframework.stereotype.Component;

@Component
public class CpuHeavyTask {

    public void executeCpuIntensive() {
        long start = System.currentTimeMillis();
        double result = 0;
        for (int i = 0; i < 500_000_000; i++) {
            result += Math.sqrt(i) * Math.sin(i);
            if (i % 50_000_000 == 0) {
                System.out.println("CPU progress: " + (i / 5_000_000) + "%");
            }
        }
        long duration = System.currentTimeMillis() - start;
        System.out.println("CPU intensive task completed in " + duration + "ms, result: " + result);
    }

    public long fibonacciRecursive(int n) {
        if (n <= 1) return n;
        return fibonacciRecursive(n - 1) + fibonacciRecursive(n - 2);
    }

    public String processData(String input) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10000; i++) {
            sb.append(input);
            sb.append(Math.random() * 10000);
        }
        return sb.toString();
    }
}
