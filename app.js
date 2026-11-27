/* =========================================================================
   MIO · LÓGICA DE LA PÁGINA
   Lee los datos de data.js y pinta apps, notas, filtros, temas y contacto.
   ========================================================================= */

(function () {
  "use strict";

  const D = window.MIO_DATA || {};
  const apps = Array.isArray(D.apps) ? D.apps : [];
  const notes = Array.isArray(D.notes) ? D.notes : [];
  const socials = Array.isArray(D.socials) ? D.socials : [];

  const $ = (selector, root) => (root || document).querySelector(selector);
  const $$ = (selector, root) => Array.from((root || document).querySelectorAll(selector));

  function esc(value) {
    return String(value == null ? "" : value)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function slug(value) {
    return String(value || "")
      .toLowerCase()
      .normalize("NFD")
      .replace(/[\u0300-\u036f]/g, "")
      .replace(/[^a-z0-9]+/g, "-")
      .replace(/^-|-$/g, "");
  }

  /* ---------- Temas ---------- */
  const THEMES = ["light", "color", "dark"];
  const THEME_COLORS = { light: "#fafaf8", color: "#f7f5ff", dark: "#080c12" };
  const storage = {
    get(key) { try { return localStorage.getItem(key); } catch (e) { return null; } },
    set(key, value) { try { localStorage.setItem(key, value); } catch (e) { /* modo privado */ } }
  };

  function setTheme(theme) {
    if (THEMES.indexOf(theme) === -1) theme = "color";
    document.documentElement.setAttribute("data-theme", theme);
    const meta = $('meta[name="theme-color"]');
    if (meta) meta.setAttribute("content", THEME_COLORS[theme]);
    $$("[data-theme-value]").forEach(function (btn) {
      btn.setAttribute("aria-pressed", String(btn.dataset.themeValue === theme));
    });
    storage.set("mio:theme", theme);
  }

  $$("[data-theme-value]").forEach(function (btn) {
    btn.addEventListener("click", function () { setTheme(btn.dataset.themeValue); });
  });
  setTheme(storage.get("mio:theme") || "color");

  /* ---------- Animaciones al hacer scroll ---------- */
  let observer = null;
  if ("IntersectionObserver" in window) {
    observer = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) {
        if (entry.isIntersecting) {
          entry.target.classList.add("is-visible");
          observer.unobserve(entry.target);
        }
      });
    }, { threshold: 0.08, rootMargin: "0px 0px -40px 0px" });
  }
  function observeReveals() {
    $$(".reveal:not(.is-visible)").forEach(function (el) {
      if (observer) observer.observe(el);
      else el.classList.add("is-visible");
    });
  }

  /* ---------- Textos y cifras ---------- */
  if (D.lead) $("#heroLead").textContent = D.lead;
  if (D.about) $("#aboutText").textContent = D.about;
  if (D.email) {
    const mail = "mailto:" + D.email;
    $("#emailLink").textContent = D.email;
    $("#emailLink").setAttribute("href", mail);
  }
  $("#statApps").textContent = apps.length;
  $("#statNotes").textContent = notes.length;
  const year = String(new Date().getFullYear());
  $("#heroYear").textContent = year;
  $("#footerYear").textContent = year;

  /* ---------- Apps y filtros ---------- */
  const grid = $("#appsGrid");
  const filters = $("#appFilters");
  const categories = ["Todas"];
  apps.forEach(function (app) {
    const cat = app.category || "Otros";
    if (categories.indexOf(cat) === -1) categories.push(cat);
  });

  filters.innerHTML = categories.map(function (cat, index) {
    return '<button type="button" data-filter="' + esc(cat) + '" aria-pressed="' + (index === 0) + '">' + esc(cat) + "</button>";
  }).join("");

  function renderApps(filter) {
    const list = (!filter || filter === "Todas")
      ? apps
      : apps.filter(function (app) { return (app.category || "Otros") === filter; });

    if (!list.length) {
      grid.innerHTML = '<p style="color:var(--muted)">Todavía no hay apps en esta categoría.</p>';
      return;
    }

    grid.innerHTML = list.map(function (app) {
      const tags = (app.tags || []).map(function (tag) {
        return "<span>" + esc(tag) + "</span>";
      }).join("");
      const status = app.status || "Idea";
      const link = app.url
        ? '<a class="link-arrow" href="' + esc(app.url) + '" target="_blank" rel="noopener noreferrer">Ver app →</a>'
        : '<span class="soon">Próximamente</span>';

      return [
        '<article class="app-card reveal">',
        '<div class="app-top">',
        '<div class="app-icon">' + esc(app.emoji || "◈") + "</div>",
        '<span class="status status-' + slug(status) + '">' + esc(status) + "</span>",
        "</div>",
        "<h3>" + esc(app.name) + "</h3>",
        "<p>" + esc(app.description) + "</p>",
        '<div class="tags">' + tags + "</div>",
        '<div class="app-foot"><span>' + esc(app.category || "App") + "</span>" + link + "</div>",
        "</article>"
      ].join("");
    }).join("");
    observeReveals();
  }

  filters.addEventListener("click", function (event) {
    const btn = event.target.closest("button[data-filter]");
    if (!btn) return;
    $$("button[data-filter]", filters).forEach(function (b) {
      b.setAttribute("aria-pressed", String(b === btn));
    });
    renderApps(btn.dataset.filter);
  });
  renderApps("Todas");

  /* ---------- Bitácora ---------- */
  const notesGrid = $("#notesGrid");
  if (notes.length) {
    notesGrid.innerHTML = notes.map(function (note) {
      const date = String(note.date || "");
      const readable = date
        ? new Date(date + "T12:00:00").toLocaleDateString("es-ES", { day: "numeric", month: "short", year: "numeric" })
        : "";
      const link = note.url
        ? '<a class="note-link" href="' + esc(note.url) + '" target="_blank" rel="noopener noreferrer">Leer nota →</a>'
        : '<span class="note-link" style="opacity:.5">Nota interna</span>';
      return [
        '<article class="note-card reveal">',
        '<div class="note-meta"><span class="note-tag">' + esc(note.tag || "Nota") + "</span><span>" + esc(readable) + "</span></div>",
        "<h3>" + esc(note.title) + "</h3>",
        "<p>" + esc(note.excerpt) + "</p>",
        link,
        "</article>"
      ].join("");
    }).join("");
  } else {
    notesGrid.innerHTML = '<p style="color:var(--muted)">Pronto publicaré las primeras notas.</p>';
  }

  /* ---------- Redes sociales ---------- */
  $("#socials").innerHTML = socials.map(function (item) {
    const empty = !item.url;
    const safe = esc(item.label || "Enlace");
    return empty
      ? '<span class="is-empty">' + safe + " · pronto</span>"
      : '<a href="' + esc(item.url) + '" target="_blank" rel="noopener noreferrer">' + safe + " ↗</a>";
  }).join("");

  /* ---------- Menú móvil ---------- */
  const navToggle = $("#navToggle");
  const navLinks = $("#navLinks");
  navToggle.addEventListener("click", function () {
    const open = navLinks.classList.toggle("is-open");
    navToggle.setAttribute("aria-expanded", String(open));
  });
  $$("a", navLinks).forEach(function (link) {
    link.addEventListener("click", function () {
      navLinks.classList.remove("is-open");
      navToggle.setAttribute("aria-expanded", "false");
    });
  });

  /* ---------- Copiar correo ---------- */
  $("#copyEmail").addEventListener("click", function () {
    const btn = this;
    const email = D.email || "";
    function done() {
      btn.textContent = "¡Copiado!";
      setTimeout(function () { btn.textContent = "Copiar"; }, 1800);
    }
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(email).then(done).catch(function () { selectFallback(email, done); });
    } else {
      selectFallback(email, done);
    }
  });

  function selectFallback(text, done) {
    const input = document.createElement("textarea");
    input.value = text;
    input.style.position = "fixed";
    input.style.opacity = "0";
    document.body.appendChild(input);
    input.select();
    try { document.execCommand("copy"); done(); } catch (e) { /* sin permisos */ }
    document.body.removeChild(input);
  }

  /* ---------- Formulario (abre el correo del visitante) ---------- */
  $("#contactForm").addEventListener("submit", function (event) {
    event.preventDefault();
    const dataForm = new FormData(this);
    const name = String(dataForm.get("name") || "").trim();
    const email = String(dataForm.get("email") || "").trim();
    const message = String(dataForm.get("message") || "").trim();
    const subject = "Hola Mio 👋 — " + name;
    const body = "Nombre: " + name + "\nCorreo: " + email + "\n\n" + message;
    const hint = $("#formHint");
    hint.textContent = "Abriendo tu aplicación de correo…";
    window.location.href = "mailto:" + (D.email || "") +
      "?subject=" + encodeURIComponent(subject) +
      "&body=" + encodeURIComponent(body);
  });

  observeReveals();
})();
