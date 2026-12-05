#!/usr/bin/env python3
"""Build the canonical LexiFlash course deck and its bundled/HTTPS catalogue copies."""
from __future__ import annotations

import csv
import json
import pathlib
import re

ROOT = pathlib.Path(__file__).resolve().parent.parent
SOURCE = ROOT / "catalog" / "source_cards.json"
DECK_ID = "lexiflash-course"
LICENSE = "Apache-2.0"
CONTENT_VERSION = 3  # Bump when the bundled course contents change; preserves existing learners' progress.
REMOTE_ROOT = "https://raw.githubusercontent.com/sarzaminaryan-arch/LearnEn/main/catalog"


def read_source() -> dict:
    doc = json.loads(SOURCE.read_text(encoding="utf-8"))
    cards = doc["cards"]
    if len({c["english"] for c in cards}) != len(cards):
        raise ValueError("English sentences must be unique after deduplication")
    if len({c["id"] for c in cards}) != len(cards):
        raise ValueError("Card IDs must be unique")
    return doc


def estimate_difficulty(english: str) -> float:
    """Simple within-level complexity hint for sampling difficult practice cards."""
    words = len(re.findall(r"[A-Za-z]+(?:['’][A-Za-z]+)?", english))
    clauses = len(re.findall(r"[,;:]", english))
    return round(max(0.02, min(0.98, (words - 4) / 18 + clauses * 0.06)), 3)


def build_deck(source: dict) -> dict:
    stages = source["stages"]
    cards_by_stage: dict[str, list[dict]] = {s["level"]: [] for s in stages}
    for card in source["cards"]:
        cards_by_stage[card["level"]].append(card)

    parts = []
    for stage in stages:
        level = stage["level"]
        cards = []
        for card in cards_by_stage[level]:
            cards.append({
                "id": card["id"],
                "english": card["english"],
                "persian": card["persian"],
                "topic_id": card["topic_id"],
                "vocab": card.get("vocab", []),
                "difficulty": estimate_difficulty(card["english"]),
                "reviewed": True,
                "source": "original",
                "license": LICENSE,
                "note": level,
            })
        parts.append({"index": stage["index"], "cards": cards})

    return {
        "version": 2,
        "content_version": CONTENT_VERSION,
        "title": "دورهٔ کامل انگلیسی–فارسی LexiFlash",
        "source_lang": "en",
        "target_lang": "fa",
        "license": LICENSE,
        "topics": source["topics"],
        "parts": parts,
    }


def write_json(path: pathlib.Path, data: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def main() -> None:
    source = read_source()
    deck = build_deck(source)
    card_count = sum(len(p["cards"]) for p in deck["parts"])
    if card_count != len(source["cards"]):
        raise ValueError("Generated deck card count does not match source")

    # One official course deck keeps all eight gated levels in a single unlock chain.
    catalog = {
        "version": 1,
        "decks": [{
            "id": DECK_ID,
            "title": "دورهٔ کامل انگلیسی–فارسی LexiFlash",
            "description": "۱۶ موضوع، هشت مرحله و محتوای اختصاصی LexiFlash.",
            "url": f"{REMOTE_ROOT}/decks/{DECK_ID}.json",
            "card_count": card_count,
        }],
    }

    # Remove only the previous app-supplied catalogue decks. User decks are in Room
    # and are not affected by this build-time cleanup.
    for directory in (ROOT / "catalog" / "decks", ROOT / "app" / "src" / "main" / "assets" / "catalog" / "decks"):
        if directory.exists():
            for old_json in directory.glob("*.json"):
                old_json.unlink()

    write_json(ROOT / "catalog" / "decks" / f"{DECK_ID}.json", deck)
    write_json(ROOT / "catalog" / "catalog.json", catalog)
    write_json(ROOT / "app" / "src" / "main" / "assets" / "content" / "core_deck.json", deck)
    write_json(ROOT / "app" / "src" / "main" / "assets" / "catalog" / "catalog.json", catalog)
    write_json(ROOT / "app" / "src" / "main" / "assets" / "catalog" / "decks" / f"{DECK_ID}.json", deck)

    credits_path = ROOT / "docs" / "CREDITS.csv"
    credits_path.parent.mkdir(parents=True, exist_ok=True)
    with credits_path.open("w", encoding="utf-8", newline="") as handle:
        writer = csv.writer(handle, lineterminator="\n")
        writer.writerow(["card_id", "level", "topic_id", "source_reference", "license"])
        for card in source["cards"]:
            writer.writerow([card["id"], card["level"], card["topic_id"], card["source_ref"], LICENSE])

    print(f"Built {card_count} cards, {len(deck['parts'])} stages, {len(source['topics'])} topics")
    for stage, part in zip(source["stages"], deck["parts"]):
        counts = {}
        for card in part["cards"]:
            counts[card["topic_id"]] = counts.get(card["topic_id"], 0) + 1
        print(f"{stage['level']}: {len(part['cards'])} cards; minimum/topic={min(counts.values())}")


if __name__ == "__main__":
    main()
