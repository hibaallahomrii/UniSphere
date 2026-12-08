import { useEffect, useMemo, useState } from 'react';
import {
  BookIcon,
  BriefcaseIcon,
  BuildingIcon,
  CalendarIcon,
  CheckIcon,
  RepeatIcon,
  SparklesIcon,
  UsersIcon,
} from '../../components/Icons';
import { api } from '../../services/apiClient';
import type {
  AiStudyPlanItem,
  CampusEvent,
  InternshipOffer,
  JobApplication,
  ModuleKey,
  SkillExchange,
  Student,
  StudentSkill,
  StudyDashboard,
  StudyTask,
} from '../../types';

interface Props {
  student: Student;
  onNavigate: (module: ModuleKey) => void;
  onOpenAssistant: (contextSummary: string, initialPrompt?: string) => void;
}

export function DashboardView({ student, onNavigate, onOpenAssistant }: Props) {
  const [studyDash, setStudyDash] = useState<StudyDashboard | null>(null);
  const [tasks, setTasks] = useState<StudyTask[]>([]);
  const [studyPlan, setStudyPlan] = useState<AiStudyPlanItem[]>([]);
  const [offers, setOffers] = useState<InternshipOffer[]>([]);
  const [applications, setApplications] = useState<JobApplication[]>([]);
  const [events, setEvents] = useState<CampusEvent[]>([]);
  const [skills, setSkills] = useState<StudentSkill[]>([]);
  const [exchanges, setExchanges] = useState<SkillExchange[]>([]);
  const [error, setError] = useState<string | null>(null);

  async function loadDashboard() {
    try {
      const [dash, taskList, plan, offerList, appList, eventList, skillList, exchangeList] =
        await Promise.all([
          api.getStudyDashboard(),
          api.getTasks(),
          api.getAiStudyPlan(),
          api.getOffers({ status: 'OPEN', sort: 'relevance' }),
          api.getMyApplications(),
          api.getEvents(),
          api.getSkills({ direction: 'OFFER' }),
          api.getMyExchanges(),
        ]);
      setStudyDash(dash);
      setTasks(taskList);
      setStudyPlan(plan);
      setOffers(offerList);
      setApplications(appList);
      setEvents(eventList);
      setSkills(skillList.filter((s) => s.studentId !== student.id));
      setExchanges(exchangeList);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors du chargement du tableau de bord.');
    }
  }

  useEffect(() => {
    void loadDashboard();
  }, [student.id]);

  async function quickMarkTaskDone(taskId: number) {
    try {
      await api.updateTaskStatus(taskId, 'DONE');
      await loadDashboard();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Impossible de mettre à jour la tâche.');
    }
  }

  const upcomingDeadlines = useMemo(() => {
    const items: Array<{ id: string; date: string; title: string; kind: 'Tâche' | 'Événement'; module: ModuleKey }> = [];
    for (const t of tasks) {
      if (t.status !== 'DONE' && t.dueDate) {
        items.push({ id: `t-${t.id}`, date: t.dueDate, title: t.title, kind: 'Tâche', module: 'study' });
      }
    }
    for (const ev of events) {
      if (ev.eventDate) {
        items.push({
          id: `e-${ev.id}`,
          date: ev.eventDate.slice(0, 10),
          title: ev.title,
          kind: 'Événement',
          module: 'campus',
        });
      }
    }
    return items.sort((a, b) => a.date.localeCompare(b.date)).slice(0, 6);
  }, [tasks, events]);

  const activeExchangesCount = exchanges.filter(
    (ex) => ex.status === 'PENDING' || ex.status === 'ACCEPTED',
  ).length;

  return (
    <div className="fade-in">
      {error && <div className="alert error">{error}</div>}

      <section className="hero-banner">
        <div>
          <span className="badge" style={{ background: 'rgba(255,255,255,0.18)', color: '#ffffff', marginBottom: '0.45rem' }}>
            {student.major} • Niveau {student.academicLevel} · Semestre {student.semester}
          </span>
          <h1>Bonjour {student.firstName}, prêt(e) pour votre journée ?</h1>
          <p>
            Retrouvez en un coup d’œil vos priorités académiques, vos échéances de la semaine, les opportunités de stages et les talents à échanger sur le campus.
          </p>
        </div>
        <div style={{ display: 'flex', gap: '0.6rem', flexWrap: 'wrap' }}>
          <button
            type="button"
            className="btn btn-white"
            onClick={() =>
              onOpenAssistant(
                `Tableau de bord — ${studyDash?.todoCount ?? 0} tâches à faire, ${applications.length} candidatures, ${activeExchangesCount} échanges actifs.`,
                'Quelles tâches dois-je traiter en priorité cette semaine ?',
              )
            }
          >
            <SparklesIcon size={16} />
            Aide organisation
          </button>
          <button type="button" className="btn btn-secondary" onClick={() => onNavigate('study')}>
            Ouvrir UniStudy
          </button>
        </div>
      </section>

      <div className="grid-4" style={{ marginBottom: '1.25rem' }}>
        <div className="kpi-card">
          <div className="kpi-header">
            <span>Progression d’étude</span>
            <span className="icon-pill brand"><BookIcon size={17} /></span>
          </div>
          <div className="kpi-value">{studyDash ? `${studyDash.completionRate}%` : '—'}</div>
          <div className="progress-track">
            <div className="progress-fill" style={{ width: `${studyDash?.completionRate ?? 0}%` }} />
          </div>
          <div className="kpi-foot">
            {studyDash ? `${studyDash.doneCount}/${studyDash.totalTasks} tâches terminées · ${studyDash.totalCourses} matières` : 'Chargement...'}
          </div>
        </div>

        <div className="kpi-card">
          <div className="kpi-header">
            <span>Tâches urgentes</span>
            <span className="icon-pill warning"><CalendarIcon size={17} /></span>
          </div>
          <div className="kpi-value">{studyDash ? studyDash.highPriorityPendingCount : '—'}</div>
          <div className="kpi-foot">
            {studyDash ? `${studyDash.todoCount + studyDash.inProgressCount} tâche(s) encore actives` : 'Chargement...'}
          </div>
        </div>

        <div className="kpi-card">
          <div className="kpi-header">
            <span>Candidatures Stage/PFE</span>
            <span className="icon-pill sky"><BriefcaseIcon size={17} /></span>
          </div>
          <div className="kpi-value">{applications.length}</div>
          <div className="kpi-foot">{offers.length} offre(s) de démonstration ouvertes</div>
        </div>

        <div className="kpi-card">
          <div className="kpi-header">
            <span>Échanges UniSkills</span>
            <span className="icon-pill success"><RepeatIcon size={17} /></span>
          </div>
          <div className="kpi-value">{activeExchangesCount}</div>
          <div className="kpi-foot">{skills.length} compétence(s) proposées par vos pairs</div>
        </div>
      </div>

      <div className="layout-split-sidebar" style={{ marginBottom: '1.25rem' }}>
        <div className="card">
          <div className="card-title">
            <span>Priorités du moment</span>
            <button type="button" className="btn btn-secondary btn-sm" onClick={() => onNavigate('study')}>
              Tout planifier
            </button>
          </div>
          <div className="list-stack">
            {studyPlan.slice(0, 4).map((item) => (
              <div key={item.taskId} className="item-row">
                <div style={{ flex: 1 }}>
                  <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap', marginBottom: '0.25rem' }}>
                    <span className={`badge ${item.priority === 'HIGH' ? 'danger' : item.priority === 'MEDIUM' ? 'warning' : 'neutral'}`}>
                      {item.priority === 'HIGH' ? 'Priorité haute' : item.priority === 'MEDIUM' ? 'Priorité moyenne' : 'Normale'}
                    </span>
                    {item.dueDate && <span className="badge neutral">Échéance : {item.dueDate}</span>}
                  </div>
                  <strong>{item.title}</strong>
                  <div className="muted-sm">{item.recommendedAction}</div>
                </div>
                <button
                  type="button"
                  className="btn btn-success btn-sm"
                  onClick={() => void quickMarkTaskDone(item.taskId)}
                >
                  <CheckIcon size={14} />
                  Terminer
                </button>
              </div>
            ))}
            {studyPlan.length === 0 && (
              <div className="empty-state">
                <h4>Tout est à jour !</h4>
                <p>Aucune tâche en attente pour le moment. Profitez-en pour explorer UniSkills ou UniCareer.</p>
              </div>
            )}
          </div>
        </div>

        <div className="card">
          <div className="card-title">
            <span>Agenda & Échéances à venir</span>
            <CalendarIcon size={18} style={{ color: 'var(--brand)' }} />
          </div>
          <div className="list-stack">
            {upcomingDeadlines.map((entry) => (
              <div
                key={entry.id}
                className="item-row clickable"
                onClick={() => onNavigate(entry.module)}
                role="button"
                tabIndex={0}
              >
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', width: '100%' }}>
                  <div
                    style={{
                      minWidth: '54px',
                      textAlign: 'center',
                      padding: '0.35rem 0.45rem',
                      borderRadius: '10px',
                      background: entry.kind === 'Tâche' ? 'var(--brand-soft)' : 'var(--success-soft)',
                      color: entry.kind === 'Tâche' ? 'var(--brand)' : 'var(--success)',
                      fontWeight: 800,
                      fontSize: '0.78rem',
                    }}
                  >
                    {entry.date.slice(5)}
                  </div>
                  <div style={{ flex: 1 }}>
                    <div style={{ fontWeight: 700, fontSize: '0.9rem' }}>{entry.title}</div>
                    <div className="muted-xs">{entry.kind}</div>
                  </div>
                </div>
              </div>
            ))}
            {upcomingDeadlines.length === 0 && (
              <p className="muted-sm">Aucune échéance datée pour les prochains jours.</p>
            )}
          </div>
        </div>
      </div>

      <div className="grid-3">
        <div className="card interactive">
          <div className="card-title">
            <span>Opportunités Stage & PFE</span>
            <button type="button" className="btn btn-secondary btn-sm" onClick={() => onNavigate('career')}>
              Explorer
            </button>
          </div>
          <div className="list-stack">
            {offers.slice(0, 2).map((o) => (
              <div key={o.id} className="item-row">
                <div>
                  <div style={{ display: 'flex', gap: '0.35rem', flexWrap: 'wrap', marginBottom: '0.25rem' }}>
                    <span className="badge sky">{o.companyName}</span>
                    <span className="badge demo">Offre de démonstration</span>
                  </div>
                  <div style={{ fontWeight: 700, fontSize: '0.92rem' }}>{o.title}</div>
                  <div className="muted-sm">{o.city ?? o.location} • {o.requiredLevel}</div>
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className="card interactive">
          <div className="card-title">
            <span>Talents à échanger (UniSkills)</span>
            <button type="button" className="btn btn-secondary btn-sm" onClick={() => onNavigate('skills')}>
              Découvrir
            </button>
          </div>
          <div className="list-stack">
            {skills.slice(0, 2).map((sk) => (
              <div key={sk.id} className="item-row">
                <div>
                  <span className="badge success" style={{ marginBottom: '0.25rem' }}>{sk.category}</span>
                  <div style={{ fontWeight: 700, fontSize: '0.92rem' }}>{sk.skillName}</div>
                  <div className="muted-sm">Proposé par {sk.studentName} • {sk.availability}</div>
                </div>
              </div>
            ))}
            {skills.length === 0 && (
              <p className="muted-sm">Publiez vos premières compétences dans UniSkills.</p>
            )}
          </div>
        </div>

        <div className="card interactive">
          <div className="card-title">
            <span>Raccourcis Campus & Entraide</span>
            <BuildingIcon size={18} style={{ color: 'var(--success)' }} />
          </div>
          <div className="list-stack">
            {events.slice(0, 2).map((ev) => (
              <div key={ev.id} className="item-row">
                <div>
                  <span className="badge warning">{ev.category}</span>
                  <div style={{ fontWeight: 700, fontSize: '0.92rem', marginTop: '0.2rem' }}>{ev.title}</div>
                  <div className="muted-sm">{ev.location} • {ev.registeredCount}/{ev.capacity} inscrits</div>
                </div>
              </div>
            ))}
            <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap', marginTop: '0.25rem' }}>
              <button type="button" className="btn btn-secondary btn-sm" onClick={() => onNavigate('community')}>
                <UsersIcon size={14} /> Forum d’entraide
              </button>
              <button type="button" className="btn btn-secondary btn-sm" onClick={() => onNavigate('campus')}>
                <BuildingIcon size={14} /> Vie du campus
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
