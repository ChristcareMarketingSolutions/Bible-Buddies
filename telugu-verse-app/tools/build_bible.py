#!/usr/bin/env python3
"""
Builds the whole-Bible data files the app reads (app/src/main/assets/bible/).

Sources (both public domain):
  Telugu  - Telugu Old Version (BSI, 1880s), from
            https://github.com/godlytalias/Bible-Database  (Telugu/bible.json)
  English - King James Version, from
            https://github.com/thiagobodruk/bible  (json/en_kjv.json)

Output, all in canonical verse order (31,102 verses, Genesis 1:1 = 0):
  te.txt / en.txt   one verse per line, UTF-8
  te.idx / en.idx   big-endian int32 byte offset of every line, plus the file length
  books.tsv         Telugu name, English name, verse counts per chapter (comma separated)
  selected.idx      big-endian int32 numbers of the verses the app picks from at random:
                    verses that are complete sentences in BOTH Telugu and English (see
                    select_standalone), so no verse starts or stops mid-sentence

Run:  python3 tools/build_bible.py   (from the telugu-verse-app folder)
"""
import json
import os
import re
import struct
import sys
import urllib.request

TE_URL = "https://raw.githubusercontent.com/godlytalias/Bible-Database/master/Telugu/bible.json"
EN_URL = "https://raw.githubusercontent.com/thiagobodruk/bible/master/json/en_kjv.json"

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "assets", "bible")

TE_BOOKS = [
    "ఆదికాండము", "నిర్గమకాండము", "లేవీయకాండము", "సంఖ్యాకాండము", "ద్వితీయోపదేశకాండము",
    "యెహోషువ", "న్యాయాధిపతులు", "రూతు", "1 సమూయేలు", "2 సమూయేలు",
    "1 రాజులు", "2 రాజులు", "1 దినవృత్తాంతములు", "2 దినవృత్తాంతములు", "ఎజ్రా",
    "నెహెమ్యా", "ఎస్తేరు", "యోబు", "కీర్తనలు", "సామెతలు",
    "ప్రసంగి", "పరమగీతము", "యెషయా", "యిర్మీయా", "విలాపవాక్యములు",
    "యెహెజ్కేలు", "దానియేలు", "హోషేయ", "యోవేలు", "ఆమోసు",
    "ఓబద్యా", "యోనా", "మీకా", "నహూము", "హబక్కూకు",
    "జెఫన్యా", "హగ్గయి", "జెకర్యా", "మలాకీ",
    "మత్తయి", "మార్కు", "లూకా", "యోహాను", "అపొస్తలుల కార్యములు",
    "రోమీయులకు", "1 కొరింథీయులకు", "2 కొరింథీయులకు", "గలతీయులకు", "ఎఫెసీయులకు",
    "ఫిలిప్పీయులకు", "కొలొస్సయులకు", "1 థెస్సలొనీకయులకు", "2 థెస్సలొనీకయులకు", "1 తిమోతికి",
    "2 తిమోతికి", "తీతుకు", "ఫిలేమోనుకు", "హెబ్రీయులకు", "యాకోబు",
    "1 పేతురు", "2 పేతురు", "1 యోహాను", "2 యోహాను", "3 యోహాను",
    "యూదా", "ప్రకటన",
]

# Verses that are cut off in the Telugu source (they end in a stray "¸"), with the
# text that continues them, completed by hand in Telugu Old Version style. Key: (book number 1-66, chapter, verse).
# These should be proofread against a printed Telugu Bible.
TE_ENDINGS = {
    (1, 27, 37): "యగలనని ఏశావుతో ఉత్తరమిచ్చెను.",
    (1, 33, 2): "యోసేపును కడపట నుంచెను.",
    (2, 8, 17): "యెను.",
    (40, 21, 21): "యబడుమని చెప్పినను ఆలాగు జరుగును.",
    (40, 25, 44): "యైనను, చెరసాలలో ఉండుటయైనను మేము చూచి నీకు ఉపచారము చేయకపోతిమని ఆయనతో చెప్పుదురు.",
    (42, 1, 22): "యుండెను.",
    (42, 11, 42): "యవలసియుండెను.",
    (43, 3, 2): "యలను ఎవడును చేయలేడని ఆయనతో చెప్పెను.",
    (44, 3, 13): "యుటకు నిశ్చయించినప్పుడు మీరు ఆయన యెదుట ఆయనను నిరాకరించితిరి.",
    (44, 14, 17): "యుటచేత తన్నుగూర్చి సాక్ష్యములేకుండ చేసికొనలేదని చెప్పిరి.",
    (46, 3, 2): "యున్నారు.",
    (47, 8, 19): "యాణము చేయుటకు సంఘములచేత ఏర్పరచబడెను.",
    (47, 11, 12): "యుచున్నది ఇకను చేతును.",
    (54, 3, 15): "యుచున్నాను.",
    (58, 8, 8): "యుదును.",
    (66, 6, 4): "య్యబడెను; మరియు అతనికి ఒక పెద్ద ఖడ్గమియ్యబడెను.",
    (66, 18, 8): "యబడును.",
}
TE_MISSING = {
    (14, 35, 27): "అతడు చేసిన కార్యములను గూర్చియు, మొదటినుండి కడవరకు అతని చర్యను గూర్చియు ఇశ్రాయేలు యూదారాజుల గ్రంథమందు వ్రాయబడియున్నది.",
}


def fetch(url):
    with urllib.request.urlopen(url) as r:
        return json.loads(r.read().decode("utf-8-sig"))


def clean_te(s, key):
    if key in TE_MISSING:
        return TE_MISSING[key]
    s = s.replace("¸°", "యౌ")                       # legacy-font "yau" (యౌవనుడు etc.)
    s = s.replace("బ ³ూ", "భూ").replace("³", "")
    s = re.sub(r"[ऀ-ॿ]+", "", s)           # stray Hindi fragment (Daniel 9:27)
    s = re.sub(r" ?é", "", s)                        # stray accent from the old font
    s = s.replace("\xad", " ")                       # soft hyphens used as spaces
    s = re.sub(r"[A-Za-z]", "", s)                   # stray Latin letters
    if key in TE_ENDINGS:
        assert s.endswith("¸"), key
        s = s[:-1] + TE_ENDINGS[key]
    assert "¸" not in s and "°" not in s, (key, s)
    s = s.replace("​", "")
    s = re.sub(r"\d+", "", s)                        # footnote markers (only 1-6 occur)
    s = re.sub(r"\s+", " ", s).strip()
    return s


def clean_en(s):
    s = re.sub(r"\s+([,;:.?!])", r"\1", s)
    return re.sub(r"\s+", " ", s).strip()


def write_lines(path_base, lines):
    data = bytearray()
    offsets = []
    for line in lines:
        assert "\n" not in line
        offsets.append(len(data))
        data += (line + "\n").encode("utf-8")
    offsets.append(len(data))
    with open(path_base + ".txt", "wb") as f:
        f.write(data)
    with open(path_base + ".idx", "wb") as f:
        f.write(struct.pack(">%di" % len(offsets), *offsets))


END_EN = re.compile(r"[.?!][’'\")]*$")
END_TE = re.compile(r"[.?!][\"”’')]*$")


def select_standalone(te_lines, en_lines, chapter_first):
    """
    Verses that read on their own: in both languages the verse ends a sentence and the
    verse before it also ended one (or it opens a chapter). Every kind of verse is kept
    (promises, warnings, laws, history, prophecy); only mid-sentence fragments, very
    short pieces, genealogies ("begat") and lists of names are left out.
    """
    def caps(t):
        return len(re.findall(r"\b[A-Z][a-z]+", t[1:]))

    out = []
    for i, (t, e) in enumerate(zip(te_lines, en_lines)):
        first = i in chapter_first
        whole_en = (first or END_EN.search(en_lines[i - 1])) and END_EN.search(e)
        whole_te = (first or END_TE.search(te_lines[i - 1])) and END_TE.search(t)
        words = len(e.split())
        names = caps(e) >= 6 and caps(e) > words * 0.25
        begat = "begat" in e or re.search(r"\bsons of\b.*\bsons of\b.*\bsons of\b", e)
        if whole_en and whole_te and 5 <= words <= 60 and not names and not begat:
            out.append(i)
    return out


def main():
    te = fetch(TE_URL)["Book"]
    en = fetch(EN_URL)
    assert len(te) == len(en) == 66

    te_lines, en_lines, books = [], [], []
    chapter_first = set()
    for b, (tb, eb) in enumerate(zip(te, en), start=1):
        assert len(tb["Chapter"]) == len(eb["chapters"]), eb["name"]
        counts = []
        for c, (tc, ec) in enumerate(zip(tb["Chapter"], eb["chapters"]), start=1):
            assert len(tc["Verse"]) == len(ec), (eb["name"], c)
            counts.append(len(ec))
            chapter_first.add(len(te_lines))
            for v, (tv, evs) in enumerate(zip(tc["Verse"], ec), start=1):
                t = clean_te(tv["Verse"], (b, c, v))
                e = clean_en(evs)
                assert t and e, (eb["name"], c, v)
                te_lines.append(t)
                en_lines.append(e)
        name = "Psalm" if eb["name"] == "Psalms" else eb["name"]
        books.append("%s\t%s\t%s" % (TE_BOOKS[b - 1], name, ",".join(map(str, counts))))

    assert len(te_lines) == len(en_lines) == 31102
    os.makedirs(OUT, exist_ok=True)
    write_lines(os.path.join(OUT, "te"), te_lines)
    write_lines(os.path.join(OUT, "en"), en_lines)
    with open(os.path.join(OUT, "books.tsv"), "w", encoding="utf-8") as f:
        f.write("\n".join(books) + "\n")
    selected = select_standalone(te_lines, en_lines, chapter_first)
    with open(os.path.join(OUT, "selected.idx"), "wb") as f:
        f.write(struct.pack(">%di" % len(selected), *selected))
    print("wrote %d verses (%d selected for notifications) to %s"
          % (len(te_lines), len(selected), os.path.normpath(OUT)))


if __name__ == "__main__":
    sys.exit(main())
