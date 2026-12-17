/* =====================================================================
   BIBLE BUDDIES — contact form mailer (Google Apps Script)

   Runs inside YOUR Google account and sends email from YOUR Gmail:
     1. a notification to you with the visitor's message (Reply goes to them)
     2. a welcome email to the visitor

   This file is NOT used by the website directly. Copy it into a Google
   Apps Script project and deploy it as a Web app — see
   google-apps-script/SETUP.md for the step-by-step guide.
   ===================================================================== */

/* ---------- SETTINGS (edit these) ---------- */
const OWNER_EMAIL = "biblebuddiesworld@gmail.com";   // where messages are sent
const SENDER_NAME = "Bible Buddies";                    // name shown as the sender
const SITE_URL    = "https://christcaremarketingsolutions.github.io/Bible-Buddies/"; // your live site, ending in /
const MAX_SUBMISSIONS_PER_DAY = 40;   // each one sends 2 emails; free Gmail allows ~100 emails/day

/* Welcome email sent to the visitor. {name} becomes their name, {site} the site address.
   Kept short, plain text, one link and a personal tone on purpose: automatic
   mails with coloured buttons and many links tend to land in Spam. */
const WELCOME_SUBJECT = "We got your message, {name}";
const WELCOME_TEXT =
`Hi {name},

Thank you for writing to Bible Buddies. Your message has reached us, and we will reply to you personally as soon as we can.

If you'd like to explore while you wait, our Bible stories, games and colouring pages are here:
{site}

"Let the little children come to me." (Matthew 19:14)

God bless,
The Bible Buddies Team`;

/* ---------- web app entry points ---------- */
function doGet() {
  return ContentService.createTextOutput("Bible Buddies contact form is running.");
}

function doPost(e) {
  try {
    const data = JSON.parse((e && e.postData && e.postData.contents) || "{}");

    // spam trap: real people never fill this hidden field — pretend success
    if (data._honey) return reply_(true);

    const name    = cleanName_(data.name);
    const email   = String(data.email || "").trim().slice(0, 200);
    const message = String(data.message || "").trim().slice(0, 5000);
    if (!name || !message || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      return reply_(false, "Please fill in your name, a valid email and a message.");
    }

    // limits: one message per email address per minute, and a daily cap
    const cache = CacheService.getScriptCache();
    const key = "sent:" + email.toLowerCase();
    if (cache.get(key)) return reply_(false, "Please wait a minute before sending another message.");
    if (!countToday_()) return reply_(false, "We've had lots of messages today. Please try again tomorrow.");
    cache.put(key, "1", 60);

    // 1. notification to you
    GmailApp.sendEmail(OWNER_EMAIL, "Bible Buddies message from " + name,
      "Name: " + name + "\nEmail: " + email + "\n\n" + message, {
        name: SENDER_NAME + " Website",
        replyTo: email,
        htmlBody:
          "<p><b>Name:</b> " + esc_(name) + "<br><b>Email:</b> " + esc_(email) + "</p>" +
          "<p style='white-space:pre-wrap'>" + esc_(message) + "</p>" +
          "<p style='color:#777;font-size:12px'>Sent from the Bible Buddies contact form. Press Reply to answer " + esc_(name) + ".</p>"
      });

    // 2. welcome email to the visitor (plain text only — see the note at WELCOME_SUBJECT)
    GmailApp.sendEmail(email, fill_(WELCOME_SUBJECT, name), fill_(WELCOME_TEXT, name), {
      name: SENDER_NAME,
      replyTo: OWNER_EMAIL
    });

    return reply_(true);
  } catch (err) {
    console.error(err);
    return reply_(false, "Sorry, something went wrong. Please try again later.");
  }
}

/* ---------- helpers ---------- */
function reply_(success, message) {
  return ContentService.createTextOutput(JSON.stringify({ success: success, message: message || "" }))
    .setMimeType(ContentService.MimeType.JSON);
}

/* Names go into emails sent from your Gmail, so keep them short and plain:
   no links or web addresses (stops spammers using the form to send links). */
function cleanName_(raw) {
  let n = String(raw || "").replace(/[\r\n\t<>]/g, " ").replace(/\s+/g, " ").trim().slice(0, 60);
  if (/https?:|www\.|\.[a-z]{2,}\//i.test(n)) n = "friend";
  return n;
}

function fill_(template, name) {
  return template.split("{name}").join(name).split("{site}").join(SITE_URL);
}

function esc_(s) {
  return String(s).replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
}

/* Counts today's submissions; returns false once the daily cap is reached. */
function countToday_() {
  const lock = LockService.getScriptLock();
  lock.waitLock(5000);
  try {
    const props = PropertiesService.getScriptProperties();
    const today = Utilities.formatDate(new Date(), Session.getScriptTimeZone(), "yyyy-MM-dd");
    const n = props.getProperty("day") === today ? Number(props.getProperty("count") || 0) : 0;
    if (n >= MAX_SUBMISSIONS_PER_DAY) return false;
    props.setProperties({ day: today, count: String(n + 1) });
    return true;
  } finally {
    lock.releaseLock();
  }
}
