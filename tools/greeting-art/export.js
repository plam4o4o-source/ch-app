// Рисунките на честитките (art/<id>.js → SVG) → res/raw/greet_<id>.txt и параметрите им за приложението.
//   node tools/greeting-art/export.js [--art <папка с lib.js и art/>] [--check] [--shots <папка>] [id …]
// Защо не VectorDrawable: всяка преливка в него е отделен файл в APK-то (~20 на рисунка — над 1000 файла и
// стотици КБ), а низът е ограничен до 32 КБ. Тук рисунката е един компресиран текст; чертае я
// GreetingArtRenderer.kt. Ред = фигура: запълване \t щрих \t път (path data, абсолютно начало, относителни команди).
//   запълване: RRGGBB | AARRGGBB | „l x1 y1 x2 y2 място цвят …“ | „r cx cy радиус мащабY ъгъл място цвят …“; „e“ отпред — evenOdd
//   щрих: „дебелина край(b/r/s) връзка(m/r/b) боя“
//   „( път“ … „)“ — изрязана група; „=“ — следващото е пред живия текст (година, буква, дата).
// Накрая готовият файл се обръща обратно в SVG и се сравнява пиксел по пиксел с оригинала (без зърното и без
// живия текст) — общо и по плочки, за да не се загуби и дребна фигура. Разлика над прага — грешка.
// --check: само сравнява готовите. --shots: пази двете картинки на всяка рисунка.
// Без id — всички от папката; с id — само те (останалите редове в GreetingArtData.kt остават).
const { chromium } = require('playwright'), fs = require('fs'), path = require('path'), zlib = require('zlib');
const repo = path.resolve(__dirname, '../..');
const args = process.argv.slice(2), ids = [];
let artDir = __dirname, check = false, shots = null;
while (args.length) {
  const a = args.shift();
  if (a === '--art') artDir = path.resolve(args.shift());
  else if (a === '--check') check = true;
  else if (a === '--shots') shots = path.resolve(args.shift());
  else ids.push(a);
}
const RES = path.join(repo, 'app/src/main/res/raw');
const DATA = path.join(repo, 'app/src/main/kotlin/org/chyavorec/app/ui/share/GreetingArtData.kt');
// Прагът: средна разлика на канал (0–255), дял на точките с разлика над 32 (ръбове от закръглянето) и
// същият дял в най-лошата плочка 16×16 px от макета — липсваща дребна фигура.
const MAX_MEAN = 0.3, MAX_BAD = 0.25, MAX_TILE = 40;

/** В страницата: SVG-то на рисунката → слоеве от фигури (виж item() за вида им). */
function convert() {
  const card = CARDS[0], NS = 'http://www.w3.org/2000/svg', warn = [];
  document.body.innerHTML = `<svg id="src" xmlns="${NS}" width="540" height="960" viewBox="0 0 540 960">${card.art()}</svg>`;
  const svg = document.getElementById('src');

  // ---- матрици [a b c d e f] ----
  const mul = (m, n) => [m[0] * n[0] + m[2] * n[1], m[1] * n[0] + m[3] * n[1], m[0] * n[2] + m[2] * n[3], m[1] * n[2] + m[3] * n[3], m[0] * n[4] + m[2] * n[5] + m[4], m[1] * n[4] + m[3] * n[5] + m[5]];
  const inv = m => { const d = m[0] * m[3] - m[1] * m[2]; return [m[3] / d, -m[1] / d, -m[2] / d, m[0] / d, (m[2] * m[5] - m[3] * m[4]) / d, (m[1] * m[4] - m[0] * m[5]) / d]; };
  const at = (m, x, y) => [m[0] * x + m[2] * y + m[4], m[1] * x + m[3] * y + m[5]];
  const det = m => m[0] * m[3] - m[1] * m[2];
  const similar = m => { const s = Math.hypot(m[0], m[1]); return Math.abs(Math.hypot(m[2], m[3]) - s) < 1e-3 * s && Math.abs(m[0] * m[2] + m[1] * m[3]) < 1e-3 * s * s; };
  const local = el => { const t = el.transform && el.transform.baseVal.consolidate(); if (!t) return [1, 0, 0, 1, 0, 0]; const m = t.matrix; return [m.a, m.b, m.c, m.d, m.e, m.f]; };

  // ---- пътища: [['M',x,y] ['L',x,y] ['C',…6] ['Q',…4] ['A',rx,ry,φ,large,sweep,x,y] ['Z']] в абсолютни координати ----
  function parse(d) {
    const t = d.match(/[a-zA-Z]|[-+]?(?:\d+\.?\d*|\.\d+)(?:e[-+]?\d+)?/gi) || [], out = [];
    let i = 0, x = 0, y = 0, sx = 0, sy = 0, cmd = '', px = 0, py = 0, last = '';
    const n = () => +t[i++];
    // Флаговете на дъгата може да са слепени („01“, „1 0-5“): по един знак наведнъж.
    const flag = () => { const s = t[i]; if (s.length > 1 && /^[01]/.test(s)) { t[i] = s.slice(1); return +s[0]; } i++; return +s; };
    while (i < t.length) {
      if (/[a-zA-Z]/.test(t[i])) cmd = t[i++]; else if (cmd === 'M') cmd = 'L'; else if (cmd === 'm') cmd = 'l';
      const r = cmd === cmd.toLowerCase(), C = cmd.toUpperCase(), ox = r ? x : 0, oy = r ? y : 0;
      if (C === 'M') { x = ox + n(); y = oy + n(); sx = x; sy = y; out.push(['M', x, y]); }
      else if (C === 'L') { x = ox + n(); y = oy + n(); out.push(['L', x, y]); }
      else if (C === 'H') { x = ox + n(); out.push(['L', x, y]); }
      else if (C === 'V') { y = oy + n(); out.push(['L', x, y]); }
      else if (C === 'C' || C === 'S') {
        const x1 = C === 'C' ? ox + n() : /[CS]/.test(last) ? 2 * x - px : x, y1 = C === 'C' ? oy + n() : /[CS]/.test(last) ? 2 * y - py : y;
        px = ox + n(); py = oy + n(); x = ox + n(); y = oy + n(); out.push(['C', x1, y1, px, py, x, y]);
      } else if (C === 'Q' || C === 'T') {
        if (C === 'Q') { px = ox + n(); py = oy + n(); } else if (/[QT]/.test(last)) { px = 2 * x - px; py = 2 * y - py; } else { px = x; py = y; }
        x = ox + n(); y = oy + n(); out.push(['Q', px, py, x, y]);
      } else if (C === 'A') {
        const rx = Math.abs(n()), ry = Math.abs(n()), f = n(), l = flag(), s = flag(); x = ox + n(); y = oy + n();
        out.push(rx && ry ? ['A', rx, ry, f, l, s, x, y] : ['L', x, y]);
      } else if (C === 'Z') { x = sx; y = sy; out.push(['Z']); }
      else { warn.push('команда ' + cmd); i++; }
      last = C;
    }
    return out;
  }
  // Започва отдясно и върви по часовника — както SVG (от там тръгват и прекъсванията на щриха).
  const ellipse = (cx, cy, rx, ry) => Object.assign([['M', cx + rx, cy], ['A', rx, ry, 0, 1, 1, cx - rx, cy], ['A', rx, ry, 0, 1, 1, cx + rx, cy], ['Z']], rx === ry ? { circle: [cx, cy, rx] } : {});
  function shape(el) {
    const v = a => el[a].baseVal.value, tag = el.tagName;
    if (tag === 'path') return parse(el.getAttribute('d') || '');
    if (tag === 'circle') return v('r') > 0 ? ellipse(v('cx'), v('cy'), v('r'), v('r')) : [];
    if (tag === 'ellipse') return v('rx') > 0 && v('ry') > 0 ? ellipse(v('cx'), v('cy'), v('rx'), v('ry')) : [];
    if (tag === 'line') return [['M', v('x1'), v('y1')], ['L', v('x2'), v('y2')]];
    if (tag === 'rect') {
      const x = v('x'), y = v('y'), w = v('width'), h = v('height'), A = el.getAttribute('rx'), B = el.getAttribute('ry');
      if (!(w > 0 && h > 0)) return [];
      const rx = Math.min(+(A ?? B ?? 0), w / 2), ry = Math.min(+(B ?? A ?? 0), h / 2);
      if (!rx || !ry) return [['M', x, y], ['L', x + w, y], ['L', x + w, y + h], ['L', x, y + h], ['Z']];
      const a = (X, Y) => ['A', rx, ry, 0, 0, 1, X, Y];
      return [['M', x + rx, y], ['L', x + w - rx, y], a(x + w, y + ry), ['L', x + w, y + h - ry], a(x + w - rx, y + h), ['L', x + rx, y + h], a(x, y + h - ry), ['L', x, y + ry], a(x + rx, y), ['Z']];
    }
    if (tag === 'polygon' || tag === 'polyline') {
      const p = [...el.points].map((q, i) => [i ? 'L' : 'M', q.x, q.y]);
      return tag === 'polygon' ? [...p, ['Z']] : p;
    }
    return null;
  }
  /** Дъгата → кубични криви (за неравномерен мащаб и за нарязване). */
  function arc(x0, y0, [, rx, ry, phi, large, sweep, x, y]) {
    const f = phi * Math.PI / 180, c = Math.cos(f), s = Math.sin(f), dx = (x0 - x) / 2, dy = (y0 - y) / 2;
    const X = c * dx + s * dy, Y = -s * dx + c * dy, k = Math.max(1, Math.sqrt(X * X / rx / rx + Y * Y / ry / ry)); rx *= k; ry *= k;
    const q = Math.sqrt(Math.max(0, (rx * rx * ry * ry - rx * rx * Y * Y - ry * ry * X * X) / (rx * rx * Y * Y + ry * ry * X * X))) * (large === sweep ? -1 : 1);
    const CX = q * rx * Y / ry, CY = -q * ry * X / rx, cx = c * CX - s * CY + (x0 + x) / 2, cy = s * CX + c * CY + (y0 + y) / 2;
    const a0 = Math.atan2((Y - CY) / ry, (X - CX) / rx); let da = Math.atan2((-Y - CY) / ry, (-X - CX) / rx) - a0;
    if (sweep && da < 0) da += 2 * Math.PI; if (!sweep && da > 0) da -= 2 * Math.PI;
    const n = Math.max(1, Math.ceil(Math.abs(da) / (Math.PI / 2) - 1e-6)), h = da / n, t = 4 / 3 * Math.tan(h / 4), out = [];
    const P = (u, v) => [cx + c * rx * u - s * ry * v, cy + s * rx * u + c * ry * v];
    for (let i = 0; i < n; i++) {
      const a = a0 + i * h, b = a + h;
      out.push(['C', ...P(Math.cos(a) - t * Math.sin(a), Math.sin(a) + t * Math.cos(a)), ...P(Math.cos(b) + t * Math.sin(b), Math.sin(b) - t * Math.cos(b)), ...(i === n - 1 ? [x, y] : P(Math.cos(b), Math.sin(b)))]);
    }
    return out;
  }
  function transform(p, m) {
    const sim = similar(m), k = Math.hypot(m[0], m[1]), rot = Math.atan2(m[1], m[0]) * 180 / Math.PI, flip = det(m) < 0, out = [];
    // Завъртяният кръг пак е кръг — краищата на дъгите остават на диаметъра и след закръглянето.
    if (p.circle && sim) { const r = p.circle[2] * k; return ellipse(...at(m, p.circle[0], p.circle[1]), r, r); }
    let x = 0, y = 0, sx = 0, sy = 0;
    for (const s of p) {
      if (s[0] === 'Z') { out.push(['Z']); x = sx; y = sy; continue; }
      if (s[0] === 'A') {
        if (sim) out.push(['A', s[1] * k, s[2] * k, s[1] === s[2] ? 0 : flip ? rot - s[3] : rot + s[3], s[4], flip ? 1 - s[5] : s[5], ...at(m, s[6], s[7])]);
        else for (const c of arc(x, y, s)) out.push(['C', ...at(m, c[1], c[2]), ...at(m, c[3], c[4]), ...at(m, c[5], c[6])]);
      } else { const o = [s[0]]; for (let i = 1; i < s.length; i += 2) o.push(...at(m, s[i], s[i + 1])); out.push(o); }
      x = s[s.length - 2]; y = s[s.length - 1]; if (s[0] === 'M') { sx = x; sy = y; }
    }
    return out;
  }
  /** Начупената линия на всяка част — за площ, рамка и дължини. */
  function flatten(p, steps = 12) {
    const subs = []; let cur = null, x = 0, y = 0;
    const bez = (P, n) => { for (let i = 1; i <= n; i++) { const t = i / n, u = 1 - t; cur.push(P.length === 6 ? [u * u * x + 2 * u * t * P[0] + t * t * P[2], u * u * y + 2 * u * t * P[1] + t * t * P[3]] : [u * u * u * x + 3 * u * u * t * P[0] + 3 * u * t * t * P[2] + t * t * t * P[4], u * u * u * y + 3 * u * u * t * P[1] + 3 * u * t * t * P[3] + t * t * t * P[5]]); } };
    for (const s of p) {
      if (s[0] === 'M') { cur = [[s[1], s[2]]]; subs.push(cur); }
      else if (s[0] === 'Z') { [x, y] = cur[0]; cur.closed = true; const c = cur; cur = [c[0]]; cur.phantom = true; subs.push(cur); continue; }
      else {
        cur.phantom = false;
        if (s[0] === 'L') cur.push([s[1], s[2]]);
        else if (s[0] === 'Q') { const q = [s[1], s[2], s[3], s[4], 0, 0]; bez(q, steps); }
        else if (s[0] === 'C') { const [, a, b, c, d, e, f] = s; for (let i = 1; i <= steps; i++) { const t = i / steps, u = 1 - t; cur.push([u ** 3 * x + 3 * u * u * t * a + 3 * u * t * t * c + t ** 3 * e, u ** 3 * y + 3 * u * u * t * b + 3 * u * t * t * d + t ** 3 * f]); } }
        else for (const c of arc(x, y, s)) { const [, a, b, cc, d, e, f] = c, X = x, Y = y; for (let i = 1; i <= steps; i++) { const t = i / steps, u = 1 - t; cur.push([u ** 3 * X + 3 * u * u * t * a + 3 * u * t * t * cc + t ** 3 * e, u ** 3 * Y + 3 * u * u * t * b + 3 * u * t * t * d + t ** 3 * f]); } x = e; y = f; }
      }
      x = s[s.length - 2]; y = s[s.length - 1];
    }
    return subs.filter(s => !s.phantom);
  }
  function bbox(p, pad = 0) {
    let a = 1e9, b = 1e9, c = -1e9, d = -1e9;
    for (const s of flatten(p)) for (const [x, y] of s) { a = Math.min(a, x); b = Math.min(b, y); c = Math.max(c, x); d = Math.max(d, y); }
    return [a - pad, b - pad, c + pad, d + pad];
  }
  const hit = (a, b) => a[0] < b[2] && b[0] < a[2] && a[1] < b[3] && b[1] < a[3];
  /** Посоката на частите: 1/-1 — всички в една, 0 — различни. Слетите фигури с различна посока биха се „изяли“. */
  function winding(p) {
    let w = null;
    for (const s of flatten(p, 4)) { let a = 0; for (let i = 0; i < s.length; i++) { const [x, y] = s[i], [X, Y] = s[(i + 1) % s.length]; a += x * Y - X * y; } const g = Math.sign(a); if (w === null) w = g; else if (w !== g) return 0; }
    return w || 0;
  }

  // ---- щрихи с прекъсвания → отделни отсечки ----
  function dashes(p, pattern, offset) {
    const out = []; if (pattern.length % 2) pattern = [...pattern, ...pattern];
    const total = pattern.reduce((a, b) => a + b, 0); if (!(total > 0)) return p;
    for (const s of flatten(p, 48)) {
      const pts = s.closed ? [...s, s[0]] : s; let k = 0, left = ((offset % total) + total) % total;
      while (left >= pattern[k]) { left -= pattern[k]; k = (k + 1) % pattern.length; } left = pattern[k] - left;
      let cur = k % 2 ? null : [pts[0]];
      for (let i = 1; i < pts.length; i++) {
        let [x, y] = pts[i - 1]; const [X, Y] = pts[i]; let len = Math.hypot(X - x, Y - y); if (!len) continue;
        const ux = (X - x) / len, uy = (Y - y) / len;
        while (len > left) { x += ux * left; y += uy * left; len -= left; if (cur) { cur.push([x, y]); out.push(cur); cur = null; } else cur = [[x, y]]; k = (k + 1) % pattern.length; left = pattern[k]; }
        left -= len; if (cur) cur.push([X, Y]);
      }
      if (cur && cur.length > 1) out.push(cur);
    }
    // Късите парченца са почти прави: права, а по-извитите — една квадратична крива през средата.
    return out.map(c => {
      const a = c[0], b = c[c.length - 1], len = c.reduce((n, q, i) => i ? n + Math.hypot(q[0] - c[i - 1][0], q[1] - c[i - 1][1]) : 0, 0);
      const chord = Math.hypot(b[0] - a[0], b[1] - a[1]);
      if (len < .5) return { dot: [(a[0] + b[0]) / 2, (a[1] + b[1]) / 2] };
      if (len - chord < .02) return [['M', ...a], ['L', ...b]];
      let half = len / 2, i = 1; while (i < c.length - 1) { const l = Math.hypot(c[i][0] - c[i - 1][0], c[i][1] - c[i - 1][1]); if (l >= half) break; half -= l; i++; }
      if (len > 24) return [['M', ...a], ...c.slice(1).filter((_, j, all) => j % 3 === 2 || j === all.length - 1).map(q => ['L', ...q])];
      const l = Math.hypot(c[i][0] - c[i - 1][0], c[i][1] - c[i - 1][1]) || 1, m = [c[i - 1][0] + (c[i][0] - c[i - 1][0]) * half / l, c[i - 1][1] + (c[i][1] - c[i - 1][1]) * half / l];
      return [['M', ...a], ['Q', 2 * m[0] - (a[0] + b[0]) / 2, 2 * m[1] - (a[1] + b[1]) / 2, ...b]];
    });
  }

  // ---- цветове и преливки ----
  const hex = n => Math.round(Math.max(0, Math.min(255, n))).toString(16).padStart(2, '0').toUpperCase();
  const rgba = s => { const m = s.match(/[\d.]+/g).map(Number); return { r: m[0], g: m[1], b: m[2], a: m[3] ?? 1 }; };
  const color = (s, alpha) => { const c = rgba(s), a = c.a * alpha; return (a > .998 ? '#' : '#' + hex(a * 255)) + hex(c.r) + hex(c.g) + hex(c.b); };
  const urlId = s => (s.match(/^url\(["']?#([^"')]+)["']?\)/) || [])[1];
  const len = (el, a, def) => { const v = el.getAttribute(a); if (v === null) return def; return v.endsWith('%') ? parseFloat(v) / 100 : parseFloat(v); };
  const stops = g => { let last = 0; return [...g.querySelectorAll('stop')].map(s => { const cs = getComputedStyle(s); last = Math.max(last, Math.min(1, len(s, 'offset', 0))); return { at: last, color: color(cs.stopColor, +cs.stopOpacity) }; }); };
  /**
   * Преливките на Android смесват цветовете с вече умножена прозрачност, SVG — без: където се менят и
   * цветът, и прозрачността, се добавят междинни стъпки.
   */
  function premul(items, alpha) {
    const c = items.map(i => { const h = i.color.length === 9 ? i.color.slice(1) : 'FF' + i.color.slice(1); return [0, 2, 4, 6].map(k => parseInt(h.slice(k, k + 2), 16)); }), out = [];
    const add = (at, v) => out.push({ at, color: (v[0] * alpha > 254.4 ? '' : hex(v[0] * alpha)) + v.slice(1).map(hex).join('') });
    items.forEach((it, i) => {
      if (i && c[i][0] !== c[i - 1][0] && c[i].slice(1).some((v, k) => Math.abs(v - c[i - 1][k + 1]) > 2)) for (let q = 1; q < 6; q++) add(items[i - 1].at + (it.at - items[i - 1].at) * q / 6, c[i].map((v, k) => c[i - 1][k] + (v - c[i - 1][k]) * q / 6));
      add(it.at, c[i]);
    });
    return out;
  }
  /** Преливката в координатите на картичката: линейна (две точки) или радиална (център, радиус, мащаб по Y и ъгъл — елипса). */
  function gradient(g, box, m, alpha) {
    const obb = g.getAttribute('gradientUnits') !== 'userSpaceOnUse', gt = g.gradientTransform.baseVal.consolidate();
    let M = m; if (obb) M = mul(M, [box[2] - box[0], 0, 0, box[3] - box[1], box[0], box[1]]);
    if (gt) { const t = gt.matrix; M = mul(M, [t.a, t.b, t.c, t.d, t.e, t.f]); }
    if (g.getAttribute('spreadMethod') && g.getAttribute('spreadMethod') !== 'pad') warn.push('spreadMethod');
    const pct = obb ? 1 : null, items = premul(stops(g), alpha);
    if (g.tagName === 'linearGradient') {
      const x1 = len(g, 'x1', 0), y1 = len(g, 'y1', 0), x2 = len(g, 'x2', pct ?? 540), y2 = len(g, 'y2', 0);
      // Линиите с еднакъв цвят остават успоредни и след неравномерен мащаб — посоката се смята от тях.
      const a = at(M, x1, y1), b = at(M, x2, y2), u = [-(y2 - y1), x2 - x1], iso = [M[0] * u[0] + M[2] * u[1], M[1] * u[0] + M[3] * u[1]];
      const n = [-iso[1], iso[0]], nn = n[0] * n[0] + n[1] * n[1], q = nn ? ((b[0] - a[0]) * n[0] + (b[1] - a[1]) * n[1]) / nn : 0;
      return { type: 'linear', x1: a[0], y1: a[1], x2: a[0] + n[0] * q, y2: a[1] + n[1] * q, items };
    }
    if (g.getAttribute('fx') || g.getAttribute('fy')) warn.push('fx/fy');
    const cx = len(g, 'cx', .5) * (obb || String(g.getAttribute('cx')).includes('%') ? 1 : 1), cy = len(g, 'cy', .5), r = len(g, 'r', .5), c = at(M, cx, cy);
    // Кръгът става елипса: M = R(θ)·S·(въртене на кръга) — остават θ и двата радиуса.
    const A = M[0] * M[0] + M[2] * M[2], B = M[0] * M[1] + M[2] * M[3], C = M[1] * M[1] + M[3] * M[3], th = Math.atan2(2 * B, A - C) / 2, mid = (A + C) / 2, dif = Math.hypot((A - C) / 2, B);
    const R = Math.sqrt(mid + dif) * r, q = Math.sqrt(Math.max(1e-9, mid - dif)) * r;
    return { type: 'radial', cx: c[0], cy: c[1], r: R, sy: R - q > .05 ? q / R : 1, rot: R - q > .05 ? th * 180 / Math.PI : 0, items };
  }

  // ---- писане на пътища: относителни команди, закръглени до 0.1 (дребните фигури — до 0.01) ----
  function write(p, dec) {
    const k = 10 ** dec, R = v => Math.round(v * k); let out = '', x = 0, y = 0, sx = 0, sy = 0, last = '';
    const num = v => { let s = String(v / k); if (/e/.test(s)) s = (v / k).toFixed(dec); return s.replace(/^(-?)0\./, '$1.'); };
    const put = (c, ...v) => { const s = v.map((n, i) => { const t = num(n); return (i && t[0] !== '-' ? ' ' : '') + t; }).join(''); out += c === last ? (s[0] === '-' ? '' : ' ') + s : c + s; last = c; };
    for (const s of p) {
      if (s[0] === 'Z') { out += 'z'; last = 'z'; x = sx; y = sy; continue; }
      const X = R(s[s.length - 2]), Y = R(s[s.length - 1]), dx = X - x, dy = Y - y;
      if (s[0] === 'M') { out ? put('m', dx, dy) : put('M', X, Y); last = 'm!'; sx = X; sy = Y; }
      else if (s[0] === 'L') { if (!dx && !dy) continue; if (!dy) { put('h', dx); } else if (!dx) { put('v', dy); } else put('l', dx, dy); }
      else if (s[0] === 'C') put('c', R(s[1]) - x, R(s[2]) - y, R(s[3]) - x, R(s[4]) - y, dx, dy);
      else if (s[0] === 'Q') put('q', R(s[1]) - x, R(s[2]) - y, dx, dy);
      else { const r = v => Math.round(v * 100) / 100; out += `a${r(s[1])} ${r(s[2])} ${Math.round(s[3] * 10) / 10} ${s[4]} ${s[5]} ${num(dx)} ${num(dy)}`; last = 'a!'; }
      x = X; y = Y;
    }
    return out;
  }
  const small = b => b[2] - b[0] < 8 && b[3] - b[1] < 8;

  /** Квадратчетата на шевицата: съседните се сливат в правоъгълници (по-малко точки, без шевове). */
  function joinRects(p) {
    const subs = []; let cur = null; for (const s of p) { if (s[0] === 'M') subs.push(cur = []); cur.push(s); }
    if (subs.length < 6) return p;
    const rects = [];
    for (const s of subs) {
      if (s.length < 5 || s[s.length - 1][0] !== 'Z' || s.some((q, i) => q[0] !== (i ? i === s.length - 1 ? 'Z' : 'L' : 'M'))) return p;
      const pts = s.slice(0, -1).map(q => [q[1], q[2]]), xs = [...new Set(pts.map(q => +q[0].toFixed(3)))], ys = [...new Set(pts.map(q => +q[1].toFixed(3)))];
      if (pts.length > 5 || xs.length !== 2 || ys.length !== 2) return p;
      rects.push([Math.min(...xs), Math.min(...ys), Math.max(...xs), Math.max(...ys)]);
    }
    const join = (a, i, j) => { a.sort((p, q) => p[1 - i] - q[1 - i] || p[3 - i] - q[3 - i] || p[i] - q[i]); const o = []; for (const r of a) { const l = o[o.length - 1]; if (l && Math.abs(l[1 - i] - r[1 - i]) < .01 && Math.abs(l[3 - i] - r[3 - i]) < .01 && Math.abs(l[j] - r[i]) < .01) l[j] = r[j]; else o.push([...r]); } return o; };
    return join(join(rects, 0, 2), 1, 3).flatMap(([a, b, c, d]) => [['M', a, b], ['L', c, b], ['L', c, d], ['L', a, d], ['Z']]);
  }

  // ---- обхождане ----
  /** Фигура: { p, fill?, stroke?, w, cap, join, rule, boxes, wind } или { clip, items, boxes } (изрязана група). */
  const slots = {}; const box = b => [b];
  function paints(el, cs, p, m, alpha, out) {
    const lb = bbox(p), tag = cs.fill, sw = parseFloat(cs.strokeWidth) || 0, vis = v => v && v !== 'none';
    const fa = alpha * +cs.fillOpacity, sa = alpha * +cs.strokeOpacity;
    const paint = (v, a) => {
      if (!vis(v) || a < .004) return null; const id = urlId(v);
      if (!id) { const c = rgba(v); return c.a * a < .004 ? null : color(v, a).slice(1); }
      const g = document.getElementById(id); if (!g) { warn.push('няма ' + id); return null; }
      if (g.tagName === 'pattern') return { pattern: g };
      return gradient(g, lb, m, a);
    };
    const T = transform(p, m), scale = Math.sqrt(Math.abs(det(m))), rule = cs.fillRule === 'evenodd';
    let fill = paint(tag, fa), stroke = sw > 0 ? paint(cs.stroke, sa) : null, sp = T;
    if (fill && fill.pattern) { pattern(fill.pattern, bbox(T), m, fa, out); fill = null; }
    if (stroke && stroke.pattern) { warn.push('pattern в щрих'); stroke = null; }
    if (!fill && !stroke) return;
    const w = sw * scale, dash = cs.strokeDasharray;
    if (stroke && !similar(m) && Math.abs(Math.hypot(m[0], m[1]) - Math.hypot(m[2], m[3])) > .15 * scale) warn.push('щрих с неравномерен мащаб');
    const st = { w, cap: cs.strokeLinecap, join: cs.strokeLinejoin }, pad = w / 2 * (st.join === 'miter' ? 1.4 : 1) + .2;
    if (stroke && dash && dash !== 'none') {
      const parts = dashes(T, dash.match(/[\d.]+/g).map(n => n * scale), (parseFloat(cs.strokeDashoffset) || 0) * scale);
      if (Array.isArray(parts[0]) || parts[0]?.dot) {
        if (fill) out.push({ p: T, fill, rule, boxes: box(bbox(T, .2)), wind: winding(T) });
        const line = parts.filter(q => !q.dot).flat(), dots = parts.filter(q => q.dot && st.cap === 'round');
        if (line.length) out.push({ p: line, stroke, ...st, boxes: box(bbox(line, pad)) });
        if (dots.length) { const c = dots.flatMap(q => ellipse(q.dot[0], q.dot[1], w / 2, w / 2)); out.push({ p: c, fill: stroke, boxes: box(bbox(c, .2)), wind: 1 }); }
        return;
      }
    }
    out.push({ p: T, fill, stroke, ...(stroke ? st : {}), rule: !!fill && rule, boxes: box(bbox(T, stroke ? pad : .2)), wind: fill ? winding(T) : 0 });
  }
  /** Мрежа от прави черти (pattern): чертите на съседните плочки се сливат в дълги линии. */
  function pattern(g, area, m, alpha, out) {
    const v = a => parseFloat(g.getAttribute(a) || 0), W = v('width'), H = v('height');
    if (g.getAttribute('patternUnits') !== 'userSpaceOnUse' || g.getAttribute('patternTransform') || !(W > 0 && H > 0)) { warn.push('pattern: само userSpaceOnUse'); return; }
    if (Math.abs(m[1]) + Math.abs(m[2]) > 1e-6 || m[0] !== 1 || m[3] !== 1) { warn.push('pattern с трансформация'); return; }
    for (const el of g.children) {
      const cs = getComputedStyle(el), segs = []; let ok = cs.fill === 'none' || el.tagName === 'path', p = shape(el), lines = [];
      for (const s of flatten(p)) for (let i = 1; i < s.length; i++) segs.push([...s[i - 1], ...s[i]]);
      if (!ok || !segs.every(s => s[0] === s[2] || s[1] === s[3])) { warn.push('pattern: само прави черти'); continue; }
      const x0 = v('x'), y0 = v('y');
      for (const [a, b, c, d] of segs) {
        const hor = b === d, full = hor ? Math.abs(c - a) >= W : Math.abs(d - b) >= H;
        for (let j = Math.floor((area[1] - y0) / H); y0 + j * H < area[3]; j++) for (let i = Math.floor((area[0] - x0) / W); x0 + i * W < area[2]; i++) {
          if (full && (hor ? i > Math.floor((area[0] - x0) / W) : j > Math.floor((area[1] - y0) / H))) continue;
          const X = x0 + i * W, Y = y0 + j * H;
          lines.push(...(full ? hor ? [['M', area[0], Y + b], ['L', area[2], Y + b]] : [['M', X + a, area[1]], ['L', X + a, area[3]]] : [['M', X + a, Y + b], ['L', X + c, Y + d]]));
        }
      }
      if (lines.length) out.push({ p: lines, stroke: color(cs.stroke, alpha * +cs.strokeOpacity * +cs.opacity).slice(1), w: parseFloat(cs.strokeWidth), cap: cs.strokeLinecap, join: cs.strokeLinejoin, boxes: box(bbox(lines, .5)) });
    }
  }
  function walk(el, m, alpha, out) {
    const tag = el.tagName;
    if (['defs', 'title', 'desc', 'linearGradient', 'radialGradient', 'clipPath'].includes(tag)) return;
    if (el.getAttribute('filter')) return; // общото зърно (grainRect) — без него
    const cs = getComputedStyle(el); if (cs.display === 'none') return;
    if (cs.mask && cs.mask !== 'none' && !cs.mask.startsWith('none')) warn.push('mask');
    if (cs.mixBlendMode !== 'normal') warn.push('mix-blend-mode');
    const M = mul(m, local(el)), a = alpha * +cs.opacity;
    if (tag === 'text') {
      const k = el.dataset.slot; if (!k) { warn.push('text'); return; }
      const X = +el.getAttribute('x'), Y = +el.getAttribute('y'), [x, y] = at(M, X, Y), s = Math.sqrt(Math.abs(det(M))), id = urlId(cs.fill);
      const b = el.getBBox(), bx = [b.x, b.y, b.x + b.width, b.y + b.height];
      const fill = id ? gradient(document.getElementById(id), bx, M, a * +cs.fillOpacity) : color(cs.fill, a * +cs.fillOpacity).slice(1);
      if (id && fill.type !== 'linear') warn.push('радиална преливка в буква');
      const pts = transform([['M', bx[0], bx[1]], ['L', bx[2], bx[1]], ['L', bx[2], bx[3]], ['L', bx[0], bx[3]], ['Z']], M), B = bbox(pts), c = (B[0] + B[2]) / 2;
      // Най-широкият възможен текст: четири цифри, „Щ“, „27 СЕПТЕМВРИ“.
      const half = Math.max((B[2] - B[0]) / 2 * 1.2, k === 'initial' ? s * +el.getAttribute('font-size') * .6 : 0);
      if (slots[k]) warn.push('два пъти слот ' + k);
      slots[k] = { x, y, size: parseFloat(cs.fontSize) * s, rot: Math.atan2(M[1], M[0]) * 180 / Math.PI, spacing: (parseFloat(cs.letterSpacing) || 0) * s, fill };
      out.push({ slot: k, boxes: [[c - half, B[1], c + half, B[3]]] });
      return;
    }
    let target = out; const clip = urlId(cs.clipPath || '');
    if (clip) {
      const cp = document.getElementById(clip), kids = [...cp.children], cm = mul(M, local(cp));
      if (cp.getAttribute('clipPathUnits') === 'objectBoundingBox') warn.push('clipPathUnits');
      const p = kids.flatMap(k => transform(shape(k), mul(cm, local(k))));
      if (kids.length > 1) warn.push('clipPath с повече от една фигура');
      target = []; out.push({ clip: p, items: target, boxes: box(bbox(p, .2)) });
    }
    if (tag === 'g' || tag === 'svg') { for (const c of el.children) walk(c, M, a, target); }
    else { const p = shape(el); if (p === null) warn.push('елемент ' + tag); else if (p.length && a > .003) paints(el, cs, p, M, a, target); }
    if (clip && target.some(i => i.slot)) warn.push('жив текст в изрязана група');
  }
  const items = []; for (const c of svg.children) walk(c, [1, 0, 0, 1, 0, 0], 1, items);

  // ---- предният слой: само това, което закрива живия текст (и фигурите върху него) ----
  const back = [], front = [], over = [];
  for (const it of items) {
    if (it.slot) { over.push(...it.boxes); continue; }
    if (over.length && it.boxes.some(b => over.some(o => hit(b, o)))) { front.push(it); over.push(...it.boxes); } else back.push(it);
  }

  // ---- сливане: еднакъв стил и нищо чуждо помежду им, което застъпват ----
  const key = i => JSON.stringify([i.fill, i.stroke, i.w && i.w.toFixed(2), i.cap, i.join, i.rule]);
  const solid = c => !c || (typeof c === 'string' && c.length === 6);
  function merge(list) {
    const out = [];
    for (const it of list) {
      if (it.items) { it.items = merge(it.items); if (it.items.length) out.push(it); continue; }
      if (it.fill && !it.stroke) it.p = joinRects(it.p);
      it.key = key(it); let host = null;
      for (let j = out.length - 1, n = 0; j >= 0 && n < 400; j--, n++) {
        const o = out[j], over = it.boxes.some(b => o.boxes.some(c => hit(b, c)));
        if (o.key === it.key) {
          const safe = !over || (!(it.fill && it.stroke) && solid(it.fill) && solid(it.stroke) && !it.rule && (!it.fill || (it.wind && it.wind === o.wind)));
          if (safe) { host = o; break; }
        }
        if (over) break;
      }
      if (host) { host.p = [...host.p, ...it.p]; host.boxes.push(...it.boxes); if (host.wind !== it.wind) host.wind = 0; host.parts.push(it.p); }
      else { it.parts = [it.p]; out.push(it); }
    }
    return out;
  }

  // ---- редовете на файла ----
  const n1 = v => String(Math.round(v * 10) / 10), n3 = v => String(Math.round(v * 1000) / 1000);
  const brush = v => typeof v === 'string' ? v : (v.type === 'linear' ? ['l', n1(v.x1), n1(v.y1), n1(v.x2), n1(v.y2)] : ['r', n1(v.cx), n1(v.cy), n1(v.r), n3(v.sy), n1(v.rot)]).concat(v.items.flatMap(i => [n3(i.at), i.color])).join(' ');
  function data(it) {
    return it.parts.map(p => {
      // До 0.1; дребните фигури, дъгите и точките от къси щрихи — до 0.01.
      const fine = small(bbox(p)) || p.some((c, i) => c[0] === 'A' || (c[0] === 'L' && Math.hypot(c[1] - p[i - 1][p[i - 1].length - 2], c[2] - p[i - 1][p[i - 1].length - 1]) < .4));
      return write(p, fine ? 2 : 1);
    }).join('');
  }
  const lines = list => list.flatMap(it => it.items ? ['( ' + write(it.clip, 2), ...lines(it.items), ')']
    : [`${it.rule ? 'e' : ''}${it.fill ? brush(it.fill) : ''}\t${it.stroke ? `${Math.round(it.w * 100) / 100} ${it.cap[0]} ${it.join[0]} ${brush(it.stroke)}` : ''}\t${data(it)}`]);
  const B = merge(back), F = merge(front), count = l => l.reduce((n, i) => n + (i.items ? count(i.items) : i.parts.length), 0), paths = l => l.reduce((n, i) => n + (i.items ? paths(i.items) : 1), 0);
  return {
    text: [...lines(B), ...(F.length ? ['=', ...lines(F)] : [])].join('\n') + '\n', layers: F.length ? 2 : 1, slots, top: card.top, colors: card.colors, warn: [...new Set(warn)],
    shapes: count(B) + count(F), paths: paths(B) + paths(F),
  };
}

/** Обратно: нашият файл → SVG — точно това, което ще нарисува телефонът. */
function toSvg(text) {
  let id = 0, defs = '', out = '';
  const col = h => h.length === 8 ? [`#${h.slice(2)}`, parseInt(h.slice(0, 2), 16) / 255] : [`#${h}`, 1];
  const brush = (name, s) => {
    if (!s) return ` ${name}="none"`;
    const t = s.split(' ');
    if (t.length === 1) { const [c, o] = col(s); return ` ${name}="${c}" ${name}-opacity="${o}"`; }
    const k = `g${id++}`, n = t[0] === 'l' ? 5 : 6; let stops = '';
    for (let i = n; i < t.length; i += 2) { const [c, o] = col(t[i + 1]); stops += `<stop offset="${t[i]}" stop-color="${c}" stop-opacity="${o}"/>`; }
    defs += t[0] === 'l' ? `<linearGradient id="${k}" gradientUnits="userSpaceOnUse" x1="${t[1]}" y1="${t[2]}" x2="${t[3]}" y2="${t[4]}">${stops}</linearGradient>`
      : `<radialGradient id="${k}" gradientUnits="userSpaceOnUse" cx="0" cy="0" r="${t[3]}" gradientTransform="translate(${t[1]} ${t[2]}) rotate(${t[5]}) scale(1 ${t[4]})">${stops}</radialGradient>`;
    return ` ${name}="url(#${k})"`;
  };
  const CAP = { b: 'butt', r: 'round', s: 'square' }, JOIN = { m: 'miter', r: 'round', b: 'bevel' };
  for (const l of text.split('\n')) {
    if (!l || l === '=') continue;
    if (l[0] === '(') { const k = `c${id++}`; defs += `<clipPath id="${k}"><path d="${l.slice(2)}"/></clipPath>`; out += `<g clip-path="url(#${k})">`; continue; }
    if (l === ')') { out += '</g>'; continue; }
    let [fill, stroke, d] = l.split('\t'), even = ''; if (fill[0] === 'e') { even = ' fill-rule="evenodd"'; fill = fill.slice(1); }
    let st = ''; if (stroke) { const [w, c, j, ...b] = stroke.split(' '); st = `${brush('stroke', b.join(' '))} stroke-width="${w}" stroke-linecap="${CAP[c]}" stroke-linejoin="${JOIN[j]}"`; }
    out += `<path d="${d}"${brush('fill', fill)}${even}${st}/>`;
  }
  return `<defs>${defs}</defs>${out}`;
}

const kColor = c => { const h = c.replace('#', ''); if (!/^([0-9a-f]{6}|[0-9a-f]{8})$/i.test(h)) throw Error('цвят ' + c); return '0x' + (h.length === 8 ? h : 'FF' + h).toUpperCase(); };
/** Цветовете на картичката (#hex или rgba()) → #AARRGGBB. */
const css = c => {
  if (!c || c === 'transparent') return '#00000000';
  if (c[0] === '#') return c.length === 4 ? '#' + [...c.slice(1)].map(x => x + x).join('') : c;
  const m = c.match(/[\d.]+/g).map(Number), h = n => Math.round(n).toString(16).padStart(2, '0');
  return '#' + h((m[3] ?? 1) * 255) + m.slice(0, 3).map(h).join('');
};
const f = v => String(Math.round(v * 100) / 100) + 'f';
function kotlinSlot(s) {
  const fill = typeof s.fill === 'string' ? `listOf(0f to ${kColor(s.fill)})` : `listOf(${s.fill.items.map(i => `${f(i.at)} to ${kColor(i.color)}`).join(', ')}), ${f(s.fill.x1)}, ${f(s.fill.y1)}, ${f(s.fill.x2)}, ${f(s.fill.y2)}`;
  const extra = (Math.abs(s.spacing) > .01 ? `, spacing = ${f(s.spacing)}` : '') + (Math.abs(s.rot) > .05 ? `, rotation = ${f(s.rot)}` : '');
  return `GreetingSlot(${f(s.x)}, ${f(s.y)}, ${f(s.size)}, GreetingInk(${fill})${extra})`;
}
function kotlinRow(id, r, bg) {
  const k = r.colors, c = n => kColor(css(k[n]));
  const slots = Object.entries(r.slots).map(([n, s]) => `, ${n} = ${kotlinSlot(s)}`).join('');
  return `    "${id}" to GreetingArt(R.raw.greet_${id}, ${r.top}, ` +
    `GreetingColors(${kColor(bg)}, ${['ink', 'title', 'accent', 'muted', 'line', 'head', 'seal', 'panel', 'leaf'].map(c).join(', ')})${slots}),`;
}
const DATA_HEAD = `package org.chyavorec.app.ui.share

import org.chyavorec.app.R

// Генерирано от tools/greeting-art/export.js — не се редактира на ръка.
// Ред: рисунката | файлът ѝ, откъде започва текстът | цветовете: основа, текст, заглавие, акцент,
// приглушен, рамка, горен ред, печат, кутия, листо | местата за жив текст.
internal val GREETING_ART: Map<String, GreetingArt> = mapOf(
`;

(async () => {
  const all = fs.readdirSync(artDir + '/art').filter(n => n.endsWith('.js')).map(n => n.slice(0, -3)).sort();
  const list = ids.length ? ids : all; let failed = 0, gz = 0;
  const b = await chromium.launch(), ctx = await b.newContext({ viewport: { width: 540, height: 960 }, deviceScaleFactor: 2 });
  const rows = {};
  if (fs.existsSync(DATA)) for (const l of fs.readFileSync(DATA, 'utf8').split('\n')) { const m = l.match(/^ {4}"(\w+)" to /); if (m && (ids.length || check)) rows[m[1]] = l; }
  if (shots) fs.mkdirSync(shots, { recursive: true });
  for (const id of list) {
    if (!/^[a-z][a-z0-9_]*$/.test(id)) throw Error('id за ресурс: ' + id);
    const page = await ctx.newPage(); page.on('pageerror', e => { console.log('ГРЕШКА', id, e.message); failed++; });
    // setContent, а не файл: в чуждата папка не се пише нищо; шрифтовете са на приложението.
    const font = n => `data:font/ttf;base64,${fs.readFileSync(path.join(repo, 'app/src/main/res/font', n)).toString('base64')}`;
    await page.setContent(`<!doctype html><meta charset="utf-8"><style>@font-face{font-family:Cg;src:url(${font('cormorant_garamond_semibold.ttf')});font-weight:600}@font-face{font-family:Rw;src:url(${font('raleway_semibold.ttf')});font-weight:600}body{margin:0;background:#fff}svg{display:block}</style><body>`);
    await page.addScriptTag({ path: artDir + '/lib.js' }); await page.addScriptTag({ path: `${artDir}/art/${id}.js` });
    // CARDS е const в общия обхват на страницата — скриптовете и evaluate го виждат.
    await page.evaluate(() => Promise.all([document.fonts.load('600 20px Cg', 'С2'), document.fonts.load('600 20px Rw', 'Д2')]));
    const r = await page.evaluate(`(${convert})()`);
    const file = `${RES}/greet_${id}.txt`;
    if (!check) fs.writeFileSync(file, r.text);
    // Оригиналът без зърното и без живия текст срещу готовия ресурс.
    const shot = async inner => { await page.evaluate(h => { document.body.innerHTML = `<svg xmlns="http://www.w3.org/2000/svg" width="540" height="960" viewBox="0 0 540 960">${h}</svg>`; for (const e of document.querySelectorAll('[filter],text')) e.remove(); }, inner); return page.screenshot(); };
    const src = await shot(await page.evaluate(() => CARDS[0].art()));
    const text = fs.readFileSync(file, 'utf8'), out = await shot(toSvg(text));
    const d = await page.evaluate(async ([a, b]) => {
      const px = async s => { const i = await createImageBitmap(await (await fetch('data:image/png;base64,' + s)).blob()), c = new OffscreenCanvas(i.width, i.height).getContext('2d'); c.drawImage(i, 0, 0); return c.getImageData(0, 0, i.width, i.height).data; };
      const A = await px(a), B = await px(b); const tiles = new Map(); let sum = 0, bad = 0, max = 0, R = 0, G = 0, Bl = 0; const n = A.length / 4;
      for (let i = 0; i < A.length; i += 4) { const m = Math.max(Math.abs(A[i] - B[i]), Math.abs(A[i + 1] - B[i + 1]), Math.abs(A[i + 2] - B[i + 2])); sum += Math.abs(A[i] - B[i]) + Math.abs(A[i + 1] - B[i + 1]) + Math.abs(A[i + 2] - B[i + 2]); if (m > 32) { bad++; const p = i / 4, k = (p % 1080 >> 5) + 64 * (p / 1080 >> 5); tiles.set(k, (tiles.get(k) || 0) + 1); } if (m > max) max = m; R += B[i]; G += B[i + 1]; Bl += B[i + 2]; }
      return { mean: sum / n / 3, bad: bad / n * 100, max, tile: Math.max(0, ...tiles.values()) / 1024 * 100, avg: '#' + [R, G, Bl].map(v => Math.round(v / n).toString(16).padStart(2, '0')).join('') };
    }, [src.toString('base64'), out.toString('base64')]);
    if (shots) { fs.writeFileSync(`${shots}/${id}-a.png`, src); fs.writeFileSync(`${shots}/${id}-b.png`, out); }
    if (!check) rows[id] = kotlinRow(id, r, d.avg);
    const size = zlib.deflateRawSync(text).length, ok = d.mean <= MAX_MEAN && d.bad <= MAX_BAD && d.tile <= MAX_TILE && !r.warn.length;
    gz += size; if (!ok) failed++;
    console.log(`${ok ? 'OK     ' : 'ГРЕШКА '} ${id.padEnd(16)} ${String(r.shapes).padStart(4)} фигури → ${String(r.paths).padStart(3)} пътя${r.layers > 1 ? ' (2 слоя)' : ''}, ${(size / 1024).toFixed(1)} КБ (deflate); разлика средно ${d.mean.toFixed(3)}, над 32: ${d.bad.toFixed(3)}%, в плочка ${d.tile.toFixed(0)}%${r.warn.length ? '; ' + r.warn.join(', ') : ''}`);
    await page.close();
  }
  await b.close();
  if (!check) fs.writeFileSync(DATA, DATA_HEAD + Object.keys(rows).sort().map(k => rows[k]).join('\n') + '\n)\n');
  console.log(`${list.length} рисунки, общо ${(gz / 1024).toFixed(0)} КБ${failed ? `; ${failed} с грешка` : ''}`);
  process.exit(failed ? 1 : 0);
})();
