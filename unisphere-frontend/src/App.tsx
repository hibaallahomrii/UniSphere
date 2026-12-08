import { useEffect, useState, type ReactElement } from 'react';
import { ContextualAssistantDrawer } from './components/ContextualAssistantDrawer';
import {
  BellIcon,
  BookIcon,
  BriefcaseIcon,
  BuildingIcon,
  DashboardIcon,
  LogOutIcon,
  MenuIcon,
  RepeatIcon,
  SparklesIcon,
  UserIcon,
  UsersIcon,
} from './components/Icons';
import { AuthView } from './modules/auth/AuthView';
import { UniCampusView } from './modules/campus/UniCampusView';
import { UniCareerView } from './modules/career/UniCareerView';
import { UniCommunityView } from './modules/community/UniCommunityView';
import { DashboardView } from './modules/dashboard/DashboardView';
import { UniSkillsView } from './modules/skills/UniSkillsView';
import { StudentProfileView } from './modules/student/StudentProfileView';
import { UniStudyView } from './modules/study/UniStudyView';
import { api, getStoredToken, setStoredToken, setUnauthorizedHandler } from './services/apiClient';
import type { ModuleKey, Student } from './types';

interface NavEntry {
  key: ModuleKey;
  label: string;
  description: string;
  icon: (props: { size?: number }) => ReactElement;
}

const NAV_ITEMS: NavEntry[] = [
  { key: 'dashboard', label: 'Tableau de bord', description: 'Vue d’ensemble et priorités', icon: DashboardIcon },
  { key: 'study', label: 'UniStudy', description: 'Cours, devoirs et calendrier', icon: BookIcon },
  { key: 'career', label: 'UniCareer', description: 'Stages, PFE et candidatures', icon: BriefcaseIcon },
  { key: 'skills', label: 'UniSkills', description: 'Échange de compétences', icon: RepeatIcon },
  { key: 'community', label: 'UniCommunity', description: 'Entraide et discussions', icon: UsersIcon },
  { key: 'campus', label: 'UniCampus', description: 'Événements et vie campus', icon: BuildingIcon },
  { key: 'profile', label: 'Mon Profil', description: 'Dossier académique', icon: UserIcon },
];

interface AppNotification {
  id: string;
  title: string;
  detail: string;
  target: ModuleKey;
}

export function App() {
  const [student, setStudent] = useState<Student | null>(null);
  const [activeModule, setActiveModule] = useState<ModuleKey>('dashboard');
  const [checkingSession, setCheckingSession] = useState(true);
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const [notifications, setNotifications] = useState<AppNotification[]>([]);
  const [notifOpen, setNotifOpen] = useState(false);

  const [assistantOpen, setAssistantOpen] = useState(false);
  const [assistantContext, setAssistantContext] = useState('');
  const [assistantInitialPrompt, setAssistantInitialPrompt] = useState<string | undefined>(undefined);

  useEffect(() => {
    setUnauthorizedHandler(() => {
      setStoredToken(null);
      setStudent(null);
    });

    if (!getStoredToken()) {
      setCheckingSession(false);
      return;
    }

    api
      .getMe()
      .then((me) => setStudent(me))
      .catch(() => setStoredToken(null))
      .finally(() => setCheckingSession(false));
  }, []);

  useEffect(() => {
    if (!student) {
      setNotifications([]);
      return;
    }

    Promise.all([api.getTasks({ status: 'TODO' }), api.getMyExchanges()])
      .then(([todoTasks, exchanges]) => {
        const list: AppNotification[] = [];
        for (const task of todoTasks.filter((t) => t.priority === 'HIGH').slice(0, 3)) {
          list.push({
            id: `task-${task.id}`,
            title: `Tâche prioritaire : ${task.title}`,
            detail: task.dueDate ? `Échéance prévue le ${task.dueDate}` : 'À traiter dans UniStudy',
            target: 'study',
          });
        }
        for (const ex of exchanges.filter((e) => e.providerId === student.id && e.status === 'PENDING').slice(0, 3)) {
          list.push({
            id: `ex-${ex.id}`,
            title: `Proposition UniSkills de ${ex.requesterName ?? 'un étudiant'}`,
            detail: `${ex.offeredSkill} ↔ ${ex.requestedSkill}`,
            target: 'skills',
          });
        }
        setNotifications(list);
      })
      .catch(() => setNotifications([]));
  }, [student, activeModule]);

  function handleLogout() {
    setStoredToken(null);
    setStudent(null);
    setActiveModule('dashboard');
  }

  function navigateTo(module: ModuleKey) {
    setActiveModule(module);
    setMobileMenuOpen(false);
    setNotifOpen(false);
  }

  function openAssistant(contextSummary: string, initialPrompt?: string) {
    setAssistantContext(contextSummary);
    setAssistantInitialPrompt(initialPrompt);
    setAssistantOpen(true);
  }

  if (checkingSession) {
    return (
      <div className="auth-panel" style={{ minHeight: '100vh' }}>
        <div className="auth-card" style={{ textAlign: 'center' }}>
          <h2>UniSphere</h2>
          <p className="muted-sm">Chargement de votre espace étudiant...</p>
        </div>
      </div>
    );
  }

  if (!student) {
    return <AuthView onAuthenticated={(logged) => setStudent(logged)} />;
  }

  const activeNav = NAV_ITEMS.find((i) => i.key === activeModule) ?? NAV_ITEMS[0];
  const pendingSkillsBadge = notifications.filter((n) => n.target === 'skills').length;
  const initials = `${student.firstName.charAt(0)}${student.lastName.charAt(0)}`.toUpperCase();

  return (
    <div className="app-shell">
      <div
        className={`sidebar-backdrop ${mobileMenuOpen ? 'open' : ''}`}
        onClick={() => setMobileMenuOpen(false)}
        role="presentation"
      />

      <aside className={`sidebar ${mobileMenuOpen ? 'open' : ''}`}>
        <div className="brand-row">
          <div className="brand-mark">
            <div className="brand-logo">U</div>
            <div>
              <div className="brand-title">UniSphere</div>
              <div className="brand-sub">Portail Étudiant</div>
            </div>
          </div>
        </div>

        <div className="nav-section-label">Navigation</div>
        <nav className="nav-list" aria-label="Navigation UniSphere">
          {NAV_ITEMS.map((item) => {
            const Icon = item.icon;
            return (
              <button
                key={item.key}
                type="button"
                className={`nav-item ${activeModule === item.key ? 'active' : ''}`}
                onClick={() => navigateTo(item.key)}
              >
                <span className="nav-item-left">
                  <Icon size={18} />
                  <span>{item.label}</span>
                </span>
                {item.key === 'skills' && pendingSkillsBadge > 0 && (
                  <span className="nav-badge">{pendingSkillsBadge}</span>
                )}
              </button>
            );
          })}
        </nav>

        <div className="sidebar-footer">
          <div
            className="student-mini-card"
            onClick={() => navigateTo('profile')}
            role="button"
            tabIndex={0}
          >
            <div className="avatar-circle">{initials}</div>
            <div style={{ minWidth: 0 }}>
              <div style={{ fontWeight: 700, fontSize: '0.88rem', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                {student.firstName} {student.lastName}
              </div>
              <div style={{ fontSize: '0.74rem', color: '#94a3b8' }}>
                {student.academicLevel} · S{student.semester} · {student.matricule}
              </div>
            </div>
          </div>
          <button type="button" className="btn btn-secondary btn-sm" onClick={handleLogout}>
            <LogOutIcon size={15} />
            Se déconnecter
          </button>
        </div>
      </aside>

      <div className="main-wrapper">
        <header className="topbar">
          <div className="topbar-left">
            <button
              type="button"
              className="icon-btn mobile-only"
              onClick={() => setMobileMenuOpen(true)}
              aria-label="Ouvrir le menu"
            >
              <MenuIcon size={19} />
            </button>
            <div>
              <h2>{activeNav.label}</h2>
              <div className="topbar-sub">
                {activeNav.description} • {student.major}
              </div>
            </div>
          </div>

          <div className="topbar-actions">
            <button
              type="button"
              className="btn btn-secondary btn-sm"
              onClick={() => openAssistant(`${activeNav.label} — Espace de ${student.firstName} (${student.major})`)}
            >
              <SparklesIcon size={15} />
              Besoin d’aide ?
            </button>

            <button
              type="button"
              className="icon-btn"
              onClick={() => setNotifOpen((prev) => !prev)}
              aria-label="Notifications"
            >
              <BellIcon size={18} />
              {notifications.length > 0 && <span className="notif-dot" />}
            </button>

            <button
              type="button"
              className="btn btn-secondary btn-sm"
              onClick={() => navigateTo('profile')}
            >
              {student.firstName} · {student.academicLevel}
            </button>

            {notifOpen && (
              <div className="popover-panel">
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.6rem' }}>
                  <strong>Notifications ({notifications.length})</strong>
                  <button type="button" className="btn btn-ghost btn-sm" onClick={() => setNotifOpen(false)}>
                    Fermer
                  </button>
                </div>
                <div className="list-stack">
                  {notifications.map((n) => (
                    <div
                      key={n.id}
                      className="item-row clickable"
                      onClick={() => navigateTo(n.target)}
                    >
                      <div>
                        <div style={{ fontWeight: 700, fontSize: '0.84rem' }}>{n.title}</div>
                        <div className="muted-sm">{n.detail}</div>
                      </div>
                    </div>
                  ))}
                  {notifications.length === 0 && (
                    <p className="muted-sm">Aucune alerte urgente en attente.</p>
                  )}
                </div>
              </div>
            )}
          </div>
        </header>

        <main className="main-content">
          {activeModule === 'dashboard' && (
            <DashboardView student={student} onNavigate={navigateTo} onOpenAssistant={openAssistant} />
          )}
          {activeModule === 'study' && <UniStudyView onOpenAssistant={openAssistant} />}
          {activeModule === 'career' && <UniCareerView onOpenAssistant={openAssistant} />}
          {activeModule === 'skills' && <UniSkillsView student={student} onOpenAssistant={openAssistant} />}
          {activeModule === 'community' && <UniCommunityView student={student} onOpenAssistant={openAssistant} />}
          {activeModule === 'campus' && <UniCampusView onOpenAssistant={openAssistant} />}
          {activeModule === 'profile' && (
            <StudentProfileView
              student={student}
              onUpdated={setStudent}
              onNavigate={navigateTo}
              onOpenAssistant={openAssistant}
            />
          )}
        </main>
      </div>

      <button
        type="button"
        className="floating-help-btn"
        onClick={() => openAssistant(`${activeNav.label} — Parcours ${student.major} (${student.academicLevel})`)}
      >
        <SparklesIcon size={17} />
        Assistant {activeNav.label === 'Tableau de bord' ? 'UniSphere' : activeNav.label}
      </button>

      <ContextualAssistantDrawer
        open={assistantOpen}
        moduleKey={activeModule}
        contextSummary={assistantContext}
        initialPrompt={assistantInitialPrompt}
        onClose={() => setAssistantOpen(false)}
      />
    </div>
  );
}

export default App;
