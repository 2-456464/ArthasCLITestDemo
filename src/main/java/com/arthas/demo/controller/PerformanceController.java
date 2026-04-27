package com.arthas.demo.controller;

import com.arthas.demo.performance.CpuHeavyTask;
import com.arthas.demo.performance.DeadlockTask;
import com.arthas.demo.performance.MemoryLeakTask;
import com.arthas.demo.performance.SlowQueryTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/performance")
public class PerformanceController {

    @Autowired
    private CpuHeavyTask cpuHeavyTask;

    @Autowired
    private MemoryLeakTask memoryLeakTask;

    @Autowired
    private DeadlockTask deadlockTask;

    @Autowired
    private SlowQueryTask slowQueryTask;

    @GetMapping("/cpu/heavy")
    public String cpuHeavy(@RequestParam(defaultValue = "heavy") String type) {
        if ("heavy".equals(type)) {
            cpuHeavyTask.executeCpuIntensive();
        } else if ("recursive".equals(type)) {
            cpuHeavyTask.fibonacciRecursive(30);
        } else {
            cpuHeavyTask.processData("test");
        }
        return "CPU intensive task completed";
    }

    @PostMapping("/memory/leak")
    public String memoryLeak(@RequestParam(defaultValue = "10") String size) {
        memoryLeakTask.allocateMemory(size);
        return memoryLeakTask.getLeakStatus();
    }

    @GetMapping("/memory/status")
    public String memoryStatus() {
        return memoryLeakTask.getLeakStatus();
    }

    @PostMapping("/memory/clear")
    public String clearMemory() {
        memoryLeakTask.clearLeak();
        return "Memory cleared";
    }

    @PostMapping("/deadlock/start")
    public String startDeadlock() {
        deadlockTask.startDeadlock();
        return "Deadlock scenario started";
    }

    @GetMapping("/deadlock/check")
    public String checkDeadlock() {
        return deadlockTask.checkDeadlock();
    }

    @GetMapping("/deadlock/threads")
    public String getThreadInfo() {
        return deadlockTask.getThreadInfo();
    }

    @GetMapping("/slow/query")
    public String slowQuery(@RequestParam(defaultValue = "10000") int delay) {
        slowQueryTask.simulateSlowQuery(delay);
        return "Slow query completed after " + delay + "ms";
    }

    @GetMapping("/slow/nested")
    public String nestedLoopQuery(@RequestParam(defaultValue = "500") int records) {
        return "Result length: " + slowQueryTask.queryWithNestedLoops(records).length();
    }

    @GetMapping("/slow/processing")
    public String slowProcessing() {
        return "Processed: " + slowQueryTask.inefficientDataProcessing().length() + " chars";
    }
}
