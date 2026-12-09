"""Check alignment and UTF-8 data in the Hebrew translations shipped with the app."""

from contextlib import closing
import json
from pathlib import Path
import re
import sqlite3
import unittest
import xml.etree.ElementTree as ET


ROOT = Path(__file__).resolve().parents[2]
ANDROID = ROOT / "app/src/main"
ASSETS = ANDROID / "assets"
HEBREW = re.compile(r"[א-ת]")


def unique_object(entries):
    values = dict(entries)
    if len(values) != len(entries):
        raise ValueError("duplicate JSON key")
    return values


def translation_rows(filename):
    entries = [
        line.split("\t", 1)
        for line in (ASSETS / filename).read_text(encoding="utf8").splitlines()
        if line and not line.startswith("#")
    ]
    return unique_object(entries)


class HebrewContentTest(unittest.TestCase):
    def test_every_source_card_has_one_hebrew_translation(self):
        notes = json.loads(
            (ASSETS / "grammar-he.json").read_text(encoding="utf8"),
            object_pairs_hook=unique_object,
        )
        paths = sorted((ROOT / "content").glob("stage*/*.md"))
        self.assertEqual(set(notes), {path.stem for path in paths})
        expected = set()
        for path in paths:
            titles = re.findall(r"^## Card:\s+(.+)$", path.read_text(encoding="utf8"), re.M)
            self.assertCountEqual(notes[path.stem].keys(), titles)
            expected.update((path.stem, title) for title in titles)
            for text in notes[path.stem].values():
                title, _, explanation = text.partition("\n")
                self.assertRegex(title, HEBREW)
                self.assertRegex(explanation, HEBREW)
        self.assertEqual(len(expected), sum(len(cards) for cards in notes.values()))
        with closing(sqlite3.connect(ASSETS / "content.db")) as db:
            self.assertEqual(db.execute("pragma quick_check").fetchone(), ("ok",))
            self.assertCountEqual(expected, db.execute(
                "select unit.id, card.title from card join unit on card.unit = unit.n"
            ))

    def test_translated_rows_have_valid_keys_and_hebrew_text(self):
        with closing(sqlite3.connect(ASSETS / "content.db")) as db:
            for filename, query in [
                ("glossary-he.tsv", "select lemma from word"),
                ("units-he.tsv", "select id from unit"),
                ("units-summary-he.tsv", "select id from unit"),
                ("passages-he.tsv", "select id from passage"),
                ("passage-intros-he.tsv", "select id from passage"),
                ("reading-he.tsv", "select id from reading"),
                ("sentences-he.tsv", "select id from sentence"),
            ]:
                with self.subTest(filename=filename):
                    translations = translation_rows(filename)
                    self.assertTrue(translations)
                    keys = {str(row[0]) for row in db.execute(query)}
                    self.assertEqual(translations.keys(), keys)
                    for value in translations.values():
                        variants = value.split("|")
                        self.assertEqual(len(set(variants)), len(variants))
                        for variant in variants:
                            self.assertRegex(variant, HEBREW)

    def test_hebrew_ui_resources_cover_translatable_english_resources(self):
        resources = ANDROID / "res"
        source = {
            element.attrib["name"]: element
            for element in ET.parse(resources / "values/strings.xml").getroot()
            if element.get("translatable") != "false"
        }
        localized = unique_object([
            (element.attrib["name"], element)
            for element in ET.parse(resources / "values-iw/strings.xml").getroot()
        ])
        self.assertEqual(localized.keys(), source.keys())
        for key, element in localized.items():
            self.assertEqual(element.tag, source[key].tag, key)
            if element.tag == "string":
                self.assertCountEqual(
                    re.findall(r"%\d+\$[ds]", element.text),
                    re.findall(r"%\d+\$[ds]", source[key].text),
                    key,
                )

    def test_every_exercise_explanation_is_translated(self):
        translations = translation_rows("explain-he.tsv")
        with closing(sqlite3.connect(ASSETS / "content.db")) as db:
            tracking = dict(db.execute("select key, label from explain"))
        self.assertEqual(translations.keys(), tracking.keys())
        for key, translation in translations.items():
            label, text = translation.split("|", 1)
            self.assertRegex(text, HEBREW)
            if tracking[key]:
                self.assertRegex(label, HEBREW)
            else:
                self.assertEqual(label, "")

    def test_card_examples_point_to_their_translated_sentences(self):
        translations = translation_rows("sentences-he.tsv")
        with closing(sqlite3.connect(ASSETS / "content.db")) as db:
            sentences = dict(db.execute("select id, translation from sentence"))
            for (body,) in db.execute("select body from card"):
                for block in json.loads(body):
                    if block["t"] == "ex":
                        self.assertEqual(block["en"], sentences[block["sentence"]])
                        self.assertIn(str(block["sentence"]), translations)

    def test_paradigm_translations_match_the_source(self):
        with closing(sqlite3.connect(ASSETS / "content.db")) as db:
            titles, labels, meanings = set(), set(), set()
            for title, caption, columns, rows in db.execute("select title, caption, cols, rows from paradigm"):
                titles.add(title)
                labels.add(caption)
                labels.update(json.loads(columns))
                for row in json.loads(rows):
                    labels.add(row["label"])
                    meanings.update(cell["meaning"] for cell in row["cells"])
        latin_titles = {"amaturus sum", "eo, fero, fio", "laudandus sum", "odi, memini, coepi", "volo, nolo, malo"}
        latin_labels = {
            "ager", "amo, amare", "animal", "audio", "audio, audire", "capio", "capio, capere", "dies",
            "duco", "duco, ducere", "eo", "exercitus", "fero", "fio", "fortior", "habeo", "habeo, habere",
            "malo", "mitto, mittere", "nolo", "possum", "puer", "scio, scire", "sum", "sum, esse", "volo",
        }
        for name, expected in [
            ("titles", titles - latin_titles), ("labels", labels - latin_labels), ("meanings", meanings),
        ]:
            translations = translation_rows(f"table-{name}-he.tsv")
            self.assertEqual(translations.keys(), expected - {""})
            for text in translations.values():
                self.assertRegex(text, HEBREW)

    def test_reading_questions_and_choice_keys_match_the_course(self):
        questions = json.loads(
            (ASSETS / "questions-he.json").read_text(encoding="utf8"),
            object_pairs_hook=unique_object,
        )
        with closing(sqlite3.connect(ASSETS / "content.db")) as db:
            expected = {
                (passage, prompt): set(json.loads(options))
                for passage, prompt, options in db.execute("select passage, text, options from question")
            }
        actual = {
            (passage, prompt): row
            for passage, entries in questions.items()
            for prompt, row in entries.items()
        }
        self.assertEqual(actual.keys(), expected.keys())
        for key, row in actual.items():
            self.assertEqual(row["options"].keys(), expected[key])
            self.assertEqual(len(set(row["options"].values())), len(expected[key]))
            self.assertRegex(row["prompt"], HEBREW)
            self.assertRegex(row["explanation"], HEBREW)
            for original, translated in row["options"].items():
                if translated != original:
                    self.assertRegex(translated, HEBREW)

    def test_notes_have_current_sources_and_hebrew_text(self):
        translations = translation_rows("notes-he.tsv")
        card_notes, beginner_notes = set(), set()
        with closing(sqlite3.connect(ASSETS / "content.db")) as db:
            for stage, body in db.execute("select unit.stage, card.body from card join unit on card.unit = unit.n"):
                notes = {block["note"] for block in json.loads(body) if block["t"] == "ex" and block["note"]}
                card_notes.update(notes)
                if stage <= 2:
                    beginner_notes.update(notes)
            reading_notes = {note for (note,) in db.execute("select distinct note from reading_token where note <> ''")}
        self.assertLessEqual(beginner_notes | reading_notes, translations.keys())
        self.assertLessEqual(translations.keys(), card_notes | reading_notes)
        for text in translations.values():
            self.assertRegex(text, HEBREW)
