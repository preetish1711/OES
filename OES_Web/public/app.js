const state = {
    user: null,
    currentScreen: 'auth-screen',
    isRegistering: false,
    questions: [],
    currentExam: {
        score: 0,
        currentIndex: 0,
        timeLeft: 15 * 60,
        timerId: null,
        violation: false
    }
};

const screens = ['auth-screen', 'student-dashboard', 'admin-dashboard', 'exam-screen'];

// --- Utility Functions ---
function showScreen(screenId) {
    screens.forEach(s => document.getElementById(s).classList.add('hidden'));
    const el = document.getElementById(screenId);
    el.classList.remove('hidden');
    el.classList.add('animate-in');
    state.currentScreen = screenId;
}

function updateUI() {
    if (state.user) {
        const role = state.user.role ? state.user.role.toLowerCase() : '';
        if (role === 'admin' || role === 'teacher') {
            document.getElementById('admin-name').innerText = state.user.name;
        } else {
            document.getElementById('student-name').innerText = state.user.name;
        }
    }
}

// --- Custom Modal System ---
const modalLayer = document.getElementById('modal-layer');
const modalTitle = document.getElementById('modal-title');
const modalContent = document.getElementById('modal-content');
const modalConfirm = document.getElementById('modal-confirm');
const modalCancel = document.getElementById('modal-cancel');

function showModal(title, contentHTML, onConfirm) {
    modalTitle.innerText = title;
    modalContent.innerHTML = contentHTML;
    modalLayer.classList.remove('hidden');
    
    modalConfirm.onclick = () => {
        onConfirm();
        modalLayer.classList.add('hidden');
    };
    modalCancel.onclick = () => {
        modalLayer.classList.add('hidden');
    };
}

// --- API Calls ---
async function apiCall(method, url, data = null) {
    try {
        const options = {
            method,
            headers: { 'Content-Type': 'application/json' }
        };
        if (data) options.body = JSON.stringify(data);
        const res = await fetch(url, options);
        return await res.json();
    } catch (e) {
        console.error("API Error:", e);
        return { error: "Network communication failure" };
    }
}

// --- Auth ---
document.getElementById('login-btn').onclick = handleLogin;
document.getElementById('toggle-auth-btn').onclick = () => {
    state.isRegistering = !state.isRegistering;
    document.getElementById('auth-title').innerText = state.isRegistering ? 'Create Account' : 'Welcome Back';
    document.getElementById('auth-subtitle').innerText = state.isRegistering ? 'Sign up as a student' : 'Please enter your details to login';
    document.getElementById('login-btn').innerText = state.isRegistering ? 'Register' : 'Login to Dashboard';
    document.getElementById('toggle-auth-btn').innerText = state.isRegistering ? 'Back to Login' : 'Create Student Account';
};

async function handleLogin() {
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;

    if (state.isRegistering) {
        showModal("Complete Profile", `
            <div class="form-group">
                <label>Full Name</label>
                <input id="reg-name" placeholder="John Doe">
            </div>
        `, async () => {
            const name = document.getElementById('reg-name').value;
            if (!name) return;
            const res = await apiCall('POST', '/api/register', { name, email, password });
            if (res.error) showModal("Error", `<p>${res.error}</p>`, () => {});
            else {
                state.isRegistering = false;
                showModal("Success", "<p>Registration successful! Please login now.</p>", () => {
                    document.getElementById('toggle-auth-btn').click();
                });
            }
        });
    } else {
        const res = await apiCall('POST', '/api/login', { email, password });
        if (res.error) showModal("Login Failed", `<p>${res.error}</p>`, () => {});
        else {
            state.user = res;
            updateUI();
            const role = state.user.role ? state.user.role.toLowerCase() : '';
            if (role === 'admin' || role === 'teacher') {
                showScreen('admin-dashboard');
                switchAdminView('questions');
            } else {
                showScreen('student-dashboard');
                loadStudentDashboardData();
            }
        }
    }
}

// --- Student Logic ---
async function loadStudentDashboardData() {
    const questions = await apiCall('GET', '/api/questions');
    state.questions = questions;
    document.getElementById('question-count-info').innerText = `${questions.length} questions available for this exam.`;
}

document.getElementById('start-exam-btn').onclick = startExam;
document.getElementById('student-logout').onclick = logout;

function startExam() {
    if (state.questions.length === 0) return showModal("No Data", "<p>No questions are currently available. Contact admin.</p>", () => {});
    
    state.currentExam = {
        score: 0,
        correctCount: 0,
        incorrectCount: 0,
        currentIndex: 0,
        timeLeft: 15 * 60,
        violation: false
    };
    
    state.questions = state.questions.sort(() => Math.random() - 0.5);
    showScreen('exam-screen');
    renderQuestion();
    startTimer();
}

function startTimer() {
    if (state.currentExam.timerId) clearInterval(state.currentExam.timerId);
    state.currentExam.timerId = setInterval(() => {
        state.currentExam.timeLeft--;
        const mins = Math.floor(state.currentExam.timeLeft / 60);
        const secs = state.currentExam.timeLeft % 60;
        document.getElementById('exam-timer').innerText = `${mins < 10 ? '0' : ''}${mins}:${secs < 10 ? '0' : ''}${secs}`;
        
        if (state.currentExam.timeLeft <= 0) finishExam(false);
    }, 1000);
}

function renderQuestion() {
    const q = state.questions[state.currentExam.currentIndex];
    document.getElementById('question-text').innerText = `Q${state.currentExam.currentIndex + 1}. ${q.question}`;
    
    const container = document.getElementById('options-container');
    container.innerHTML = '';
    
    [q.option1, q.option2, q.option3, q.option4].forEach((opt, idx) => {
        const div = document.createElement('div');
        div.className = 'option-item animate-in';
        div.style.animationDelay = `${idx * 0.1}s`;
        div.innerText = opt;
        div.onclick = () => {
            document.querySelectorAll('.option-item').forEach(el => el.classList.remove('selected'));
            div.classList.add('selected');
        };
        container.appendChild(div);
    });

    document.getElementById('exam-progress').style.width = `${(state.currentExam.currentIndex / state.questions.length) * 100}%`;
    document.getElementById('progress-text').innerText = `Question ${state.currentExam.currentIndex + 1} of ${state.questions.length}`;
}

document.getElementById('next-question-btn').onclick = () => {
    const selected = document.querySelector('.option-item.selected');
    if (!selected) return showModal("Required", "<p>Please select an answer to continue.</p>", () => {});

    const q = state.questions[state.currentExam.currentIndex];
    if (selected.innerText === q.correctAnswer) {
        state.currentExam.score += 4;
        state.currentExam.correctCount++;
    } else {
        state.currentExam.score -= 1;
        state.currentExam.incorrectCount++;
    }

    state.currentExam.currentIndex++;
    if (state.currentExam.currentIndex < state.questions.length) renderQuestion();
    else finishExam(false);
};

// --- Anti-Cheat ---
window.onblur = () => {
    if (state.currentScreen === 'exam-screen') {
        showModal("CHEATING DETECTED", "<p>Violation: Tab Switch / Minimization detected. The exam is now terminated with 0 score.</p>", () => {
            finishExam(true);
        });
    }
};

async function finishExam(violation) {
    clearInterval(state.currentExam.timerId);
    
    const result = {
        userId: state.user.id,
        score: violation ? 0 : state.currentExam.score,
        totalQuestions: state.questions.length,
        violation: violation
    };

    await apiCall('POST', '/api/results', result);
    
    document.getElementById('res-modal-title').innerText = violation ? "EXAM TERMINATED" : "Exam Complete";
    document.getElementById('res-modal-message').innerText = violation ? "Violation Detected: Tab Switch" : "Submission received successfully!";
    document.getElementById('final-score').innerText = result.score;
    document.getElementById('final-total').innerText = result.totalQuestions * 4;
    
    const correctCount = violation ? 0 : state.currentExam.correctCount;
    const incorrectCount = violation ? 0 : state.currentExam.incorrectCount;
    document.getElementById('score-breakdown').innerHTML = violation ? '' : `
        <span style="color: #4caf50; font-weight: 600;">✓ ${correctCount} Correct (+${correctCount * 4})</span>
        <span style="color: #f44336; font-weight: 600;">✗ ${incorrectCount} Incorrect (−${incorrectCount})</span>
    `;
    
    document.getElementById('result-modal').classList.remove('hidden');
}

document.getElementById('close-modal-btn').onclick = () => {
    document.getElementById('result-modal').classList.add('hidden');
    showScreen('student-dashboard');
};

// --- Admin Logic ---
document.getElementById('nav-users').onclick = () => switchAdminView('users');
document.getElementById('nav-questions').onclick = () => switchAdminView('questions');
document.getElementById('nav-results').onclick = () => switchAdminView('results');
document.getElementById('admin-logout').onclick = logout;

function switchAdminView(view) {
    document.querySelectorAll('.admin-view').forEach(v => v.classList.add('hidden'));
    document.querySelectorAll('.sidebar-menu button').forEach(b => b.classList.remove('active'));
    
    if (view === 'questions') {
        document.getElementById('admin-view-questions').classList.remove('hidden');
        document.getElementById('nav-questions').classList.add('active');
        loadQuestions();
    } else if (view === 'users') {
        document.getElementById('admin-view-users').classList.remove('hidden');
        document.getElementById('nav-users').classList.add('active');
        loadUsers();
    } else {
        document.getElementById('admin-view-results').classList.remove('hidden');
        document.getElementById('nav-results').classList.add('active');
        loadResults();
    }
}

// --- Data Management (Admin) ---
async function loadUsers() {
    const users = await apiCall('GET', '/api/users');
    document.getElementById('stat-total-users').innerText = users.length;
    const tbody = document.querySelector('#users-table tbody');
    tbody.innerHTML = '';
    users.forEach(u => {
        const tr = document.createElement('tr');
        const status = u.is_logged_in ? '<span style="color:var(--accent)">● Online</span>' : '<span style="color:var(--text-dim)">Offline</span>';
        const deleteBtn = u.id === state.user.id ? '' : `<button class="btn-secondary" onclick="deleteUser('${u.id}')">Delete</button>`;
        tr.innerHTML = `
            <td>${u.name}</td>
            <td>${u.email}</td>
            <td><span style="background: rgba(255,255,255,0.05); padding: 4px 8px; border-radius: 6px; font-size: 0.8rem;">${u.role}</span></td>
            <td>${status}</td>
            <td>${deleteBtn}</td>
        `;
        tbody.appendChild(tr);
    });
}

window.deleteUser = (id) => {
    showModal("Delete User", "<p>Are you sure you want to permanently remove this user and all their records?</p>", async () => {
        await apiCall('DELETE', `/api/users/${id}`);
        loadUsers();
    });
};

document.getElementById('open-add-user-modal').onclick = () => {
    showModal("Add New User", `
        <div class="form-group">
            <label>Name</label><input id="add-u-name">
        </div>
        <div class="form-group">
            <label>Email</label><input id="add-u-email">
        </div>
        <div class="form-group">
            <label>Password</label><input type="password" id="add-u-pass">
        </div>
        <div class="form-group">
            <label>Role</label>
            <select id="add-u-role" style="width:100%; padding:10px; border-radius:12px; background:var(--bg-dark); color:white; border:1px solid var(--glass-border);">
                <option>Student</option>
                <option>Teacher</option>
                <option>Admin</option>
            </select>
        </div>
    `, async () => {
        const name = document.getElementById('add-u-name').value;
        const email = document.getElementById('add-u-email').value;
        const password = document.getElementById('add-u-pass').value;
        const role = document.getElementById('add-u-role').value;
        if (name && email) {
            await apiCall('POST', '/api/users', { name, email, password, role });
            loadUsers();
        }
    });
};

async function loadQuestions() {
    const questions = await apiCall('GET', '/api/questions');
    document.getElementById('stat-total-questions').innerText = questions.length;
    const tbody = document.querySelector('#questions-table tbody');
    tbody.innerHTML = '';
    questions.forEach(q => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>${q.question}</td>
            <td>${q.correctAnswer}</td>
            <td><button class="btn-secondary" onclick="deleteQuestion('${q.id}')">Delete</button></td>
        `;
        tbody.appendChild(tr);
    });
}

window.deleteQuestion = (id) => {
    showModal("Delete Question", "<p>Remove this question from the bank?</p>", async () => {
        await apiCall('DELETE', `/api/questions/${id}`);
        loadQuestions();
    });
};

document.getElementById('open-add-question-modal').onclick = () => {
    showModal("Add Question", `
        <div class="form-group"><label>Question</label><input id="add-q-text"></div>
        <div class="form-group"><label>Option 1</label><input id="add-q-o1"></div>
        <div class="form-group"><label>Option 2</label><input id="add-q-o2"></div>
        <div class="form-group"><label>Option 3</label><input id="add-q-o3"></div>
        <div class="form-group"><label>Option 4</label><input id="add-q-o4"></div>
        <div class="form-group"><label>Correct Answer</label><input id="add-q-ans"></div>
    `, async () => {
        const data = {
            question: document.getElementById('add-q-text').value,
            option1: document.getElementById('add-q-o1').value,
            option2: document.getElementById('add-q-o2').value,
            option3: document.getElementById('add-q-o3').value,
            option4: document.getElementById('add-q-o4').value,
            correctAnswer: document.getElementById('add-q-ans').value
        };
        if (data.question && data.correctAnswer) {
            await apiCall('POST', '/api/questions', data);
            loadQuestions();
        }
    });
};

async function loadResults() {
    const results = await apiCall('GET', '/api/results');
    document.getElementById('stat-total-results').innerText = results.length;
    const tbody = document.querySelector('#results-table tbody');
    tbody.innerHTML = '';
    results.forEach(r => {
        const tr = document.createElement('tr');
        const status = r.violation ? '<span style="color:var(--warning)">⚠ MALPRACTICE</span>' : '<span style="color:var(--accent)">Valid</span>';
        tr.innerHTML = `
            <td>${r.studentName}</td>
            <td>${new Date(r.date).toLocaleDateString()}</td>
            <td style="font-weight:600;">${r.score} / ${r.totalQuestions * 4}</td>
            <td>${status}</td>
            <td><button class="btn-secondary" onclick="deleteResult('${r.id}')">Delete</button></td>
        `;
        tbody.appendChild(tr);
    });
}

window.deleteResult = (id) => {
    showModal("Delete Result", "<p>Delete this student record?</p>", async () => {
        await apiCall('DELETE', `/api/results/${id}`);
        loadResults();
    });
};

document.getElementById('delete-all-results').onclick = () => {
    showModal("WIPE DATA", "<p style='color:var(--warning)'>ARE YOU SURE? This will permanently delete ALL student results.</p>", async () => {
        await apiCall('DELETE', '/api/results-all');
        loadResults();
    });
};

document.getElementById('refresh-results').onclick = loadResults;

function logout() {
    state.user = null;
    showScreen('auth-screen');
    document.getElementById('email').value = '';
    document.getElementById('password').value = '';
}
