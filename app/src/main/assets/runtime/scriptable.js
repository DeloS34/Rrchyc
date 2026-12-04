// Scriptable-style API on top of the native bridge. Extend freely.
const console = {
  log: (...a) => __native.log(a.map(x => typeof x === 'object' ? JSON.stringify(x) : String(x)).join(' ')),
  warn: (...a) => console.log('[warn]', ...a),
  error: (...a) => console.log('[error]', ...a),
};

class Color {
  constructor(hex, alpha) { this.hex = hex; this.alpha = alpha === undefined ? 1 : alpha; }
  static white() { return new Color('#FFFFFF'); }
  static black() { return new Color('#000000'); }
  static gray() { return new Color('#8E8E93'); }
  static red() { return new Color('#FF453A'); }
  static green() { return new Color('#30D158'); }
  static blue() { return new Color('#0A84FF'); }
  static orange() { return new Color('#FF9F0A'); }
  static clear() { return new Color('#00000000'); }
}

class Font {
  constructor(size, bold) { this.size = size; this.bold = !!bold; }
  static systemFont(s) { return new Font(s, false); }
  static boldSystemFont(s) { return new Font(s, true); }
  static title1() { return new Font(28, true); }
  static headline() { return new Font(17, true); }
  static body() { return new Font(17, false); }
  static caption1() { return new Font(12, false); }
}

class WidgetText {
  constructor(t) { this.text = String(t); this.textColor = Color.white(); this.font = Font.systemFont(14); }
  serialize() { return { type: 'text', text: this.text, color: this.textColor.hex, size: this.font.size, bold: this.font.bold }; }
}

class Container {
  constructor() { this.items = []; }
  addText(t) { const x = new WidgetText(t); this.items.push(x); return x; }
  addSpacer(n) { this.items.push({ serialize: () => ({ type: 'spacer', length: n === undefined ? -1 : n }) }); }
  addStack() { const s = new WidgetStack(); this.items.push(s); return s; }
}
class WidgetStack extends Container {
  constructor() { super(); this.horizontal = false; }
  layoutHorizontally() { this.horizontal = true; }
  layoutVertically() { this.horizontal = false; }
  serialize() { return { type: 'stack', horizontal: this.horizontal, items: this.items.map(i => i.serialize()) }; }
}
class ListWidget extends Container {
  constructor() { super(); this.backgroundColor = new Color('#1C1C1E'); this.refreshMinutes = 15; }
  serialize() { return { bg: this.backgroundColor.hex, refresh: this.refreshMinutes, items: this.items.map(i => i.serialize()) }; }
  presentSmall() { Script.setWidget(this); } presentMedium() { Script.setWidget(this); } presentLarge() { Script.setWidget(this); }
}

const Script = {
  setWidget(w) { __native.setWidget(JSON.stringify(w.serialize())); },
  complete() {},
};

class Request {
  constructor(url) { this.url = url; this.method = 'GET'; this.headers = {}; this.body = ''; this.response = null; }
  async load() {
    const r = JSON.parse(__native.httpRequest(this.url, this.method, JSON.stringify(this.headers), this.body));
    this.response = { statusCode: r.status };
    if (r.error) throw new Error(r.error);
    return r.body;
  }
  async loadString() { return await this.load(); }
  async loadJSON() { return JSON.parse(await this.load()); }
}

const Device = {
  _i() { return JSON.parse(__native.deviceInfo()); },
  model() { return this._i().model; },
  systemVersion() { return this._i().systemVersion; },
  batteryLevel() { return this._i().battery; },
  isCharging() { return this._i().charging; },
  isUsingDarkAppearance() { return this._i().dark; },
  locale() { return this._i().locale; },
};

const Pasteboard = { paste: () => __native.clipboardGet(), copy: (t) => __native.clipboardSet(String(t)) };
const Clipboard = Pasteboard;

class Notification {
  constructor() { this.title = ''; this.body = ''; }
  async schedule() { __native.notify(this.title, this.body); }
}

const Location = {
  async current() {
    const r = JSON.parse(__native.location());
    if (r.error) throw new Error(r.error);
    return r;
  },
};

const CalendarEvent = {
  async between(from, to) {
    const r = JSON.parse(__native.calendarEvents(from.getTime(), to.getTime()));
    if (r.error) throw new Error(r.error);
    return r.map(e => ({ title: e.title, location: e.location, startDate: new Date(e.start), endDate: new Date(e.end) }));
  },
  async today() {
    const s = new Date(); s.setHours(0, 0, 0, 0);
    const e = new Date(s.getTime() + 86400000);
    return await CalendarEvent.between(s, e);
  },
};

const FileManager = {
  local() { return { readString: (n) => __native.readFile(n), writeString: (n, c) => __native.writeFile(n, c) }; },
};

const Safari = { open: (url) => __native.openUrl(url) };

function importModule(name) {
  const src = __native.readModule(name);
  if (!src) throw new Error('Module not found: ' + name);
  const module = { exports: {} };
  new Function('module', 'exports', src)(module, module.exports);
  return module.exports;
}
