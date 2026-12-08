# Программ хангамжийн чанарын баталгаа ба туршилт - Лаб 12
B232270105 - Б.Хан-Эрдэнэ
<hr>

java -version:
```
java version "23.0.2" 2025-01-21
Java(TM) SE Runtime Environment (build 23.0.2+7-58)
Java HotSpot(TM) 64-Bit Server VM (build 23.0.2+7-58, mixed mode, sharing)
```

mvn -version:
```
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: C:\Program Files\apache-maven-3.9.9
Java version: 23.0.2, vendor: Oracle Corporation, runtime: C:\Program Files\Java\jdk-23
Default locale: en_US, platform encoding: UTF-8
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin = true (true)
    IDLE --> IDLE : ejectCoin / (false)
    IDLE --> IDLE : turnCrank / (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs += n (true)

    READY --> READY : insertCoin / (false)
    READY --> IDLE : ejectCoin / hasCoin = false (true)
    READY --> IDLE : turnCrank [gumballs > 0] / dispensed++, hasCoin = false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 0] / dispensed++, hasCoin = false (true)
    READY --> READY : refill(n) [n > 0] / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n (true)
    SOLD_OUT --> SOLD_OUT : refill(n) [n <= 0] / (false)
```
