# NOTICE

## LexiFlash Persian (فلش‌لکس)

Copyright 2026 LexiFlash Persian contributors.

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) for the full
text.

---

## Bundled sentence data

The bundled English–Persian course is **original educational content prepared for
LexiFlash** from the project-provided source material. The course is organized in
16 topics and eight learning levels. The source material is used under the
Apache License, Version 2.0; the final course cards are distributed under the
same licence.

* Licence: **Apache-2.0**. See [LICENSE](LICENSE).
* Provenance and exact duplicate review: `catalog/source_cards.json` and
  `analysis/duplicate-audit.md`.
* The application labels the material **“محتوای اختصاصی LexiFlash”** in About.

The catalogue build tool packages the reviewed course content. It does not
retrieve or scrape Tatoeba, subtitles, transcripts, lyrics, books, or course
books.

### Downloadable catalogue decks

The conversation, market, café, workplace, health, travel and small-talk decks in
`catalog/decks/` are original educational material written for this project, paired
with Persian translations and word-level glosses. They are released under
**Apache-2.0**. Per-card records are listed in
`docs/CREDITS.csv`. These are not copied from films, TV, talks or third-party
course books.

### Downloadable catalogue decks

The conversation, market, café, workplace, health, travel and small-talk decks in
`catalog/decks/` are original educational material written for this project, paired
with Persian translations and word-level glosses. They are released under
**Apache-2.0**. Per-card records are listed in
`docs/CREDITS.csv`. These are not copied from films, TV, talks or third-party
course books.

### What is *not* bundled

No subtitle file, film dialogue, television transcript, TED talk transcript,
lyrics, book excerpt or other copyrighted text is downloaded, scraped, stored or
distributed by this project or by its tooling. Learners may import files they
already have for personal study; the app does not include or redistribute them.

---

## The hand-written sample deck

`app/src/main/assets/content/sample_deck.json` contains 30 sentence pairs written
expressly for this project. They are licensed under the Apache License 2.0, the
same as the code, and are not copied from any corpus.

---

## Third-party software

The app is assembled from open-source components. Each remains under its own
licence; the list below records what is used and where to read the terms.

| Component | Licence | Project |
|---|---|---|
| AndroidX Core, Activity, Lifecycle, Navigation | Apache 2.0 | <https://developer.android.com/jetpack> |
| Jetpack Compose (UI, Material 3, Foundation) | Apache 2.0 | <https://developer.android.com/jetpack/compose> |
| AndroidX Room | Apache 2.0 | <https://developer.android.com/training/data-storage/room> |
| AndroidX DataStore | Apache 2.0 | <https://developer.android.com/topic/libraries/architecture/datastore> |
| AndroidX DocumentFile | Apache 2.0 | <https://developer.android.com/jetpack/androidx/releases/documentfile> |
| Kotlin standard library and coroutines | Apache 2.0 | <https://kotlinlang.org> |
| ML Kit Translate (online flavour only) | Google Terms / proprietary | <https://developers.google.com/ml-kit/terms> |

ML Kit is present **only in the `online` flavour**. The `offline` flavour links no
Google service, no network library and requests no `INTERNET` permission.

### The FSRS algorithm

The spaced-repetition scheduler implements **FSRS-5**, published by the
open-spaced-repetition community. Its documentation and reference implementations
are available at <https://github.com/open-spaced-repetition>. The algorithm
description is used as a specification; no source file was copied, and the
implementation here is an independent Kotlin port with its own tests.

---

## Trademarks

"Android", "Google Play" and "ML Kit" are trademarks of Google LLC. "Tatoeba" is
the name of the Tatoeba project.

**Not affiliated with TED, Interstellar or any rights holder.**
