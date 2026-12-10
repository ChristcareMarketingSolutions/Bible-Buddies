#!/usr/bin/env python3
"""Bible Buddies: refresh js/latest-reels.json with the newest YouTube Shorts.

Run by .github/workflows/latest-reels.yml every few hours (or by hand:
python3 tools/update-reels.py). It reads the channel's public Shorts feed, so
no API key is needed. If the channel has no Shorts yet, it uses the newest
uploads instead. The file is only rewritten when the list of reels changes.
"""
import json, os, re, sys, urllib.request
import xml.etree.ElementTree as ET

CHANNEL_ID = "UCvpC4jj6CYPIaCPRTPmmATg"
CHANNEL_URL = f"https://www.youtube.com/channel/{CHANNEL_ID}"
FEEDS = [
    f"https://www.youtube.com/feeds/videos.xml?playlist_id=UUSH{CHANNEL_ID[2:]}",   # Shorts only
    f"https://www.youtube.com/feeds/videos.xml?channel_id={CHANNEL_ID}",           # all uploads
]
KEEP = 8
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "js", "latest-reels.json")
NS = {"a": "http://www.w3.org/2005/Atom", "yt": "http://www.youtube.com/xml/schemas/2015"}


def clean_title(t):
    t = re.sub(r"#\S+", "", t)                     # hashtags are for YouTube, not for our cards
    t = re.sub(r"\s+", " ", t).strip()
    return re.sub(r"(\s*\|\s*)+$", "", t).strip()


def read(url):
    req = urllib.request.Request(url, headers={"User-Agent": "BibleBuddies-reels/1.0"})
    with urllib.request.urlopen(req, timeout=30) as r:
        root = ET.fromstring(r.read())
    reels = []
    for e in root.findall("a:entry", NS):
        vid = e.findtext("yt:videoId", namespaces=NS)
        if vid:
            reels.append({"id": vid, "title": clean_title(e.findtext("a:title", "", NS)),
                          "published": e.findtext("a:published", "", NS)})
    reels.sort(key=lambda r: r["published"], reverse=True)
    return reels[:KEEP]


def main():
    reels = []
    for url in FEEDS:
        try:
            reels = read(url)
        except Exception as err:                       # a hiccup at YouTube: keep the last list
            print(f"warning: could not read {url}: {err}")
        if reels:
            break
    if not reels:
        print("No reels found; js/latest-reels.json left as it was.")
        return 0
    data = {"channel": CHANNEL_URL, "reels": reels}
    try:
        with open(OUT, encoding="utf-8") as f:
            if json.load(f) == data:
                print(f"No change ({len(reels)} reels).")
                return 0
    except (OSError, ValueError):
        pass
    with open(OUT, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=1)
        f.write("\n")
    print(f"Updated: {len(reels)} reels, newest {reels[0]['id']} ({reels[0]['title']}).")
    return 0


if __name__ == "__main__":
    sys.exit(main())
