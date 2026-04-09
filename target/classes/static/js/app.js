/* ============================================
   SIPNA - app.js
   Lógica principal, dados mock e utilitários
   ============================================ */

'use strict';

/* ── Dados Mock ── */
const SIPNA_DATA = {
  usuarios: [],
  escolas: [],
  alunos: [],
  professores: [],
  materias: [],
  boletim: [],
  aulas: [],
};

const API_BASE_URL = 'http://localhost:8080/api';

const Api = {
  async request(path, options = {}) {
    const response = await fetch(`${API_BASE_URL}${path}`, {
      headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
      ...options,
    });

    let payload = null;
    try { payload = await response.json(); } catch (_) { payload = null; }

    if (!response.ok) {
      const msg = payload?.erro || `Erro HTTP ${response.status}`;
      throw new Error(msg);
    }
    return payload;
  },

  async login(username, password) {
    return this.request('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password }),
    });
  },

  async listarUsuarios() {
    return this.request('/usuarios', { method: 'GET' });
  },

  async criarUsuario({ username, password, perfil }) {
    return this.request('/usuarios', {
      method: 'POST',
      body: JSON.stringify({ username, password, perfil }),
    });
  },

  async removerUsuario(username) {
    return this.request(`/usuarios/${encodeURIComponent(username)}`, { method: 'DELETE' });
  },

  async boletimAluno(username) {
    return this.request(`/boletim?aluno=${encodeURIComponent(username)}`, { method: 'GET' });
  },

  async listarAlunos() {
    return this.request('/alunos', { method: 'GET' });
  },

  async listarDisciplinas() {
    return this.request('/disciplinas', { method: 'GET' });
  },

  async registrarAula({ disciplinaId, numeroAula, dataAula, professor, presentes }) {
    return this.request('/aulas', {
      method: 'POST',
      body: JSON.stringify({
        disciplinaId: String(disciplinaId),
        numeroAula: String(numeroAula),
        dataAula,
        professor,
        presentes: presentes.join(','),
      }),
    });
  },

  async historicoAulas(professor) {
    return this.request(`/aulas?professor=${encodeURIComponent(professor)}`, { method: 'GET' });
  },
};

/* ── Sessão Simulada ── */
const Session = {
  get() {
    try { return JSON.parse(sessionStorage.getItem('sipna_user') || 'null'); } catch { return null; }
  },
  set(user) {
    sessionStorage.setItem('sipna_user', JSON.stringify(user));
  },
  clear() {
    sessionStorage.removeItem('sipna_user');
  },
  require(perfis = []) {
    const user = this.get();
    if (!user) { window.location.href = '../index.html'; return null; }
    if (perfis.length && !perfis.includes(user.perfil)) {
      window.location.href = '../index.html';
      return null;
    }
    return user;
  }
};

/* ── Toast ── */
const Toast = {
  el: null,
  show(msg, tipo = 'default', duracao = 3000) {
    if (!this.el) {
      this.el = document.createElement('div');
      this.el.className = 'toast';
      document.body.appendChild(this.el);
    }
    const icons = { success: '✓', error: '✕', warning: '⚠', default: 'ℹ' };
    this.el.innerHTML = `<span>${icons[tipo] || icons.default}</span> ${msg}`;
    this.el.className = `toast ${tipo}`;
    setTimeout(() => this.el.classList.add('show'), 10);
    clearTimeout(this._timer);
    this._timer = setTimeout(() => this.el.classList.remove('show'), duracao);
  }
};

/* ── Validação de formulários ── */
const Validar = {
  obrigatorio(val) { return val.trim() !== ''; },
  minLen(val, n)   { return val.trim().length >= n; },
  numero(val)      { return !isNaN(val) && val.trim() !== ''; },
  entre(val, min, max) {
    const n = parseFloat(val);
    return !isNaN(n) && n >= min && n <= max;
  },
  campo(input, mensagem, condicao) {
    const errEl = input.parentElement.querySelector('.form-error, .form-error-msg');
    if (!condicao) {
      input.classList.add('error');
      if (errEl) { errEl.textContent = mensagem; errEl.classList.add('show'); }
      return false;
    } else {
      input.classList.remove('error');
      if (errEl) errEl.classList.remove('show');
      return true;
    }
  },
};

/* ── Render Helpers ── */
const Render = {
  /* Inicializa topbar com dados do usuário */
  topbar(user) {
    const el = document.getElementById('topbar-user-name');
    const roleEl = document.getElementById('topbar-user-role');
    const avatarEl = document.getElementById('topbar-avatar');
    const roles = {
      admin: 'Administrador', secretario: 'Secretário(a)',
      professor: 'Professor(a)', aluno: 'Aluno(a)'
    };
    if (el) el.textContent = user.nome;
    if (roleEl) roleEl.textContent = roles[user.perfil] || '';
    if (avatarEl) avatarEl.textContent = user.nome.charAt(0).toUpperCase();
  },

  /* Mensagem de boas-vindas */
  welcome(user) {
    const el = document.getElementById('welcome-user');
    if (el) el.textContent = user.nome;
  },

  /* Badge de frequência colorida */
  badgeFreq(freq) {
    const f = parseFloat(freq);
    if (f >= 75) return `<span class="freq-good">${freq}%</span>`;
    if (f >= 60) return `<span class="freq-warn">${freq}%</span>`;
    return `<span class="freq-bad">${freq}%</span>`;
  },
};

/* ── Logout ── */
function sair() {
  Session.clear();
  window.location.href = '../index.html';
}

/* ── Navegação ativa ── */
function marcarNavAtiva() {
  const path = window.location.pathname.split('/').pop();
  document.querySelectorAll('.sidebar-nav a').forEach(a => {
    const href = a.getAttribute('href');
    if (href && href.includes(path)) a.classList.add('active');
  });
}

document.addEventListener('DOMContentLoaded', () => { marcarNavAtiva(); });