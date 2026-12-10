/* =====================================================================
   BIBLE BUDDIES — reels.js
   "Check out our latest Short Bible Story": the newest Shorts from our YouTube channel.
   The list lives in js/latest-reels.json, which a GitHub robot refreshes
   every few hours (.github/workflows/latest-reels.yml), so a new reel shows
   up here by itself. Reels play in a frame on our own page.

   Put a box on a page with:
     <div data-reels="feature"></div>   newest reel big, the next 3 beside it
     <div data-reels="row"></div>       a row of the newest reels
   The section around it (data-reels-section) stays hidden until reels load.
   ===================================================================== */
(function () {
  const boxes = document.querySelectorAll("[data-reels]");
  if (!boxes.length) return;
  const base = typeof BB_BASE !== "undefined" ? BB_BASE : "";
  const esc = t => String(t).replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
  const thumb = id => `https://i.ytimg.com/vi/${id}/oardefault.jpg`;      // tall Shorts picture (not made for every reel)
  const thumbWide = id => `https://i.ytimg.com/vi/${id}/sddefault.jpg`;   // wide picture with the tall frame in the middle
  // YouTube answers a missing picture with a small grey 120×90 image instead of an error, so check the size too
  window.bbReelThumb = img => { if (img.naturalWidth > 120 || img.dataset.wide) return; img.dataset.wide = 1; img.src = thumbWide(img.dataset.id); };
  const watchUrl = id => `https://www.youtube.com/shorts/${id}`;
  let channel = "";

  /* ---------- the player (made once, shared by every box on the page) ---------- */
  let modal, frame, titleEl, lastFocus;
  function makeModal() {
    modal = document.createElement("div");
    modal.className = "modal reel-modal"; modal.id = "reel-modal";
    modal.setAttribute("role", "dialog"); modal.setAttribute("aria-modal", "true"); modal.setAttribute("aria-labelledby", "reel-title");
    modal.innerHTML = `<div class="modal-box reel-box">
        <button class="modal-close" aria-label="Close story">✕</button>
        <div class="reel-frame"><div class="vs-shield" aria-hidden="true"></div></div>
        <h2 id="reel-title" class="reel-title"></h2>
        <div class="reel-actions">
          <button type="button" class="btn btn-ghost btn-sm" data-reel-share>📤 Share</button>
          <a class="btn btn-coral btn-sm" data-reel-sub target="_blank" rel="noopener">▶ Subscribe</a>
        </div>
        <p class="reel-yt">Not playing? <a data-reel-yt target="_blank" rel="noopener">Watch it on YouTube</a></p>
      </div>`;
    document.body.append(modal);
    frame = modal.querySelector(".reel-frame"); titleEl = modal.querySelector(".reel-title");
    modal.querySelector(".modal-close").addEventListener("click", close);
    modal.addEventListener("click", e => { if (e.target === modal) close(); });
    document.addEventListener("keydown", e => { if (e.key === "Escape" && modal.classList.contains("open")) close(); });
  }
  function open(r) {
    if (!modal) makeModal();
    lastFocus = document.activeElement;
    titleEl.textContent = r.title;
    modal.querySelector("[data-reel-sub]").href = channel + "?sub_confirmation=1";
    modal.querySelector("[data-reel-yt]").href = watchUrl(r.id);
    modal.querySelector("[data-reel-share]").onclick = () =>
      bbShare({ url: watchUrl(r.id), title: r.title, text: "Watch this Short Bible Story from Bible Buddies: " + r.title });
    frame.querySelectorAll("iframe").forEach(f => f.remove());
    const f = document.createElement("iframe");
    f.src = bbVideo(watchUrl(r.id)).embed; f.title = r.title + " (video)";
    f.referrerPolicy = "strict-origin-when-cross-origin";   // YouTube refuses to play an embed that doesn't say which site it is on
    f.allow = "autoplay; fullscreen; picture-in-picture; encrypted-media"; f.setAttribute("allowfullscreen", "");
    frame.prepend(f);
    if (typeof bbStopSpeaking === "function") bbStopSpeaking();
    modal.classList.add("open");
    modal.querySelector(".modal-close").focus();
  }
  function close() {
    modal.classList.remove("open");
    frame.querySelectorAll("iframe").forEach(f => f.remove());   // stops the reel
    if (lastFocus) lastFocus.focus();
  }

  /* ---------- the cards ---------- */
  function card(r, big) {
    return `<button type="button" class="reel-card${big ? " reel-big" : ""}" data-reel="${esc(r.id)}">
        <span class="reel-thumb"><img src="${thumb(r.id)}" alt="" loading="lazy" data-id="${esc(r.id)}" onload="bbReelThumb(this)" onerror="bbReelThumb(this)">
          <span class="reel-play" aria-hidden="true">▶</span>${big ? '<span class="reel-new">NEW</span>' : ""}</span>
        <span class="reel-name">${esc(r.title)}</span>
      </button>`;
  }
  function draw(box, reels) {
    const mode = box.getAttribute("data-reels");
    const sub = `<a class="btn btn-coral reel-sub" href="${esc(channel)}?sub_confirmation=1" target="_blank" rel="noopener">▶ Subscribe to our YouTube channel</a>`;
    if (mode === "feature") {
      const [first, ...rest] = reels;
      box.innerHTML = `<div class="reel-feature">
          <div class="reel-lead">${card(first, true)}</div>
          <div class="reel-side">
            <p class="reel-kicker">🎬 Check out our latest Short Bible Story!</p>
            <p class="reel-lead-title">${esc(first.title)}</p>
            ${rest.length ? `<div class="reel-more">${rest.slice(0, 3).map(r => card(r)).join("")}</div>` : ""}
            ${sub}
          </div>
        </div>`;
    } else {
      box.innerHTML = `<div class="reel-row">${reels.slice(0, 6).map((r, i) => card(r, i === 0)).join("")}</div><div class="center">${sub}</div>`;
    }
    box.querySelectorAll("[data-reel]").forEach(b => b.addEventListener("click", () => open(reels.find(r => r.id === b.dataset.reel))));
    const sec = box.closest("[data-reels-section]"); if (sec) sec.hidden = false;
  }

  fetch(base + "js/latest-reels.json", { cache: "no-cache" })
    .then(r => r.ok ? r.json() : null)
    .then(d => {
      if (!d || !Array.isArray(d.reels) || !d.reels.length) return;
      channel = d.channel;
      boxes.forEach(b => draw(b, d.reels));
    })
    .catch(() => {});   // no reels (offline): the section simply stays hidden
})();
