# DuckKitchen

เกม 2D แนวชิลล์ ตกปลาและเปิดร้านทำอาหาร พัฒนาด้วย **Java 25**, **JavaFX** และ **Gradle**

---

## ความต้องการของระบบ (Requirements)

- **Java 25+** (JDK 25)
- รองรับ **Windows (x64)** และ **macOS (Apple Silicon)**

---

## วิธีการรันเกม (How to Run)

เลือกวิธีใดวิธีหนึ่งตามต้องการได้เลย:

### Option A: รันจากไฟล์ [`DuckKitchen.jar`](DuckKitchen.jar) ทันที *(แนะนำสำหรับเปิดเล่นเลย)*

ตัวเกมแพ็กเป็น Fat JAR (รวม JavaFX มาในไฟล์เดียวแล้ว) สามารถดาวน์โหลดหรือ clone โปรเจกต์แล้วรันคำสั่งนี้ได้ทันที:

```bash
java -jar DuckKitchen.jar
```

*(หรือดับเบิลคลิกที่ไฟล์ `DuckKitchen.jar` ได้เลย ถ้าเครื่องผูกไฟล์ `.jar` ไว้กับ Java 25+ แล้ว)*

---

### Option B: รันและเทสต์จากซอร์สโค้ดผ่าน Gradle *(สำหรับรันโค้ด / พัฒนาต่อ)*

**Windows (PowerShell / CMD):**
```powershell
.\gradlew.bat run      # เปิดเล่นเกม
.\gradlew.bat test     # รัน JUnit 5 tests ทั้งหมด
.\gradlew.bat jar      # Build ไฟล์ .jar ใหม่ไว้ที่ build/libs/
```

**macOS / Linux:**
```bash
./gradlew run          # เปิดเล่นเกม
./gradlew test         # รัน JUnit 5 tests ทั้งหมด
./gradlew jar          # Build ไฟล์ .jar ใหม่ไว้ที่ build/libs/
```

> **กรณีเปิดผ่าน IDE (IntelliJ IDEA / Eclipse / VS Code):**  
> ให้กด Run ที่ไฟล์ `src/main/java/duckkitchen/Launcher.java` หรือสั่งผ่านแถบ Gradle (`Tasks -> application -> run`) **ห้ามกด Run ที่ `Main.java` โดยตรง**

---

## ปุ่มควบคุมในเกม (Controls)

- **บนท่าเรือ (Dock):** `A` / `D` เดินซ้าย–ขวา, `E` ใช้งานจุดตรงหน้า (เข้าครัว, ร้านอุปกรณ์, เสิร์ฟลูกค้า), `Space` ที่เรือเพื่อออกตกปลา, `B` เปิดสมุดบันทึก (ปลา / ลูกค้า / อาหาร), `Esc` หยุดเกมและตั้งค่า (เปลี่ยนภาษา ไทย/อังกฤษ)
- **ตอนตกปลา (Fishing):** คลิกเมาส์ซ้ายค้างเพื่อบังคับทิศทางตะขอ, กด `R` เพื่อม้วนสายกลับ
- **เตรียมปลา & ทำอาหาร:** ใช้เมาส์ขูดเกล็ด หั่น ตัด คีบ คน ผัด/ทอด/ต้ม/ย่าง และจัดจานเสิร์ฟลูกค้า
