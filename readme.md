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


## Хэсэг A - State диаграм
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
    READY --> IDLE : turnCrank [gumballs > 1] / dispensed++, hasCoin = false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / dispensed++, hasCoin = false (true)
    READY --> READY : refill(n) [n > 0] / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n (true)
    SOLD_OUT --> SOLD_OUT : refill(n) [n <= 0] / (false)
```

## Хэсэг B - Шилжилтийн хүснэгт, тестүүд
|Тоо|Эх төлөв|Event|Guard|Очих төлөв|Тестийн нэр|
|:-:|--------|-----|-----|----------|-----------|
|1  |(эхлэл)|insertCoin| - |IDLE|constructorsPreserveInitialStateAndValidation()|
|2  |(эхлэл)|ejectCoin| - |SOLD_OUT|constructorsPreserveInitialStateAndValidation()|
|3  |IDLE|insertCoin| - |READY| idleInsertCoinMovesToReady()|
|4  |IDLE|ejectCoin| - |IDLE| idleEjectCoinIsIgnored()|
|5  |IDLE|turnCrank| - |IDLE|idleTurnCrankIsIgnored()|
|6  |IDLE|refill(n)|n > 0|IDLE|refillInOtherStatesKeepsStateAndAddsStock()|
|7  |READY|insertCoin| - |READY|readyInsertCoinIsIgnored()|
|8  |READY|ejectCoin| - |IDLE| readyEjectCoinMovesToIdle()|
|9  |READY|turnCrank|gumballs - 1 > 0|IDLE| readyTurnCrankWithStockLeftMovesToIdle()|
|10 |READY|turnCrank|gumballs - 1 == 0|SOLD_OUT|readyTurnCrankOnLastGumballMovesToSoldOutAndClearsCoin()|
|11 |READY|refill(n)|n > 0|READY|refillInOtherStatesKeepsStateAndAddsStock()|
|12 |SOLD_OUT|insertCoin| - |SOLD_OUT| soldOutInsertCoinIsIgnored()|
|13 |SOLD_OUT|ejectCoin| - |SOLD_OUT|soldOutEjectCoinIsIgnored()|
|14 |SOLD_OUT|turnCrank| - |SOLD_OUT|soldOutTurnCrankIsIgnored()|
|15 |SOLD_OUT|refill(n)|n > 0|IDLE|refillMovesSoldOutToIdleWhenAmountIsPositive()|
|16 |SOLD_OUT|refill(n)|n <= 0|SOLD_OUT|refillWithNonPositiveAmountIsIgnored()|

Ажиллуулахад `readyTurnCrankOnLastGumballMovesToSoldOutAndClearsCoin()` тестийн `assertFalse(machine.hasCoin());` аssertion алдаа олов. Бохь гаргахад зоос байгаа хэвээр байна.

Нийт ажилласан тестүүд: 15

## Хэсэг C - Bounded model checker

Хамгийн богино дараалал: INSERT_COIN, TURN_CRANK (зоос хийх, бариулыг татах)

Анхны бохийн тоо: 1

Зөрчсөн инвариант I3: hasCoin бол заавал state == READY

Машиний сүүлчийн төлөв: state=SOLD_OUT, gumballs=0, hasCoin=true

`readyTurnCrankOnLastGumballMovesToSoldOutAndClearsCoin()` тестийн `assertFalse(machine.hasCoin());` аssertion-тай ижил алдаа байна.

## Хэсэг D - Алдааг засах, дахин баталгаажуулах

67-р мөрт hasCoin = false гэж нэмэж бичснээр алдааг заслаа. Нийт 16 тест, ExplorerTest-д 0 зөрчил.

Гүн ихэссэнээр нийт алхмын тоо нь зэрэгт дэвшсэн тооноос хамаарах тул хурдан маш том болно. Үүнээс улмаас шалгах гүний тоонд хязгаар тавина. Энэ нь бүрэн баталгаа биш хэвээр ч цөөн шилжилттэй элбэг кэйсүүдийг туулах тул хэрэгтэй.

## Дүгнэлт

Энэ лабораторийн хичээлээр програмийн төлөвийг шинжилж, Finite State Diagram үүүсгэн, тест бичиж сурав.

B хэсэгт үүсгэсэн state diagram-аасаа бүх төлөвийн шилжилтийг авч, эдгээрийг шалгасан тестүүдийг бичиж, программын нэгэн согогийг олов. C хэсэгт state machine-ийн 5 хүртлэх үйлдлийн дарааллыг авч, инвариантууд зөрчигдсөн хэмээхийг шалган программын алдааг олов. Энэ хэсэгт олдсон алдаа нь B хэсгийн алдаатай ижил байлаа.

TLA+ шиг багаж нь n гүн k үйлдэлтэй state machine-д k^n дараалал шалгахыг шаардах учир лабораторын C хэсгийг "том" болгосон. Лабораторын 4095 төлөвийг шалгахад их хугацаа шаардахгүй ч гүний тоо, эсвэл олон үйлдэлтэй, том state machine-d илүү их тоо гарч болно.