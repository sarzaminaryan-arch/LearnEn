"""Offline integrity checks for the downloadable educational catalogue."""

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def test_catalog_entries_match_deck_files_and_card_counts():
    manifest_path = ROOT / "catalog" / "catalog.json"
    asset_manifest_path = ROOT / "app" / "src" / "main" / "assets" / "catalog" / "catalog.json"
    assert manifest_path.read_bytes() == asset_manifest_path.read_bytes()
    catalogue = json.loads(manifest_path.read_text(encoding="utf-8"))
    seen_ids = set()
    for entry in catalogue["decks"]:
        assert entry["id"] not in seen_ids
        seen_ids.add(entry["id"])
        deck_path = ROOT / "catalog" / "decks" / f"{entry['id']}.json"
        asset_path = ROOT / "app" / "src" / "main" / "assets" / "catalog" / "decks" / f"{entry['id']}.json"
        assert deck_path.read_bytes() == asset_path.read_bytes()
        deck = json.loads(deck_path.read_text(encoding="utf-8"))
        assert sum(len(part["cards"]) for part in deck["parts"]) == entry["card_count"]
        assert deck["license"] == "Apache-2.0"
        assert isinstance(deck.get("content_version"), int) and deck["content_version"] >= 1
        assert all(card.get("source") == "original" for part in deck["parts"] for card in part["cards"])


def test_course_covers_every_level_and_topic_with_at_least_thirty_cards():
    deck = json.loads((ROOT / "catalog" / "decks" / "lexiflash-course.json").read_text(encoding="utf-8"))
    topics = {topic["id"] for topic in deck["topics"]}
    assert len(topics) == 16
    assert len(deck["parts"]) == 8
    english = []
    for part in deck["parts"]:
        by_topic = {}
        for card in part["cards"]:
            english.append(card["english"].strip())
            assert card["topic_id"] in topics
            by_topic[card["topic_id"]] = by_topic.get(card["topic_id"], 0) + 1
            assert card["persian"].strip()
            assert not card["persian"].lstrip().startswith(("،", "؛", "؟", ".", "!", "?")), card["id"]
        assert set(by_topic) == topics
        assert min(by_topic.values()) >= 30
    assert len(english) == len(set(english))
    credits = (ROOT / "docs" / "CREDITS.csv").read_text(encoding="utf-8").splitlines()
    assert len(credits) == len(english) + 1


def test_every_catalog_keyword_has_a_persian_meaning_and_unique_card_id():
    catalogue = json.loads((ROOT / "catalog" / "catalog.json").read_text(encoding="utf-8"))
    for entry in catalogue["decks"]:
        deck = json.loads((ROOT / "catalog" / "decks" / f"{entry['id']}.json").read_text(encoding="utf-8"))
        ids = [card["id"] for part in deck["parts"] for card in part["cards"]]
        assert len(ids) == len(set(ids)), entry["id"]
        for card in (card for part in deck["parts"] for card in part["cards"]):
            assert card["english"].strip()
            assert card["persian"].strip()
            assert all(vocab.get("word") and vocab.get("meaning") for vocab in card.get("vocab", [])), card["id"]
