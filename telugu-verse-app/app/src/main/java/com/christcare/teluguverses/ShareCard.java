package com.christcare.teluguverses;

import android.app.Activity;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Draws a verse as a shareable picture in the Bible Buddies website style
 * (sky, sun, parchment card with a dark outline, green meadow) with the
 * website name and address at the bottom, then opens the share sheet.
 */
public final class ShareCard {

    private ShareCard() {}

    public static final String SITE_NAME = "Bible Buddies";
    public static final String SITE_TAGLINE = "Learn • Play • Discover Jesus";
    public static final String SITE_URL = "christcaremarketingsolutions.github.io/Bible-Buddies";

    // Bible Buddies brand colours (css/style.css on the website)
    private static final int SKY = 0xFF4CB4E7;
    private static final int SKY_DEEP = 0xFF2E93C9;
    private static final int CLOUD = 0xFFEAF6FF;
    private static final int SUN = 0xFFFFC93C;
    private static final int SUN_DEEP = 0xFFF0A500;
    private static final int MEADOW = 0xFF63C67A;
    private static final int MEADOW_DEEP = 0xFF3FA857;
    private static final int GRAPE = 0xFF7C5CBF;
    private static final int PARCHMENT = 0xFFFFF6E5;
    private static final int INK = 0xFF41383B;
    private static final int INK_SOFT = 0xFF6E6266;

    private static final int W = 1080;
    private static final int PAD = 64;
    private static final int MAX_H = 1920;

    private static Typeface fredoka, fredokaBold, nunito, nunitoBold, telugu, teluguBold;

    private static void loadFonts(Context c) {
        if (fredoka != null) return;
        fredoka = font(c, "fonts/Fredoka.ttf", "'wght' 500");
        fredokaBold = font(c, "fonts/Fredoka.ttf", "'wght' 700");
        nunito = font(c, "fonts/Nunito.ttf", "'wght' 500");
        nunitoBold = font(c, "fonts/Nunito.ttf", "'wght' 800");
        // Bundled so the Telugu looks the same on every phone.
        telugu = font(c, "fonts/NotoSansTelugu.ttf", "'wght' 500");
        teluguBold = font(c, "fonts/NotoSansTelugu.ttf", "'wght' 700");
    }

    private static Typeface font(Context c, String path, String variation) {
        try {
            Typeface t = new Typeface.Builder(c.getAssets(), path)
                    .setFontVariationSettings(variation).build();
            return t != null ? t : Typeface.DEFAULT;
        } catch (RuntimeException e) {
            return Typeface.DEFAULT;
        }
    }

    private static StaticLayout layout(CharSequence text, TextPaint p, int width, Layout.Alignment align,
                                       float spacing) {
        return StaticLayout.Builder.obtain(text, 0, text.length(), p, width)
                .setAlignment(align)
                .setLineSpacing(spacing, 1f)
                .setIncludePad(false)
                .build();
    }

    /** Renders verse {@code i} in the chosen language as a Bible Buddies picture. */
    public static Bitmap render(Context c, int i, String lang) {
        loadFonts(c);
        Verses bible = Verses.get(c);
        boolean te = !Verses.LANG_ENGLISH.equals(lang);
        boolean en = !Verses.LANG_TELUGU.equals(lang);
        String teText = te ? "“" + bible.teluguText(i) + "”" : "";
        String enText = en ? "“" + bible.englishText(i) + "”" : "";
        String teRef = "— " + bible.teluguReference(i);
        String enRef = "— " + bible.englishReference(i) + " (KJV)";

        Bitmap logo = BitmapFactory.decodeResource(c.getResources(), R.drawable.bb_logo);
        int logoW = 600;
        int logoH = logo.getHeight() * logoW / logo.getWidth();
        int top = PAD / 2 + logoH + 16;   // card starts below the logo
        int footerH = 330;
        int cardPad = 56;
        int textW = W - 2 * PAD - 2 * cardPad;

        // Fit the verse: shrink the text until the picture is no taller than 1080 x 1920.
        float size = 54f;
        StaticLayout teL = null, enL = null, teRefL = null, enRefL = null;
        int cardH = 0;
        TextPaint teP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        TextPaint enP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        TextPaint refP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        TextPaint teRefP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        teP.setColor(INK);
        teP.setTypeface(telugu);
        teRefP.setColor(GRAPE);
        teRefP.setTypeface(teluguBold);
        enP.setColor(INK);
        enP.setTypeface(nunito);
        refP.setColor(GRAPE);
        refP.setTypeface(fredokaBold);
        while (true) {
            teP.setTextSize(size);
            enP.setTextSize(size * 0.9f);
            refP.setTextSize(Math.max(30f, size * 0.72f));
            teRefP.setTextSize(Math.max(28f, size * 0.66f));
            cardH = 2 * cardPad;
            if (te) {
                teL = layout(teText, teP, textW, Layout.Alignment.ALIGN_NORMAL, size * 0.35f);
                teRefL = layout(teRef, teRefP, textW, Layout.Alignment.ALIGN_OPPOSITE, 0);
                cardH += teL.getHeight() + 20 + teRefL.getHeight();
            }
            if (te && en) cardH += 80; // divider
            if (en) {
                enL = layout(enText, enP, textW, Layout.Alignment.ALIGN_NORMAL, size * 0.25f);
                enRefL = layout(enRef, refP, textW, Layout.Alignment.ALIGN_OPPOSITE, 0);
                cardH += enL.getHeight() + 20 + enRefL.getHeight();
            }
            int total = top + cardH + 60 + footerH;
            if (total <= MAX_H || size <= 24f) break;
            size -= 2f;
        }
        int H = Math.max(W, top + cardH + 60 + footerH);

        Bitmap bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        // Sky
        p.setShader(new LinearGradient(0, 0, 0, H, new int[]{SKY, 0xFF9AD6F3, CLOUD},
                new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        cv.drawRect(0, 0, W, H, p);
        p.setShader(null);

        // Sun with rays (top right) and soft clouds (top left)
        float sx = W - 120, sy = 130;
        p.setColor(0x55FFC93C);
        cv.drawCircle(sx, sy, 130, p);
        p.setStrokeWidth(12);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(SUN);
        for (int k = 0; k < 12; k++) {
            double a = Math.PI * 2 * k / 12;
            cv.drawLine((float) (sx + Math.cos(a) * 105), (float) (sy + Math.sin(a) * 105),
                    (float) (sx + Math.cos(a) * 140), (float) (sy + Math.sin(a) * 140), p);
        }
        p.setColor(SUN);
        cv.drawCircle(sx, sy, 85, p);
        p.setColor(Color.WHITE);
        p.setAlpha(230);
        cloud(cv, p, 150, 120, 1f);
        p.setAlpha(255);

        // Logo
        cv.drawBitmap(logo, null, new RectF((W - logoW) / 2f, PAD / 2f,
                (W + logoW) / 2f, PAD / 2f + logoH), new Paint(Paint.FILTER_BITMAP_FLAG));

        // Parchment card with a chunky dark outline and offset shadow (like the website cards)
        RectF card = new RectF(PAD, top, W - PAD, top + cardH);
        p.setColor(0x26000000);
        cv.drawRoundRect(new RectF(card.left, card.top + 14, card.right, card.bottom + 14), 44, 44, p);
        p.setColor(PARCHMENT);
        cv.drawRoundRect(card, 44, 44, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(7);
        p.setColor(INK);
        cv.drawRoundRect(card, 44, 44, p);
        p.setStyle(Paint.Style.FILL);

        float y = card.top + cardPad;
        float x = card.left + cardPad;
        if (te) {
            y = drawLayout(cv, teL, x, y) + 20;
            y = drawLayout(cv, teRefL, x, y);
        }
        if (te && en) {
            Paint dash = new Paint(Paint.ANTI_ALIAS_FLAG);
            dash.setColor(SUN_DEEP);
            dash.setStrokeWidth(6);
            dash.setStrokeCap(Paint.Cap.ROUND);
            dash.setPathEffect(new DashPathEffect(new float[]{18, 18}, 0));
            cv.drawLine(x, y + 40, card.right - cardPad, y + 40, dash);
            y += 80;
        }
        if (en) {
            y = drawLayout(cv, enL, x, y) + 20;
            drawLayout(cv, enRefL, x, y);
        }

        // Meadow footer: two rolling hills
        float gTop = H - footerH;
        Path back = new Path();
        back.moveTo(0, gTop + 40);
        back.cubicTo(W * 0.3f, gTop - 30, W * 0.6f, gTop + 70, W, gTop + 10);
        back.lineTo(W, H);
        back.lineTo(0, H);
        back.close();
        p.setColor(MEADOW);
        cv.drawPath(back, p);
        Path front = new Path();
        front.moveTo(0, gTop + 110);
        front.cubicTo(W * 0.35f, gTop + 60, W * 0.65f, gTop + 140, W, gTop + 90);
        front.lineTo(W, H);
        front.lineTo(0, H);
        front.close();
        p.setColor(MEADOW_DEEP);
        cv.drawPath(front, p);

        // Website name and address
        TextPaint name = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        name.setTypeface(fredokaBold);
        name.setTextSize(64);
        name.setTextAlign(Paint.Align.CENTER);
        float nameY = gTop + 180;
        name.setStyle(Paint.Style.STROKE);
        name.setStrokeWidth(10);
        name.setStrokeJoin(Paint.Join.ROUND);
        name.setColor(INK);
        cv.drawText("✝ " + SITE_NAME, W / 2f, nameY, name);
        name.setStyle(Paint.Style.FILL);
        name.setColor(SUN);
        cv.drawText("✝ " + SITE_NAME, W / 2f, nameY, name);

        TextPaint url = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        url.setTypeface(nunitoBold);
        url.setTextSize(36);
        url.setColor(Color.WHITE);
        url.setTextAlign(Paint.Align.CENTER);
        while (url.measureText(SITE_URL) > W - 2 * PAD - 56 && url.getTextSize() > 20) {
            url.setTextSize(url.getTextSize() - 1);
        }
        // Pill behind the address so it reads clearly
        float uw = url.measureText(SITE_URL) + 56;
        float uy = nameY + 82;
        p.setColor(SKY_DEEP);
        cv.drawRoundRect(new RectF((W - uw) / 2f, uy - 44, (W + uw) / 2f, uy + 16), 30, 30, p);
        cv.drawText(SITE_URL, W / 2f, uy, url);

        return bmp;
    }

    private static float drawLayout(Canvas cv, StaticLayout l, float x, float y) {
        cv.save();
        cv.translate(x, y);
        l.draw(cv);
        cv.restore();
        return y + l.getHeight();
    }

    private static void cloud(Canvas cv, Paint p, float cx, float cy, float s) {
        cv.drawCircle(cx - 50 * s, cy + 10 * s, 38 * s, p);
        cv.drawCircle(cx, cy - 10 * s, 52 * s, p);
        cv.drawCircle(cx + 55 * s, cy + 8 * s, 40 * s, p);
        cv.drawRoundRect(new RectF(cx - 88 * s, cy + 5 * s, cx + 95 * s, cy + 48 * s), 22 * s, 22 * s, p);
    }

    /** Renders the card and opens the Android share sheet with the picture and the verse text. */
    public static void share(Activity a, int i, String lang) {
        try {
            Bitmap bmp = render(a, i, lang);
            File dir = new File(a.getCacheDir(), CardProvider.DIR);
            if (!dir.exists() && !dir.mkdirs()) throw new IOException("no cache dir");
            File f = new File(dir, CardProvider.FILE);
            try (FileOutputStream out = new FileOutputStream(f)) {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
            }
            bmp.recycle();

            Uri uri = CardProvider.uri(a);
            String text = Verses.get(a).shareText(i, lang)
                    + "\n\n" + SITE_NAME + " – " + SITE_TAGLINE + "\nhttps://" + SITE_URL + "/";
            Intent send = new Intent(Intent.ACTION_SEND)
                    .setType("image/png")
                    .putExtra(Intent.EXTRA_STREAM, uri)
                    .putExtra(Intent.EXTRA_TEXT, text)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            send.setClipData(ClipData.newRawUri("verse", uri));
            Intent chooser = Intent.createChooser(send, "వాక్యము పంచుకోండి / Share verse");
            chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            a.startActivity(chooser);
        } catch (IOException | RuntimeException e) {
            Toast.makeText(a, "Could not create the picture", Toast.LENGTH_SHORT).show();
        }
    }
}
