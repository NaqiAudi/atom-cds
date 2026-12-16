(function () {
  'use strict';
  var C = Object.assign({slideSeconds:20,refreshMinutes:5,promoSource:'manifest',github:{},ws:'',welcome:'',shopName:'Atom Egg Shop'}, window.CDS_CONFIG || {});
  var qs = new URLSearchParams(location.search);
  if (qs.get('ws')) C.ws = qs.get('ws');
  var $ = function (id) { return document.getElementById(id); };
  var num = function (v) { return parseFloat(String(v).replace(/,/g, '')) || 0; };
  var fmt = function (n) { return num(n).toFixed(2); };
  if (qs.get('debug') === '1') $('st').classList.remove('hide');

  /* ---- logo & QR ---- */
  var lg = $('logo'), li = new Image();
  li.onload = function () { lg.textContent = ''; lg.appendChild(li); };
  li.onerror = function () { lg.textContent = C.shopName; };
  li.alt = C.shopName; li.src = C.logo || ''; lg.textContent = C.shopName;
  var qr = $('qr');
  qr.onerror = function () {
    var b = $('qrbox'); b.textContent = 'QR code';
    b.style.cssText = 'align-items:center;justify-content:center;text-align:center;font-weight:700;font-size:2.4vmin;color:#2F4A3A;background:#C5D3BB';
  };
  qr.src = C.qr || '';

  /* ---- tiket ---- */
  function render(cart) {
    var items = (cart && cart.items) || [], box = $('lines');
    box.textContent = '';
    if (!items.length) {
      var w = document.createElement('div'); w.className = 'welcome'; w.textContent = C.welcome || ''; box.appendChild(w);
      $('r1').classList.add('hide'); $('r2').classList.add('hide'); $('tot').textContent = 'RM 0.00'; return;
    }
    var sum = 0;
    items.forEach(function (it) {
      var d = document.createElement('div'); d.className = 'line';
      var a = document.createElement('b'); a.textContent = it.name;
      var q = document.createElement('span'); q.className = 'q'; q.textContent = 'x' + (it.qty || 1);
      var p = document.createElement('span'); p.className = 'p'; p.textContent = fmt(it.price);
      d.appendChild(a); d.appendChild(q); d.appendChild(p); box.appendChild(d); sum += num(it.price);
    });
    var sub = cart.subtotal != null ? num(cart.subtotal) : sum, dis = num(cart.discount);
    var tot = cart.total != null ? num(cart.total) : sub - dis;
    $('sub').textContent = fmt(sub); $('dis').textContent = '-' + fmt(dis);
    $('r1').classList.toggle('hide', !(dis > 0)); $('r2').classList.toggle('hide', !(dis > 0));
    $('tot').textContent = 'RM ' + fmt(tot);
    box.scrollTop = box.scrollHeight;
  }
  window.CDS = { update: render };

  /* ---- sambungan ke Android 1 (WebSocket) ---- */
  function connect() {
    var url = /^wss?:/.test(C.ws) ? C.ws : 'ws://' + C.ws, ws;
    function retry() { setTimeout(connect, 3000); }
    try { ws = new WebSocket(url); } catch (e) { return retry(); }
    ws.onopen = function () { $('st').classList.add('ok'); };
    ws.onclose = function () { $('st').classList.remove('ok'); retry(); };
    ws.onerror = function () { try { ws.close(); } catch (e) {} };
    ws.onmessage = function (e) { try { render(JSON.parse(e.data)); } catch (x) {} };
  }

  /* ---- mod demo (data ujian, tiada sambungan POS) ---- */
  var DEMO = [["TELUR AYAM -GRED A 30'S",1,13.20],["TELUR AYAM -GRED B 30'S",1,11.10],["TELUR AYAM -GRED C 30'S",1,10.80],["AYAM BISMI FFC 12",2,45.00],["AYAM BISMI FFC 9",2,41.00],["FFC DRUMSTICK THIGH 1KG",1,20.50]];
  function demo() {
    var s = 0, cart = {items: [], discount: 0}, n = DEMO.length;
    render(cart);
    setInterval(function () {
      if (s < n) { var d = DEMO[s]; cart.items.push({name: d[0], qty: d[1], price: d[2]}); }
      else if (s === n) cart.discount = 5;
      else if (s === n + 3) { cart.items = []; cart.discount = 0; }
      render(cart); s = (s + 1) % (n + 5);
    }, 3000);
  }
  if (C.ws) connect(); else demo();

  /* ---- slide promosi ---- */
  var sig = null, idx = 0, timer = null;
  function addQ(u, v) { return u + (u.indexOf('?') < 0 ? '?' : '&') + 'v=' + v; }
  function getList() {
    var g = C.github || {};
    if (C.promoSource === 'github' && g.owner) {
      return fetch('https://api.github.com/repos/' + g.owner + '/' + g.repo + '/contents/' + (g.folder || 'promo') + '?ref=' + (g.branch || 'main'), {cache: 'no-store'})
        .then(function (r) { if (!r.ok) throw 0; return r.json(); })
        .then(function (j) {
          return j.filter(function (f) { return f.type === 'file' && /\.(jpe?g|png|webp)$/i.test(f.name); })
            .sort(function (a, b) { return a.name.localeCompare(b.name); })
            .map(function (f) { return {src: addQ(f.download_url, f.sha.slice(0, 7)), sig: f.name + f.sha}; });
        });
    }
    return fetch('promo/manifest.json?t=' + Date.now(), {cache: 'no-store'})
      .then(function (r) { if (!r.ok) throw 0; return r.json(); })
      .then(function (m) {
        return (m.images || []).map(function (n) { return {src: addQ('promo/' + encodeURIComponent(n), m.version || 0), sig: n + (m.version || 0)}; });
      });
  }
  function slides() { return Array.prototype.slice.call($('stage').querySelectorAll('.slide')); }
  function show(i) {
    var s = slides(); if (!s.length) return;
    idx = (i + s.length) % s.length;
    s.forEach(function (el, k) { el.classList.toggle('on', k === idx); });
    var d = $('dots').children; for (var k = 0; k < d.length; k++) d[k].classList.toggle('on', k === idx);
  }
  function dots() {
    var d = $('dots'); d.textContent = '';
    slides().forEach(function () { var x = document.createElement('div'); x.className = 'dot'; d.appendChild(x); });
  }
  function build(list) {
    var st = $('stage'); st.textContent = ''; clearInterval(timer);
    if (!list.length) { var f = document.createElement('div'); f.className = 'fb'; f.textContent = C.shopName; st.appendChild(f); $('dots').textContent = ''; return; }
    list.forEach(function (it) {
      var im = new Image(); im.className = 'slide'; im.alt = '';
      im.onerror = function () { var was = slides().indexOf(im); im.remove(); dots(); show(was); };
      im.src = it.src; st.appendChild(im);
    });
    dots(); show(0);
    timer = setInterval(function () { show(idx + 1); }, (C.slideSeconds || 20) * 1000);
  }
  function refresh() {
    getList().then(function (l) {
      var s = l.map(function (x) { return x.sig; }).join('|');
      if (s !== sig) { sig = s; build(l); }
    }).catch(function () { if (sig === null) { sig = ''; build([]); } /* luar talian: kekalkan slide semasa */ });
  }
  refresh(); setInterval(refresh, (C.refreshMinutes || 5) * 60000);

  /* ---- skrin sentiasa hidup & skrin penuh ---- */
  function wl() { try { if (navigator.wakeLock) navigator.wakeLock.request('screen').catch(function () {}); } catch (e) {} }
  wl(); document.addEventListener('visibilitychange', function () { if (!document.hidden) wl(); });
  document.addEventListener('click', function () {
    var d = document.documentElement; if (!document.fullscreenElement && d.requestFullscreen) d.requestFullscreen().catch(function () {});
  }, {once: true});
})();
