package com.arthas.demo.performance;

import org.springframework.stereotype.Component;

@Component
public class SlowQueryTask {

    public void simulateSlowQuery(int delayMs) {
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public String queryWithNestedLoops(int records) {
        StringBuilder sb = new StringBuilder();
        int target = Math.min(records, 500);
        for (int i = 0; i < target; i++) {
            for (int j = 0; j < target; j++) {
                for (int k = 0; k < target; k++) {
                    sb.append(i).append("-").append(j).append("-").append(k);
                }
            }
            if (i % 100 == 0) {
                System.out.println("Nested loop progress: " + i + "/" + target);
            }
        }
        return sb.toString();
    }

    public void slowConnectionPool() {
        try {
            System.out.println("Simulating slow database connection...");
            Thread.sleep(5000);
            System.out.println("Connection acquired");
        } catch (InterruptedException e) {
        }
    }

    public String inefficientDataProcessing() {
        String data = "";
        for (int i = 0; i < 1000; i++) {
            data += "record_" + i + "_";
            if (data.length() > 10000) {
                data = data.substring(data.length() - 10000);
            }
        }
        return data;
    }
}
