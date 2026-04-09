/* ============================================
   SIPNA - layout.js
   Renderiza sidebar e topbar dinamicamente
   ============================================ */

'use strict';

const Layout = {

  menus: {
    admin: [
      { icon: '📋', label: 'Consultar Nota',   href: 'dashboard-admin.html',      id: 'menu-consultar' },
      { icon: '🏫', label: 'Alunos e Escolas', href: 'alunos-escolas.html',       id: 'menu-alunos'    },
      { icon: '📊', label: 'Relatório',         href: 'relatorio-admin.html',      id: 'menu-relatorio' },
      { icon: '👤', label: 'Registrar Usuário', href: 'registro-usuario.html',     id: 'menu-registro'  },
    ],
    secretario: [
      { icon: '➕', label: 'Adicionar Prof/Aluno', href: 'registro-prof-aluno.html', id: 'menu-add'       },
      { icon: '🖥', label: 'Controle',              href: 'dashboard-secretario.html', id: 'menu-controle' },
      { icon: '🏫', label: 'Alunos e Escolas',      href: 'alunos-escolas.html',      id: 'menu-alunos'   },
      { icon: '📊', label: 'Relatório',              href: 'relatorio-admin.html',     id: 'menu-relatorio'},
    ],
    professor: [
      { icon: '➕', label: 'Registrar Aula e Presença', href: 'registrar-aula.html', id: 'menu-aula' },
    ],
    aluno: [
      { icon: '📚', label: 'Consultar Boletim', href: 'boletim-aluno.html', id: 'menu-boletim' },
    ],
  },

  titulos: {
    admin:      'Visão do Admin',
    secretario: 'Visão do Secretário',
    professor:  'Visão do Professor',
    aluno:      'Visão do Aluno',
  },

  render(user) {
    if (!user) return;
    const perfil = user.perfil;
    const menu   = this.menus[perfil] || [];
    const titulo = this.titulos[perfil] || 'SIPNA';
    const path   = window.location.pathname.split('/').pop();

    /* Sidebar HTML */
    const sidebarHTML = `
      <aside class="sidebar">
        <div class="sidebar-logo">
          <div class="logo-icon">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 14H9V8h2v8zm4 0h-2V8h2v8z"
                fill="#3a86c8"/>
            </svg>
          </div>
          <span><em>S</em>IPNA</span>
        </div>
        <nav class="sidebar-nav">
          <a href="${this._dashHref(perfil)}" class="${path === this._dashHref(perfil) ? 'active' : ''}">
            <span class="nav-icon">🏠</span>
            <span class="nav-label">Início</span>
          </a>
          ${menu.map(item => `
            <a href="${item.href}" id="${item.id}"
               class="${path === item.href ? 'active' : ''}">
              <span class="nav-icon">${item.icon}</span>
              <span class="nav-label">${item.label}</span>
            </a>
          `).join('')}
        </nav>
        <div class="sidebar-footer">
          <a href="#" onclick="sair(); return false;">
            <span>🚪</span>
            <span>Sair</span>
          </a>
        </div>
      </aside>
    `;

    /* Topbar HTML */
    const topbarHTML = `
      <header class="topbar">
        <span class="topbar-title">${titulo}</span>
        <div class="topbar-user" tabindex="0">
          <div class="avatar" id="topbar-avatar">${user.nome.charAt(0)}</div>
          <div class="user-info">
            <div class="user-name" id="topbar-user-name">${user.nome}</div>
            <div class="user-role" id="topbar-user-role">${this._roleLabel(perfil)}</div>
          </div>
          <div class="user-dropdown">
            <a href="#" onclick="sair(); return false;">🚪 Sair do sistema</a>
          </div>
        </div>
      </header>
    `;

    /* Injetar */
    const sidebarEl = document.getElementById('sidebar-slot');
    const topbarEl  = document.getElementById('topbar-slot');
    if (sidebarEl) sidebarEl.outerHTML = sidebarHTML;
    if (topbarEl)  topbarEl.outerHTML  = topbarHTML;
  },

  _dashHref(perfil) {
    const map = {
      admin: 'dashboard-admin.html', secretario: 'dashboard-secretario.html',
      professor: 'dashboard-professor.html', aluno: 'dashboard-aluno.html',
    };
    return map[perfil] || 'dashboard-admin.html';
  },

  _roleLabel(perfil) {
    const map = {
      admin: 'Administrador', secretario: 'Secretário(a)',
      professor: 'Professor(a)', aluno: 'Aluno(a)',
    };
    return map[perfil] || '';
  },
};