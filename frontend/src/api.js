const TOKEN_KEY = 'sharely.token';

export function getToken() {
  try {
    return localStorage.getItem(TOKEN_KEY);
  } catch {
    return null;
  }
}

export function setToken(token) {
  try {
    if (token) localStorage.setItem(TOKEN_KEY, token);
    else localStorage.removeItem(TOKEN_KEY);
  } catch {

  }
}

export class ApiError extends Error {
  constructor(status, problem) {
    super(problem?.detail || problem?.title || `Ошибка ${status}`);
    this.status = status;
    this.problem = problem;
  }
}

const listeners = new Set();
export function onUnauthorized(fn) {
  listeners.add(fn);
  return () => listeners.delete(fn);
}

function query(params) {
  if (!params) return '';
  const q = new URLSearchParams();
  Object.entries(params).forEach(([k, v]) => {
    if (v !== undefined && v !== null && v !== '') q.append(k, v);
  });
  const s = q.toString();
  return s ? `?${s}` : '';
}

export async function request(method, path, { body, params, headers } = {}) {
  const h = { Accept: 'application/json', ...headers };
  const token = getToken();
  if (token) h.Authorization = `Bearer ${token}`;
  if (body !== undefined) h['Content-Type'] = 'application/json';

  let res;
  try {
    res = await fetch(path + query(params), {
      method,
      headers: h,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
  } catch {
    throw new ApiError(0, { detail: 'Сервер недоступен. Проверьте, что бэкенд запущен.' });
  }

  if (res.status === 401) {
    setToken(null);
    listeners.forEach((fn) => fn());
  }
  if (res.status === 204) return null;

  const text = await res.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = { detail: text };
    }
  }
  if (!res.ok) throw new ApiError(res.status, data);
  return data;
}

const get = (p, params) => request('GET', p, { params });
const post = (p, body, params) => request('POST', p, { body, params });
const put = (p, body) => request('PUT', p, { body });

export const api = {

  register: (data) => post('/api/auth/register', data),
  login: (email, password) => post('/api/auth/login', { email, password }),
  me: () => get('/api/auth/me'),
  confirmEmail: (code) => post('/api/auth/email/confirm', { code }),
  resendEmail: () => post('/api/auth/email/resend'),
  forgotPassword: (email) => post('/api/auth/password/forgot', { email }),
  resetPassword: (userId, token, newPassword) => post('/api/auth/password/reset', { userId, token, newPassword }),

  categories: () => get('/api/catalog/categories'),
  points: () => get('/api/catalog/points'),
  models: (filter) => get('/api/catalog/models', filter),
  model: (id, start, end) => get(`/api/catalog/models/${id}`, { start, end }),
  calendar: (id, pointId, from, to) => get(`/api/catalog/models/${id}/calendar`, { pointId, from, to }),
  modelReviews: (id, page = 0) => get(`/api/catalog/models/${id}/reviews`, { page, size: 10 }),

  quote: (req) => post('/api/bookings/quote', req),
  book: (req) => post('/api/bookings', req),
  bookings: (page = 0) => get('/api/bookings', { page, size: 50, sort: 'id,desc' }),
  booking: (id) => get(`/api/bookings/${id}`),
  cancelBooking: (id) => post(`/api/bookings/${id}/cancel`),
  extensionQuote: (id, newEndDate) => post(`/api/bookings/${id}/extension/quote`, { newEndDate }),
  extend: (id, newEndDate) => post(`/api/bookings/${id}/extension`, { newEndDate }),
  buyoutQuote: (id) => get(`/api/bookings/${id}/buyout`),
  buyout: (id) => post(`/api/bookings/${id}/buyout`),
  cancelBuyout: (id) => post(`/api/bookings/${id}/buyout/cancel`),
  courierReturn: (id, address) => post(`/api/bookings/${id}/courier-return`, { address }),
  dispute: (id) => get(`/api/bookings/${id}/dispute`),
  openDispute: (id, body) => post(`/api/bookings/${id}/dispute`, body),

  passport: () => get('/api/profile/passport'),
  savePassport: (data) => put('/api/profile/passport', data),
  debt: () => get('/api/profile/debt'),
  payDebt: () => post('/api/profile/debt/pay'),

  gateway: () => get('/api/payments/gateway'),
  myPayments: (page = 0) => get('/api/payments/my', { page, size: 50, sort: 'id,desc' }),
  checkout: (paymentId) => post(`/api/payments/${paymentId}/checkout`),
  checkoutSession: (paymentId, successUrl, cancelUrl) =>
    post(`/api/payments/${paymentId}/checkout-session`, { successUrl, cancelUrl }),
  syncPayment: (paymentId) => post(`/api/payments/${paymentId}/sync`),
  testConfirm: (paymentId, paymentMethod = 'pm_card_visa') =>
    post(`/api/payments/${paymentId}/test-confirm`, { paymentMethod }),

  myRating: () => get('/api/rating/me'),
  myRatingHistory: (page = 0) => get('/api/rating/me/history', { page, size: 20, sort: 'id,desc' }),
  leaveReview: (rentalId, score, text) => post('/api/rating/reviews', { rentalId, score, text }),

  notifications: (page = 0) => get('/api/cabinet/notifications', { page, size: 50, sort: 'id,desc' }),
  unread: () => get('/api/cabinet/notifications/unread'),
  readNotification: (id) => post(`/api/cabinet/notifications/${id}/read`),
  readAll: () => post('/api/cabinet/notifications/read-all'),

  byCode: (code) => get(`/api/operations/rentals/by-code/${encodeURIComponent(code)}`),
  issue: (id, body) => post(`/api/operations/rentals/${id}/issue`, body),
  acceptReturn: (id, body) => post(`/api/operations/rentals/${id}/return`, body),
  staffPassport: (id) => get(`/api/operations/rentals/${id}/passport`),
  revealPassport: (id) => post(`/api/operations/rentals/${id}/passport/reveal`),
  inspectionQueue: () => get('/api/operations/inspections/queue'),
  startInspection: (rentalId) => post(`/api/operations/rentals/${rentalId}/inspection`),
  addDamage: (inspectionId, body) => post(`/api/operations/inspections/${inspectionId}/damages`, body),
  finishInspection: (inspectionId, body) => post(`/api/operations/inspections/${inspectionId}/finish`, body),
  damagePrices: () => get('/api/damage-prices', { size: 200 }),
};

export function rub(value) {
  if (value === null || value === undefined) return '—';
  const n = Number(value);
  return n.toLocaleString('ru-RU', { maximumFractionDigits: 2 }) + ' ₽';
}

export function date(value, opts = { day: 'numeric', month: 'long' }) {
  if (!value) return '—';
  return new Date(value).toLocaleDateString('ru-RU', opts);
}

export function dateTime(value) {
  if (!value) return '—';
  return new Date(value).toLocaleString('ru-RU', {
    day: 'numeric', month: 'long', hour: '2-digit', minute: '2-digit',
  });
}

export function isoDay(d) {
  const x = new Date(d);
  const m = String(x.getMonth() + 1).padStart(2, '0');
  const day = String(x.getDate()).padStart(2, '0');
  return `${x.getFullYear()}-${m}-${day}`;
}

export function addDays(d, n) {
  const x = new Date(d);
  x.setDate(x.getDate() + n);
  return x;
}

export function initials(name) {
  if (!name) return '?';
  return name.split(/\s+/).filter(Boolean).slice(0, 2).map((p) => p[0].toUpperCase()).join('');
}

export function plural(n, one, few, many) {
  const a = Math.abs(n) % 100;
  const b = a % 10;
  if (a > 10 && a < 20) return many;
  if (b > 1 && b < 5) return few;
  if (b === 1) return one;
  return many;
}

export const STATUS_LABEL = {
  AWAITING_PAYMENT: 'Ждет оплаты',
  CONFIRMED: 'Забронирована',
  ACTIVE: 'У вас',
  OVERDUE: 'Просрочена',
  INSPECTION: 'На проверке',
  CLOSED: 'Завершена',
  CANCELLED: 'Отменена',
  NO_SHOW: 'Не забрали',
};

export const STAFF_ROLES = ['EMPLOYEE', 'TECHNICIAN', 'MANAGER', 'ADMIN'];
