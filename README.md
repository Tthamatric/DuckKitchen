# DuckKitchen

เกม 2D แนวชิลล์ ตกปลาและเปิดร้านทำอาหาร พัฒนาด้วย **Java 25**, **JavaFX** และ **Gradle**

*A cozy 2D fishing and cooking game, built with Java 25 and JavaFX.*

สร้างโดย [Tthamatric](https://github.com/Tthamatric) และ [twokja](https://github.com/twokja)

![ภาพตัวอย่างการเล่น](media/gameplay.gif)

| ท่าเรือ | ตกปลา |
|---|---|
| ![ท่าเรือและร้าน](media/dock.png) | ![ตกปลาใต้น้ำ](media/fishing.png) |
| **เตรียมปลา** | **ทำอาหาร** |
| ![เตรียมปลาบนเขียง](media/prep.png) | ![ทำซาชิมิ](media/cooking.png) |

---

## โหลดมาเล่น

ใช้ได้บน **Windows (x64)** และ **macOS (Apple Silicon: M1 ขึ้นไป)** Mac ชิป Intel ยังไม่รองรับ

1. ติดตั้ง **Java 25** จาก [adoptium.net](https://adoptium.net/temurin/releases/?version=25) (เลือก JDK 25)
2. ดาวน์โหลด `DuckKitchen-1-with-sources.jar` จากหน้า [Releases](../../releases/latest)
3. เปิด Terminal (Windows: PowerShell) ในโฟลเดอร์ที่โหลดมา แล้วรัน

```bash
java -jar DuckKitchen-1-with-sources.jar
```

หรือดับเบิลคลิกไฟล์ก็ได้ ถ้าเครื่องผูกไฟล์ `.jar` กับ Java 25 ไว้แล้ว
ถ้ามีคำเตือน `Unsupported JavaFX configuration` ให้ข้ามได้ เกมรันได้ตามปกติ

เกมเซฟอัตโนมัติไว้ที่โฟลเดอร์ `.duckkitchen` ในโฮมของผู้ใช้

## รันจากซอร์สโค้ด

ต้องมี JDK 25

| | macOS | Windows |
|---|---|---|
| เล่นเกม | `./gradlew run` | `.\gradlew.bat run` |
| รันเทสต์ (JUnit 5) | `./gradlew test` | `.\gradlew.bat test` |
| สร้างไฟล์ `.jar` ที่ `build/libs/` | `./gradlew jar` | `.\gradlew.bat jar` |

ใน IDE ให้รันที่ `duckkitchen.Launcher` ไม่ใช่ `Main`

## วิธีเล่น

- **ท่าเรือ:** `A` / `D` เดิน, `E` ใช้จุดตรงหน้า (เข้าครัว, ร้านอุปกรณ์, เสิร์ฟลูกค้า), `Space` ที่เรือเพื่อตกปลา, `B` เปิดสมุด, `Esc` หยุดและตั้งค่า
- **ตกปลา:** คลิกซ้ายค้างเพื่อบังคับตะขอ, `R` ม้วนสายกลับ
- **เตรียมปลาและทำอาหาร:** ใช้เมาส์ขูดเกล็ด หั่น ตัด คีบ คน ทอด ต้ม ย่าง และจัดจาน ยิ่งพลาดน้อยยิ่งได้ดาวและราคาดี
- หน้าต่างปรับขนาดได้ เปลี่ยนภาษาไทย/อังกฤษได้ที่ Settings

## โครงสร้าง

- `src/main/java/duckkitchen/logic`: กติกาของเกม ไม่ขึ้นกับ JavaFX
- `src/main/java/duckkitchen/ui`: หน้าจอและภาพ pixel art ที่วาดด้วยโค้ด
- [UML.md](UML.md) และ [docs/](docs/): แผนภาพคลาสและเอกสารออกแบบ

## เครดิต

- เพลง "Town 3" และ "Happy" โดย Pro Sensory จาก OpenGameArt.org (CC0)
- ฟอนต์ [Athiti](src/main/resources/duckkitchen/Athiti-OFL.txt) (SIL Open Font License)
- [OpenJFX](https://openjfx.io) (GPL v2 with Classpath Exception)

## License

© 2026 Tthamatric และ twokja สงวนลิขสิทธิ์ ดู [LICENSE](LICENSE)
