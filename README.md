# DuckKitchen (working title)

2D fishing and cooking game. JavaFX, Java 26, Gradle. The design is in [docs/SPEC.md](docs/SPEC.md).

## Run

```bash
./gradlew run
```

## Test

```bash
./gradlew test
```

## Export jars

```bash
./gradlew jarMac jarWin
```

This writes `dist/DuckKitchen-mac.jar` (Apple Silicon) and `dist/DuckKitchen-win.jar` (Windows x64).
Run one with `java -jar <file>` using Java 26.

## At the dock

- `A`/`D` walk, `E` use what is in front of you, `Space` at the boat to fish, `Esc` pause.
- `B` (or the Fish book button) opens the fish dictionary.

## Preparing fish

Pick a tool on the left: scaler (drag over the fish), knife and shears (click the marks),
tweezers (grab and pull), extractor (hold on the sac and let go in the green). Each creature needs its
own set of tools. Fewer mistakes give more stars and a better price.

## ร้านอุปกรณ์ สมุด และภาษา

- ซุ้ม TACKLE ข้างกระท่อม กด E: อัปเกรดตะขอ (ความแรง), คันเบ็ด (เลี้ยวไว), สายเบ็ด (ยาว) และกระบะปลา อย่างละ 10 ขั้น
- กระบะปลาเริ่มที่ 4 ช่อง สายเริ่มที่ 45 ม. (พื้นทะเล 75 ม.)
- ปุ่ม Books หรือกด B: สมุดปลา ลูกค้า และอาหาร
- เปลี่ยนไทย/อังกฤษได้ที่ Settings ชื่อปลาเป็นภาษาอังกฤษทั้งสองภาษา
