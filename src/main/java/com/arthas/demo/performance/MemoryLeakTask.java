package com.arthas.demo.performance;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class MemoryLeakTask {

    private static final List<byte[]> leakedMemory = new ArrayList<>();

    public void allocateMemory(String size) {
        int mb = parseSize(size);
        for (int i = 0; i < mb; i++) {
            byte[] data = new byte[1024 * 1024];
            leakedMemory.add(data);
            for (int j = 0; j < data.length; j++) {
                data[j] = (byte) (j % 256);
            }
            if (i % 10 == 0) {
                System.out.println("Memory leak progress: " + i + "/" + mb + " MB allocated");
            }
        }
        System.out.println("Allocated " + mb + "MB, total leaked: " + leakedMemory.size() + "MB");
    }

    public void leakMemoryContinuously() {
        while (true) {
            try {
                leakedMemory.add(new byte[1024 * 1024]);
                Thread.sleep(100);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    public String getLeakStatus() {
        long totalLeaked = leakedMemory.stream().mapToLong(arr -> arr.length).sum();
        return "Leaked memory: " + (totalLeaked / (1024 * 1024)) + "MB, List size: " + leakedMemory.size();
    }

    public void clearLeak() {
        leakedMemory.clear();
        System.out.println("Memory leak cleared");
    }

    private int parseSize(String size) {
        try {
            return Integer.parseInt(size);
        } catch (NumberFormatException e) {
            return 10;
        }
    }

    public static int getLeakedSize() {
        return leakedMemory.size();
    }
}
