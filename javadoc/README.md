# DuckKitchen — Javadoc summary

> [!NOTE]
> สร้างจากซอร์สโค้ดใน `DuckKitchen-1-with-sources_(1).jar` (14 packages, 157 types) โดยจัดกลุ่มตามโครงสร้างสถาปัตยกรรม 4 ชั้น และสร้างเว็บไซต์ **HTML Javadoc** ครบชุดพร้อมใช้งาน

- **HTML Javadoc (เปิดดูในเบราว์เซอร์):** [index.html](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/index.html)
- **Package Overview:** [overview-summary.html](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/overview-summary.html)
- **Class Hierarchy Tree:** [overview-tree.html](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/overview-tree.html)
- **ไฟล์บีบอัดพร้อมส่ง (ZIP):** [DuckKitchen-Javadoc.zip](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc.zip)

---

## สถาปัตยกรรมภาพรวม (Package Architecture)

```mermaid
flowchart TD
    Entry["1. Entry Point (duckkitchen)"]
    UI["3. User Interface & Screens (ui.core, menu, dock, fish, kitchen)"]
    Art["4. Procedural Pixel Art (ui.art)"]
    Logic["2. Core Game Logic (logic.*)"]

    Entry --> UI
    UI --> Art
    UI --> Logic
    Art --> Logic
```

### ลำดับการสืบทอดหลัก (Key Inheritance & Interface Hierarchies)

- **`SeaCreature` (`abstract class`)** ⟵ `Fish`, `Flatfish`, `Squid`, `Crustacean`, `Shellfish`
- **`Temperament` (`interface`)** ⟵ `Calm`, `Skittish`, `Panicky`, `Schooling`, `Ambusher`, `Hider`, `Inker`, `Puffer`, `Clamshell`
- **`ToolTask` (`interface`)** ⟵ `CutTask`, `TargetTask` (`abstract class`) ⟵ `SnipTask`, `PullTask`, `HoldTask`
- **`CookingJob` (`abstract class`)** ⟵ `SashimiJob`, `TempuraJob`, `BoilJob`, `GrillJob`
- **`BaseScreen` (`abstract class`)** ⟵ `TitleScreen`, `NameScreen`, `SettingsScreen`, `PauseScreen`, `DockScreen`, `ShopScreen`, `DexScreen`, `FishingScreen`, `KitchenScreen`, `DragScreen` (`abstract`) ⟵ `PrepScreen`, `CookingScreen` (`abstract`) ⟵ `SashimiScreen`, `TempuraScreen`, `BoilScreen`, `GrillScreen`
- **`Exception`** ⟵ `MissingFishException`, `StorageFullException`

---

## 1. Entry Point (`duckkitchen`)

จุดเริ่มต้นของโปรแกรมและหน้าต่างหลักของ JavaFX — [Package Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/package-summary.html)

| Type | Kind | Description | Links |
| :--- | :--- | :--- | :--- |
| `Launcher` | `public final class` | จุดเริ่มต้นของ JAR แยกจาก `Application` เพื่อรัน JavaFX บน classpath ได้ | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/Launcher.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/Launcher.java) |
| `Main` | `public class extends Application implements Navigator` | หน้าต่างหลัก รัน game loop และส่ง input ไปยังหน้าจอปัจจุบัน | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/Main.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/Main.java) |

---

## 2. Core Game Logic (`duckkitchen.logic.*`)

### 2.1 `duckkitchen.logic.game` — ระบบเกม เซฟ เวลา และคลังเก็บ
[Package Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/game/package-summary.html)

| Type | Kind | Description | Links |
| :--- | :--- | :--- | :--- |
| `GameState` | `public class` | เก็บสถานะทั้งหมดของผู้เล่นและกติกาการย้ายวัตถุดิบจากถังถึงลูกค้า | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/game/GameState.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/game/GameState.java) |
| `GameClock` | `public class` | เวลาในเกม (1 วัน = 6 นาทีจริง แบ่งเป็น 4 ช่วง ช่วงละ 1.5 นาที) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/game/GameClock.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/game/GameClock.java) |
| `GameSave` | `public record` | ข้อมูลเซฟระหว่างรอบ (ชื่อร้าน เงิน เวลา เสียง สถานที่ log อุปกรณ์ ของในร้าน) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/game/GameSave.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/game/GameSave.java) |
| `StockText` | `final class` | แปลงรายการปลา จานอาหาร และลูกค้าเป็นข้อความสำหรับเซฟและโหลดกลับ | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/game/StockText.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/game/StockText.java) |
| `Storage<T>` | `public class` | ภาชนะเก็บของแบบจำกัดความจุ (ถังปลา ปลาเตรียมแล้ว และจานอาหาร) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/game/Storage.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/game/Storage.java) |
| `FishLog` | `public class` | บันทึกสถิติการจับปลาแต่ละสายพันธุ์และสกินที่เคยพบ | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/game/FishLog.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/game/FishLog.java) |
| `MissingFishException` | `public class extends Exception` | โยนเมื่อพยายามทำเมนูโดยไม่มีปลาชนิดที่ต้องการ | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/game/MissingFishException.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/game/MissingFishException.java) |
| `StorageFullException` | `public class extends Exception` | โยนเมื่อเพิ่มของลงใน `Storage` ที่เต็มแล้ว | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/game/StorageFullException.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/game/StorageFullException.java) |

### 2.2 `duckkitchen.logic.fishing` — การดำน้ำตกปลา อุปกรณ์ และสภาพอากาศ
[Package Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/fishing/package-summary.html)

| Type | Kind | Description | Links |
| :--- | :--- | :--- | :--- |
| `Dive` | `public class` | รอบการตกปลา 1 ครั้ง คุมการจม/เลี้ยว/ดึงกลับของตะขอและการชนปลา | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/fishing/Dive.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/fishing/Dive.java) |
| `Gear` | `public class` | ระดับอุปกรณ์ของผู้เล่น (เริ่มที่เลเวล 1 ทุกชิ้น) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/fishing/Gear.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/fishing/Gear.java) |
| `Upgrade` | `public enum` | รายการอัปเกรดที่ร้านอุปกรณ์ พร้อมจำนวนขั้นและราคา | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/fishing/Upgrade.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/fishing/Upgrade.java) |
| `Catch` | `public record` | สัตว์น้ำที่จับได้ในถัง พร้อมจำสกินที่พบในน้ำ | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/fishing/Catch.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/fishing/Catch.java) |
| `Chest` | `public record` | หีบสมบัติในน้ำที่เปิดเมื่อตะขอชน (`Loot`, `Prize`, `Tier`) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/fishing/Chest.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/fishing/Chest.java) |
| `Solid` | `public record` | หินหรือซากเรือที่เป็นสิ่งกีดขวางทั้งตะขอและสัตว์น้ำ | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/fishing/Solid.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/fishing/Solid.java) |
| `Plant` | `public record` | สาหร่าย/พืชบนโขดหินที่สัตว์น้ำขี้อายใช้ซ่อนตัว | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/fishing/Plant.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/fishing/Plant.java) |
| `Weather` | `public class` | สภาพอากาศรายวัน (ฝนตกแบบค่อยๆ เพิ่ม/ลด และหิมะตกช่วงละ 2 วัน) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/fishing/Weather.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/fishing/Weather.java) |

### 2.3 `duckkitchen.logic.creature` — สัตว์น้ำและสายพันธุ์
[Package Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/creature/package-summary.html)

| Type | Kind | Description | Links |
| :--- | :--- | :--- | :--- |
| `SeaCreature` | `public abstract class` | คลาสแม่ของสัตว์น้ำขณะดำน้ำ คุมพลังชีวิตและการเด้งผนัง | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/creature/SeaCreature.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/creature/SeaCreature.java) |
| `Fish` | `public class extends SeaCreature` | ปลาทั่วไป ว่ายตรงและขยับขึ้นลงเบาๆ | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/creature/Fish.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/creature/Fish.java) |
| `Flatfish` | `public class extends SeaCreature` | ปลาแบน คลาน/เลื้อยตามพื้นทะเลหรือบนโขดหิน | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/creature/Flatfish.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/creature/Flatfish.java) |
| `Squid` | `public class extends SeaCreature` | หมึก พุ่งตัวเป็นจังหวะสั้นๆ แล้วลอยจมลง | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/creature/Squid.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/creature/Squid.java) |
| `Crustacean` | `public class extends SeaCreature` | กุ้ง/ปู เดินรอบโขดหินหรือพื้นทะเล และเดินกลับเมื่อพุ่งเสร็จ | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/creature/Crustacean.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/creature/Crustacean.java) |
| `Shellfish` | `public class extends SeaCreature` | หอยที่เกาะนิ่งอยู่กับที่บนพื้นทะเล | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/creature/Shellfish.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/creature/Shellfish.java) |
| `FishCategory` | `public enum` | กลุ่มของสัตว์น้ำสำหรับผูกกับเมนูอาหารและพลังชีวิต | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/creature/FishCategory.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/creature/FishCategory.java) |
| `FishSpecies` | `public enum` | รายชื่อสายพันธุ์สัตว์น้ำทั้งหมดที่จับได้ในเกม (ชื่อภาษาอังกฤษทั้งสองภาษา) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/creature/FishSpecies.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/creature/FishSpecies.java) |

### 2.4 `duckkitchen.logic.temperament` — นิสัยและการตอบสนองต่อตะขอ
[Package Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/temperament/package-summary.html)

| Type | Kind | Description | Links |
| :--- | :--- | :--- | :--- |
| `Temperament` | `public interface` | อินเทอร์เฟซพฤติกรรมสัตว์น้ำต่อตะขอ ให้ `Dive` เรียกใช้แบบเดียวกันหมด | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/temperament/Temperament.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/temperament/Temperament.java) |
| `TemperamentKind` | `public enum` | ชนิดนิสัยและตัวคูณราคาจาน (จับยากขึ้น = ราคาสูงขึ้น) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/temperament/TemperamentKind.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/temperament/TemperamentKind.java) |
| `HookEffect` | `public enum` | ผลกระทบต่อตะขอหรือการดำน้ำเมื่อตะขอปะทะสัตว์น้ำ | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/temperament/HookEffect.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/temperament/HookEffect.java) |
| `Calm` | `public class implements Temperament` | ว่ายตามปกติ ไม่หนี | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/temperament/Calm.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/temperament/Calm.java) |
| `Skittish` | `public class implements Temperament` | เห็นตะขอแล้วชะงักก่อนพุ่งหนีเป็นเส้นตรง (จำกัดจำนวนครั้ง) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/temperament/Skittish.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/temperament/Skittish.java) |
| `Panicky` | `public class implements Temperament` | ถูกตีแล้วไม่ตายจะว่ายหนีซิกแซกอย่างรวดเร็ว | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/temperament/Panicky.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/temperament/Panicky.java) |
| `Schooling` | `public class implements Temperament` | ว่ายเป็นฝูง เมื่อถูกตี 1 ตัว ทั้งฝูงจะแตกกระจาย | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/temperament/Schooling.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/temperament/Schooling.java) |
| `Ambusher` | `public class implements Temperament` | เล็งเส้นสีแดงแล้วพุ่งโจมตีตะขอ (ทำร้ายตะขอได้เฉพาะขณะพุ่ง) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/temperament/Ambusher.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/temperament/Ambusher.java) |
| `Hider` | `public class implements Temperament` | ซ่อนในสาหร่าย/พืชบนหิน โจมตีไม่ได้จนกว่าจะพุ่งออกมา | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/temperament/Hider.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/temperament/Hider.java) |
| `Inker` | `public class implements Temperament` | พ่นหมึกบังเมื่อถูกตี (1 กลุ่มหมึกต่อรอบ) และซ่อนอยู่ในหมึกชั่วคราว | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/temperament/Inker.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/temperament/Inker.java) |
| `Puffer` | `public class implements Temperament` | พองตัวเมื่อถูกตี ทำให้ตัวใหญ่ขึ้น ตีไม่เข้า และดันตะขอออก | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/temperament/Puffer.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/temperament/Puffer.java) |
| `Clamshell` | `public class implements Temperament` | เปิด-ปิดฝาเป็นจังหวะ โจมตีได้เฉพาะตอนฝาเปิด | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/temperament/Clamshell.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/temperament/Clamshell.java) |

### 2.5 `duckkitchen.logic.prep` — การเตรียมปลาบนเขียง
[Package Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/prep/package-summary.html)

| Type | Kind | Description | Links |
| :--- | :--- | :--- | :--- |
| `PrepJob` | `public class` | งานเตรียมปลา 1 ตัว เก็บขั้นตอนที่เหลือและจำนวนความผิดพลาด | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/prep/PrepJob.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/prep/PrepJob.java) |
| `PrepStep` | `public enum` | ชนิดงานบนเขียงแต่ละอย่างคู่กับเครื่องมือของมัน | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/prep/PrepStep.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/prep/PrepStep.java) |
| `PreparedFish` | `public record` | ปลาที่เตรียมเสร็จแล้ว พร้อมคะแนนดาว (0–3) และสกิน | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/prep/PreparedFish.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/prep/PreparedFish.java) |
| `ToolTask` | `public interface` | สัญญาของงานที่ใช้เมาส์และเครื่องมือบนเขียง | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/prep/ToolTask.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/prep/ToolTask.java) |
| `TargetTask` | `public abstract class implements ToolTask` | คลาสฐานของงานที่มีจุดเป้าหมายบนตัวปลา (กดพลาดถือเป็นความผิดพลาด) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/prep/TargetTask.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/prep/TargetTask.java) |
| `DragTask` | `public class` | งานลากเมาส์ให้ทั่วช่อง (ใช้ทั้งขอดเกล็ดและทำอาหาร ลากเร็วเกินไปเนื้อเสีย) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/prep/DragTask.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/prep/DragTask.java) |
| `CutTask` | `public class implements ToolTask` | ลากมีดตามเส้นตัด (ออกนอกเส้นที่ตัดค้างไว้ถือเป็นความผิดพลาด) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/prep/CutTask.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/prep/CutTask.java) |
| `SnipTask` | `public class extends TargetTask` | ตัดตามเส้นประทีละเส้นด้วยกรรไกร | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/prep/SnipTask.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/prep/SnipTask.java) |
| `PullTask` | `public class extends TargetTask` | คีบและดึงออกอย่างเบามือด้วยแหนบ (ดึงแรงเกินไปขาด) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/prep/PullTask.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/prep/PullTask.java) |
| `HoldTask` | `public class extends TargetTask` | กดค้างบนถุงเพื่อดูดและปล่อยในจังหวะที่เหมาะสม (ค้างนานเกินไปแตก) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/prep/HoldTask.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/prep/HoldTask.java) |

### 2.6 `duckkitchen.logic.cooking` — การทำอาหาร เมนู และจานที่เสร็จแล้ว
[Package Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/cooking/package-summary.html)

| Type | Kind | Description | Links |
| :--- | :--- | :--- | :--- |
| `CookingJob` | `public abstract class` | คลาสฐานของงานทำอาหาร 1 จาน นับความคืบหน้าและความเสียหาย | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/cooking/CookingJob.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/cooking/CookingJob.java) |
| `SashimiJob` | `public class extends CookingJob` | ขั้นตอนทำซาชิมิ: แล่ จัดจาน ใส่วาซาบิ และเครื่องเคียง (`Phase`, `Placed`) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/cooking/SashimiJob.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/cooking/SashimiJob.java) |
| `TempuraJob` | `public class extends CookingJob` | ขั้นตอนทอด/เทมปุระ/ทาโกะยากิ: แล่ หั่นผัก ชุบแป้ง ผสมน้ำ ทอดสองด้าน จัดจาน | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/cooking/TempuraJob.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/cooking/TempuraJob.java) |
| `BoilJob` | `public class extends CookingJob` | ขั้นตอนต้มซุป: แล่ปลา หั่นผัก ใส่หม้อ ปรุงรส และคนด้วยกระบวย (`Phase`, `Stir`) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/cooking/BoilJob.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/cooking/BoilJob.java) |
| `GrillJob` | `public class extends CookingJob` | ขั้นตอนย่าง: แล่ หั่นเครื่อง ย่างแต่ละด้านให้แถบหยุดในโซนเขียว และจัดจาน | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/cooking/GrillJob.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/cooking/GrillJob.java) |
| `CookMethod` | `public enum` | วิธีการปรุงอาหาร (ซาชิมิ ทอด ต้ม ย่าง) และปลาที่เข้ากัน | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/cooking/CookMethod.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/cooking/CookMethod.java) |
| `Recipe` | `public record` | เมนูอาหาร 1 จาน (สายพันธุ์ปลา + วิธีปรุง + ซุป) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/cooking/Recipe.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/cooking/Recipe.java) |
| `Dish` | `public record` | จานอาหารที่ปรุงเสร็จแล้วรอเสิร์ฟ พร้อมราคาและดาว | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/cooking/Dish.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/cooking/Dish.java) |
| `Soup` | `public enum` | รายการซุปประจำร้าน (`Style`) และสัตว์น้ำที่ใช้ในแต่ละซุป | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/cooking/Soup.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/cooking/Soup.java) |
| `Ingredient` | `public enum` | วัตถุดิบผัก/สมุนไพรที่ใส่ในซุปหรือเคียงจานทอด/ย่าง | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/cooking/Ingredient.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/cooking/Ingredient.java) |
| `Condiment` | `public enum` | เครื่องปรุงปิดท้ายสำหรับจานซาชิมิ | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/cooking/Condiment.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/cooking/Condiment.java) |
| `FryPlan` | `public record` | แผนการทำเมนูทอดแต่ละชนิด (`Cut`, จำนวนชิ้น, เครื่องเคียง, ลำดับชั้น) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/cooking/FryPlan.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/cooking/FryPlan.java) |
| `GrillPlan` | `public record` | แผนการทำเมนูย่างแต่ละชนิด (`Kind`, `Layer`, ชิ้นใหญ่/เล็ก, ลำดับการจัดจาน) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/cooking/GrillPlan.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/cooking/GrillPlan.java) |

### 2.7 `duckkitchen.logic.customer` — บาร์ลูกค้า ออเดอร์ และบันทึกการเสิร์ฟ
[Package Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/customer/package-summary.html)

| Type | Kind | Description | Links |
| :--- | :--- | :--- | :--- |
| `Bar` | `public class` | เคาน์เตอร์บาร์ที่ลูกค้านั่งรอและจัดการที่นั่ง | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/customer/Bar.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/customer/Bar.java) |
| `Customer` | `public record` | การมาเยือน 1 ครั้งของสัตว์ลูกค้า (ชนิด, ลุค, ออเดอร์, เรื่องเล่า) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/customer/Customer.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/customer/Customer.java) |
| `CustomerKind` | `public enum` | สัตว์ทั้ง 12 ชนิดที่มานั่งกินที่บาร์ | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/customer/CustomerKind.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/customer/CustomerKind.java) |
| `Order` | `public class` | รายการอาหารที่ลูกค้าสั่งและระยะเวลาที่รอก่อนเดินออก | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/customer/Order.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/customer/Order.java) |
| `ServeLog` | `public class` | บันทึกว่าเคยเสิร์ฟเมนูไหนให้ลูกค้าตัวใดแล้วบ้าง สำหรับสมุดบันทึก | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/logic/customer/ServeLog.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/logic/customer/ServeLog.java) |

---

## 3. User Interface & Screens (`duckkitchen.ui.*`)

### 3.1 `duckkitchen.ui.core` — แกนกลางหน้าจอ เสียง และภาษา
[Package Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/core/package-summary.html)

| Type | Kind | Description | Links |
| :--- | :--- | :--- | :--- |
| `BaseScreen` | `public abstract class` | คลาสฐานของทุกหน้าจอ รวม state ร่วม ข้อความแจ้งเตือน และ event handlers | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/core/BaseScreen.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/core/BaseScreen.java) |
| `DragScreen` | `public abstract class extends BaseScreen` | หน้าจอแบบลากบนเขียงจนครบพื้นที่ (ทั้งเตรียมปลาและทำอาหารสืบทอดคลาสนี้) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/core/DragScreen.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/core/DragScreen.java) |
| `Navigator` | `public interface` | อินเทอร์เฟซสลับหน้าจอโดยไม่ต้องผูกตรงกับหน้าต่างหลัก | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/core/Navigator.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/core/Navigator.java) |
| `Interactable` | `public interface` | สิ่งของบนท่าเรือที่เป็ดเดินเข้าไปกด `E` โต้ตอบได้ | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/core/Interactable.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/core/Interactable.java) |
| `Hud` | `public final class` | ตัวช่วยวาดแผงข้อมูล แถบสถานะ และป้ายข้อความที่ใช้ร่วมกัน (`Row`) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/core/Hud.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/core/Hud.java) |
| `Audio` | `public final class` | ระบบเสียงทั้งหมด: เพลงประกอบและ SFX สังเคราะห์จากคลื่นเสียง (`Track`, `Sfx`) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/core/Audio.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/core/Audio.java) |
| `Lang` | `public final class` | ระบบสลับภาษา (อังกฤษ/ไทย) แปลคำขณะวาด ยกเว้นชื่อปลาที่เป็นอังกฤษ | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/core/Lang.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/core/Lang.java) |
| `PixelText` | `public final class` | ตัวอักษรพิกเซลจาก bitmap สำหรับหัวข้อและข้อความไม่ต้องพึ่งฟอนต์ | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/core/PixelText.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/core/PixelText.java) |
| `ThaiFont` | `final class` | ตัววาดภาษาไทยแบบ smooth ด้วยฟอนต์ Athiti SemiBold ให้แนวเสมอกับพิกเซล | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/core/ThaiFont.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/core/ThaiFont.java) |
| `ThaiLetters` | `final class` | ตัวอักษรไทยแบบพิกเซล (อิง Mali Bold) พร้อมจัดวางสระ/วรรณยุกต์ไม่ให้ลอย | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/core/ThaiLetters.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/core/ThaiLetters.java) |

### 3.2 `duckkitchen.ui.menu` — หน้าจอเมนูและตั้งค่า
[Package Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/menu/package-summary.html)

| Type | Kind | Description | Links |
| :--- | :--- | :--- | :--- |
| `TitleScreen` | `public class extends BaseScreen` | หน้าแรกของเกม (เล่น, ตั้งค่า, ออก) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/menu/TitleScreen.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/menu/TitleScreen.java) |
| `NameScreen` | `public class extends BaseScreen` | หน้าตั้งชื่อร้านก่อนเริ่มเกมใหม่ | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/menu/NameScreen.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/menu/NameScreen.java) |
| `SettingsScreen` | `public class extends BaseScreen` | ตั้งค่าความดังเพลง/เอฟเฟกต์ สถานที่ และภาษา | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/menu/SettingsScreen.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/menu/SettingsScreen.java) |
| `PauseScreen` | `public class extends BaseScreen` | เมนูหยุดเกม (ซุป = เล่นต่อ, ชา = ตั้งค่า, ปิ่นโต = ออก) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/menu/PauseScreen.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/menu/PauseScreen.java) |
| `Place` | `public enum` | สถานที่ตกปลาที่เลือกได้ กำหนดฉากของท่าเรือและหน้าแรก | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/menu/Place.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/menu/Place.java) |

### 3.3 `duckkitchen.ui.dock` — ท่าเรือ ร้านอุปกรณ์ และสมุดบันทึก
[Package Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/dock/package-summary.html)

| Type | Kind | Description | Links |
| :--- | :--- | :--- | :--- |
| `DockScreen` | `public class extends BaseScreen` | ฉากท่าเรือ: เรือ กระท่อมครัว ร้านค้า และบาร์ลูกค้า เดินซ้าย-ขวาได้ | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/dock/DockScreen.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/dock/DockScreen.java) |
| `ShopScreen` | `public class extends BaseScreen` | ร้านอัปเกรดอุปกรณ์ตกปลาและจำนวนที่นั่งบาร์ | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/dock/ShopScreen.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/dock/ShopScreen.java) |
| `DexScreen` | `public class extends BaseScreen` | สมุดบันทึก 3 หมวด: ปลา ลูกค้า และอาหาร (แบบสมุดภาพ) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/dock/DexScreen.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/dock/DexScreen.java) |
| `OrderPanel` | `public final class` | แผงรายการออเดอร์ด้านขวา พับเปิด/ปิดได้ (`Place`) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/dock/OrderPanel.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/dock/OrderPanel.java) |

### 3.4 `duckkitchen.ui.fish` — หน้าจอตกปลาและเตรียมปลา
[Package Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/fish/package-summary.html)

| Type | Kind | Description | Links |
| :--- | :--- | :--- | :--- |
| `FishingScreen` | `public class extends BaseScreen` | ฉากใต้น้ำ: บังคับตะขอด้วยเมาส์ กด `R` เพื่อดึงกลับ กล้องเลื่อนตามตะขอ | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/fish/FishingScreen.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/fish/FishingScreen.java) |
| `PrepScreen` | `public class extends DragScreen` | หน้าจอเตรียมปลาบนเขียง เลือกเครื่องมือทางซ้ายเพื่อทำทีละขั้นตอน | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/fish/PrepScreen.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/fish/PrepScreen.java) |

### 3.5 `duckkitchen.ui.kitchen` — ห้องครัวและหน้าจอทำอาหารทั้ง 4 แบบ
[Package Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/kitchen/package-summary.html)

| Type | Kind | Description | Links |
| :--- | :--- | :--- | :--- |
| `KitchenScreen` | `public class extends BaseScreen` | หน้าเลือกวิธีปรุงและปลาที่เตรียมไว้บนน้ำแข็ง (เรียงตามออเดอร์ก่อน) | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/kitchen/KitchenScreen.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/kitchen/KitchenScreen.java) |
| `CookingScreen` | `public abstract class extends BaseScreen` | คลาสฐานของหน้าทำอาหาร: แสดงออเดอร์ เขียง มีด แท็บปรุง และส่งจาน | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/kitchen/CookingScreen.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/kitchen/CookingScreen.java) |
| `SashimiScreen` | `public class extends CookingScreen` | มินิเกมทำซาชิมิ: แล่ จัดจาน เติมวาซาบิ และเครื่องเคียง | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/kitchen/SashimiScreen.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/kitchen/SashimiScreen.java) |
| `TempuraScreen` | `public class extends CookingScreen` | มินิเกมทอดเทมปุระ/ทาโกะยากิ: ชุบแป้ง ตีแป้ง ทอด กลับด้าน จัดชั้น | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/kitchen/TempuraScreen.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/kitchen/TempuraScreen.java) |
| `BoilScreen` | `public class extends CookingScreen` | มินิเกมต้มซุป: แล่ หั่น ใส่หม้อ ปรุง และคนด้วยกระบวย | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/kitchen/BoilScreen.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/kitchen/BoilScreen.java) |
| `GrillScreen` | `public class extends CookingScreen` | มินิเกมย่างบนเตาถ่าน: หยุดแถบความสุกในโซนสีเขียวและจัดจาน | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/kitchen/GrillScreen.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/kitchen/GrillScreen.java) |
| `GojiPick` | `final class` | ตัวช่วยมินิเกมเด็ดผลโกจิเบอร์รี่จากกิ่งลงถ้วย | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/kitchen/GojiPick.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/kitchen/GojiPick.java) |
| `OysterScrub` | `final class` | ตัวช่วยมินิเกมขัดโคลนออกจากเปลือกหอยนางรมด้วยแปรง | [Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/kitchen/OysterScrub.html) · [Source](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/duckkitchen/ui/kitchen/OysterScrub.java) |

---

## 4. Procedural Pixel Art (`duckkitchen.ui.art`)

สร้างกราฟิกพิกเซลทั้งหมดจากโค้ดโดยไม่ต้องใช้ไฟล์ภาพ — [Package Javadoc](file:///C:/Users/ADMIN/.gemini/antigravity/scratch/DuckKitchen/DuckKitchen-Javadoc/duckkitchen/ui/art/package-summary.html)

| Group | Classes | Summary |
| :--- | :--- | :--- |
| **Core Primitives** | `CellGrid`, `Sprites`, `Solid`, `Soften`, `GearParts`, `DuckHead` | ระบบตารางพิกเซล การวาดรูปทรงเรขาคณิต การไล่เฉดแบบ dithered และการขยาย Scale2x |
| **Creatures & Guests** | `FishArt`, `FishParts`, `Openings`, `Silhouette`, `GuestArt`, `BigShadow`, `TurtleArt`, `TurtleSwim` | ภาพสัตว์น้ำ 3 สกิน ชิ้นส่วนสำหรับแล่ ภาพเงาในสมุด ลูกค้า 12 ชนิด และเต่า/เงายักษ์ |
| **Maps & Scenery** | `MapArt`, `BayMap`, `DeepMap`, `ReefMap`, `ReefDepths`, `PlaceProps`, `Landmarks`, `DockArt`, `DockMotion`, `Scenery`, `SeaLife`, `SeaScene`, `Rain`, `CoralTitleArt` | ฉากใต้น้ำทั้ง 3 แผนที่ (Shipwreck Bay, Glowing Deep, Coral Island) ท่าเรือ คลื่น ฝน หิมะ |
| **UI & Menus** | `TitleArt`, `NameArt`, `SettingsArt`, `PauseArt`, `ShopArt`, `GearArt`, `BookArt`, `SignArt`, `TicketArt`, `WindowArt`, `PortholeArt`, `KitchenArt` | ฉากเมนู ป้ายไม้ ร้านอุปกรณ์ สมุดภาพ หน้าต่างครัว และช่องกลมข้างเรือ |
| **Prep & Food Dishes** | `ToolArt`, `PrepArt`, `FilletArt`, `IngredientArt`, `VegetableArt`, `UtensilArt`, `SashimiArt`, `RawPlateArt`, `TempuraArt`, `BoilArt`, `GrillArt`, `GrillParts`, `GrillItems`, `GrillDishes`, `DishArt`, `FriedDishArt`, `FriedPlateArt`, `HouseDishArt`, `SeafoodArt`, `ServedArt`, `FlagArt` | เครื่องมือเตรียมปลา เขียง วัตถุดิบ ภาชนะครัว และภาพอาหารปรุงเสร็จทุกชนิด |
