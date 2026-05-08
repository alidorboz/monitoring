import React, { useEffect, useMemo, useState } from 'react';
import { createRoot } from 'react-dom/client';
import {
  Activity,
  AlertCircle,
  Bell,
  Boxes,
  BriefcaseBusiness,
  Check,
  CheckCircle2,
  ChevronDown,
  CircleDot,
  ClipboardList,
  Code2,
  Copy,
  Edit3,
  Eye,
  Filter,
  GitBranch,
  GitPullRequest,
  Grid2X2,
  KeyRound,
  LayoutDashboard,
  List,
  Loader2,
  Lock,
  LogOut,
  Menu,
  Plus,
  Rocket,
  Search,
  Server,
  Settings,
  Shield,
  TerminalSquare,
  Trash2,
  UserPlus,
  Users,
  Webhook,
  Workflow,
  X,
  XCircle,
} from 'lucide-react';
import './styles.css';

const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081/api/v1';

const emptyProject = {
  name: '',
  description: '',
  clientName: 'Air Tun',
  projectType: 'Web/API',
  repositoryUrl: '',
  defaultBranch: 'main',
  sourceProvider: 'GITHUB',
  ciTool: 'JENKINS',
  environment: 'DEV',
  status: 'ACTIVE',
  webhookUrl: 'http://localhost:8081/api/v1/webhooks/github',
  webhookSecret: 'demo-webhook-secret',
  accessToken: '',
  deploymentServerName: 'Serveur production',
  deploymentServerUrl: 'ssh://root@192.168.1.10:22',
  deployHost: '192.168.1.10',
  deployPort: 22,
  deployUsername: 'root',
  deployPassword: '',
  deployPrivateKeyPath: '/home/ubuntu/.ssh/id_rsa',
  deployPath: '/var/www/app',
  deployCommand: 'git pull && ./mvnw clean package -DskipTests && sudo systemctl restart app',
  appName: 'spring-api',
};

const ciLabels = {
  JENKINS: 'Jenkins',
  GITLAB_CI: 'GitLab CI',
  GITHUB_ACTIONS: 'GitHub Actions',
  GITHUB: 'GitHub Actions',
};

const sourceLabels = {
  GITHUB: 'GitHub',
  GITLAB: 'GitLab',
  GENERIC_GIT: 'Git',
};

const typeMeta = {
  COMMIT: { label: 'Commit', icon: GitBranch, color: 'green' },
  PULL_REQUEST: { label: 'Pull Request', icon: GitPullRequest, color: 'blue' },
  BUILD: { label: 'Build', icon: Boxes, color: 'purple' },
  DEPLOY: { label: 'Deploy', icon: Rocket, color: 'orange' },
  APPLICATION: { label: 'App Logs', icon: ClipboardList, color: 'cyan' },
  ERROR: { label: 'Erreur', icon: AlertCircle, color: 'red' },
};

function safeDate(value) {
  if (!value) return '—';
  try {
    return new Intl.DateTimeFormat('fr-FR', {
      day: '2-digit',
      month: 'short',
      hour: '2-digit',
      minute: '2-digit',
    }).format(new Date(value));
  } catch {
    return '—';
  }
}

function timeAgo(value) {
  if (!value) return 'Jamais';
  const diff = Math.max(1, Math.round((Date.now() - new Date(value).getTime()) / 60000));
  if (diff < 60) return `${diff}m ago`;
  const hours = Math.round(diff / 60);
  if (hours < 24) return `${hours}h ago`;
  return `${Math.round(hours / 24)}d ago`;
}

function prettyStatus(status) {
  if (status === 'SUCCESS') return 'Succès';
  if (status === 'FAILED') return 'Erreur';
  if (status === 'RUNNING') return 'En cours';
  if (status === 'ACTIVE') return 'Actif';
  if (status === 'INACTIVE') return 'Non Actif';
  return status || '—';
}

function webhookFor(sourceProvider, ciTool) {
  if (ciTool === 'JENKINS') return `${API_BASE}/webhooks/jenkins`;
  if (sourceProvider === 'GITLAB' || ciTool === 'GITLAB_CI') return `${API_BASE}/webhooks/gitlab`;
  return `${API_BASE}/webhooks/github`;
}

function logSourceFor(sourceProvider, ciTool) {
  if (ciTool === 'JENKINS') return 'JENKINS';
  if (sourceProvider === 'GITLAB' || ciTool === 'GITLAB_CI') return 'GITLAB';
  return 'GITHUB';
}

function realScenarioProject() {
  return {
    ...emptyProject,
    name: 'API-Test',
    clientName: 'Air Tun',
    projectType: 'Backend API',
    description: "Backend API pour l'application mobile",
    repositoryUrl: 'https://github.com/user/api-test',
    defaultBranch: 'main',
    sourceProvider: 'GITHUB',
    ciTool: 'JENKINS',
    environment: 'DEV',
    status: 'ACTIVE',
    webhookUrl: `${API_BASE}/webhooks/jenkins`,
    webhookSecret: 'demo-webhook-secret',
    deploymentServerName: 'Serveur API DEV',
    deploymentServerUrl: 'ssh://root@192.168.1.10:22',
    deployHost: '192.168.1.10',
    deployPort: 22,
    deployUsername: 'root',
    deployPassword: '',
    deployPrivateKeyPath: '/home/ubuntu/.ssh/id_rsa',
    deployPath: '/var/www/api-test',
    appName: 'api-test',
    deployCommand: 'cd /var/www/api-test && git pull origin main && ./mvnw clean package -DskipTests && sudo systemctl restart api-test',
  };
}

function normalizeLoginResponse(res) {
  return {
    token: res?.token || res?.accessToken || '',
    role: res?.role || 'DEV',
    userId: res?.userId || '',
  };
}

function useApi(token, onAuthError) {
  return useMemo(() => {
    async function request(path, options = {}) {
      const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
      if (token) headers.Authorization = `Bearer ${token}`;

      let res;
      try {
        res = await fetch(`${API_BASE}${path}`, { ...options, headers });
      } catch (error) {
        throw new Error(`Backend inaccessible. Vérifie Spring Boot sur ${API_BASE}`);
      }

      if ((res.status === 401 || res.status === 403) && path !== '/auth/login') {
        onAuthError?.();
        throw new Error('Session expirée ou accès refusé');
      }

      if (!res.ok) {
        let message = `HTTP ${res.status}`;
        try {
          const error = await res.json();
          message = error.message || error.error || error.detail || message;
        } catch {
          const text = await res.text();
          if (text) message = text;
        }
        throw new Error(message);
      }

      if (res.status === 204) return null;
      const text = await res.text();
      return text ? JSON.parse(text) : null;
    }

    return {
      login: (email, password) => request('/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) }),
      validateInvite: (inviteToken) => request(`/auth/invite/validate?token=${encodeURIComponent(inviteToken)}`),
      setupPassword: (inviteToken, password) => request('/auth/setup-password', { method: 'POST', body: JSON.stringify({ token: inviteToken, password }) }),
      projects: () => request('/projects'),
      createProject: (body) => request('/projects', { method: 'POST', body: JSON.stringify(body) }),
      updateProject: (id, body) => request(`/projects/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
      deleteProject: (id) => request(`/projects/${id}`, { method: 'DELETE' }),
      logs: () => request('/logs'),
      createLog: (body) => request('/logs', { method: 'POST', body: JSON.stringify(body) }),
      projectLogs: (projectId) => request(`/projects/${projectId}/logs`),
      users: () => request('/admin/users'),
      createUser: (body) => request('/admin/users', { method: 'POST', body: JSON.stringify(body) }),
      updateUser: (id, body) => request(`/admin/users/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
      regenerateInvite: (id) => request(`/admin/users/${id}/regenerate-invite`, { method: 'POST' }),
    };
  }, [token, onAuthError]);
}

function Toast({ message, type, onClose }) {
  if (!message) return null;
  return (
    <div className={`toast ${type || ''}`}>
      <span>{message}</span>
      <button onClick={onClose}><X size={16} /></button>
    </div>
  );
}

function LoginScreen({ onLogin, api, toast }) {
  const [email, setEmail] = useState('admin@cicd.com');
  const [password, setPassword] = useState('admin123');
  const [loading, setLoading] = useState(false);

  async function submit(e) {
    e.preventDefault();
    setLoading(true);
    try {
      const raw = await api.login(email, password);
      const res = normalizeLoginResponse(raw);
      if (!res.token) {
        throw new Error('Login OK, mais le token est absent dans la réponse backend.');
      }
      onLogin(res);
      toast('Connexion réussie. Redirection vers les projets.', 'success');
    } catch (err) {
      toast(err.message, 'error');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="login-page">
      <div className="login-orbit" />
      <section className="login-card">
        <div className="brand-row">
          <span className="brand-icon"><BriefcaseBusiness size={30} /></span>
          <div>
            <strong>Gestion Projets</strong>
            <small>DevOps Dashboard</small>
          </div>
        </div>
        <h1>Entrée admin</h1>
        <p>Pas de registre public. L’admin entre, crée les comptes, les utilisateurs définissent leurs mots de passe seuls.</p>
        <form onSubmit={submit} className="login-form">
          <label>Email<input value={email} onChange={(e) => setEmail(e.target.value)} type="email" autoComplete="email" /></label>
          <label>Password<input value={password} onChange={(e) => setPassword(e.target.value)} type="password" autoComplete="current-password" /></label>
          <button className="primary-btn full" disabled={loading} type="submit">
            {loading ? <Loader2 className="spin" size={18} /> : <Lock size={18} />}
            Login
          </button>
        </form>
        <div className="demo-box">
          <span>Demo</span>
          <code>admin@cicd.com / admin123</code>
        </div>
      </section>
    </div>
  );
}

function SetPasswordScreen({ api, toast, onDone }) {
  const params = new URLSearchParams(window.location.search);
  const token = params.get('token') || '';
  const [invite, setInvite] = useState(null);
  const [password, setPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.validateInvite(token)
      .then(setInvite)
      .catch((err) => toast(err.message, 'error'))
      .finally(() => setLoading(false));
  }, [api, token, toast]);

  async function submit(e) {
    e.preventDefault();
    if (password.length < 6) return toast('Mot de passe minimum 6 caractères', 'error');
    if (password !== confirm) return toast('Les mots de passe ne correspondent pas', 'error');
    try {
      await api.setupPassword(token, password);
      toast('Mot de passe configuré. Connecte-toi maintenant.', 'success');
      onDone();
    } catch (err) {
      toast(err.message, 'error');
    }
  }

  return (
    <div className="login-page">
      <section className="login-card">
        <div className="brand-row"><span className="brand-icon"><KeyRound size={28} /></span><div><strong>Activation compte</strong><small>Invite privée</small></div></div>
        <h1>Créer ton mot de passe</h1>
        <p>{loading ? 'Vérification du lien...' : `Compte: ${invite?.email || 'inconnu'}`}</p>
        <form onSubmit={submit} className="login-form">
          <label>Nouveau password<input value={password} onChange={(e) => setPassword(e.target.value)} type="password" /></label>
          <label>Confirmer<input value={confirm} onChange={(e) => setConfirm(e.target.value)} type="password" /></label>
          <button className="primary-btn full"><Shield size={18} /> Activer</button>
        </form>
      </section>
    </div>
  );
}

function Sidebar({ view, setView, role, onLogout }) {
  const items = [
    ['projects', 'Projets', Boxes],
    ['tasks', 'Tâches', Check],
    ['cicd', 'Builds & Deploy', Workflow],
    ['logs', 'Logs', ClipboardList],
    ['webhooks', 'Webhooks', Webhook],
    ['servers', 'Serveurs', Server],
    ...(role === 'ADMIN' ? [['users', 'Équipe', Users]] : []),
    ['clients', 'Clients', Users],
    ['reports', 'Rapports', Activity],
    ['settings', 'Paramètres', Settings],
  ];

  return (
    <aside className="sidebar">
      <div className="side-brand">
        <span><BriefcaseBusiness size={29} /></span>
        <div><strong>Gestion Projets</strong><small>DevOps Dashboard</small></div>
      </div>
      <nav>
        {items.map(([key, label, Icon]) => (
          <button key={key} onClick={() => setView(key)} className={view === key ? 'active' : ''}>
            <Icon size={21} /> <span>{label}</span>
          </button>
        ))}
      </nav>
      <div className="side-user">
        <span className="avatar">A</span>
        <div><strong>Admin</strong><small>{role === 'ADMIN' ? 'Administrateur' : 'Développeur'}</small></div>
      </div>
      <button className="logout-btn" onClick={onLogout}><LogOut size={20} /> Logout</button>
    </aside>
  );
}

function Header({ title, subtitle, action, setMobileOpen }) {
  return (
    <header className="main-header">
      <button className="icon-btn menu-btn" onClick={() => setMobileOpen?.(true)}><Menu /></button>
      <div className="header-title">
        <h1>{title}</h1>
        <p>{subtitle}</p>
      </div>
      <div className="header-search"><Search size={18} /><input placeholder="Rechercher un projet..." /></div>
      <button className="bell"><Bell size={23} /><b>3</b></button>
      {action}
    </header>
  );
}

function StatCard({ label, value, help, icon: Icon, tone }) {
  return (
    <div className={`stat-card ${tone || ''}`}>
      <div><span>{label}</span><strong>{value}</strong><small>{help}</small></div>
      <i><Icon size={27} /></i>
    </div>
  );
}

function ProjectsView({ api, toast, setView, setEditingProject, setLogsProject }) {
  const [projects, setProjects] = useState([]);
  const [logs, setLogs] = useState([]);
  const [query, setQuery] = useState('');
  const [status, setStatus] = useState('ALL');
  const [source, setSource] = useState('ALL');
  const [modal, setModal] = useState(null);
  const [deleteProject, setDeleteProject] = useState(null);
  const [filterOpen, setFilterOpen] = useState(false);
  const [loading, setLoading] = useState(false);
  const [flowingProjectId, setFlowingProjectId] = useState('');

  async function load() {
    setLoading(true);
    try {
      const [p, l] = await Promise.all([api.projects(), api.logs()]);
      setProjects(p || []);
      setLogs(l || []);
    } catch (err) {
      toast(err.message, 'error');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { load(); }, []);

  const latestLogByProject = useMemo(() => {
    const map = new Map();
    logs.forEach((log) => {
      if (!map.has(log.projectId)) map.set(log.projectId, log);
    });
    return map;
  }, [logs]);

  const filtered = projects.filter((p) => {
    const q = `${p.name} ${p.description} ${p.repositoryUrl} ${p.defaultBranch} ${p.sourceProvider}`.toLowerCase();
    const statusOk = status === 'ALL' || p.status === status;
    const sourceOk = source === 'ALL' || p.sourceProvider === source;
    return q.includes(query.toLowerCase()) && statusOk && sourceOk;
  });

  const failedProjectIds = new Set(logs.filter((l) => l.status === 'FAILED').map((l) => l.projectId));
  const deployedProjectIds = new Set(logs.filter((l) => l.type === 'DEPLOY' && l.status === 'SUCCESS').map((l) => l.projectId));

  async function remove(project) {
    try {
      await api.deleteProject(project.id);
      toast('Projet supprimé', 'success');
      setDeleteProject(null);
      load();
    } catch (err) {
      toast(err.message, 'error');
    }
  }

  function openLogs(project) {
    setLogsProject(project);
    setView('logs');
    window.history.pushState({}, '', '/logs');
  }

  function edit(project) {
    setEditingProject(project);
    setView('edit-project');
    window.history.pushState({}, '', `/projects/${project.id}/edit`);
  }

  async function runProjectFlow(project) {
    setFlowingProjectId(project.id);
    const source = logSourceFor(project.sourceProvider, project.ciTool);
    const stamp = Date.now();
    const events = [
      { type: 'COMMIT', status: 'SUCCESS', message: `Commit reçu sur ${project.defaultBranch || 'main'}: feat CI/CD setup`, externalId: `commit-${stamp}`, lines: [{ level: 'INFO', content: 'Webhook push reçu depuis le repository Git.' }, { level: 'INFO', content: `Branche surveillée: ${project.defaultBranch || 'main'}` }] },
      { type: 'PULL_REQUEST', status: 'SUCCESS', message: 'Pull request mergée vers la branche principale', externalId: `pr-${stamp}`, lines: [{ level: 'INFO', content: 'Review validée.' }, { level: 'INFO', content: 'Merge terminé.' }] },
      { type: 'BUILD', status: 'SUCCESS', message: `${ciLabels[project.ciTool] || 'Pipeline'} build terminé avec succès`, externalId: `build-${stamp}`, lines: [{ level: 'INFO', content: 'Checkout du code source.' }, { level: 'INFO', content: 'Installation des dépendances.' }, { level: 'INFO', content: 'Tests unitaires OK.' }, { level: 'INFO', content: 'Artifact généré.' }] },
      { type: 'DEPLOY', status: 'SUCCESS', message: `Déploiement réussi sur ${project.deployHost || 'serveur SSH'}`, externalId: `deploy-${stamp}`, lines: [{ level: 'INFO', content: `SSH: ${project.deployUsername || 'user'}@${project.deployHost || 'host'}:${project.deployPort || 22}` }, { level: 'INFO', content: `Path: ${project.deployPath || '/var/www/app'}` }, { level: 'INFO', content: project.deployCommand || 'Commande de déploiement exécutée.' }] },
      { type: 'APPLICATION', status: 'SUCCESS', message: `Healthcheck OK pour ${project.appName || project.name}`, externalId: `health-${stamp}`, lines: [{ level: 'INFO', content: 'HTTP 200 /actuator/health' }, { level: 'INFO', content: 'Application stable après déploiement.' }] },
    ];
    try {
      for (const event of events) {
        await api.createLog({ projectId: project.id, source, ...event });
      }
      toast('Flow complet généré: commit → PR → build → deploy → app logs.', 'success');
      await load();
      setLogsProject(project);
      setView('logs');
    } catch (err) {
      toast(err.message, 'error');
    } finally {
      setFlowingProjectId('');
    }
  }

  return (
    <section className="page fixed-page">
      <Header
        title="Liste des projets"
        subtitle="Gérez et suivez tous vos projets DevOps"
        action={<button className="primary-btn" onClick={() => setModal({ mode: 'create', project: realScenarioProject() })}><Plus size={18} /> Ajouter un projet <ChevronDown size={16} /></button>}
      />

      <div className="stats-row light">
        <StatCard label="Total projets" value={projects.length} help="Tous les projets" icon={Boxes} />
        <StatCard label="En cours" value={projects.filter((p) => p.status === 'ACTIVE').length} help="Actifs" icon={CircleDot} tone="green" />
        <StatCard label="Déployés" value={deployedProjectIds.size} help="En production" icon={Rocket} tone="orange" />
        <StatCard label="En erreur" value={failedProjectIds.size} help="À corriger" icon={AlertCircle} tone="red" />
      </div>

      <div className="table-card projects-table-card">
        <div className="table-toolbar">
          <label className="search-input"><Search size={17} /><input placeholder="Rechercher un projet..." value={query} onChange={(e) => setQuery(e.target.value)} /></label>
          <select value={status} onChange={(e) => setStatus(e.target.value)}><option value="ALL">Tous les statuts</option><option value="ACTIVE">Actif</option><option value="INACTIVE">Non actif</option></select>
          <select value={source} onChange={(e) => setSource(e.target.value)}><option value="ALL">Toutes les technologies</option><option value="GITHUB">GitHub</option><option value="GITLAB">GitLab</option><option value="GENERIC_GIT">Git</option></select>
          <button className="soft-btn" onClick={() => setFilterOpen(true)}><Filter size={17} /> Filtres</button>
          <button className="icon-btn"><Grid2X2 size={18} /></button>
          <button className="icon-btn active"><List size={18} /></button>
        </div>

        <div className="desktop-table-wrap">
          <table className="project-table">
            <thead><tr><th>Projet</th><th>Type</th><th>Client</th><th>Statut</th><th>Git</th><th>Build</th><th>Déploy.</th><th>Logs</th><th>SSH</th><th>Actions</th></tr></thead>
            <tbody>
              {loading && <tr><td colSpan="10" className="center"><Loader2 className="spin" /> Chargement...</td></tr>}
              {!loading && filtered.map((p, index) => {
                const last = latestLogByProject.get(p.id);
                const hasFailure = logs.some((l) => l.projectId === p.id && l.status === 'FAILED');
                const hasDeploy = logs.some((l) => l.projectId === p.id && l.type === 'DEPLOY' && l.status === 'SUCCESS');
                const iconTone = ['blue', 'green', 'purple', 'orange', 'red', 'cyan', 'pink'][index % 7];
                return (
                  <tr key={p.id}>
                    <td className="project-cell"><span className={`project-icon ${iconTone}`}><LayoutDashboard size={23} /></span><div><strong>{p.name}</strong><small>{p.description || 'Application web'}</small></div></td>
                    <td><span className="tag">{p.projectType || (p.environment === 'PROD' ? 'Web' : p.environment)}</span></td>
                    <td>{p.clientName || 'Interne'}</td>
                    <td><span className={`badge ${hasFailure ? 'danger' : 'success'}`}>{hasFailure ? 'En erreur' : prettyStatus(p.status)}</span></td>
                    <td><div className="git-cell"><GitBranch size={18} /> {sourceLabels[p.sourceProvider] || 'Git'}<small>{p.defaultBranch || 'main'}</small></div></td>
                    <td><span className={`mini-status ${hasFailure ? 'failed' : 'success'}`}>{hasFailure ? <XCircle size={16} /> : <CheckCircle2 size={16} />} {hasFailure ? 'Failed' : 'Success'}</span><small>{last ? timeAgo(last.createdAt) : '—'}</small></td>
                    <td><span className={`mini-status ${hasDeploy ? 'success' : hasFailure ? 'failed' : 'idle'}`}>{hasDeploy ? <CheckCircle2 size={16} /> : hasFailure ? <XCircle size={16} /> : <Loader2 size={16} />} {hasDeploy ? 'Déployé' : hasFailure ? 'Échec' : 'En attente'}</span><small>{last ? timeAgo(last.createdAt) : '—'}</small></td>
                    <td><button className="link-btn" onClick={() => openLogs(p)}>Voir logs</button></td>
                    <td><span className="ssh-pill">SSH</span></td>
                    <td><div className="row-actions"><button title="Run flow demo" onClick={() => runProjectFlow(p)} disabled={flowingProjectId === p.id}>{flowingProjectId === p.id ? <Loader2 className="spin" size={16} /> : <Rocket size={16} />}</button><button onClick={() => edit(p)}><Eye size={16} /></button><button onClick={() => edit(p)}><Edit3 size={16} /></button><button className="red" onClick={() => setDeleteProject(p)}><Trash2 size={16} /></button></div></td>
                  </tr>
                );
              })}
              {!loading && filtered.length === 0 && <tr><td colSpan="10" className="center">Aucun projet trouvé</td></tr>}
            </tbody>
          </table>
        </div>
      </div>

      <QuickAccess setView={setView} />

      {modal && <ProjectModal api={api} toast={toast} data={modal} onClose={() => setModal(null)} onSaved={() => { setModal(null); load(); }} />}
      {deleteProject && <DeleteModal project={deleteProject} onCancel={() => setDeleteProject(null)} onDelete={() => remove(deleteProject)} />}
      {filterOpen && <LogFilterModal onClose={() => setFilterOpen(false)} toast={toast} />}
    </section>
  );
}

function QuickAccess({ setView }) {
  const items = [
    ['Build', 'Lancer un build', Boxes],
    ['Deploy', 'Déployer maintenant', Rocket],
    ['Logs', 'Voir les logs', ClipboardList],
    ['SSH', 'Se connecter', TerminalSquare],
    ['Webhook', 'Gérer webhook', Webhook],
    ['Activité', "Voir l'activité", Activity],
  ];
  return (
    <div className="quick-card">
      <strong>Accès rapides</strong>
      <div>
        {items.map(([title, sub, Icon]) => <button key={title} onClick={() => title === 'Logs' && setView('logs')}><Icon size={21} /><b>{title}</b><small>{sub}</small></button>)}
      </div>
    </div>
  );
}

function ProjectModal({ api, toast, data, onClose, onSaved }) {
  const [form, setForm] = useState({ ...emptyProject, ...data.project });
  const [saving, setSaving] = useState(false);
  const set = (k, v) => setForm((old) => ({ ...old, [k]: v }));

  function setSourceProvider(value) {
    const nextCi = value === 'GITLAB' ? 'GITLAB_CI' : form.ciTool;
    setForm((old) => ({ ...old, sourceProvider: value, ciTool: nextCi, webhookUrl: webhookFor(value, nextCi) }));
  }

  function setCiTool(value) {
    setForm((old) => ({ ...old, ciTool: value, webhookUrl: webhookFor(old.sourceProvider, value) }));
  }

  async function save() {
    if (!form.name.trim()) return toast('Nom du projet obligatoire', 'error');
    if (!form.repositoryUrl.trim()) return toast('URL Git obligatoire', 'error');
    if (!form.deployHost.trim()) return toast('IP serveur obligatoire', 'error');
    if (!form.deployUsername.trim()) return toast('Login SSH obligatoire', 'error');
    if (!form.deployPath.trim()) return toast('Chemin de déploiement obligatoire', 'error');
    setSaving(true);
    try {
      const payload = {
        ...form,
        deploymentServerUrl: `ssh://${form.deployUsername}@${form.deployHost}:${form.deployPort || 22}`,
      };
      if (data.mode === 'edit') await api.updateProject(form.id, payload);
      else await api.createProject(payload);
      toast(data.mode === 'edit' ? 'Projet modifié avec pipeline + SSH + webhook' : 'Projet créé avec pipeline + SSH + webhook', 'success');
      onSaved();
    } catch (err) {
      toast(err.message, 'error');
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="modal-backdrop">
      <div className="project-dialog wide-dialog">
        <div className="dialog-head">
          <h2>{data.mode === 'edit' ? 'Modifier le projet' : 'Ajouter un projet'}</h2>
          <div className="dialog-head-actions">
            <button className="soft-btn" onClick={() => setForm(realScenarioProject())}>Remplir scénario réel</button>
            <button className="plain-x" onClick={onClose}><X /></button>
          </div>
        </div>

        <div className="flow-note">
          <b>Flow complet:</b> création projet → source Git → CI/CD → webhook → serveur SSH → logs commit/build/deploy/app.
        </div>

        <div className="dialog-grid advanced-project-grid">
          <FormSection title="Informations projet" icon={ClipboardList}>
            <Field required label="Nom du projet" value={form.name} onChange={(v) => set('name', v)} placeholder="API-Test" />
            <div className="two-grid compact">
              <Field label="Client" value={form.clientName} onChange={(v) => set('clientName', v)} placeholder="Air Tun" />
              <Select label="Type" value={form.projectType} onChange={(v) => set('projectType', v)} options={['Web/API', 'Backend API', 'Application web', 'Mobile', 'Reporting', 'Personnel']} />
            </div>
            <Textarea label="Description" value={form.description} onChange={(v) => set('description', v)} placeholder="Description du projet..." />
          </FormSection>

          <FormSection title="Code source" icon={Code2}>
            <Select required label="Provider" value={form.sourceProvider} onChange={setSourceProvider} options={['GITHUB', 'GITLAB', 'GENERIC_GIT']} />
            <Field required label="URL Git" value={form.repositoryUrl} onChange={(v) => set('repositoryUrl', v)} placeholder="https://github.com/user/api-test" />
            <Select required label="Branche" value={form.defaultBranch} onChange={(v) => set('defaultBranch', v)} options={['main', 'develop', 'release']} />
          </FormSection>

          <FormSection title="CI/CD" icon={Workflow}>
            <div className="ci-choice">
              {['JENKINS', 'GITLAB_CI', 'GITHUB_ACTIONS'].map((ci) => <button type="button" key={ci} className={form.ciTool === ci ? 'selected' : ''} onClick={() => setCiTool(ci)}><span>{ci === 'JENKINS' ? '🤵' : ci === 'GITLAB_CI' ? '🦊' : '🔵'}</span>{ciLabels[ci]}</button>)}
            </div>
            <Field label="Token accès API" type="password" value={form.accessToken} onChange={(v) => set('accessToken', v)} placeholder="GitHub/GitLab/Jenkins token optionnel" />
          </FormSection>

          <FormSection title="Webhook" icon={Webhook}>
            <Field label="Webhook URL" value={form.webhookUrl} onChange={(v) => set('webhookUrl', v)} />
            <Field label="Webhook secret" value={form.webhookSecret} onChange={(v) => set('webhookSecret', v)} />
            <div className="mini-help">À coller dans GitHub/GitLab/Jenkins. Le backend transformera les événements en logs.</div>
          </FormSection>

          <FormSection title="Serveur de déploiement (SSH)" icon={Server} wide>
            <div className="four-grid">
              <Field required label="IP serveur" value={form.deployHost} onChange={(v) => set('deployHost', v)} placeholder="192.168.1.10" />
              <Field required label="Port" type="number" value={form.deployPort} onChange={(v) => set('deployPort', Number(v))} />
              <Field required label="Login" value={form.deployUsername} onChange={(v) => set('deployUsername', v)} placeholder="root" />
              <Field label="Password SSH" type="password" value={form.deployPassword} onChange={(v) => set('deployPassword', v)} placeholder="Optionnel si clé SSH" />
            </div>
            <div className="three-grid">
              <Field label="Clé privée" value={form.deployPrivateKeyPath} onChange={(v) => set('deployPrivateKeyPath', v)} placeholder="/home/ubuntu/.ssh/id_rsa" />
              <Field required label="Chemin deploy" value={form.deployPath} onChange={(v) => set('deployPath', v)} placeholder="/var/www/api-test" />
              <Field label="Nom service/app" value={form.appName} onChange={(v) => set('appName', v)} placeholder="api-test" />
            </div>
            <Textarea label="Commande deploy" value={form.deployCommand} onChange={(v) => set('deployCommand', v)} placeholder="git pull && systemctl restart app" />
          </FormSection>

          <FormSection title="État du projet" icon={CheckCircle2} wide>
            <div className="radio-row">
              <RadioLine checked={form.status === 'ACTIVE'} onClick={() => set('status', 'ACTIVE')} label="Actif" />
              <RadioLine checked={form.status === 'INACTIVE'} onClick={() => set('status', 'INACTIVE')} label="Non Actif" />
            </div>
          </FormSection>
        </div>
        <div className="dialog-foot"><button className="soft-btn" onClick={onClose}>Annuler</button><button className="primary-btn" onClick={save} disabled={saving}>{saving ? <Loader2 className="spin" /> : null} Enregistrer le flow</button></div>
      </div>
    </div>
  );
}

function EditProjectView({ api, toast, project, setView }) {
  const [form, setForm] = useState({ ...emptyProject, ...project });
  const [saving, setSaving] = useState(false);
  const set = (k, v) => setForm((old) => ({ ...old, [k]: v }));

  function setSourceProvider(value) {
    const nextCi = value === 'GITLAB' ? 'GITLAB_CI' : form.ciTool;
    setForm((old) => ({ ...old, sourceProvider: value, ciTool: nextCi, webhookUrl: webhookFor(value, nextCi) }));
  }

  function setCiTool(value) {
    setForm((old) => ({ ...old, ciTool: value, webhookUrl: webhookFor(old.sourceProvider, value) }));
  }

  async function save() {
    setSaving(true);
    try {
      await api.updateProject(form.id, {
        ...form,
        deploymentServerUrl: `ssh://${form.deployUsername}@${form.deployHost}:${form.deployPort || 22}`,
      });
      toast('Modifications enregistrées: projet + pipeline + webhook + serveur SSH', 'success');
      setView('projects');
      window.history.pushState({}, '', '/projects');
    } catch (err) {
      toast(err.message, 'error');
    } finally {
      setSaving(false);
    }
  }

  if (!project) return <Placeholder title="Aucun projet sélectionné" />;

  const developers = [
    ['JD', 'John Doe', 'john.doe@example.com', 'Admin'],
    ['JS', 'Jane Smith', 'jane.smith@example.com', 'Dev'],
    ['MJ', 'Mike Johnson', 'mike.johnson@example.com', 'Dev'],
    ['LA', 'LLM Agent', 'llm.agent@example.com', 'LLM'],
  ];

  return (
    <section className="page edit-page">
      <Header
        title="Éditer le projet"
        subtitle="Projets  ›  Éditer le projet"
        action={<button className="primary-btn" onClick={() => { setView('projects'); window.history.pushState({}, '', '/projects'); }}>← Retour à la liste</button>}
      />
      <div className="flow-note edit-note"><b>Configuration complète:</b> chaque sauvegarde met à jour le projet, le pipeline, le webhook et la cible SSH.</div>
      <div className="edit-grid full-edit-grid">
        <FormSection title="Informations projet" icon={ClipboardList}>
          <Field required label="Nom du projet" value={form.name} onChange={(v) => set('name', v)} />
          <div className="two-grid compact">
            <Field label="Client" value={form.clientName} onChange={(v) => set('clientName', v)} />
            <Select label="Type" value={form.projectType} onChange={(v) => set('projectType', v)} options={['Web/API', 'Backend API', 'Application web', 'Mobile', 'Reporting', 'Personnel']} />
          </div>
          <Textarea label="Description" value={form.description} onChange={(v) => set('description', v)} />
        </FormSection>
        <FormSection title="Code source" icon={Code2}>
          <Select required label="Provider" value={form.sourceProvider} onChange={setSourceProvider} options={['GITHUB', 'GITLAB', 'GENERIC_GIT']} />
          <Field required label="URL Git" value={form.repositoryUrl} onChange={(v) => set('repositoryUrl', v)} />
          <Select required label="Branche" value={form.defaultBranch} onChange={(v) => set('defaultBranch', v)} options={['main', 'develop', 'release']} />
        </FormSection>
        <FormSection title="CI/CD" icon={Workflow}>
          <div className="ci-choice large">{['JENKINS', 'GITLAB_CI', 'GITHUB_ACTIONS'].map((ci) => <button type="button" key={ci} className={form.ciTool === ci ? 'selected' : ''} onClick={() => setCiTool(ci)}><span>{ci === 'JENKINS' ? '🤵' : ci === 'GITLAB_CI' ? '🦊' : '🔵'}</span>{ciLabels[ci]}</button>)}</div>
          <Field label="Token accès API" type="password" value={form.accessToken} onChange={(v) => set('accessToken', v)} />
        </FormSection>
        <FormSection title="Webhook" icon={Webhook}>
          <Field label="Webhook URL" value={form.webhookUrl} onChange={(v) => set('webhookUrl', v)} />
          <Field label="Webhook secret" value={form.webhookSecret} onChange={(v) => set('webhookSecret', v)} />
        </FormSection>
        <FormSection title="État du projet" icon={CheckCircle2}>
          <RadioLine checked={form.status === 'ACTIVE'} onClick={() => set('status', 'ACTIVE')} label="Actif" />
          <RadioLine checked={form.status === 'INACTIVE'} onClick={() => set('status', 'INACTIVE')} label="Non Actif" />
        </FormSection>
        <FormSection title="Serveur de déploiement (SSH)" icon={Server} wide>
          <div className="four-grid"><Field required label="IP serveur" value={form.deployHost} onChange={(v) => set('deployHost', v)} /><Field required label="Port" type="number" value={form.deployPort} onChange={(v) => set('deployPort', Number(v))} /><Field required label="Login" value={form.deployUsername} onChange={(v) => set('deployUsername', v)} /><Field label="Password SSH" type="password" value={form.deployPassword} onChange={(v) => set('deployPassword', v)} /></div>
          <div className="three-grid"><Field label="Clé privée" value={form.deployPrivateKeyPath} onChange={(v) => set('deployPrivateKeyPath', v)} /><Field required label="Chemin deploy" value={form.deployPath} onChange={(v) => set('deployPath', v)} /><Field label="Nom service/app" value={form.appName} onChange={(v) => set('appName', v)} /></div>
          <Textarea label="Commande deploy" value={form.deployCommand} onChange={(v) => set('deployCommand', v)} />
        </FormSection>
      </div>
      <div className="dev-card">
        <div className="dev-head"><div><Users size={23} /><strong>Développeurs</strong><small>Liste des développeurs ayant accès au projet</small></div><button className="primary-btn"><Plus size={17} /> Ajouter un développeur</button></div>
        <table><thead><tr><th>Développeur</th><th>Email</th><th>Rôle</th><th>Actions</th></tr></thead><tbody>{developers.map(([initials, name, email, role]) => <tr key={email}><td><span className="round-avatar">{initials}</span><strong>{name}</strong></td><td>{email}</td><td><span className="tag">{role}</span></td><td><div className="row-actions"><button><Edit3 size={16} /></button><button className="red"><Trash2 size={16} /></button></div></td></tr>)}</tbody></table>
      </div>
      <div className="edit-footer"><button className="soft-btn" onClick={() => setView('projects')}><X size={17} /> Annuler</button><button className="danger-outline"><Trash2 size={17} /> Supprimer le projet</button><button className="primary-btn" onClick={save} disabled={saving}>{saving ? <Loader2 className="spin" /> : null} Enregistrer les modifications</button></div>
    </section>
  );
}

function LogsView({ api, toast, project }) {
  const [logs, setLogs] = useState([]);
  const [selectedType, setSelectedType] = useState(null);
  const [filterOpen, setFilterOpen] = useState(false);
  const [loading, setLoading] = useState(false);

  async function load() {
    setLoading(true);
    try {
      const data = project?.id ? await api.projectLogs(project.id) : await api.logs();
      setLogs(data || []);
    } catch (err) {
      toast(err.message, 'error');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { load(); }, [project?.id]);

  const categories = ['COMMIT', 'PULL_REQUEST', 'BUILD', 'DEPLOY', 'APPLICATION'];
  const shown = selectedType ? logs.filter((l) => l.type === selectedType || l.status === selectedType) : logs;

  return (
    <section className="page logs-page">
      <Header
        title={project ? `Logs - ${project.name}` : 'Logs'}
        subtitle="Commits, Pull Requests, Builds, Déploiements et logs applicatifs"
        action={<button className="soft-btn" onClick={() => setFilterOpen(true)}><Filter size={17} /> Filtrer</button>}
      />
      <div className="logs-layout">
        <div className="log-type-list">
          {categories.map((type) => {
            const meta = typeMeta[type];
            const Icon = meta.icon;
            const count = logs.filter((l) => l.type === type).length;
            return <button key={type} className={selectedType === type ? 'active' : ''} onClick={() => setSelectedType(type)}><span className={`type-icon ${meta.color}`}><Icon size={22} /></span><div><strong>{meta.label}</strong><small>{type === 'COMMIT' ? 'Historique des commits' : type === 'PULL_REQUEST' ? 'Pull requests et reviews' : `Logs des ${meta.label.toLowerCase()}`}</small></div><b>{count}</b></button>;
          })}
        </div>
        <div className="logs-panel">
          <div className="logs-panel-head"><h3>{selectedType ? `${typeMeta[selectedType]?.label} Logs` : 'Tous les logs'}</h3><button onClick={() => setSelectedType(null)}>Tous</button></div>
          {loading && <div className="empty-state"><Loader2 className="spin" /> Chargement...</div>}
          {!loading && shown.map((log) => <LogRow key={log.id} log={log} />)}
          {!loading && shown.length === 0 && <div className="empty-state">Aucun log dans ce canal.</div>}
        </div>
      </div>
      {filterOpen && <LogFilterModal onClose={() => setFilterOpen(false)} toast={toast} />}
    </section>
  );
}

function LogRow({ log }) {
  const meta = typeMeta[log.type] || typeMeta.ERROR;
  const Icon = meta.icon;
  return (
    <article className="log-row">
      <span className={`type-icon ${meta.color}`}><Icon size={20} /></span>
      <div><strong>{log.message}</strong><small>{log.source || 'SYSTEM'} · {log.externalId || 'local'} · {safeDate(log.createdAt)}</small></div>
      <span className={`badge ${log.status === 'FAILED' ? 'danger' : 'success'}`}>{log.status === 'FAILED' ? 'Closed' : 'Merged'}</span>
    </article>
  );
}

function UsersView({ api, toast }) {
  const [users, setUsers] = useState([]);
  const [modal, setModal] = useState(false);
  const [invite, setInvite] = useState(null);

  async function load() {
    try { setUsers(await api.users() || []); } catch (err) { toast(err.message, 'error'); }
  }
  useEffect(() => { load(); }, []);

  async function toggle(user) {
    try {
      await api.updateUser(user.id, { enabled: !user.enabled });
      toast('Utilisateur modifié', 'success');
      load();
    } catch (err) { toast(err.message, 'error'); }
  }

  async function regenerate(id) {
    try {
      const res = await api.regenerateInvite(id);
      setInvite(res);
      toast('Nouveau lien généré', 'success');
      load();
    } catch (err) { toast(err.message, 'error'); }
  }

  return (
    <section className="page fixed-page">
      <Header title="Équipe" subtitle="Admin crée les comptes. Mot de passe invisible côté admin." action={<button className="primary-btn" onClick={() => setModal(true)}><UserPlus size={17} /> Créer utilisateur</button>} />
      <div className="table-card users-card">
        <table><thead><tr><th>Utilisateur</th><th>Rôle</th><th>Password</th><th>Statut</th><th>Créé</th><th>Actions</th></tr></thead><tbody>
          {users.map((u) => <tr key={u.id}><td className="project-cell"><span className="round-avatar">{(u.fullName || u.email || '?').slice(0, 2).toUpperCase()}</span><div><strong>{u.fullName}</strong><small>{u.email}</small></div></td><td><span className="tag">{u.role}</span></td><td>{u.passwordConfigured ? 'Configuré' : 'Invitation en attente'}</td><td><span className={`badge ${u.enabled ? 'success' : 'danger'}`}>{u.enabled ? 'Actif' : 'Désactivé'}</span></td><td>{safeDate(u.createdAt)}</td><td><div className="row-actions"><button onClick={() => regenerate(u.id)}><KeyRound size={16} /></button><button onClick={() => toggle(u)}>{u.enabled ? 'Disable' : 'Enable'}</button></div></td></tr>)}
        </tbody></table>
      </div>
      {modal && <CreateUserModal api={api} toast={toast} onClose={() => setModal(false)} onCreated={(res) => { setInvite(res); setModal(false); load(); }} />}
      {invite && <InviteModal invite={invite} onClose={() => setInvite(null)} toast={toast} />}
    </section>
  );
}

function CreateUserModal({ api, toast, onClose, onCreated }) {
  const [form, setForm] = useState({ fullName: '', email: '', role: 'DEV', enabled: true });
  const set = (k, v) => setForm((old) => ({ ...old, [k]: v }));
  async function save() {
    try {
      const res = await api.createUser(form);
      toast('Compte créé. Envoie le lien invite.', 'success');
      onCreated(res);
    } catch (err) { toast(err.message, 'error'); }
  }
  return <div className="modal-backdrop"><div className="small-dialog"><div className="dialog-head"><h2>Créer utilisateur</h2><button onClick={onClose}><X /></button></div><div className="dialog-body"><Field label="Nom complet" value={form.fullName} onChange={(v) => set('fullName', v)} /><Field label="Email" value={form.email} onChange={(v) => set('email', v)} /><Select label="Rôle" value={form.role} onChange={(v) => set('role', v)} options={['DEV', 'ADMIN']} /></div><div className="dialog-foot"><button className="soft-btn" onClick={onClose}>Annuler</button><button className="primary-btn" onClick={save}>Créer invite</button></div></div></div>;
}

function InviteModal({ invite, onClose, toast }) {
  const link = invite?.inviteLink || '';
  async function copy() {
    await navigator.clipboard.writeText(link);
    toast('Lien copié', 'success');
  }
  return <div className="modal-backdrop"><div className="small-dialog"><div className="dialog-head"><h2>Lien de création password</h2><button onClick={onClose}><X /></button></div><div className="invite-box"><code>{link}</code><button className="primary-btn" onClick={copy}><Copy size={16} /> Copier</button><p>L’admin ne voit jamais le mot de passe. Le lien expire le {safeDate(invite.expiresAt)}.</p></div></div></div>;
}

function DeleteModal({ project, onCancel, onDelete }) {
  return (
    <div className="modal-backdrop blur-heavy">
      <div className="delete-dialog">
        <div className="trash-orb"><Trash2 size={34} /></div>
        <h2>Supprimer projet ?</h2>
        <p>Êtes-vous sûr de vouloir supprimer <b>{project.name}</b> ?<br />Cette action est irréversible.</p>
        <div><button className="soft-btn dark" onClick={onCancel}>Cancel</button><button className="danger-btn" onClick={onDelete}>Delete</button></div>
      </div>
    </div>
  );
}

function LogFilterModal({ onClose }) {
  return (
    <div className="modal-backdrop">
      <div className="filter-dialog">
        <div className="dialog-head"><h2>Filtrer les logs</h2><button onClick={onClose}><X /></button></div>
        <div className="filter-content">
          <div><label>Type<select defaultValue="ALL"><option>All</option><option>Success</option><option>Failed</option></select></label></div>
          <div className="checkboxes"><strong>Logs</strong>{['Commits', 'PR', 'Build', 'Deploy', 'App Logs'].map((x, i) => <label key={x}><input type="checkbox" defaultChecked={i < 4} /> {x}</label>)}</div>
        </div>
        <div className="dialog-foot"><button className="soft-btn" onClick={onClose}>Annuler</button><button className="primary-btn" onClick={onClose}>Enregistrer</button></div>
      </div>
    </div>
  );
}

function Placeholder({ title }) {
  return (
    <section className="page placeholder-page">
      <div><Workflow size={38} /><h2>{title}</h2><p>Module prêt pour brancher le scénario réel.</p></div>
    </section>
  );
}

function FormSection({ title, icon: Icon, children, wide }) {
  return <section className={`form-section ${wide ? 'wide' : ''}`}><h3><Icon size={22} /> {title}</h3>{children}</section>;
}

function Field({ label, value, onChange, type = 'text', placeholder = '', required }) {
  return <label className="field-label">{label} {required ? <b>*</b> : null}<input type={type} value={value || ''} onChange={(e) => onChange(e.target.value)} placeholder={placeholder} /></label>;
}

function Textarea({ label, value, onChange, placeholder = '' }) {
  return <label className="field-label">{label}<textarea value={value || ''} onChange={(e) => onChange(e.target.value)} placeholder={placeholder} /></label>;
}

function Select({ label, value, onChange, options, required }) {
  return <label className="field-label">{label} {required ? <b>*</b> : null}<select value={value || options[0]} onChange={(e) => onChange(e.target.value)}>{options.map((o) => <option key={o} value={o}>{o}</option>)}</select></label>;
}

function RadioLine({ checked, onClick, label }) {
  return <button type="button" className={`radio-line ${checked ? 'checked' : ''}`} onClick={onClick}><span /> {label}</button>;
}

function App() {
  const [token, setToken] = useState(localStorage.getItem('token') || '');
  const [role, setRole] = useState(localStorage.getItem('role') || '');
  const [view, setViewState] = useState(() => {
    const path = window.location.pathname;
    if (path.includes('logs')) return 'logs';
    if (path.includes('users')) return 'users';
    if (path.includes('edit')) return 'edit-project';
    return 'projects';
  });
  const [editingProject, setEditingProject] = useState(null);
  const [logsProject, setLogsProject] = useState(null);
  const [toastState, setToastState] = useState({ message: '', type: '' });

  const toast = (message, type = '') => setToastState({ message, type });
  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    setToken('');
    setRole('');
    window.history.pushState({}, '', '/');
  };
  const api = useApi(token, logout);

  function setView(next) {
    setViewState(next);
    const path = next === 'logs' ? '/logs' : next === 'users' ? '/users' : next === 'projects' ? '/projects' : window.location.pathname;
    if (path !== window.location.pathname) window.history.pushState({}, '', path);
  }

  function login(res) {
    localStorage.setItem('token', res.token);
    localStorage.setItem('role', res.role);
    setToken(res.token);
    setRole(res.role);
    setViewState('projects');
    window.history.pushState({}, '', '/projects');
  }

  if (window.location.pathname === '/set-password') return <><SetPasswordScreen api={api} toast={toast} onDone={() => { window.history.replaceState({}, '', '/'); }} /><Toast {...toastState} onClose={() => toast('')} /></>;
  if (!token) return <><LoginScreen api={api} onLogin={login} toast={toast} /><Toast {...toastState} onClose={() => toast('')} /></>;

  return (
    <main className="app-shell">
      <Sidebar view={view} setView={setView} role={role} onLogout={logout} />
      <div className="workspace">
        {view === 'projects' && <ProjectsView api={api} toast={toast} setView={setView} setEditingProject={setEditingProject} setLogsProject={setLogsProject} />}
        {view === 'edit-project' && <EditProjectView api={api} toast={toast} project={editingProject} setView={setView} />}
        {view === 'logs' && <LogsView api={api} toast={toast} project={logsProject} />}
        {view === 'users' && role === 'ADMIN' && <UsersView api={api} toast={toast} />}
        {['tasks', 'cicd', 'webhooks', 'servers', 'clients', 'reports', 'settings'].includes(view) && <Placeholder title={view} />}
      </div>
      <Toast {...toastState} onClose={() => toast('')} />
    </main>
  );
}

createRoot(document.getElementById('root')).render(<App />);
