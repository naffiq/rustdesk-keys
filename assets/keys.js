// One-way calls from the activity. No native interface is exposed to the page.
(() => {
  if (location.origin !== 'https://rustdesk.com' || !location.pathname.startsWith('/web/')) return false;
  if (window.deskKeysV1) return true;
  let owner = null, locks = 0;
  const held = new Set();
  function current(physical) {
    const s = window.curConn;
    if (!s || !s.isNormalRemoteSession?.() || !s.getPeerPlatform?.() ||
        typeof window.setByName !== 'function' || s.getToggleOption?.('view-only') ||
        s._serverPerms?.keyboardEnabled !== true || document.hidden) return null;
    if (physical) {
      const a = document.activeElement, hidden = document.getElementById('hiddenInput');
      if (!hidden || (a && a !== hidden && (a.isContentEditable || a.matches('input,textarea,select')))) return null;
    }
    return s;
  }
  function send(id, down) {
    if (!owner || owner !== window.curConn) return;
    window.setByName('flutter_key_event', JSON.stringify({
      usb_hid:id, down:String(down), lock_modes:locks
    }));
    if (down) held.add(id); else held.delete(id);
  }
  function release() {
    try {
      for (const id of [...held].reverse()) send(id, false);
    } finally {
      held.clear();
      owner = null;
    }
  }
  function ready(physical = true) {
    const s = current(physical);
    if (owner && owner !== s) release();
    owner = s;
    return !!s;
  }
  function chord(ids) {
    if (!ready(false)) return false;
    const added = [];
    try {
      for (const id of ids) if (!held.has(id)) { send(id, true); added.push(id); }
    } finally {
      for (const id of added.reverse()) send(id, false);
    }
    return true;
  }
  function key(id, down, lockBits, modifiers, shortcut) {
    if (!ready()) return false;
    locks = lockBits;
    if (!down) {
      if (held.has(id)) send(id, false);
      return true;
    }
    // Some keyboards report only a modifier bit with a shortcut.
    const extra = [];
    if (id < 224) for (let i=0; i<4; ++i) {
      if ((modifiers & (1<<i)) && !held.has(224+i) && !held.has(228+i)) {
        send(224+i, true); extra.push(224+i);
      }
    }
    try {
      if (shortcut && id === 65 && !(modifiers & 13)) return chord([226,43]);
      if (shortcut && id === 66 && !(modifiers & 13)) return chord([227,43]);
      if (!held.has(id) || id < 224) send(id, true);
      if (extra.length) send(id, false);
    } finally {
      for (const mod of extra.reverse()) send(mod, false);
    }
    return true;
  }
  window.addEventListener('blur', release);
  window.addEventListener('pagehide', release);
  document.addEventListener('visibilitychange', () => { if (document.hidden) release(); });
  window.deskKeysV1 = Object.freeze({ ready, release, key, chord });
  return true;
})()
