# Arthas 性能问题分析示例

基于 Spring Boot JDK 17 的性能问题演示项目，可使用 Arthas 进行分析。

## 快速启动

```bash
# 运行项目
java -jar target/arthas-demo.jar

# 启动 Arthas（另开终端）
java -jar arthas-boot.jar
```

---

## 1. CPU 占用过高

### 触发方式

```bash
# 终端1: 调用CPU密集型接口
curl http://localhost:8080/api/performance/cpu/heavy?type=heavy
curl http://localhost:8080/api/performance/cpu/heavy?type=recursive
```

### Arthas 分析命令

```bash
# 查看CPU占用最高的线程
thread -n 5

# 实时监控CPU使用率
dashboard

# 追踪方法调用栈和耗时
trace com.arthas.demo.performance.CpuHeavyTask executeCpuIntensive
trace com.arthas.demo.performance.CpuHeavyTask fibonacciRecursive

# 查看方法耗时详情
monitor -c 5 com.arthas.demo.performance.CpuHeavyTask executeCpuIntensive
```

### 预期异常结果

- `thread -n 5` 显示 "main" 线程或 http-nio-8080-exec 线程 CPU 占用 80%+
- `dashboard` 显示 CPU 使用率飙升
- `trace` 输出显示方法执行耗时数秒

---

## 2. 内存泄漏

### 触发方式

```bash
# 持续分配内存（不释放）
curl -X POST http://localhost:8080/api/performance/memory/leak?size=100

# 多次调用累积泄漏
for i in {1..10}; do curl -X POST http://localhost:8080/api/performance/memory/leak?size=50; done
```

### Arthas 分析命令

```bash
# 查看内存使用情况
dashboard

# 导出堆内存快照
heapdump /tmp/heap.bin

# 查看 ArrayList 实例数量和大小
sm -d java.util.ArrayList

# 监控内存分配
monitor -c 5 com.arthas.demo.performance.MemoryLeakTask allocateMemory

# 查看对象的field值
ognl '@com.arthas.demo.performance.MemoryLeakTask@leakedMemory.size()'
```

### 预期异常结果

- `dashboard` 显示堆内存持续增长，Old Gen 不断上升
- `heapdump` 导出后用 MAT 分析发现大量 `byte[]` 在 `ArrayList` 中
- `ognl` 显示 `leakedMemory.size()` 不断增大

---

## 3. 死锁

### 触发方式

```bash
# 触发死锁（保持10秒）
curl -X POST http://localhost:8080/api/performance/deadlock/start

# 立即检查死锁
sleep 1 && curl http://localhost:8080/api/performance/deadlock/check
```

### Arthas 分析命令

```bash
# 查看死锁线程（最直接）
thread -b

# 查看所有线程状态
thread

# 查看指定线程的详细堆栈
thread Deadlock-Thread-1
thread Deadlock-Thread-2

# 查看线程持有锁的情况
thread -l
```

### 预期异常结果

- `thread -b` 报告发现死锁，显示 `Deadlock-Thread-1` 和 `Deadlock-Thread-2` 互相等待
- `thread` 显示这两个线程状态为 `BLOCKED`
- `thread Deadlock-Thread-1` 堆栈显示在等待 `lock2` 而持有 `lock1`

---

## 4. 慢查询/方法执行慢

### 触发方式

```bash
# 模拟10秒慢查询
curl http://localhost:8080/api/performance/slow/query?delay=10000

# 三层嵌套循环查询（执行约10秒）
curl "http://localhost:8080/api/performance/slow/nested?records=500"

# 低效字符串处理
curl http://localhost:8080/api/performance/slow/processing
```

### Arthas 分析命令

```bash
# 追踪方法耗时（实时显示调用链路和每步耗时）
trace com.arthas.demo.performance.SlowQueryTask simulateSlowQuery
trace com.arthas.demo.performance.SlowQueryTask queryWithNestedLoops
trace com.arthas.demo.performance.SlowQueryTask inefficientDataProcessing

# 监控方法调用频率和耗时统计
monitor -c 10 com.arthas.demo.performance.SlowQueryTask simulateSlowQuery

# 查看方法入参和返回值
watch com.arthas.demo.performance.SlowQueryTask simulateSlowQuery '{params,returnObj}' -x 2

# 记录方法调用异常
monitor -c 5 com.arthas.demo.performance.SlowQueryTask *

# 查看方法执行最慢的调用
sm -l com.arthas.demo.performance.SlowQueryTask | grep -E "(slow|query)"
```

### 预期异常结果

- `trace` 显示 `simulateSlowQuery` 执行耗时 10000ms
- `monitor` 显示平均响应时间超过阈值
- `watch` 显示入参 `delayMs` 值和实际执行时长

---

## 常用 Arthas 命令速查

| 命令 | 用途 |
|------|------|
| `dashboard` | 实时查看系统运行状态（CPU、内存、线程） |
| `thread -n 5` | 查看CPU占用最高的5个线程 |
| `thread -b` | 查看死锁线程 |
| `trace 类 方法` | 追踪方法调用链路和耗时 |
| `monitor -c 次数 类 方法` | 统计方法调用频率和耗时 |
| `watch 类 方法 '{params,returnObj}'` | 查看方法入参和返回值 |
| `stack 类 方法` | 查看方法调用堆栈 |
| `heapdump /tmp/xxx.bin` | 导出堆内存快照 |
| `ognl 表达式` | 执行 OGNL 表达式 |
| `sm -l 类` | 查看类的方法列表 |
| `sc -d 类` | 查看类的详细信息 |

---

## 健康检查

```bash
# 确认服务正常运行
curl http://localhost:8080/api/performance/memory/status
```

## 停止服务

```bash
# 在 Arthas 中输入
stop

# 或者直接 Ctrl+C 停止 Spring Boot 应用
```
