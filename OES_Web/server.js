require('dotenv').config();
const express = require('express');
const { MongoClient } = require('mongodb');
const cors = require('cors');
const path = require('path');
const crypto = require('crypto');

const app = express();
const port = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());
app.use(express.static('public'));

const mongoUri = process.env.MONGODB_URI || "mongodb://localhost:27017";
const dbName = "oes_db";
let db;

MongoClient.connect(mongoUri)
    .then(client => {
        db = client.db(dbName);
        console.log(`Connected to Database: ${dbName}`);
    })
    .catch(console.error);

// --- Auth Routes ---
app.post('/api/login', async (req, res) => {
    const { email, password } = req.body;
    const user = await db.collection('Users').findOne({ email });
    if (!user) return res.status(401).json({ error: 'Invalid credentials' });
    if (user.password !== password) return res.status(401).json({ error: 'Invalid credentials' });
    
    // Clear potentially stuck session if the user explicitly confirms (in frontend confirmation dialog)
    // For now, we'll just return the user data.
    res.json(user);
});

app.post('/api/register', async (req, res) => {
    const { name, email, password } = req.body;
    const exist = await db.collection('Users').findOne({ email });
    if (exist) return res.status(400).json({ error: 'Email already registered' });
    
    const newUser = {
        id: crypto.randomUUID(),
        name, email, password,
        role: 'Student',
        failed_attempts: 0,
        is_logged_in: false
    };
    await db.collection('Users').insertOne(newUser);
    res.json({ success: true });
});

app.get('/api/users', async (req, res) => {
    const users = await db.collection('Users').find().toArray();
    res.json(users);
});

app.post('/api/users', async (req, res) => {
    const { name, email, password, role } = req.body;
    const newUser = {
        id: crypto.randomUUID(),
        name, email, password,
        role: role || 'Student',
        failed_attempts: 0,
        is_logged_in: false
    };
    await db.collection('Users').insertOne(newUser);
    res.json(newUser);
});

app.delete('/api/users/:id', async (req, res) => {
    await db.collection('Users').deleteOne({ id: req.params.id });
    res.json({ success: true });
});

// --- Questions Routes ---
app.get('/api/questions', async (req, res) => {
    const questions = await db.collection('Questions').find().toArray();
    res.json(questions);
});

app.post('/api/questions', async (req, res) => {
    const question = { ...req.body, id: crypto.randomUUID() };
    await db.collection('Questions').insertOne(question);
    res.json(question);
});

app.delete('/api/questions/:id', async (req, res) => {
    await db.collection('Questions').deleteOne({ id: req.params.id });
    res.json({ success: true });
});

// --- Results Routes ---
app.get('/api/results', async (req, res) => {
    const results = await db.collection('Results').find().toArray();
    const users = await db.collection('Users').find().toArray();
    const userMap = users.reduce((acc, user) => ({ ...acc, [user.id]: user.name }), {});
    
    const enrichedResults = results.map(r => ({
        ...r,
        studentName: userMap[r.userId] || 'Unknown'
    }));
    res.json(enrichedResults);
});

app.post('/api/results', async (req, res) => {
    const result = { 
        ...req.body, 
        id: crypto.randomUUID(),
        date: new Date()
    };
    await db.collection('Results').insertOne(result);
    res.json(result);
});

app.delete('/api/results/:id', async (req, res) => {
    await db.collection('Results').deleteOne({ id: req.params.id });
    res.json({ success: true });
});

app.delete('/api/results-all', async (req, res) => {
  await db.collection('Results').deleteMany({});
  res.json({ success: true });
});

app.listen(port, '0.0.0.0', () => {
    console.log(`OES Web Server running on port ${port}`);
    console.log(`Local:   http://localhost:${port}`);
    console.log(`Network: http://0.0.0.0:${port}`);
});
