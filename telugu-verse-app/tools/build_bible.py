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
  blessings.idx / warnings.idx / directions.idx
                    subsets of selected.idx sorted by kind (select_kinds); a verse can be in more than one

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


def _r(p):
    return re.compile(p, re.I)


# --- "Blessings, warnings & directions": sorted automatically from the KJV wording ----------
NARRATIVE = _r(r"\bcame to pass\b|\bthen came\b|^(and|then|so|now)\s+(he|she|they|it|there|[A-Z][a-z]+)\s+"
               r"(went|came|took|sent|smote|slew|departed|returned|pitched|fled|arose|rose|gathered|brought|"
               r"built|reigned|died|begat|answered|spake|said)\b")
DARK = _r(r"\b(destroy\w*|curse\w*|wrath|sword|perish\w*|burn\w*|slay|slain|consume\w*|desolat\w*|punish\w*|"
          r"woe|evil|wicked\w*|death|die|dead|famine|pestilence|enem\w+|fire|hell|fool\w*|abomination\w*|"
          r"vengeance|anger|fury|iniquit\w+|transgress\w*|sin|sins|sinners?|no mercy|faileth|mercy seat|"
          r"adversar\w+|spear|bow)\b")
RITUAL = _r(r"\b(offering\w*|altar\w*|tabernacle|cubits?|shekels?|sacrific\w+|priests?|ephod|unleavened|"
            r"bullocks?|rams?|goats?|leprosy|leper|plague|curtains?|boards|sockets|candlestick|incense|burnt|"
            r"blood|fat|kidneys|caul|oblation|holy place|vail|breastplate|garments?)\b")
BLESSINGS = _r(r"\b(bless\w*|happy is|happy are|promise\w*|everlasting life|eternal life|fear not|"
               r"be not afraid|be not dismayed|his mercy endureth|lovingkindness|his mercy|thy mercy|grace be|"
               r"peace be|shall be saved|shall live|shall prosper|shall inherit|shall be filled|"
               r"shall be comforted|shall be satisfied|shall not want|shall be delivered|shall be healed|"
               r"dwell safely|shall not be (moved|ashamed|confounded|forsaken)|never leave thee|"
               r"not forsake thee|my shepherd|my light|my strength|my refuge|my rock|my salvation|my portion|"
               r"my helper|my keeper|my shield|my fortress|my deliverer|our refuge|our help|"
               r"I will (bless|give (thee|you|unto)|be with|help|strengthen|uphold|deliver|save|heal|keep|"
               r"guide|teach|comfort|redeem|forgive|pour|restore|lead|gather|have mercy|give you rest|never)|"
               r"he shall (give|deliver|save|keep|sustain|direct|cover|bless|redeem|strengthen|preserve|feed|"
               r"guide|wipe)|the LORD (is|shall be) (thy|my|our) |rest unto|good gift|gift of God|"
               r"God of my salvation|joy of thy salvation)\b")
WARNINGS = _r(r"\b(woe|beware|take heed|wrath|cursed|curse|damnation|hell|everlasting fire|unquenchable|"
              r"shall (surely )?(perish|die|be destroyed|be cut off|be cast|be burned|not inherit|not enter|"
              r"not go unpunished|be judged|be condemned|be brought to desolation|fall)|wages of sin|"
              r"be not deceived|except ye repent|lest (ye|thou|he|any man)|pride|the wicked|the ungodly|"
              r"the fool|a fool|fools|the sluggard|the way of transgressors|I will (destroy|punish|"
              r"bring evil|cut off|consume|visit|cast|pour out my fury|judge)|abomination\w*|destruction|"
              r"day of judgment|judgment to come|vengeance|the end thereof)\b")
DIRECTIONS = _r(r"(?:^|[.;:!?]\s+|\bsaying,\s+|\bsaid,\s+|\bsaith,\s+|\bunto (them|him|her|you),\s+)"
                r"(thou shalt (not|love|keep|remember|honour|fear|serve|worship|teach|walk|rejoice|diligently)|"
                r"ye shall (not|love|keep|walk|fear|serve|seek|be holy)|let (us|him|her|them|your|every|no|"
                r"not|the|thy)|be (ye|thou|not|strong|of good|sober|kind|careful|still|patient|faithful|holy|"
                r"perfect|merciful|ready|vigilant|watchful)|trust|seek|love|fear (god|the lord)|keep|honour|"
                r"walk|pray|rejoice|give|do not|remember|hear|hearken|obey|put on|put off|take heed|go ye|"
                r"watch|repent|forgive|judge not|bless them|train up|wait on|commit|cast|ask|study|flee|follow|"
                r"abstain|owe no man|speak|submit|resist|draw nigh|humble yourselves|confess|bear ye|serve|"
                r"praise|sing|believe|come unto me|turn ye|wash|cease|learn|depart from|incline|attend|"
                r"forget not|despise not|receive|withhold not|lay up|set your|abide|stand fast|fight|look unto|"
                r"consider|examine|prove|hold fast|add to|grow|be ye doers|children, obey|wives, submit|"
                r"husbands, love|servants, be|fathers, provoke|my son)\b")
# Story books, Job's friends' speeches, Song of Solomon and the ritual law stay in "All Bible verses" only.
CURATED_SKIP_BOOKS = {1, 4, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 22, 44}


def select_kinds(en_lines, selected, verse_book_chapter):
    """Blessings & promises, warnings, and directions (commands / godly instructions)."""
    kinds = {"blessings": [], "warnings": [], "directions": []}
    for i in selected:
        e = en_lines[i]
        b, c = verse_book_chapter[i]
        if NARRATIVE.search(e) or b in CURATED_SKIP_BOOKS:
            continue
        if (b == 2 and c != 20) or (b == 3 and c != 26) or (b == 26 and c >= 40):
            continue  # Exodus except the Ten Commandments, Leviticus except ch. 26, Ezekiel's temple plans
        ritual = RITUAL.search(e) is not None
        lawbook = b == 5 and 12 <= c <= 26
        prayer = re.search(r"\bO (LORD|Lord|God)\b", e) is not None
        blessing = BLESSINGS.search(e) and not DARK.search(e) and not ritual
        warning = WARNINGS.search(e)
        direction = DIRECTIONS.search(e) and not ritual and not lawbook and not prayer
        if blessing:
            kinds["blessings"].append(i)
        if warning:
            kinds["warnings"].append(i)
        if direction:
            kinds["directions"].append(i)
    return kinds


def main():
    te = fetch(TE_URL)["Book"]
    en = fetch(EN_URL)
    assert len(te) == len(en) == 66

    te_lines, en_lines, books = [], [], []
    chapter_first = set()
    verse_book_chapter = []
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
                verse_book_chapter.append((b, c))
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
    kinds = select_kinds(en_lines, selected, verse_book_chapter)
    for name, idx in kinds.items():
        with open(os.path.join(OUT, name + ".idx"), "wb") as f:
            f.write(struct.pack(">%di" % len(idx), *idx))
    print("wrote %d verses (%d complete; %s) to %s"
          % (len(te_lines), len(selected),
             ", ".join("%s %d" % (k, len(v)) for k, v in kinds.items()), os.path.normpath(OUT)))


if __name__ == "__main__":
    sys.exit(main())
