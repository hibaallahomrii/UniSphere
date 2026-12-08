import { useEffect, useMemo, useState, type FormEvent } from 'react';
import { BookIcon, CalendarIcon, CheckIcon, PlusIcon, SparklesIcon } from '../../components/Icons';
import { api } from '../../services/apiClient';
import type { Course, StudyDashboard, StudyTask } from '../../types';

interface Props {
  onOpenAssistant: (contextSummary: string, initialPrompt?: string) => void;
}

const PRIORITY_LABELS: Record<string, string> = {
  HIGH: 'Haute',
  MEDIUM: 'Moyenne',
  LOW: 'Normale',
};

const STATUS_LABELS: Record<string, string> = {
  TODO: 'À faire',
  IN_PROGRESS: 'En cours',
  DONE: 'Terminé',
};

export function UniStudyView({ onOpenAssistant }: Props) {
  const [dashboard, setDashboard] = useState<StudyDashboard | null>(null);
  const [courses, setCourses] = useState<Course[]>([]);
  const [allTasks, setAllTasks] = useState<StudyTask[]>([]);
  const [tasks, setTasks] = useState<StudyTask[]>([]);
  const [tab, setTab] = useState<'tasks' | 'calendar' | 'courses'>('tasks');
  const [statusFilter, setStatusFilter] = useState('');
  const [priorityFilter, setPriorityFilter] = useState('');
  const [courseFilter, setCourseFilter] = useState('');
  const [error, setError] = useState<string | null>(null);

  const [editingCourseId, setEditingCourseId] = useState<number | null>(null);
  const [code, setCode] = useState('');
  const [courseTitle, setCourseTitle] = useState('');
  const [semester, setSemester] = useState(5);
  const [credits, setCredits] = useState(3);

  const [editingTaskId, setEditingTaskId] = useState<number | null>(null);
  const [taskTitle, setTaskTitle] = useState('');
  const [description, setDescription] = useState('');
  const [dueDate, setDueDate] = useState('');
  const [priority, setPriority] = useState('HIGH');
  const [taskStatus, setTaskStatus] = useState('TODO');
  const [courseId, setCourseId] = useState<string>('');

  async function loadAll(
    selectedStatus = statusFilter,
    selectedPriority = priorityFilter,
    selectedCourse = courseFilter,
  ) {
    try {
      const [dash, cList, fullTaskList, filteredTaskList] = await Promise.all([
        api.getStudyDashboard(),
        api.getCourses(),
        api.getTasks(),
        api.getTasks({
          status: selectedStatus || undefined,
          priority: selectedPriority || undefined,
          courseId: selectedCourse || undefined,
        }),
      ]);
      setDashboard(dash);
      setCourses(cList);
      setAllTasks(fullTaskList);
      setTasks(filteredTaskList);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur de chargement de votre espace d’étude.');
    }
  }

  useEffect(() => {
    void loadAll();
  }, []);

  function resetCourseForm() {
    setEditingCourseId(null);
    setCode('');
    setCourseTitle('');
    setSemester(5);
    setCredits(3);
  }

  function resetTaskForm() {
    setEditingTaskId(null);
    setTaskTitle('');
    setDescription('');
    setDueDate('');
    setPriority('HIGH');
    setTaskStatus('TODO');
    setCourseId('');
  }

  async function handleSaveCourse(e: FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      const payload = { code, title: courseTitle, semester, credits };
      if (editingCourseId !== null) {
        await api.updateCourse(editingCourseId, payload);
      } else {
        await api.createCourse(payload);
      }
      resetCourseForm();
      await loadAll();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors de l’enregistrement de la matière.');
    }
  }

  async function handleDeleteCourse(id: number) {
    setError(null);
    try {
      await api.deleteCourse(id);
      if (editingCourseId === id) resetCourseForm();
      await loadAll();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors de la suppression de la matière.');
    }
  }

  async function handleSaveTask(e: FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      const payload = {
        title: taskTitle,
        description,
        dueDate,
        priority,
        status: editingTaskId !== null ? taskStatus : 'TODO',
        courseId: courseId ? Number(courseId) : null,
      };
      if (editingTaskId !== null) {
        await api.updateTask(editingTaskId, payload);
      } else {
        await api.createTask(payload);
      }
      resetTaskForm();
      await loadAll();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors de l’enregistrement de la tâche.');
    }
  }

  async function handleDeleteTask(id: number) {
    setError(null);
    try {
      await api.deleteTask(id);
      if (editingTaskId === id) resetTaskForm();
      await loadAll();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors de la suppression de la tâche.');
    }
  }

  async function handleStatusChange(id: number, status: string) {
    setError(null);
    try {
      await api.updateTaskStatus(id, status);
      await loadAll();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors de la mise à jour du statut.');
    }
  }

  const courseById = useMemo(() => {
    const map = new Map<number, Course>();
    for (const c of courses) {
      map.set(c.id, c);
    }
    return map;
  }, [courses]);

  const calendarGroups = useMemo(() => {
    const groups = new Map<string, StudyTask[]>();
    const sorted = [...allTasks].sort((a, b) => (a.dueDate ?? '9999-12-31').localeCompare(b.dueDate ?? '9999-12-31'));
    for (const t of sorted) {
      const key = t.dueDate || 'Sans date limite';
      groups.set(key, [...(groups.get(key) ?? []), t]);
    }
    return Array.from(groups.entries());
  }, [allTasks]);

  return (
    <div className="fade-in">
      <section className="hero-banner study">
        <div>
          <h2>UniStudy — Planning & Matières</h2>
          <p>
            Organisez vos matières, suivez vos devoirs et visualisez vos prochaines échéances dans un agenda clair.
          </p>
        </div>
        <button
          type="button"
          className="btn btn-white"
          onClick={() =>
            onOpenAssistant(
              `UniStudy — ${courses.length} matière(s), ${dashboard?.todoCount ?? 0} à faire, ${dashboard?.highPriorityPendingCount ?? 0} priorité haute.`,
              'Comment organiser mes révisions selon mes échéances ?',
            )
          }
        >
          <SparklesIcon size={16} />
          Aide révisions
        </button>
      </section>

      {error && <div className="alert error">{error}</div>}

      {dashboard && (
        <div className="grid-3" style={{ marginBottom: '1.25rem' }}>
          <div className="kpi-card">
            <div className="kpi-header">
              <span>Matières inscrites</span>
              <span className="icon-pill brand"><BookIcon size={17} /></span>
            </div>
            <div className="kpi-value">{dashboard.totalCourses}</div>
            <div className="kpi-foot">Crédits suivis ce semestre</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-header">
              <span>Tâches en cours / urgentes</span>
              <span className="icon-pill warning"><CalendarIcon size={17} /></span>
            </div>
            <div className="kpi-value">
              {dashboard.todoCount + dashboard.inProgressCount}
              <span style={{ fontSize: '0.92rem', color: 'var(--danger)', marginLeft: '0.45rem' }}>
                ({dashboard.highPriorityPendingCount} urgentes)
              </span>
            </div>
            <div className="kpi-foot">{dashboard.todoCount} à faire · {dashboard.inProgressCount} en cours</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-header">
              <span>Progression globale</span>
              <span className="icon-pill success"><CheckIcon size={17} /></span>
            </div>
            <div className="kpi-value">{dashboard.completionRate}%</div>
            <div className="progress-track">
              <div className="progress-fill" style={{ width: `${dashboard.completionRate}%` }} />
            </div>
          </div>
        </div>
      )}

      <div className="tab-bar">
        <button type="button" className={`tab-btn ${tab === 'tasks' ? 'active' : ''}`} onClick={() => setTab('tasks')}>
          Tâches & Devoirs ({tasks.length})
        </button>
        <button type="button" className={`tab-btn ${tab === 'calendar' ? 'active' : ''}`} onClick={() => setTab('calendar')}>
          Calendrier des échéances
        </button>
        <button type="button" className={`tab-btn ${tab === 'courses' ? 'active' : ''}`} onClick={() => setTab('courses')}>
          Mes matières ({courses.length})
        </button>
      </div>

      {tab === 'tasks' && (
        <div className="layout-split-sidebar">
          <div className="card">
            <div className="card-title">
              <span>Liste des tâches</span>
              <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
                <select
                  style={{ width: 'auto' }}
                  value={statusFilter}
                  onChange={(e) => {
                    setStatusFilter(e.target.value);
                    void loadAll(e.target.value, priorityFilter, courseFilter);
                  }}
                >
                  <option value="">Tous statuts</option>
                  <option value="TODO">À faire</option>
                  <option value="IN_PROGRESS">En cours</option>
                  <option value="DONE">Terminé</option>
                </select>
                <select
                  style={{ width: 'auto' }}
                  value={priorityFilter}
                  onChange={(e) => {
                    setPriorityFilter(e.target.value);
                    void loadAll(statusFilter, e.target.value, courseFilter);
                  }}
                >
                  <option value="">Toutes priorités</option>
                  <option value="HIGH">Haute</option>
                  <option value="MEDIUM">Moyenne</option>
                  <option value="LOW">Normale</option>
                </select>
                <select
                  style={{ width: 'auto' }}
                  value={courseFilter}
                  onChange={(e) => {
                    setCourseFilter(e.target.value);
                    void loadAll(statusFilter, priorityFilter, e.target.value);
                  }}
                >
                  <option value="">Toutes matières</option>
                  {courses.map((c) => (
                    <option key={c.id} value={c.id}>{c.code}</option>
                  ))}
                </select>
              </div>
            </div>

            <div className="list-stack">
              {tasks.map((t) => {
                const linkedCourse = t.courseId ? courseById.get(t.courseId) : undefined;
                return (
                  <div key={t.id} className="item-row">
                    <div style={{ flex: 1 }}>
                      <div style={{ display: 'flex', gap: '0.35rem', alignItems: 'center', flexWrap: 'wrap', marginBottom: '0.25rem' }}>
                        <span className={`badge ${t.priority === 'HIGH' ? 'danger' : t.priority === 'MEDIUM' ? 'warning' : 'neutral'}`}>
                          {PRIORITY_LABELS[t.priority] ?? t.priority}
                        </span>
                        <span className={`badge ${t.status === 'DONE' ? 'success' : 'sky'}`}>
                          {STATUS_LABELS[t.status] ?? t.status}
                        </span>
                        {linkedCourse && <span className="badge">{linkedCourse.code}</span>}
                        {t.dueDate && <span className="muted-sm">Échéance : {t.dueDate}</span>}
                      </div>
                      <strong>{t.title}</strong>
                      {t.description && <div className="muted-sm">{t.description}</div>}
                    </div>
                    <div style={{ display: 'flex', gap: '0.35rem', alignItems: 'center' }}>
                      <select
                        style={{ width: 'auto' }}
                        value={t.status}
                        onChange={(e) => void handleStatusChange(t.id, e.target.value)}
                      >
                        <option value="TODO">À faire</option>
                        <option value="IN_PROGRESS">En cours</option>
                        <option value="DONE">Terminé</option>
                      </select>
                      <button
                        type="button"
                        className="btn btn-secondary btn-sm"
                        onClick={() => {
                          setEditingTaskId(t.id);
                          setTaskTitle(t.title);
                          setDescription(t.description ?? '');
                          setDueDate(t.dueDate ?? '');
                          setPriority(t.priority);
                          setTaskStatus(t.status);
                          setCourseId(t.courseId ? String(t.courseId) : '');
                        }}
                      >
                        Modifier
                      </button>
                      <button
                        type="button"
                        className="btn btn-danger btn-sm"
                        onClick={() => void handleDeleteTask(t.id)}
                      >
                        Supprimer
                      </button>
                    </div>
                  </div>
                );
              })}
              {tasks.length === 0 && (
                <div className="empty-state">
                  <h4>Aucune tâche correspondante</h4>
                  <p>Ajoutez un devoir ou ajustez vos filtres ci-dessus.</p>
                </div>
              )}
            </div>
          </div>

          <div className="card">
            <div className="card-title">
              <span>{editingTaskId !== null ? 'Modifier la tâche' : 'Nouvelle tâche / révision'}</span>
              <PlusIcon size={17} style={{ color: 'var(--brand)' }} />
            </div>
            <form onSubmit={handleSaveTask}>
              <div className="field">
                <label>Titre</label>
                <input
                  value={taskTitle}
                  onChange={(e) => setTaskTitle(e.target.value)}
                  placeholder="Ex : Réviser chapitre 3 Statistiques"
                  required
                />
              </div>
              <div className="form-grid">
                <div className="field">
                  <label>Échéance</label>
                  <input type="date" value={dueDate} onChange={(e) => setDueDate(e.target.value)} />
                </div>
                <div className="field">
                  <label>Priorité</label>
                  <select value={priority} onChange={(e) => setPriority(e.target.value)}>
                    <option value="HIGH">Haute</option>
                    <option value="MEDIUM">Moyenne</option>
                    <option value="LOW">Normale</option>
                  </select>
                </div>
              </div>
              <div className="field">
                <label>Matière associée</label>
                <select value={courseId} onChange={(e) => setCourseId(e.target.value)}>
                  <option value="">Aucune matière spécifique</option>
                  {courses.map((c) => (
                    <option key={c.id} value={c.id}>{c.code} — {c.title}</option>
                  ))}
                </select>
              </div>
              <div className="field">
                <label>Notes personnelles</label>
                <textarea
                  rows={3}
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  placeholder="Objectifs de la séance..."
                />
              </div>
              <div style={{ display: 'flex', gap: '0.5rem' }}>
                <button type="submit" className="btn btn-primary">
                  {editingTaskId !== null ? 'Enregistrer' : 'Planifier la tâche'}
                </button>
                {editingTaskId !== null && (
                  <button type="button" className="btn btn-secondary" onClick={resetTaskForm}>
                    Annuler
                  </button>
                )}
              </div>
            </form>
          </div>
        </div>
      )}

      {tab === 'calendar' && (
        <div className="card">
          <div className="card-title">
            <span>Calendrier chronologique des échéances</span>
            <CalendarIcon size={18} style={{ color: 'var(--brand)' }} />
          </div>
          <div className="list-stack">
            {calendarGroups.map(([dateKey, items]) => (
              <div key={dateKey} style={{ borderLeft: '3px solid var(--brand)', paddingLeft: '0.9rem' }}>
                <div style={{ fontWeight: 800, marginBottom: '0.45rem', color: 'var(--brand)' }}>{dateKey}</div>
                <div className="list-stack">
                  {items.map((t) => (
                    <div key={t.id} className="item-row">
                      <div>
                        <strong>{t.title}</strong>
                        <div className="muted-sm">
                          {PRIORITY_LABELS[t.priority] ?? t.priority} • {STATUS_LABELS[t.status] ?? t.status}
                          {t.description ? ` — ${t.description}` : ''}
                        </div>
                      </div>
                      {t.status !== 'DONE' && (
                        <button
                          type="button"
                          className="btn btn-success btn-sm"
                          onClick={() => void handleStatusChange(t.id, 'DONE')}
                        >
                          <CheckIcon size={14} /> Marquer terminé
                        </button>
                      )}
                    </div>
                  ))}
                </div>
              </div>
            ))}
            {calendarGroups.length === 0 && (
              <div className="empty-state">
                <h4>Calendrier vide</h4>
                <p>Planifiez des tâches avec une échéance pour les voir apparaître ici.</p>
              </div>
            )}
          </div>
        </div>
      )}

      {tab === 'courses' && (
        <div className="layout-split-sidebar">
          <div className="card">
            <div className="card-title"><span>Mes matières ({courses.length})</span></div>
            <div className="list-stack">
              {courses.map((c) => {
                const cTasks = allTasks.filter((t) => t.courseId === c.id);
                const cDone = cTasks.filter((t) => t.status === 'DONE').length;
                const pct = cTasks.length === 0 ? 0 : Math.round((cDone * 100) / cTasks.length);
                return (
                  <div key={c.id} className="item-row">
                    <div style={{ flex: 1 }}>
                      <div style={{ display: 'flex', gap: '0.4rem', alignItems: 'center', marginBottom: '0.2rem' }}>
                        <span className="badge">{c.code}</span>
                        <span className="badge neutral">Semestre {c.semester} · {c.credits} crédits</span>
                      </div>
                      <strong>{c.title}</strong>
                      <div className="muted-sm">{cDone}/{cTasks.length} tâche(s) terminées ({pct}%)</div>
                      <div className="progress-track">
                        <div className="progress-fill" style={{ width: `${pct}%` }} />
                      </div>
                    </div>
                    <div style={{ display: 'flex', gap: '0.35rem' }}>
                      <button
                        type="button"
                        className="btn btn-secondary btn-sm"
                        onClick={() => {
                          setEditingCourseId(c.id);
                          setCode(c.code);
                          setCourseTitle(c.title);
                          setSemester(c.semester);
                          setCredits(c.credits);
                        }}
                      >
                        Modifier
                      </button>
                      <button
                        type="button"
                        className="btn btn-danger btn-sm"
                        onClick={() => void handleDeleteCourse(c.id)}
                      >
                        Supprimer
                      </button>
                    </div>
                  </div>
                );
              })}
              {courses.length === 0 && <p className="muted-sm">Aucune matière enregistrée pour le moment.</p>}
            </div>
          </div>

          <div className="card">
            <div className="card-title">
              <span>{editingCourseId !== null ? 'Modifier la matière' : 'Ajouter une matière'}</span>
            </div>
            <form onSubmit={handleSaveCourse}>
              <div className="form-grid">
                <div className="field">
                  <label>Code matière</label>
                  <input value={code} onChange={(e) => setCode(e.target.value)} placeholder="MAT-204" required />
                </div>
                <div className="field">
                  <label>Semestre</label>
                  <input type="number" min={1} max={10} value={semester} onChange={(e) => setSemester(Number(e.target.value))} required />
                </div>
                <div className="field">
                  <label>Crédits</label>
                  <input type="number" min={1} max={30} value={credits} onChange={(e) => setCredits(Number(e.target.value))} required />
                </div>
              </div>
              <div className="field">
                <label>Intitulé</label>
                <input value={courseTitle} onChange={(e) => setCourseTitle(e.target.value)} placeholder="Probabilités & Statistiques" required />
              </div>
              <div style={{ display: 'flex', gap: '0.5rem' }}>
                <button type="submit" className="btn btn-primary">
                  {editingCourseId !== null ? 'Mettre à jour' : 'Ajouter'}
                </button>
                {editingCourseId !== null && (
                  <button type="button" className="btn btn-secondary" onClick={resetCourseForm}>
                    Annuler
                  </button>
                )}
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
