import express from 'express';
import bodyParser from 'body-parser';

const app = express();
app.use(bodyParser.json());

const users = new Map([['alice@example.com', { password: 'Password123!', role: 'user' }], ['admin@example.com', { password: 'AdminPass1!', role: 'admin' }]]);
const sessions = new Map<string, { email: string; expiresAt: number }>();
const storedItems = new Map<number, { id: number; name: string; value: number }>([[1, { id: 1, name: 'first item', value: 100 }]]);
let requestCount = 0;

function generateToken(email: string) {
  return Buffer.from(`${email}:${Date.now()}`).toString('base64');
}

app.post('/api/login', (req, res) => {
  const { email, password } = req.body;
  const user = users.get(email);
  if (!user || user.password !== password) {
    return res.status(401).json({ error: 'Invalid credentials' });
  }
  const token = generateToken(email);
  const expiry = Date.now() + 15 * 60 * 1000;
  sessions.set(token, { email, expiresAt: expiry });
  res.json({ token, expiresAt: expiry, role: user.role });
});

app.post('/api/forgot-password', (req, res) => {
  const { email } = req.body;
  if (!users.has(email)) {
    return res.status(404).json({ error: 'User not found' });
  }
  res.json({ status: 'reset email sent' });
});

app.get('/api/dashboard', (req, res) => {
  const auth = req.headers.authorization?.split(' ')[1];
  const session = auth ? sessions.get(auth) : undefined;
  if (!session || session.expiresAt < Date.now()) {
    return res.status(401).json({ error: 'Session expired or unauthorized' });
  }
  const role = users.get(session.email)?.role || 'user';
  res.json({ widgets: ['tasks', 'activity'], canSeeAdminPanel: role === 'admin' });
});

app.use('/api/items', (req, res, next) => {
  requestCount += 1;
  if (requestCount > 5) {
    return res.status(429).json({ error: 'Rate limit exceeded' });
  }
  next();
});

app.get('/api/items', (req, res) => {
  res.json(Array.from(storedItems.values()));
});

app.post('/api/items', (req, res) => {
  const { id, name, value } = req.body;
  if (!id || !name || typeof value !== 'number') {
    return res.status(400).json({ error: 'Invalid item payload' });
  }
  if (storedItems.has(id)) {
    return res.status(409).json({ error: 'Item already exists' });
  }
  storedItems.set(id, { id, name, value });
  res.status(201).json({ id, name, value });
});

app.put('/api/items/:id', (req, res) => {
  const id = Number(req.params.id);
  const item = storedItems.get(id);
  if (!item) {
    return res.status(404).json({ error: 'Item not found' });
  }
  const { name, value } = req.body;
  item.name = name ?? item.name;
  item.value = typeof value === 'number' ? value : item.value;
  res.json(item);
});

app.delete('/api/items/:id', (req, res) => {
  const id = Number(req.params.id);
  if (!storedItems.delete(id)) {
    return res.status(404).json({ error: 'Item not found' });
  }
  res.status(204).send();
});

app.get('/login', (req, res) => {
  res.send(`
<html>
<body>
<form id="login-form">
  <input id="email" name="email" />
  <input id="password" name="password" type="password" />
  <button id="submit" type="button">Login</button>
</form>
<script>
  document.getElementById('submit').addEventListener('click', async () => {
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;
    const resp = await fetch('/api/login', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ email, password }) });
    const data = await resp.json();
    document.body.innerText = JSON.stringify(data);
  });
</script>
</body>
</html>
  `);
});

app.get('/dashboard', (req, res) => {
  res.send(`<html><body><h1 data-test-id="dashboard-title">Dashboard</h1></body></html>`);
});

app.listen(4173, () => {
  console.log('TestMu demo server listening on http://localhost:4173');
});
