# Armored Iron Golem

Iron golems can wear armor and hold weapons. The renderer draws armor and enchantment layers separately. Start with [IronGolemArmorLayer](src/main/java/mod/wl114514/armored_iron_golem/client/layer/iron_golem/IronGolemArmorLayer.java) in the Forge 1.20.1 source.

[CurseForge downloads](https://www.curseforge.com/minecraft/mc-mods/armored-iron-golem) · [Source terms](LICENSE) · [Third-party notices](THIRD_PARTY.md)

**All Rights Reserved.** This is a public source snapshot. The project does not grant an open-source license.

## Install and build

1. Create a separate Forge profile for the chosen Minecraft version. Check the release file’s dependencies, add the matching JARs to `mods/` and launch the profile. Check the Mods screen before opening an existing save.
2. For source work, select the directory containing the matching build guide. Use JDK 17. TaCZ and JEI resolve through CurseMaven.
3. From that directory run `.\gradlew.bat build` in PowerShell or `bash gradlew build` in a Unix shell. Check `build/libs/` after success. A clean build and equivalence to published files remain unverified.

**Build guides** · [Root](BUILDING.md)

## Source history and bug reports

Latest Java import · [2026-12-09 · 2747024](https://github.com/villager-dusk/armored-iron-golem/commit/2747024f06058750acc06825c4894045f730c51e). The CurseForge counter covers the project’s file history.

[Report a problem](https://github.com/villager-dusk/armored-iron-golem/issues) with exact Forge and mod versions, steps, expected behavior and a redacted log. Equip a golem, swap armor, then reload the world. Report missing layers separately from lost equipment. Discuss proposed changes before sharing patches. Keep third-party JARs out of reports.

## 中文说明

Minecraft Forge 1.20.1 源码，版本 1.20.1-1.5.0。

[构建环境与依赖](BUILDING.md) · [项目许可](LICENSE) · [第三方许可](THIRD_PARTY.md)
