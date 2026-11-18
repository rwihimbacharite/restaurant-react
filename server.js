import express from 'express';
import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const app = express();
const DATA_FILE = path.join(__dirname, 'data', 'data.json');
const DATA_TEMPLATE_FILE = path.join(__dirname, 'data', 'data.example.json');
const RESTAURANTS = {
  'the-reserve': 'The Reserve',
  'ember-oak': 'Ember & Oak',
  'saffron-garden': 'Saffron Garden',
  'la-maison': 'La Maison',
  'sakura-table': 'Sakura Table',
  'coastal-catch': 'Coastal Catch'
};

app.use(express.json());

function readData() {
  const file = fs.existsSync(DATA_FILE) ? DATA_FILE : DATA_TEMPLATE_FILE;
  try {
    return JSON.parse(fs.readFileSync(file, 'utf8'));
  } catch (err) {
    console.error(`Failed to read ${path.basename(file)}:`, err.message);
    throw new Error('Data file could not be read: ' + err.message);
  }
}

function writeData(data) {
  try {
    fs.writeFileSync(DATA_FILE, JSON.stringify(data, null, 2));
  } catch (err) {
    console.error('Failed to write data.json:', err.message);
    throw new Error('Data file could not be written');
  }
}

const normalizeEmail = (value = '') => String(value).trim().toLowerCase();

const sanitizeUser = (user = {}) => {
  const { password: _password, _pw: _debugPassword, ...safe } = user;
  return safe;
};

const handle = (fn) => async (req, res) => {
  try {
    await fn(req, res);
  } catch (err) {
    console.error(err.message);
    if (!res.headersSent) res.status(500).json({ error: err.message || 'Internal server error' });
  }
};

// ── Data ──────────────────────────────────────────────────────────────────────
app.get('/api/data', handle((req, res) => res.json(readData())));

// ── Reservations ──────────────────────────────────────────────────────────────
app.post('/api/reservations', handle((req, res) => {
  const data = readData();
  const {
    name, contact, partySize, date, time,
    restaurantId = 'the-reserve',
    preorder = [],
    specialRequests = ''
  } = req.body || {};
  if (!name || !contact || !partySize || !date || !time)
    return res.status(400).json({ error: 'All fields required' });
  if (!RESTAURANTS[restaurantId])
    return res.status(400).json({ error: 'Choose a valid restaurant' });
  if (typeof specialRequests !== 'string' || specialRequests.length > 1000)
    return res.status(400).json({ error: 'Special requests must be 1000 characters or fewer' });
  if (!Array.isArray(preorder) || preorder.length > 100 || preorder.some(item =>
    !item || typeof item.name !== 'string' || !item.name.trim() ||
    !Number.isInteger(item.quantity) || item.quantity < 1 || item.quantity > 20
  ))
    return res.status(400).json({ error: 'Preorder items must have a name and a quantity between 1 and 20' });

  const { openTime, closeTime, slotInterval } = data.restaurant;
  const toMins = t => { const [h, m] = t.split(':').map(Number); return h * 60 + m; };
  const resMins = toMins(time);

  if (resMins < toMins(openTime) || resMins >= toMins(closeTime) - slotInterval)
    return res.status(400).json({ error: 'Time outside restaurant hours' });
  if ((resMins - toMins(openTime)) % slotInterval !== 0)
    return res.status(400).json({ error: 'Invalid time slot' });

  const resEnd = resMins + slotInterval;
  const availableTable = data.tables.find(t => {
    if (t.capacity < partySize) return false;
    return !data.reservations.some(r => {
      if (r.tableId !== t.id || r.date !== date || (r.restaurantId || 'the-reserve') !== restaurantId) return false;
      if (r.status === 'rejected' || r.status === 'cancelled') return false;
      const rStart = toMins(r.time);
      return resMins < rStart + slotInterval && resEnd > rStart;
    });
  });

  if (!availableTable)
    return res.status(409).json({ error: 'No available tables for that time and party size' });

  const reservation = {
    id: Date.now().toString(), name, contact,
    partySize: Number(partySize), date, time,
    restaurantId,
    restaurantName: RESTAURANTS[restaurantId],
    preorder: preorder.map(item => ({ name: item.name.trim(), quantity: item.quantity })),
    specialRequests: specialRequests.trim(),
    tableId: availableTable.id, tableName: availableTable.name,
    status: 'pending', createdAt: new Date().toISOString()
  };
  data.reservations.push(reservation);
  writeData(data);
  res.status(201).json(reservation);
}));

app.get('/api/reservations/:id', handle((req, res) => {
  const r = readData().reservations.find(r => r.id === req.params.id);
  if (!r) return res.status(404).json({ error: 'Not found' });
  res.json(r);
}));

app.put('/api/reservations/:id/cancel', handle((req, res) => {
  const data = readData();
  const r = data.reservations.find(r => r.id === req.params.id);
  if (!r) return res.status(404).json({ error: 'Not found' });
  if (r.status === 'seated') return res.status(400).json({ error: 'Cannot cancel a seated reservation' });
  r.status = 'cancelled';
  const table = data.tables.find(t => t.id === r.tableId);
  if (table) table.occupied = false;
  writeData(data);
  res.json(r);
}));

app.put('/api/reservations/:id', handle((req, res) => {
  const data = readData();
  const idx = data.reservations.findIndex(r => r.id === req.params.id);
  if (idx === -1) return res.status(404).json({ error: 'Not found' });
  const r = data.reservations[idx];
  if (r.status === 'seated' || r.status === 'cancelled')
    return res.status(400).json({ error: 'Cannot modify this reservation' });

  const { name, contact, partySize, date, time, specialRequests = r.specialRequests || '' } = req.body || {};
  if (typeof specialRequests !== 'string' || specialRequests.length > 1000)
    return res.status(400).json({ error: 'Special requests must be 1000 characters or fewer' });
  const { slotInterval, openTime, closeTime } = data.restaurant;
  const toMins = t => { const [h, m] = t.split(':').map(Number); return h * 60 + m; };
  const resMins = toMins(time);

  if (resMins < toMins(openTime) || resMins >= toMins(closeTime) - slotInterval)
    return res.status(400).json({ error: 'Time outside restaurant hours' });

  const resEnd = resMins + slotInterval;
  const availableTable = data.tables.find(t => {
    if (t.capacity < partySize) return false;
    return !data.reservations.some((res, i) => {
      if (i === idx || res.tableId !== t.id || res.date !== date || (res.restaurantId || 'the-reserve') !== r.restaurantId) return false;
      if (res.status === 'rejected' || res.status === 'cancelled') return false;
      const rStart = toMins(res.time);
      return resMins < rStart + slotInterval && resEnd > rStart;
    });
  });

  if (!availableTable)
    return res.status(409).json({ error: 'No available tables for that time and party size' });

  Object.assign(r, { name, contact, partySize: Number(partySize), date, time, specialRequests: specialRequests.trim(), tableId: availableTable.id, tableName: availableTable.name, status: 'pending' });
  writeData(data);
  res.json(r);
}));

// ── Admin ─────────────────────────────────────────────────────────────────────
app.put('/api/admin/reservations/:id/status', handle((req, res) => {
  const { password, status } = req.body || {};
  const data = readData();
  if (password !== data.restaurant.adminPassword)
    return res.status(401).json({ error: 'Unauthorized' });
  const r = data.reservations.find(r => r.id === req.params.id);
  if (!r) return res.status(404).json({ error: 'Not found' });
  r.status = status;
  const table = data.tables.find(t => t.id === r.tableId);
  if (table) {
    if (status === 'seated') table.occupied = true;
    if (status === 'completed' || status === 'cancelled') table.occupied = false;
  }
  writeData(data);
  res.json(r);
}));

app.post('/api/admin/tables', handle((req, res) => {
  const { password, name, capacity } = req.body || {};
  const data = readData();
  if (password !== data.restaurant.adminPassword)
    return res.status(401).json({ error: 'Unauthorized' });
  const table = { id: Date.now(), name, capacity: Number(capacity), occupied: false };
  data.tables.push(table);
  writeData(data);
  res.status(201).json(table);
}));

app.put('/api/admin/tables/:id', handle((req, res) => {
  const { password, name, capacity } = req.body || {};
  const data = readData();
  if (password !== data.restaurant.adminPassword)
    return res.status(401).json({ error: 'Unauthorized' });
  const table = data.tables.find(t => t.id === Number(req.params.id));
  if (!table) return res.status(404).json({ error: 'Not found' });
  if (name) table.name = name;
  if (capacity) table.capacity = Number(capacity);
  writeData(data);
  res.json(table);
}));

app.delete('/api/admin/users/:id', handle((req, res) => {
  const { password } = req.body || {};
  const data = readData();
  if (password !== data.restaurant.adminPassword)
    return res.status(401).json({ error: 'Unauthorized' });
  const idx = (data.users || []).findIndex(u => u.id === req.params.id);
  if (idx === -1) return res.status(404).json({ error: 'User not found' });
  data.users.splice(idx, 1);
  writeData(data);
  res.json({ success: true });
}));

// ── DateTime ──────────────────────────────────────────────────────────────────
app.get('/api/datetime', handle((req, res) => {
  const now = new Date();
  res.json({ iso: now.toISOString(), date: now.toDateString(), time: now.toTimeString().split(' ')[0], timestamp: now.getTime() });
}));

// ── Auth ──────────────────────────────────────────────────────────────────────
app.post('/api/auth/register', handle((req, res) => {
  const name = String(req.body?.name ?? '').trim();
  const email = normalizeEmail(req.body?.email ?? '');
  const phone = String(req.body?.phone ?? '').trim();
  const password = String(req.body?.password ?? '').trim();

  if (!name || !email || !password)
    return res.status(400).json({ error: 'Name, email and password required' });
  if (password.length < 6)
    return res.status(400).json({ error: 'Password must be at least 6 characters' });

  const data = readData();
  const users = Array.isArray(data.users) ? data.users : [];
  if (users.find(u => normalizeEmail(u.email) === email))
    return res.status(409).json({ error: 'Email already registered' });

  const user = { id: Date.now().toString(), name, email, phone: phone || '', role: 'user', createdAt: new Date().toISOString() };
  data.users = [...users, { ...user, password }];
  writeData(data);
  res.status(201).json(sanitizeUser(user));
}));

app.post('/api/auth/login', handle((req, res) => {
  const email = normalizeEmail(req.body?.email ?? '');
  const password = String(req.body?.password ?? '');

  if (!email || !password)
    return res.status(400).json({ error: 'Email and password are required' });

  const data = readData();
  const users = Array.isArray(data.users) ? data.users : [];
  const configuredAdminEmail = normalizeEmail(data.restaurant.adminEmail ?? 'admin@thereserve.com');
  const adminAliases = new Set([configuredAdminEmail, 'admin@reserve.com', 'admin@thereserve.com']);
  const matchingAdmin = [...adminAliases].find(alias => alias === email);
  const adminUser = users.find(u => normalizeEmail(u.email) === configuredAdminEmail && u.password === data.restaurant.adminPassword)
    || users.find(u => normalizeEmail(u.email) === 'admin@reserve.com' && u.password === data.restaurant.adminPassword)
    || users.find(u => normalizeEmail(u.email) === 'admin@thereserve.com' && u.password === data.restaurant.adminPassword);

  if (matchingAdmin && password === data.restaurant.adminPassword) {
    return res.json({
      id: adminUser?.id || 'admin',
      name: adminUser?.name || 'Admin',
      email: matchingAdmin,
      role: 'admin',
      _pw: password
    });
  }

  const user = users.find(u => normalizeEmail(u.email) === email && u.password === password);
  if (!user) return res.status(401).json({ error: 'Invalid email or password' });

  res.json({ ...sanitizeUser(user), role: user.role || 'user' });
}));

// ── Global error handler ──────────────────────────────────────────────────────
app.use((err, req, res, next) => {
  console.error('Unhandled error:', err.message);
  if (!res.headersSent) res.status(500).json({ error: err.message || 'Internal server error' });
});

app.listen(3001, () => console.log('Server running at http://localhost:3001'));
