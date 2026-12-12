package com.christcare.teluguverses;

import android.content.Context;
import android.content.res.AssetManager;

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.List;

/**
 * The whole Bible (31,102 verses) in Telugu (Telugu Old Version) and English (King James
 * Version), read from app/src/main/assets/bible/ (built by tools/build_bible.py).
 * Verses are numbered 0..count()-1 in canonical order (Genesis 1:1 = 0, Revelation 22:21 last).
 * Only the verse that is needed is read from the file, using the .idx offset tables.
 */
public final class Verses {

    /** Language choices stored in the settings. */
    public static final String LANG_BOTH = "both";
    public static final String LANG_TELUGU = "te";
    public static final String LANG_ENGLISH = "en";

    public static final String[] LANG_CODES = {LANG_BOTH, LANG_TELUGU, LANG_ENGLISH};
    /** Kinds of verses the user can tick (any combination), or KIND_ALL. */
    public static final String KIND_ALL = "all";
    public static final String KIND_BLESSINGS = "blessings";
    public static final String KIND_WARNINGS = "warnings";
    public static final String KIND_DIRECTIONS = "directions";
    public static final String[] KINDS = {KIND_BLESSINGS, KIND_WARNINGS, KIND_DIRECTIONS};

    public static final String[] LANG_LABELS = {
        "Telugu + English (KJV)",
        "Telugu only",
        "English only (KJV)",
    };

    private static final SecureRandom RANDOM = new SecureRandom();
    private static Verses instance;

    public static synchronized Verses get(Context c) {
        if (instance == null) instance = new Verses(c.getApplicationContext());
        return instance;
    }

    private final AssetManager assets;
    private final int[] teOffsets;
    private final int[] enOffsets;
    /** Verses that read on their own in both languages (bible/selected.idx); notifications pick from these. */
    private final int[] selected;
    /** Blessings / warnings / directions lists (bible/<kind>.idx), sorted out by tools/build_bible.py. */
    private final Map<String, int[]> kinds = new HashMap<>();
    private String poolKey;
    private int[] pool;
    private final List<String> teBooks = new ArrayList<>();
    private final List<String> enBooks = new ArrayList<>();
    /** For each book, the global index of the first verse of each chapter, plus the end. */
    private final List<int[]> chapterStarts = new ArrayList<>();
    private final int[] bookStarts;

    private Verses(Context c) {
        assets = c.getAssets();
        try {
            teOffsets = readOffsets("bible/te.idx");
            enOffsets = readOffsets("bible/en.idx");
            selected = readOffsets("bible/selected.idx");
            for (String k : KINDS) kinds.put(k, readOffsets("bible/" + k + ".idx"));
            int start = 0;
            List<Integer> starts = new ArrayList<>();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(
                    assets.open("bible/books.tsv"), StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) {
                    if (line.isEmpty()) continue;
                    String[] parts = line.split("\t");
                    teBooks.add(parts[0]);
                    enBooks.add(parts[1]);
                    String[] counts = parts[2].split(",");
                    int[] cs = new int[counts.length + 1];
                    starts.add(start);
                    for (int k = 0; k < counts.length; k++) {
                        cs[k] = start;
                        start += Integer.parseInt(counts[k]);
                    }
                    cs[counts.length] = start;
                    chapterStarts.add(cs);
                }
            }
            bookStarts = new int[starts.size()];
            for (int k = 0; k < bookStarts.length; k++) bookStarts[k] = starts.get(k);
        } catch (IOException e) {
            throw new IllegalStateException("Bible data missing from the app", e);
        }
    }

    private int[] readOffsets(String path) throws IOException {
        List<Integer> list = new ArrayList<>();
        try (DataInputStream in = new DataInputStream(assets.open(path))) {
            while (true) {
                try {
                    list.add(in.readInt());
                } catch (java.io.EOFException end) {
                    break;
                }
            }
        }
        int[] out = new int[list.size()];
        for (int k = 0; k < out.length; k++) out[k] = list.get(k);
        return out;
    }

    private String readVerse(String path, int[] offsets, int i) {
        int from = offsets[i];
        int len = offsets[i + 1] - from - 1; // drop the trailing newline
        byte[] buf = new byte[len];
        try (InputStream in = assets.open(path, AssetManager.ACCESS_RANDOM)) {
            long toSkip = from;
            while (toSkip > 0) {
                long s = in.skip(toSkip);
                if (s <= 0) throw new IOException("skip failed");
                toSkip -= s;
            }
            int got = 0;
            while (got < len) {
                int r = in.read(buf, got, len - got);
                if (r < 0) throw new IOException("unexpected end of file");
                got += r;
            }
        } catch (IOException e) {
            return "";
        }
        return new String(buf, StandardCharsets.UTF_8);
    }

    /** Number of verses in the whole Bible. */
    public int count() { return teOffsets.length - 1; }

    /** Number of verses notifications choose from. */
    public int selectedCount() { return selected.length; }

    /** Number of verses of one kind (KIND_ALL = all complete verses). */
    public int kindCount(String kind) {
        if (KIND_ALL.equals(kind)) return selected.length;
        int[] k = kinds.get(kind);
        return k == null ? 0 : k.length;
    }

    /** A purely random verse from all complete verses. Any verse can come again. */
    public int random() {
        return selected.length > 0 ? selected[RANDOM.nextInt(selected.length)] : RANDOM.nextInt(count());
    }

    /**
     * A purely random verse from the ticked kinds (blessings, warnings, directions, in any
     * combination). KIND_ALL, or nothing ticked, means all complete verses. Repeats can happen.
     */
    public synchronized int random(Collection<String> chosen) {
        if (chosen == null || chosen.isEmpty() || chosen.contains(KIND_ALL)) return random();
        String key = String.join(",", new java.util.TreeSet<>(chosen));
        if (!key.equals(poolKey)) {
            Set<Integer> union = new LinkedHashSet<>();
            for (String k : chosen) {
                int[] list = kinds.get(k);
                if (list != null) for (int i : list) union.add(i);
            }
            pool = new int[union.size()];
            int n = 0;
            for (int i : union) pool[n++] = i;
            poolKey = key;
        }
        return pool.length > 0 ? pool[RANDOM.nextInt(pool.length)] : random();
    }

    /** Returns i if it is a valid verse number, otherwise a random verse. */
    public int valid(int i) { return i >= 0 && i < count() ? i : random(); }

    public String teluguText(int i) { return readVerse("bible/te.txt", teOffsets, i); }

    public String englishText(int i) { return readVerse("bible/en.txt", enOffsets, i); }

    private int bookOf(int i) {
        int lo = 0, hi = bookStarts.length - 1;
        while (lo < hi) {
            int mid = (lo + hi + 1) >>> 1;
            if (bookStarts[mid] <= i) lo = mid; else hi = mid - 1;
        }
        return lo;
    }

    /** "chapter:verse" of verse i. */
    private String chapterVerse(int i) {
        int[] cs = chapterStarts.get(bookOf(i));
        int ch = 0;
        while (cs[ch + 1] <= i) ch++;
        return (ch + 1) + ":" + (i - cs[ch] + 1);
    }

    public String teluguReference(int i) { return teBooks.get(bookOf(i)) + " " + chapterVerse(i); }

    public String englishReference(int i) { return enBooks.get(bookOf(i)) + " " + chapterVerse(i); }

    /** Notification title, e.g. "యోహాను 3:16 · John 3:16". */
    public String title(int i, String lang) {
        switch (lang) {
            case LANG_TELUGU: return teluguReference(i);
            case LANG_ENGLISH: return englishReference(i) + " (KJV)";
            default: return teluguReference(i) + " · " + englishReference(i);
        }
    }

    /** Verse text for the notification. */
    public String body(int i, String lang) {
        switch (lang) {
            case LANG_TELUGU: return teluguText(i);
            case LANG_ENGLISH: return englishText(i);
            default: return teluguText(i) + "\n\n" + englishText(i);
        }
    }

    /** Text used when sharing a verse. */
    public String shareText(int i, String lang) {
        String te = "\"" + teluguText(i) + "\"\n— " + teluguReference(i);
        String en = "\"" + englishText(i) + "\"\n— " + englishReference(i) + " (KJV)";
        switch (lang) {
            case LANG_TELUGU: return te;
            case LANG_ENGLISH: return en;
            default: return te + "\n\n" + en;
        }
    }
}
