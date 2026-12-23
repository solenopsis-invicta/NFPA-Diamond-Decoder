# NFPA Diamond Decoder

A universal NFPA 704 hazard diamond decoder and US DOT hazmat placard reference for Android.

Tap any quadrant of the blank NFPA diamond to set its rating:
- **Blue / Health**, **Red / Flammability**, **Yellow / Instability** — ratings 0–4 with meaning, hazards, safety instructions and typical materials.
- **White / Special** — 16 special-hazard glyphs (water reactive W̶, oxidizer OX, SA, ACID, ALK, COR, CRY, ☣ biohazard, ☠ poison, ☢ radiation, EXP, GAS, IRR, ♻, HH and a chemical-weapon marker), each with full safety guidance.

The app opens on a **complete gallery of US DOT hazmat placards and labels** (51 markings, from Wikimedia Commons). Every placard opens a detail page with its division meaning, what it "could likely be" in general, and response guidance in the spirit of the Emergency Response Guidebook.

**Also included:**
- A complete placard summary table builds up at the bottom as you set ratings.
- Print / save: generates a PDF placard with legend via the Android printing framework.
- No permissions, no ads, no tracking, works fully offline.

## Building

No Gradle — the build uses the Android SDK command-line tools directly:

```sh
bash build.sh        # aapt2 -> javac -> d8 -> zipalign -> apksigner
```

Requirements: Android SDK (platform 34, build-tools 34), JDK 11+, zip. The script
produces `NFPA-DiamondDecoder.apk`.

## License

GPL-3.0-or-later — see [LICENSE](LICENSE).

App content (NFPA meanings, safety guidance) is provided for reference only; always
consult official sources (SDS, ERG, 49 CFR) for real emergencies.
