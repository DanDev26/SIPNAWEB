/* ============================================
   SIPNA - login.js
   ============================================ */

'use strict';

document.addEventListener('DOMContentLoaded', () => {

  /* Redireciona se já logado */
  const user = Session.get();
  if (user) redirecionarPerfil(user.perfil);

  const form       = document.getElementById('login-form');
  const inputUser  = document.getElementById('input-usuario');
  const inputSenha = document.getElementById('input-senha');
  const alertMsg   = document.getElementById('login-alert');
  const btnLogin   = document.getElementById('btn-login');

  /* ── Toggle visibilidade da senha ── */
  const toggleSenha = document.getElementById('toggle-senha');
  if (toggleSenha) {
    toggleSenha.addEventListener('click', () => {
      const tipo = inputSenha.type === 'password' ? 'text' : 'password';
      inputSenha.type = tipo;
      toggleSenha.textContent = tipo === 'password' ? '👁' : '🙈';
    });
  }

  /* ── Limpar erros ao digitar ── */
  [inputUser, inputSenha].forEach(inp => {
    inp.addEventListener('input', () => {
      inp.classList.remove('error');
      alertMsg.classList.remove('show');
    });
  });

  /* ── Submit ── */
  form.addEventListener('submit', e => {
    e.preventDefault();

    const usuario = inputUser.value.trim();
    const senha   = inputSenha.value.trim();
    let valido = true;

    if (!Validar.obrigatorio(usuario)) {
      Validar.campo(inputUser, 'Usuário obrigatório', false);
      valido = false;
    }
    if (!Validar.obrigatorio(senha)) {
      Validar.campo(inputSenha, 'Senha obrigatória', false);
      valido = false;
    }
    if (!valido) return;

    /* Simula loading */
    btnLogin.disabled = true;
    btnLogin.innerHTML = '<span class="spinner">⏳</span> Entrando...';

    setTimeout(async () => {
      try {
        const encontrado = await Api.login(usuario, senha);
        Session.set(encontrado);
        Toast.show(`Bem-vindo(a), ${encontrado.nome}!`, 'success');
        setTimeout(() => redirecionarPerfil(encontrado.perfil), 700);
      } catch (error) {
        alertMsg.textContent = error.message || 'Usuário ou senha incorretos. Tente novamente.';
        alertMsg.classList.add('show');
        inputUser.classList.add('error');
        inputSenha.classList.add('error');
        btnLogin.disabled = false;
        btnLogin.innerHTML = '→ Iniciar sessão';
      }
    }, 500);
  });

  /* ── Redirecionar por perfil ── */
  function redirecionarPerfil(perfil) {
    const rotas = {
      admin:      'pages/dashboard-admin.html',
      secretario: 'pages/dashboard-secretario.html',
      professor:  'pages/dashboard-professor.html',
      aluno:      'pages/dashboard-aluno.html',
    };
    window.location.href = rotas[perfil] || 'pages/dashboard-admin.html';
  }

});