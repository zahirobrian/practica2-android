const express = require('express');
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const { v4: uuidv4 } = require('uuid');

const app = express();
app.use(express.json());

const SECRET = 'clave_super_secreta_practica2';

// Base de datos en memoria
const users = [];
const tasks = [];

// ─── AUTH ───────────────────────────────────────────

// Registro
app.post('/auth/register', async (req, res) => {
  const { username, password } = req.body;
  if (!username || !password)
    return res.status(400).json({ error: 'Faltan campos' });
  if (users.find(u => u.username === username))
    return res.status(409).json({ error: 'Usuario ya existe' });

  const hashed = await bcrypt.hash(password, 10);
  users.push({ id: uuidv4(), username, password: hashed });
  res.status(201).json({ message: 'Usuario registrado' });
});

// Login
app.post('/auth/login', async (req, res) => {
  const { username, password } = req.body;
  const user = users.find(u => u.username === username);
  if (!user) return res.status(401).json({ error: 'Credenciales inválidas' });

  const valid = await bcrypt.compare(password, user.password);
  if (!valid) return res.status(401).json({ error: 'Credenciales inválidas' });

  const token = jwt.sign({ id: user.id, username }, SECRET, { expiresIn: '2h' });
  res.json({ token });
});

// ─── MIDDLEWARE JWT ──────────────────────────────────
function auth(req, res, next) {
  const header = req.headers['authorization'];
  if (!header) return res.status(401).json({ error: 'Sin token' });
  const token = header.replace('Bearer ', '');
  try {
    req.user = jwt.verify(token, SECRET);
    next();
  } catch {
    res.status(401).json({ error: 'Token inválido' });
  }
}

// ─── CRUD TAREAS ─────────────────────────────────────

// Crear tarea
app.post('/tasks', auth, (req, res) => {
  const { title, description } = req.body;
  if (!title) return res.status(400).json({ error: 'El título es requerido' });
  const task = { id: uuidv4(), title, description: description || '', done: false, userId: req.user.id };
  tasks.push(task);
  res.status(201).json(task);
});

// Obtener todas las tareas del usuario
app.get('/tasks', auth, (req, res) => {
  const userTasks = tasks.filter(t => t.userId === req.user.id);
  res.json(userTasks);
});

// Obtener tarea por ID
app.get('/tasks/:id', auth, (req, res) => {
  const task = tasks.find(t => t.id === req.params.id && t.userId === req.user.id);
  if (!task) return res.status(404).json({ error: 'Tarea no encontrada' });
  res.json(task);
});

// Actualizar tarea
app.put('/tasks/:id', auth, (req, res) => {
  const idx = tasks.findIndex(t => t.id === req.params.id && t.userId === req.user.id);
  if (idx === -1) return res.status(404).json({ error: 'Tarea no encontrada' });
  const { title, description, done } = req.body;
  if (title !== undefined) tasks[idx].title = title;
  if (description !== undefined) tasks[idx].description = description;
  if (done !== undefined) tasks[idx].done = done;
  res.json(tasks[idx]);
});

// Borrar tarea
app.delete('/tasks/:id', auth, (req, res) => {
  const idx = tasks.findIndex(t => t.id === req.params.id && t.userId === req.user.id);
  if (idx === -1) return res.status(404).json({ error: 'Tarea no encontrada' });
  tasks.splice(idx, 1);
  res.json({ message: 'Tarea eliminada' });
});

app.listen(3000, () => console.log('Backend corriendo en puerto 3000'));