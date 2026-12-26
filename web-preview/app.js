// Visual simulation of the launcher. Nothing here places calls or stores data.

const DEMO_PIN = '1234';
const PAGE = 4;

const initial = () => ({
  contacts: [
    { name: 'María', number: '55 5555 0101', look: ['#f2c9a5', '#4a2c17', '#d9534f'] },
    { name: 'José', number: '55 5555 0102', look: ['#d9a57a', '#2b2b2b', '#2f6fb3'] },
    { name: 'Lupita', number: '55 5555 0103', look: ['#eab98f', '#7a3b12', '#8e44ad'] },
    { name: 'Doctora Ramírez', number: '55 5555 0104', look: ['#c98f63', '#1c1c1c', '#f5f5f5'] },
    { name: 'Carmen', number: '55 5555 0105', look: ['#f2c9a5', '#9a9a9a', '#e08e0b'] },
  ],
  apps: [
    { name: 'WhatsApp', icon: 'chat', on: true },
    { name: 'Cámara', icon: 'camera', on: true },
    { name: 'Galería', icon: 'photo', on: true },
    { name: 'Mensajes', icon: 'sms', on: false },
  ],
  secondary: true, scale: 1, theme: 'claro', confirm: true, haptics: true, locked: true,
});

// Stands in for the phone's own contacts, which the app opens with the system picker.
const AGENDA = [
  { name: 'Ana', number: '55 5555 0106', look: ['#d9a57a', '#2b2b2b', '#c2185b'] },
  { name: 'Miguel', number: '55 5555 0107', look: ['#f2c9a5', '#4a2c17', '#1b7a2f'] },
  { name: 'Rosa', number: '55 5555 0108', look: ['#c98f63', '#7a3b12', '#2f6fb3'] },
  { name: 'Farmacia', number: '55 5555 0109', look: ['#eab98f', '#9a9a9a', '#f5f5f5'] },
];

let settings = initial();
let view = { name: 'home', page: 0 };
let unlocked = false;

const PATHS = {
  phone: 'M6.62 10.79c1.44 2.83 3.76 5.14 6.59 6.59l2.2-2.2c.27-.27.67-.36 1.02-.24 1.12.37 2.33.57 3.57.57.55 0 1 .45 1 1V20c0 .55-.45 1-1 1-9.39 0-17-7.61-17-17 0-.55.45-1 1-1h3.5c.55 0 1 .45 1 1 0 1.25.2 2.45.57 3.57.11.35.03.74-.25 1.02l-2.2 2.2z',
  home: 'M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z',
  history: 'M13 3a9 9 0 0 0-9 9H1l3.9 3.9L9 12H6a7 7 0 1 1 2.06 4.94l-1.42 1.42A9 9 0 1 0 13 3zm-1 5v5l4.28 2.54.72-1.21-3.5-2.08V8z',
  keypad: 'M4 3h4v4H4zm6 0h4v4h-4zm6 0h4v4h-4zM4 9h4v4H4zm6 0h4v4h-4zm6 0h4v4h-4zM4 15h4v4H4zm6 0h4v4h-4zm6 0h4v4h-4z',
  battery: 'M16 4h-2V2h-4v2H8a1 1 0 0 0-1 1v16a1 1 0 0 0 1 1h8a1 1 0 0 0 1-1V5a1 1 0 0 0-1-1z',
  back: 'M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20z',
  close: 'M19 6.41 17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z',
  more: 'M12 16l-7-7h14z',
  chat: 'M20 2H4a2 2 0 0 0-2 2v18l4-4h14a2 2 0 0 0 2-2V4a2 2 0 0 0-2-2z',
  sms: 'M20 4H4a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2zm0 4-8 5-8-5V6l8 5 8-5z',
  camera: 'M9 2 7.17 4H4a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2h-3.17L15 2zm3 15a5 5 0 1 1 0-10 5 5 0 0 1 0 10z',
  photo: 'M21 19V5a2 2 0 0 0-2-2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2zM8.5 13.5l2.5 3 3.5-4.5 4.5 6H5z',
};

const esc = (text) => text.replace(/[&<>"']/g, (c) => `&#${c.charCodeAt(0)};`);
const icon = (name) => `<svg viewBox="0 0 24 24" aria-hidden="true"><path d="${PATHS[name]}"/></svg>`;
const button = (act, label, { cls = '', value = '', pic = '', attrs = '' } = {}) =>
  `<button type="button" class="${cls}" data-act="${act}" data-value="${esc(String(value))}" ${attrs}>${pic}<span>${label}</span></button>`;
const homeButton = () => button('go', 'Volver al inicio', { cls: 'back', value: 'home', pic: icon('home') });
const title = (text) => `<h2 tabindex="-1">${text}</h2>`;

function avatar(contact, big = '') {
  const [skin, hair, shirt] = contact.look;
  return `<svg class="avatar ${big}" viewBox="0 0 80 80" aria-hidden="true">
    <rect width="80" height="80" fill="#cfe3d2"/><circle cx="40" cy="31" r="20" fill="${hair}"/>
    <path d="M10 84a30 26 0 0 1 60 0z" fill="${shirt}"/><ellipse cx="40" cy="37" rx="14" ry="17" fill="${skin}"/>
    <path d="M34 44q6 5 12 0" stroke="#7a3b2e" stroke-width="2" fill="none"/>
    <circle cx="35" cy="36" r="1.8" fill="#222"/><circle cx="45" cy="36" r="1.8" fill="#222"/></svg>`;
}

function clock() {
  const now = new Date();
  const time = new Intl.DateTimeFormat('es-MX', { hour: 'numeric', minute: '2-digit', hour12: true }).format(now);
  const date = new Intl.DateTimeFormat('es-MX', { weekday: 'long', day: 'numeric', month: 'long' }).format(now).replace(',', '');
  return `<div class="time">${time}</div><div class="date">${date[0].toUpperCase()}${date.slice(1)}</div>`;
}

function paged(items, card, moreLabel) {
  const pages = Math.max(1, Math.ceil(items.length / PAGE));
  const page = view.page % pages;
  const shown = items.slice(page * PAGE, page * PAGE + PAGE).map(card).join('');
  const more = pages > 1 ? button('page', moreLabel, { pic: icon('more') }) : '';
  return `<div class="cards">${shown}</div>${more}`;
}

const pressed = (on) => `aria-pressed="${on}"`;
const toggle = (key, label) =>
  `<button type="button" role="switch" aria-checked="${settings[key]}" class="switch" data-act="toggle" data-value="${key}"><span>${label}</span><span aria-hidden="true">${settings[key] ? 'Sí' : 'No'}</span></button>`;
const choice = (key, options) => `<div class="row">${options.map(([value, label]) =>
  button(`set-${key}`, label, { value, attrs: pressed(settings[key] === value) })).join('')}</div>`;

const KEYS = ['1', '2', '3', '4', '5', '6', '7', '8', '9'];

const VIEWS = {
  home: () => ['Inicio', `
    <div class="clock"><h2 tabindex="-1" id="clock">${clock()}</h2>
      <div class="battery">${icon('battery')}<span>Batería 80 %</span></div></div>
    ${button('go', 'LLAMAR', { cls: 'go call', value: 'call', pic: icon('phone') })}
    ${button('go', settings.secondary ? 'Más opciones' : 'Ajustes', { cls: 'quiet', value: settings.secondary ? 'apps' : 'admin' })}`],

  call: () => ['Llamar', `${title('¿A quién quiere llamar?')}
    ${settings.contacts.length
      ? paged(settings.contacts, (c) => `<button type="button" data-act="contact" data-value="${settings.contacts.indexOf(c)}">${avatar(c)}<span class="name">${esc(c.name)}</span>${icon('phone')}</button>`, 'Ver más contactos')
      : '<p class="center">Todavía no hay contactos. Un familiar puede agregarlos.</p>'}
    <div class="row tall">${button('go', 'Marcar número', { value: 'dial', pic: icon('keypad') })}${button('go', 'Recientes', { value: 'recents', pic: icon('history') })}</div>
    ${homeButton()}`],

  confirm: () => ['Confirmar llamada', `<div class="center">${view.contact.look ? avatar(view.contact, 'big') : ''}${title(`¿Llamar a ${esc(view.contact.name)}?`)}</div>
    <div class="stack">${button('ring', 'SÍ, LLAMAR', { cls: 'go', pic: icon('phone') })}${button('go', 'NO, VOLVER', { cls: 'bad', value: 'home', pic: icon('close') })}</div>`],

  ringing: () => ['Llamada simulada', `<div class="center">${view.contact.look ? avatar(view.contact, 'big') : ''}${title(`Llamando a ${esc(view.contact.name)}…`)}
      <p>Llamada simulada. En el teléfono real se abre la aplicación Teléfono de Android.</p></div>
    <div class="stack">${button('go', 'COLGAR', { cls: 'bad', value: 'home', pic: icon('phone') })}</div>`],

  dial: () => ['Marcar un número', `${title('Marcar un número')}
    <div class="number" role="status">${esc(view.digits ?? '')}</div>
    <div class="keys">${KEYS.map((k) => button('digit', k, { value: k })).join('')}${button('erase', 'Borrar', { cls: 'small' })}${button('digit', '0', { value: '0' })}${button('dial', 'Llamar', { cls: 'go small', pic: icon('phone') })}</div>
    ${homeButton()}`],

  recents: () => ['Llamadas recientes', `${title('Llamadas recientes')}
    <div class="center"><p>En el teléfono real se abre el historial de la aplicación Teléfono.</p></div>${homeButton()}`],

  apps: () => ['Más opciones', `${title('Más opciones')}
    ${paged(settings.apps.filter((a) => a.on), (a) => button('app', a.name, { value: a.name, pic: icon(a.icon) }), 'Ver más')}
    ${button('go', 'Ajustes para familiares', { cls: 'quiet', value: 'admin' })}${homeButton()}`],

  app: () => [view.app, `<div class="center">${title(esc(view.app))}<p>Aquí se abriría la aplicación.</p></div>${homeButton()}`],

  pin: () => ['PIN', `${title('Escriba el PIN')}
    <div class="number" role="status" aria-label="${(view.digits ?? '').length} de 4 dígitos">${'●'.repeat((view.digits ?? '').length)}${'○'.repeat(4 - (view.digits ?? '').length)}</div>
    <p class="error" role="alert" style="text-align:center">${view.error ?? ''}</p>
    <div class="keys">${KEYS.map((k) => button('pin', k, { value: k })).join('')}${button('erase', 'Borrar', { cls: 'small' })}${button('pin', '0', { value: '0' })}<span></span></div>
    ${homeButton()}`],

  admin: () => ['Ajustes para familiares', `${title('Ajustes para familiares')}
    <div class="scroll">
      <h3>Contactos favoritos</h3>
      ${settings.contacts.map((c, i) => `<div class="item"><span>${esc(c.name)}<br><small>${esc(c.number)}</small></span>${button('remove', 'Quitar', { value: i, attrs: `aria-label="Quitar a ${esc(c.name)}"` })}</div>`).join('')}
      ${button('go', 'Elegir de la agenda', { value: 'agenda' })}
      <p>O escríbalo a mano:</p>
      <form class="stack" id="add"><label>Nombre<input name="name" required maxlength="30" autocomplete="off"></label>
        <label>Número ficticio<input name="number" type="tel" required maxlength="20" autocomplete="off"></label>
        <button type="submit">Agregar contacto</button></form>
      <h3>Pantalla «Más opciones»</h3>
      ${toggle('secondary', 'Mostrar «Más opciones»')}
      ${settings.apps.map((a, i) => `<button type="button" role="switch" aria-checked="${a.on}" class="switch" data-act="app-toggle" data-value="${i}"><span>${a.name}</span><span aria-hidden="true">${a.on ? 'Sí' : 'No'}</span></button>`).join('')}
      <h3>Tamaño de los textos</h3>
      ${choice('scale', [[1, 'Normal'], [1.15, 'Grande'], [1.3, 'Muy grande']])}
      <h3>Colores</h3>
      ${choice('theme', [['claro', 'Claro'], ['oscuro', 'Oscuro'], ['contraste', 'Alto contraste']])}
      <h3>Uso</h3>
      ${toggle('confirm', 'Preguntar antes de llamar')}
      ${toggle('haptics', 'Vibrar al tocar')}
      ${toggle('locked', 'Pedir PIN para cambiar ajustes')}
      <h3>Teléfono</h3>
      ${button('restore', 'Restaurar la configuración original')}
    </div>${homeButton()}`],

  agenda: () => ['Elegir de la agenda', `${title('Elegir de la agenda')}
    <p>Contactos de ejemplo. En el teléfono real se abre su agenda.</p>
    <div class="scroll">${AGENDA.map((c, i) => `<button type="button" data-act="pick" data-value="${i}">${avatar(c)}<span class="name">${esc(c.name)}</span></button>`).join('')}</div>
    ${button('go', 'Volver a los ajustes', { value: 'admin' })}`],
};

const screen = document.getElementById('screen');

function render(next = view) {
  const changed = next.name !== view.name;
  const focused = document.activeElement?.dataset ?? {};
  const scroll = screen.querySelector('.scroll')?.scrollTop ?? 0;
  view = next;
  const [name, html] = VIEWS[view.name]();
  document.title = `${name} · Demo de Sencillo Launcher`;
  screen.innerHTML = `<div class="view" data-theme="${settings.theme}" style="--scale:${settings.scale}">${html}</div>`;
  if (changed) return screen.querySelector('h2').focus({ preventScroll: true });
  const list = screen.querySelector('.scroll');
  if (list) list.scrollTop = scroll;
  if (focused.act) screen.querySelector(`[data-act="${focused.act}"][data-value="${CSS.escape(focused.value)}"]`)?.focus({ preventScroll: true });
}

function go(name) {
  if (name === 'admin' && settings.locked && !unlocked) return render({ name: 'pin', page: 0 });
  if (name === 'home') unlocked = false;
  render({ name, page: 0 });
}

const call = (contact) => render({ name: settings.confirm ? 'confirm' : 'ringing', page: 0, contact });

const ACTIONS = {
  go,
  contact: (i) => call(settings.contacts[i]),
  ring: () => render({ ...view, name: 'ringing' }),
  page: () => render({ ...view, page: view.page + 1 }),
  digit: (d) => render({ ...view, digits: ((view.digits ?? '') + d).slice(0, 15) }),
  erase: () => render({ ...view, digits: (view.digits ?? '').slice(0, -1), error: '' }),
  dial: () => view.digits && call({ name: view.digits }),
  app: (name) => render({ name: 'app', page: 0, app: name }),
  pin(d) {
    const digits = (view.digits ?? '') + d;
    if (digits.length < 4) return render({ ...view, digits, error: '' });
    if (digits !== DEMO_PIN) return render({ ...view, digits: '', error: 'PIN incorrecto. En la demo es 1234.' });
    unlocked = true;
    go('admin');
  },
  toggle(key) { settings[key] = !settings[key]; render(); },
  'app-toggle'(i) { settings.apps[i].on = !settings.apps[i].on; render(); },
  'set-scale'(v) { settings.scale = Number(v); render(); },
  'set-theme'(v) { settings.theme = v; render(); },
  pick(i) {
    if (!settings.contacts.some((c) => c.number === AGENDA[i].number)) settings.contacts.push(AGENDA[i]);
    go('admin');
  },
  remove(i) { settings.contacts.splice(i, 1); render(); },
  restore() { if (confirm('¿Borrar los cambios y volver a la configuración original?')) { settings = initial(); render(); } },
};

screen.addEventListener('click', (event) => {
  const target = event.target.closest('[data-act]');
  if (!target) return;
  if (settings.haptics) navigator.vibrate?.(20);
  ACTIONS[target.dataset.act](target.dataset.value);
});

screen.addEventListener('submit', (event) => {
  event.preventDefault();
  const data = new FormData(event.target);
  const name = data.get('name').trim();
  if (!name) return;
  settings.contacts.push({ name, number: data.get('number').trim(), look: ['#eab98f', '#555', '#1b7a2f'] });
  render();
});

setInterval(() => {
  const el = document.getElementById('clock');
  if (el) el.innerHTML = clock();
}, 5000);

render();
screen.querySelector('h2').blur();
