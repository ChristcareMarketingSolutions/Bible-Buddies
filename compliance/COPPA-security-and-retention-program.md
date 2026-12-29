# Bible Buddies: Children's Privacy Programme

The written programme required by the US COPPA Rule as amended in 2025:

- 16 CFR 312.8(b): written information security programme
- 16 CFR 312.10: written data retention policy

The public summary of this programme is on the site at `privacy.html`. Review it
**at least once a year**, and again whenever the site starts collecting
anything new.

| Item | Value |
|---|---|
| Responsible person (security coordinator) | _[write the name of the team member responsible]_ |
| Last reviewed | 29 December 2026 |
| Next review due | 29 December 2027 |

## 1. What the site collects

| Data | From | Where it goes | Kept for |
|---|---|---|---|
| Personal information from children | Nobody | It is not collected | Not applicable |
| Name, email and message (contact form, grown-ups only, 18+ tick required) | Parents and teachers | Gmail `biblebuddiesworld@gmail.com` via our own Apps Script | 30 days, then the Bin (auto-emptied within 30 more days) |
| Page-view totals | All visitors | GoatCounter (no cookies, no IP storage) | Totals only |
| Stars, progress, drawings, language | The child's own browser | Stays on the device (localStorage) | Until the family clears it |

**Rules for the team**

- Never add a form, login, upload, comment box, chat or "type your name"
  feature for children without first updating this programme and the
  Privacy Policy. Any such feature must first get verifiable parental consent.
- Never copy a contact-form email address into a mailing list, spreadsheet
  or other tool.
- If a child writes to us:
  - reply at most once, and only if a reply is needed, asking them to have
    a grown-up write instead;
  - never contact the child again;
  - delete the message the same day.
- Never add advertising, tracking pixels or analytics other than GoatCounter.
  If ads are ever considered, only contextual ads are allowed, never
  personalised ones, and both documents must be updated first.
- Embed nothing from other companies except:
  - YouTube videos marked **Made for kids**, played through
    `youtube-nocookie.com` and loaded only when Play is pressed;
  - GoatCounter.

  Fonts, pictures and storybooks are hosted on our own site.

## 2. Safeguards

1. **Accounts:** two-step verification ON for:
   - the Gmail account `biblebuddiesworld@gmail.com`;
   - every GitHub account that can change the site;
   - the GoatCounter account.
2. **Access:** only the responsible person and named team members can open
   the Gmail inbox and the Apps Script project. Review that list every year.
3. **Automatic deletion:** the Apps Script trigger `deleteOldMessages` runs
   every day. Check it in Apps Script, under Triggers, every 3 months.
4. **Spam protection:** the contact form has a hidden trap field, a
   one-message-per-minute limit per email address, and a 40-a-day cap.
5. **Release check:** before publishing a change, search the site for:
   - new `<input>` or `<form>` elements;
   - new outside web addresses (`http`) in pages and scripts.
6. **YouTube:** every video and Short on the channel is set to
   **Made for kids** in YouTube Studio (Content, then Audience).

## 3. Yearly risk review (fill in each year)

| Year | Risks found | Changes made | Reviewed by |
|---|---|---|---|
| 2026 | Contact form open to children; messages kept forever; Google Fonts, Google Drive and YouTube images loaded on page view; no privacy notice | Grown-ups-only form with 18+ tick, 30-day deletion, fonts and pictures self-hosted, Drive and Shorts removed, Privacy Policy published | |

## 4. Service providers (written assurances, 312.8(c))

These providers process data only to run our service. Keep a link to each
provider's terms or data-processing terms with this file.

- **Google (Gmail, Apps Script):** Google Workspace / Google Terms of Service and Privacy Policy
- **GoatCounter:** goatcounter.com privacy policy (no personal data, no cookies)
- **GitHub Pages (hosting):** GitHub Privacy Statement
- **YouTube (video playback only, Made for kids):** YouTube Terms of Service
