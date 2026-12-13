# DuckKitchen — Core Game Logic UML (`duckkitchen.logic.*`)

เอกสาร README สำหรับโครงสร้าง **Core Game Logic (ชุดที่ 1)** ของโปรเจกต์ **DuckKitchen** ครอบคลุม 7 แพ็กเกจหลักในชั้น Logic (64 คลาส/อินเทอร์เฟซ/เรคอร์ด/อีเมอเรชัน) โดยแยก UI และ Art ออกจากโมเดลเพื่อให้เห็นการออกแบบเชิงวัตถุ (OOP) ได้ชัดเจน

---

## 1. ภาพรวมความสัมพันธ์ระดับระบบ (High-Level Domain Overview)

```mermaid
classDiagram
    direction TB

    class GameState {
        -GameClock clock
        -Bar bar
        -Gear gear
        -Storage~Catch~ bag
        -Storage~PreparedFish~ preparedFish
        -Storage~Dish~ dishes
        -Weather weather
        -FishLog fishLog
        -ServeLog serveLog
        -int money
        -String shopName
        +cook(Recipe recipe, int cookStars) void
        +serve(int seat) int
        +buy(Upgrade upgrade) boolean
        +collect(Chest.Prize prize) void
    }

    class Storage~T~ {
        +add(T item) void
        +remove(T item) boolean
        +getItems() List~T~
        +isFull() boolean
    }

    class Dive {
        +equip(Gear gear) void
        +retract() void
        +takeEffect() HookEffect
        +getCreatures() List~SeaCreature~
    }

    class SeaCreature {
        <<abstract>>
        #double x
        #double y
        -Temperament temperament
        +update(double seconds, double width) void
        +takeHit() void
    }

    class Temperament {
        <<interface>>
        +watch(SeaCreature self, double hookX, double hookY) void
        +onHit(SeaCreature self, double hookX, double hookY) HookEffect
    }

    class PrepJob {
        -FishSpecies species
        +needs(PrepStep step) boolean
        +finish(PrepStep step, int slips) void
        +stars() int
    }

    class ToolTask {
        <<interface>>
        +press(double x, double y) void
        +getMistakes() int
        +getProgress() double
        +isDone() boolean
    }

    class CookingJob {
        <<abstract>>
        -int mistakes
        +stars() int
        +progress()* double
        +isDone()* boolean
    }

    class Bar {
        -Customer[] seats
        -Gear gear
        +update(double now, boolean raining) void
        +getCustomer(int seat) Customer
        +leave(int seat) void
    }

    GameState *-- GameClock
    GameState *-- Bar
    GameState *-- Gear
    GameState *-- Weather
    GameState *-- FishLog
    GameState *-- ServeLog
    GameState *-- "3" Storage~T~
    GameState ..> MissingFishException : throws
    GameState ..> StorageFullException : throws

    Dive ..> Gear : equip
    Dive --> Storage~T~ : bag
    Dive o-- SeaCreature
    SeaCreature *-- Temperament
    PrepJob --> PrepStep
    Bar *-- Customer
    Bar --> Gear
```

---

## 2. Game State, Storage & Exceptions (`duckkitchen.logic.game`)

จัดการข้อมูลหลักของผู้เล่น เวลาในเกม การเก็บของแบบจำกัดความจุ ระบบบันทึกเกม และ Custom Exceptions

```mermaid
classDiagram
    class GameState {
        -GameClock clock
        -Bar bar
        -Gear gear
        -Storage~Catch~ bag
        -Storage~PreparedFish~ preparedFish
        -Storage~Dish~ dishes
        -Weather weather
        -FishLog fishLog
        -ServeLog serveLog
        -int money
        -String shopName
        +GameState(Random random)
        +update(double seconds) void
        +restore(int money, double elapsedSeconds) void
        +fishFor(Recipe recipe) Optional~PreparedFish~
        +pendingSeats() List~Integer~
        +cook(Recipe recipe, int cookStars) void
        +dishFor(int seat) Optional~Dish~
        +serve(int seat) int
        +collect(Chest.Prize prize) void
        +buy(Upgrade upgrade) boolean
        +loadGear(String text) void
    }

    class Storage~T~ {
        +Storage(int capacity)
        +setCapacity(int capacity) void
        +add(T item) void
        +remove(T item) boolean
        +getItems() List~T~
        +size() int
        +getCapacity() int
        +isFull() boolean
    }

    class GameClock {
        +advance(double seconds) void
        +getElapsedSeconds() double
        +getDay() int
        +getPhase() Phase
    }

    class FishLog {
        +record(Catch fish) void
        +recordChest(Chest.Tier tier) void
        +count(FishSpecies species) int
        +hasSeen(FishSpecies species, int skin) boolean
        +speciesFound() int
        +encode() String
        +load(String text) void
    }

    class GameSave {
        <<record>>
        +String shopName
        +int money
        +double elapsedSeconds
        +double musicVolume
        +double sfxVolume
        +String place
        +String fishLog
        +String gear
        +String served
        +String language
        +int snow
        +applyTo(GameState state) void
        +write(Path file) void
        +read(Path file)$ Optional~GameSave~
    }

    class StockText {
        <<package-private>>
        ~bag(GameState state)$ String
        ~prepared(GameState state)$ String
        ~dishes(GameState state)$ String
    }

    class Exception {
        <<Java Standard>>
    }

    class MissingFishException {
        +MissingFishException(String recipeName)
    }

    class StorageFullException {
        +StorageFullException(int capacity)
    }

    Exception <|-- MissingFishException
    Exception <|-- StorageFullException

    GameState *-- GameClock
    GameState *-- FishLog
    GameState *-- Storage~T~
    GameState ..> MissingFishException : throws on cook
    Storage~T~ ..> StorageFullException : throws on add
    GameSave ..> GameState : restores/reads
    GameSave ..> StockText : serializes stock
```

---

## 3. Fishing, Sea Creatures & Temperaments (`logic.fishing`, `logic.creature`, `logic.temperament`)

แสดงการใช้ **Inheritance** (`SeaCreature`) ร่วมกับ **Strategy Pattern / Interface** (`Temperament`) เพื่อแยกพฤติกรรมการว่ายน้ำออกจากการตอบสนองต่อตะขอ

```mermaid
classDiagram
    class Dive {
        +double WIDTH$
        +double DEPTH$
        +double SPEED$
        +double TURN_RATE$
        +Dive(Storage~Catch~ bag, Random random, boolean raining)
        +equip(Gear gear) void
        +retract() void
        +takeEffect() HookEffect
        +takePrize() Chest.Prize
        +getCreatures() List~SeaCreature~
        +getChest() Chest
        +isFinished() boolean
    }

    class Gear {
        +level(Upgrade upgrade) int
        +value(Upgrade upgrade) double
        +isMax(Upgrade upgrade) boolean
        +raise(Upgrade upgrade) void
        +encode() String
        +load(String text) void
    }

    class Upgrade {
        <<enumeration>>
        +getTitle() String
        +getEffect() String
        +getMaxLevel() int
        +value(int level) double
        +price(int level) int
    }

    class Weather {
        +Weather(Random random)
        +update(double elapsedSeconds) void
        +isRaining() boolean
        +isSnowing() boolean
        +getIntensity() double
    }

    class Catch {
        <<record>>
        +FishSpecies species
        +int skin
    }

    class Chest {
        <<record>>
        +double x
        +double y
        +Tier tier
        +open(Random random) Prize
    }

    class Solid {
        <<record>>
        +double x
        +double y
        +double width
        +double height
        +pushOut(double cx, double cy, double radius) double[]
    }

    class Plant {
        <<record>>
        +Solid rock
        +double x
        +y() double
    }

    class SeaCreature {
        <<abstract>>
        -FishSpecies species
        #double x
        #double y
        #double age
        -Temperament temperament
        +create(FishSpecies species, double x, double y)$ SeaCreature
        +update(double seconds, double width) void
        #move(double seconds)* void
        +watch(double hookX, double hookY) void
        +provoked(double hookX, double hookY) HookEffect
        +takeHit() void
        +isDefeated() boolean
    }

    class Fish {
        #move(double seconds) void
    }
    class Flatfish {
        +lieOn(Solid rock) void
        #move(double seconds) void
    }
    class Squid {
        #move(double seconds) void
    }
    class Crustacean {
        +crawlOn(Solid home, double start, int way) void
        #move(double seconds) void
    }
    class Shellfish {
        #move(double seconds) void
    }

    class FishSpecies {
        <<enumeration>>
        +getDisplayName() String
        +getCategory() FishCategory
        +getTemperament() TemperamentKind
        +getPriceFactor() double
    }

    class FishCategory {
        <<enumeration>>
        +getName() String
        +getHealth() int
        +getSpeed() double
        +getRadius() double
    }

    class Temperament {
        <<interface>>
        +watch(SeaCreature self, double hookX, double hookY) void
        +onHit(SeaCreature self, double hookX, double hookY) HookEffect
        +guards(SeaCreature self) boolean
        +isHidden(SeaCreature self) boolean
        +isStill(SeaCreature self) boolean
        +hurtsHook() boolean
    }

    class TemperamentKind {
        <<enumeration>>
        +getPriceFactor() double
        +create() Temperament
    }

    class HookEffect {
        <<enumeration>>
    }

    SeaCreature <|-- Fish
    SeaCreature <|-- Flatfish
    SeaCreature <|-- Squid
    SeaCreature <|-- Crustacean
    SeaCreature <|-- Shellfish

    Temperament <|.. Calm
    Temperament <|.. Skittish
    Temperament <|.. Panicky
    Temperament <|.. Schooling
    Temperament <|.. Ambusher
    Temperament <|.. Hider
    Temperament <|.. Inker
    Temperament <|.. Puffer
    Temperament <|.. Clamshell

    Dive o-- SeaCreature
    Dive o-- Chest
    Dive --> Solid : SOLIDS
    Dive --> Plant : PLANTS
    Dive ..> Gear : equip
    Dive ..> Catch : creates
    Gear ..> Upgrade : uses
    Plant --> Solid
    SeaCreature --> FishSpecies
    SeaCreature *-- Temperament
    FishSpecies --> FishCategory
    FishSpecies --> TemperamentKind
    TemperamentKind ..> Temperament : creates
    Temperament ..> HookEffect : returns
```

---

## 4. Fish Preparation (`duckkitchen.logic.prep`)

แสดงลำดับชั้น **Interface + Abstract Class** (`ToolTask` ⟵ `TargetTask`) สำหรับเครื่องมือเตรียมปลาแต่ละชนิด และ `DragTask` ที่เป็นคลาสอิสระสำหรับงานลากเมาส์ (เรียกใช้งานร่วมกันจากฝั่ง UI เช่น `PrepScreen` และ `CookingScreen`)

```mermaid
classDiagram
    class PrepJob {
        -FishSpecies species
        +PrepJob(FishSpecies species)
        +needs(PrepStep step) boolean
        +isDone(PrepStep step) boolean
        +isBlocked(PrepStep step) boolean
        +finish(PrepStep step, int slips) void
        +isFinished() boolean
        +getMistakes() int
        +limits() int[]
        +stars() int
    }

    class PrepStep {
        <<enumeration>>
        +getTool() String
        +stepsFor(FishSpecies species)$ Set~PrepStep~
        +firstFor(FishSpecies species, PrepStep step)$ PrepStep
        +picksFor(FishSpecies species)$ int
    }

    class PreparedFish {
        <<record>>
        +FishSpecies species
        +int stars
        +int skin
        +perfect() boolean
        +priceFactor() double
    }

    class DragTask {
        +DragTask(int cells)
        +drag(int[] touched, double speed, double seconds) void
        +isCellDone(int cell) boolean
        +getProgress() double
        +isDone() boolean
        +getDamage() int
        +isPerfect() boolean
    }

    class ToolTask {
        <<interface>>
        +press(double x, double y) void
        +drag(double x, double y) void
        +release() void
        +update(double seconds) void
        +getTargets() List~double[]~
        +getMistakes() int
        +getProgress() double
        +isDone() boolean
    }

    class TargetTask {
        <<abstract>>
        #TargetTask(List~double[]~ targets)
        #targetAt(double x, double y) Optional~double[]~
        #complete(double[] spot) void
        #slip() void
        +getTargets() List~double[]~
        +getMistakes() int
        +getProgress() double
    }

    class CutTask {
        +CutTask(List~List~double[]~~ lines)
        +isCut(int line) boolean
    }

    class SnipTask {
        +SnipTask(List~List~double[]~~ lines)
        +getDone() int
    }

    class PullTask {
        +PullTask(List~double[]~ targets, boolean hides)
        +outness(double[] spot) double
        +getHeld() double[]
    }

    class HoldTask {
        +HoldTask(List~double[]~ targets)
        +spill() void
        +getLevel() double
    }

    ToolTask <|.. CutTask
    ToolTask <|.. TargetTask
    TargetTask <|-- SnipTask
    TargetTask <|-- PullTask
    TargetTask <|-- HoldTask

    PrepJob --> PrepStep : tracks
    PrepJob --> FishSpecies : species
    PrepStep ..> FishSpecies : stepsFor
    PreparedFish --> FishSpecies : species
```

---

## 5. Cooking & Customer Service (`logic.cooking`, `logic.customer`)

แสดง **Abstract Class** `CookingJob` และคลาสลูกสำหรับวิธีปรุงทั้ง 4 แบบ เชื่อมกับสูตรอาหาร (`Recipe`, `Dish`) และระบบบาร์ลูกค้า (`Bar`, `Customer`, `Order`, `ServeLog`)

```mermaid
classDiagram
    class CookingJob {
        <<abstract>>
        -int mistakes
        +addMistakes(int count) void
        +getMistakes() int
        +limits() int[]
        +stars() int
        +progress()* double
        +isDone()* boolean
    }

    class SashimiJob {
        +SashimiJob(List~FishSpecies~ fish)
        +finishCut() void
        +place(int index, double x, double y) boolean
        +addWasabi(double x, double y) boolean
        +addLemon(double x, double y) boolean
        +finishSauce() void
        +progress() double
        +isDone() boolean
    }

    class TempuraJob {
        +TempuraJob(FishSpecies species)
        +finishCut() void
        +flour(int piece) void
        +pour(double share) void
        +stir(double radians) boolean
        +drop(int piece, boolean dipped) boolean
        +fry(double seconds) void
        +flip(int piece) void
        +progress() double
        +isDone() boolean
    }

    class BoilJob {
        -Soup.Style style
        +BoilJob(FishSpecies fish, Soup soup)
        +finishCut() void
        +addPiece() void
        +addVegetable(int vegetable) void
        +addDose() void
        +stir(double radians) Stir
        +simmer(double seconds) Stir
        +progress() double
        +isDone() boolean
    }

    class GrillJob {
        +GrillJob(FishSpecies species)
        +finishCut() void
        +stop(double marker, double target) Verdict
        +place(int layer) boolean
        +progress() double
        +isDone() boolean
    }

    class Recipe {
        <<record>>
        +FishSpecies species
        +CookMethod method
        +Soup soup
        +name() String
        +price() int
        +isBoiled() boolean
    }

    class Dish {
        <<record>>
        +Recipe recipe
        +boolean perfect
        +int value
        +int stars
    }

    class CookMethod {
        <<enumeration>>
        +getPriceFactor() double
        +starFactor(int prepStars, int cookStars) double
        +suits(FishSpecies fish) boolean
    }

    class Soup {
        <<enumeration>>
        +getIngredients() List~Ingredient~
        +getStyle() Style
        +suits(FishSpecies fish) boolean
    }

    class Ingredient {
        <<enumeration>>
    }
    class Condiment {
        <<enumeration>>
    }
    class FryPlan {
        <<record>>
        +of(FishSpecies species)$ FryPlan
    }
    class GrillPlan {
        <<record>>
        +of(FishSpecies species)$ GrillPlan
    }

    class Bar {
        -Customer[] seats
        -Gear gear
        +Bar(int seatCount, Random random, Gear gear)
        +update(double now, boolean raining) void
        +getCustomer(int seat) Customer
        +leave(int seat) void
        +restore(Map~Integer, Customer~ saved) void
    }

    class Customer {
        <<record>>
        +CustomerKind kind
        +int look
        +Order order
        +int talk
    }

    class CustomerKind {
        <<enumeration>>
        +getName() String
    }

    class Order {
        -Recipe recipe
        +Order(Recipe recipe)
        +accept(double now) void
        +isAccepted() boolean
        +isExpired(double now) boolean
        +getRecipe() Recipe
    }

    class ServeLog {
        +record(CustomerKind guest, int look, Recipe dish, int paid, int stars) void
        +favourite(CustomerKind guest) Optional~Recipe~
        +topGuest(Recipe dish) Optional~CustomerKind~
        +encode() String
        +load(String text) void
    }

    CookingJob <|-- SashimiJob
    CookingJob <|-- TempuraJob
    CookingJob <|-- BoilJob
    CookingJob <|-- GrillJob

    Dish --> Recipe
    Recipe --> FishSpecies
    Recipe --> CookMethod
    Recipe --> Soup
    SashimiJob --> Condiment
    TempuraJob --> FryPlan
    GrillJob --> GrillPlan
    BoilJob ..> Soup
    Soup --> Ingredient
    FryPlan --> Ingredient
    GrillPlan --> Ingredient
    GrillPlan ..> FryPlan : FryPlan.Cut

    Bar *-- Customer
    Customer --> CustomerKind
    Customer *-- Order
    Order --> Recipe
    ServeLog ..> CustomerKind
    ServeLog ..> Recipe
```

---

## 6. สรุปแนวคิด OOP ที่ปรากฏใน Logic ชุดที่ 1

| OOP Concept | ตัวอย่างในโค้ด | บทบาทในการออกแบบ |
| :--- | :--- | :--- |
| **Abstraction & Inheritance** | `SeaCreature`, `CookingJob`, `TargetTask` | รวมสถานะและกฎร่วม (เช่น พลังชีวิต, การนับความผิดพลาด/ดาว, จุดเป้าหมาย) ไว้ที่คลาสแม่ แล้วให้คลาสลูกกำหนดพฤติกรรมเฉพาะ |
| **Interface & Polymorphism** | `Temperament` (9 implementations), `ToolTask` (`CutTask`, `TargetTask`) | `Dive` เรียก `watch()`/`onHit()` และหน้าเตรียมปลาเรียก `ToolTask` ผ่านอินเทอร์เฟซเดียวกันโดยไม่ต้องแยก `if/else` ตามชนิด |
| **Generics** | `Storage<T>` | ใช้โค้ดจัดการความจุ เพิ่ม/ลบ รายการชุดเดียวกับทั้ง `Catch`, `PreparedFish` และ `Dish` |
| **Custom Exceptions** | `MissingFishException`, `StorageFullException` | แยกกรณีผิดพลาดทางธุรกิจ (ปลาไม่พอทำเมนู / ถังหรือชั้นวางเต็ม) ออกมาอย่างชัดเจนใน `GameState.cook()` และ `Storage.add()` |
| **Immutable Data (`record` & `enum`)** | `Recipe`, `Dish`, `Catch`, `PreparedFish`, `Customer`, `FishSpecies`, `CookMethod` | เก็บข้อมูลโมเดลและค่าคงที่ของเกมอย่างปลอดภัย อ่านง่าย และไม่ต้องเขียน boilerplate |
