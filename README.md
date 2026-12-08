# TuronCraft New Year (Java 21 · Spigot / Paper 1.21+)

Official New Year & Winter Event plugin branded for **TURONCRAFT** with 100% Uzbek (Latin) player-facing localization.

## Build `.jar` (Java 21 Required)
1. Ensure **JDK 21** and **Apache Maven** are installed (`java -version`).
2. Run one of the following:
   - Linux / macOS: `./build-jar.sh`
   - Windows: double-click `build-jar.bat`
   - Manual: `mvn clean package`
3. Copy `target/TuronCraftNewYear-1.0.0.jar` into your server `plugins/` folder.

### Automatic Cloud `.jar` Build (No Local JDK Needed)
Push this folder to a GitHub repository — `.github/workflows/build-jar.yml` will automatically compile `TuronCraftNewYear-1.0.0.jar` on Java 21 and attach it as an Action artifact.

## Configuration
- `src/main/resources/lang.yml` — All player-facing messages (default: `uz_latn`).
- `src/main/resources/config.yml` — Countdown target time, snow particles, boss health, and reward commands.

## Commands
- `/yangiyil` — Main New Year menu
- `/qorbobo` — Santa Claus dialogue & daily gift
- `/sovga` — Open held New Year gift
- `/vazifalar` — Holiday quests menu
- `/yytadbir <boshlash|tugatish|qor|boss|sovga|qaytayuklash>` — Admin event controls
