/* =====================================================================
   BIBLE BUDDIES — contact form mailer (Google Apps Script)

   Runs inside YOUR Google account and sends email from YOUR Gmail:
     1. a notification to you with the visitor's message (Reply goes to them)
     2. a short "we got your message" confirmation to the visitor

   Children's privacy (COPPA, see privacy.html on the site):
     - the form is for grown-ups only; messages without the grown-up tick are refused
     - every message is labelled "Contact form" and deleted after 30 days by
       deleteOldMessages(). Run setupCleanup() ONCE to switch that on (SETUP.md).
     - the confirmation has no links and no invitations, and nobody is ever
       added to a mailing list

   This file is NOT used by the website directly. Copy it into a Google
   Apps Script project and deploy it as a Web app — see
   google-apps-script/SETUP.md for the step-by-step guide.
   ===================================================================== */

/* ---------- SETTINGS (edit these) ---------- */
const OWNER_EMAIL = "biblebuddiesworld@gmail.com";   // where messages are sent
const SENDER_NAME = "Bible Buddies";                    // name shown as the sender
const SITE_URL    = "https://christcaremarketingsolutions.github.io/Bible-Buddies/"; // your live site, ending in /
const MAX_SUBMISSIONS_PER_DAY = 40;   // each one sends 2 emails; free Gmail allows ~100 emails/day
const KEEP_DAYS   = 30;               // contact messages are deleted after this many days
const LABEL_NAME  = "Contact form";   // Gmail label put on every contact-form message

/* Confirmation sent to the visitor. {name} becomes their name.
   Plain text with no links on purpose: it only confirms the message arrived
   (no invitations to come back, no mailing lists) and plain mails stay out of Spam. */
const WELCOME_SUBJECT = "We got your message, {name}";
const WELCOME_TEXT =
`Hi {name},

Thank you for writing to Bible Buddies. Your message has reached us, and we will reply to you personally as soon as we can.

We use your name, email address and message only to answer you. We never share them or add you to any mailing list, and we delete them within 30 days.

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

    // the form is for grown-ups only (children's privacy rules)
    if (data.adult !== true) {
      return reply_(false, "This form is for grown-ups. Kids, please ask a parent, guardian or teacher to write to us for you.");
    }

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

    // 1. notification to you (labelled so it can be deleted after KEEP_DAYS)
    const subject = "Bible Buddies message from " + name;
    GmailApp.sendEmail(OWNER_EMAIL, subject,
      "Name: " + name + "\nEmail: " + email + "\n\n" + message, {
        name: SENDER_NAME + " Website",
        replyTo: email,
        htmlBody:
          "<p><b>Name:</b> " + esc_(name) + "<br><b>Email:</b> " + esc_(email) + "</p>" +
          "<p style='white-space:pre-wrap'>" + esc_(message) + "</p>" +
          "<p style='color:#777;font-size:12px'>Sent from the Bible Buddies contact form. Press Reply to answer " + esc_(name) + ". " +
          "This message is deleted automatically after " + KEEP_DAYS + " days. Do not copy the address anywhere else.</p>"
      });

    // 2. confirmation to the visitor (plain text only — see the note at WELCOME_SUBJECT)
    GmailApp.sendEmail(email, fill_(WELCOME_SUBJECT, name), fill_(WELCOME_TEXT, name), {
      name: SENDER_NAME,
      replyTo: OWNER_EMAIL
    });
    labelRecent_(subject, fill_(WELCOME_SUBJECT, name));

    return reply_(true);
  } catch (err) {
    console.error(err);
    return reply_(false, "Sorry, something went wrong. Please try again later.");
  }
}

/* ---------- 30-day deletion (COPPA data retention) ---------- */

/* Run this ONCE by hand (Run ▶ in the Apps Script editor). It makes
   deleteOldMessages() run by itself every day. */
function setupCleanup() {
  ScriptApp.getProjectTriggers()
    .filter(t => t.getHandlerFunction() === "deleteOldMessages")
    .forEach(t => ScriptApp.deleteTrigger(t));
  ScriptApp.newTrigger("deleteOldMessages").timeBased().everyDays(1).atHour(3).create();
  label_();
  deleteOldMessages();
}

/* Moves contact-form conversations older than KEEP_DAYS to the Bin. That
   includes your own replies in the same conversation and the confirmations
   sent to visitors. Gmail empties the Bin for good within 30 more days. */
function deleteOldMessages() {
  const queries = [
    'label:"' + LABEL_NAME + '" older_than:' + KEEP_DAYS + 'd',
    'in:sent subject:"We got your message" older_than:' + KEEP_DAYS + 'd',
    'subject:"Bible Buddies message from" older_than:' + KEEP_DAYS + 'd'
  ];
  queries.forEach(q => {
    let threads;
    do {
      threads = GmailApp.search(q, 0, 100);
      threads.forEach(t => t.moveToTrash());
    } while (threads.length === 100);
  });
}

function label_() {
  return GmailApp.getUserLabelByName(LABEL_NAME) || GmailApp.createLabel(LABEL_NAME);
}

/* Labels the two emails just sent so deleteOldMessages() finds them. */
function labelRecent_(ownerSubject, visitorSubject) {
  try {
    const label = label_();
    [ownerSubject, visitorSubject].forEach(subj => {
      GmailApp.search('subject:"' + subj.replace(/"/g, "") + '" newer_than:1d', 0, 5).forEach(t => t.addLabel(label));
    });
  } catch (e) { console.error(e); }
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
