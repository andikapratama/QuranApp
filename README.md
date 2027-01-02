<div align="center">

<img src="desktopApp/src/main/resources/app_icon.png" alt="Smooth Quran logo" height="128"/>

# Smooth Quran

A calm, ad-free, open-source Quran reader for **Android** and **macOS Desktop**, designed to make fluent, accurate recitation easier for beginners, reverts, and everyday readers — without changing a single Arabic letter.

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-0f6d4a.svg?style=flat-square)](LICENSE)
[![Website](https://img.shields.io/badge/Docs-GitHub%20Pages-0f6d4a.svg?style=flat-square)](https://andikapratama.github.io/QuranApp/)
[![Releases](https://img.shields.io/github/v/release/andikapratama/QuranApp?include_prereleases&sort=semver&color=0f6d4a&style=flat-square)](https://github.com/andikapratama/QuranApp/releases)

</div>

---

> **Upstream Attribution & GPLv3 Modification Notice**
>
> Smooth Quran is a modified derivative work based on the open-source [**AlfaazPlus/QuranApp**](https://github.com/AlfaazPlus/QuranApp) project originally created by Faisal Khan and its [contributors](CONTRIBUTORS.md).
>
> Substantially modified starting **December 2026 (2026–2027)** by Andika Pratama (Pratama Labs) under the **GNU General Public License v3.0 ([LICENSE](LICENSE))** to add Guided Reading, Phonological Phrase grouping, Beat Pacer, Study Mode, macOS Desktop support, and optional Google Drive Cloud Sync.
>
> Please report Smooth Quran bugs, recitation feedback, or questions to [**andikapratama/QuranApp/issues**](https://github.com/andikapratama/QuranApp/issues) rather than the upstream AlfaazPlus repository.

## Highlights

- **Strict Qira'at & Script Accuracy:** Adheres strictly to **Hafs 'an 'Asim (Tariq Ash-Shatibiyyah — Muqaddam fil-Ada')** using authentic Kemenag MSI Rasm (LPMQ Isep Misbah).
- **[Phonological Phrases](https://en.wikipedia.org/wiki/Phonological_hierarchy):** Groups connected Tajweed words into natural breath-sized phonological phrases so you never stop in the middle of a sound transition.
- **1-Color = 1-Meaning Tajweed Cues:** Clean, color-vision-friendly visual cues for Ghunnah, Qalqalah, 6-beat Madd, silent letters, and Waqaf signs.
- **Beat Pacer & Study Mode:** Real-time rhythm pacing (with optional Qari sync), isolated phrase playback, emergency-stop preview, translations, Tafsir, and Arabic zoom up to 300%.
- **Local-First & Privacy-Focused:** No ads, no analytics, and no tracking. Optional private **Google Drive Cloud Sync** (hidden `appDataFolder`) keeps your Last Recitation, bookmarks, notes, and reading settings synced between Android and macOS.

## Building & Testing

```bash
# Run shared unit tests
./gradlew :shared:testAndroidHostTest

# Build R8-optimized Android profile APK (120Hz Compose performance)
./gradlew :androidApp:assembleProfile

# Build macOS Desktop app bundle
./gradlew :desktopApp:createDistributable
```

## Credits & Data Sources

- **Upstream Foundation & Asset Inventory:** [AlfaazPlus/QuranApp](https://github.com/AlfaazPlus/QuranApp) and [AlfaazPlus/QuranAppInventory](https://github.com/AlfaazPlus/QuranAppInventory) (see [CONTRIBUTORS.md](CONTRIBUTORS.md) for upstream contributors and translators)
- **Mushaf Script & Font:** Kemenag RI / LPMQ (Isep Misbah MSI Rasm)
- **Quran Text, Translations, Tafsir & Audio:**
  - [Tanzil](https://tanzil.net/)
  - [QuranEnc](https://quranenc.com/en/home)
  - [Quran.com](https://quran.com/)
  - [QuranicAudio](https://quranicaudio.com/)
  - [EveryAyah](https://everyayah.com/)
  - [Tarteel](https://tarteel.ai/)
  - [QuranDB](https://qurandb.com/)

## License

This project is licensed under the **GNU General Public License v3.0 (GPLv3)** — see the [LICENSE](LICENSE) file for details.
