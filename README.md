# جلجامش

مود ماين كرافت (Fabric) لنسخة 1.21.1 — بُني عبر ModForge v9.

## الميزات (4)

- **opt_armor** — armor
- **my_mob** — وحش
- **hud** — hud
- **opt_gwweapon** — gwweapon

## معلومات تقنية

- **Mod ID**: `gilgamesh`
- **Package**: `com.example.gilgamesh`
- **Minecraft**: `1.21.1`
- **Fabric Loader**: `>= 0.20.1`
- **Fabric API**: `0.116.19+1.21.1`
- **Java**: 21 (لتشغيل اللعبة) — أدوات البناء تستخدم JDK 25

## البناء يدوياً

```bash
./gradlew build
```
الملف الجاهز للتوزيع يكون في `build/libs/gilgamesh-1.0.0.jar` (تجاهل ملفات `-sources` و `-dev`).

## التثبيت

1. ثبّت [Fabric Loader](https://fabricmc.net/use/).
2. ضع Fabric API وملف هذا المود داخل مجلد `mods`.
