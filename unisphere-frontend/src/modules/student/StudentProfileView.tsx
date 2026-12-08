import { useEffect, useState, type FormEvent } from 'react';
import { RepeatIcon, SparklesIcon, UserIcon } from '../../components/Icons';
import { api } from '../../services/apiClient';
import type { ModuleKey, Student, StudentSkill } from '../../types';

interface Props {
  student: Student;
  onUpdated: (student: Student) => void;
  onNavigate: (module: ModuleKey) => void;
  onOpenAssistant: (contextSummary: string, initialPrompt?: string) => void;
}

export function StudentProfileView({ student, onUpdated, onNavigate, onOpenAssistant }: Props) {
  const [firstName, setFirstName] = useState(student.firstName);
  const [lastName, setLastName] = useState(student.lastName);
  const [major, setMajor] = useState(student.major);
  const [academicLevel, setAcademicLevel] = useState(student.academicLevel);
  const [semester, setSemester] = useState(student.semester);
  const [mySkills, setMySkills] = useState<StudentSkill[]>([]);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    api.getMySkills().then(setMySkills).catch(() => setMySkills([]));
  }, [student.id]);

  async function handleSave(e: FormEvent) {
    e.preventDefault();
    setSaving(true);
    setMessage(null);
    setError(null);
    try {
      const updated = await api.updateProfile({ firstName, lastName, major, academicLevel, semester });
      onUpdated(updated);
      setMessage('Votre dossier étudiant a été mis à jour avec succès.');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur de mise à jour');
    } finally {
      setSaving(false);
    }
  }

  const initials = `${student.firstName.charAt(0)}${student.lastName.charAt(0)}`.toUpperCase();

  return (
    <div className="fade-in">
      <div className="hero-banner" style={{ marginBottom: '1.25rem' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
          <div className="avatar-circle lg">{initials}</div>
          <div>
            <h2>{student.firstName} {student.lastName}</h2>
            <p>
              Matricule {student.matricule} • {student.major} ({student.academicLevel} — Semestre {student.semester})
            </p>
          </div>
        </div>
        <button
          type="button"
          className="btn btn-white"
          onClick={() =>
            onOpenAssistant(
              `Profil de ${student.firstName} : ${student.major}, ${student.academicLevel} S${student.semester}, ${mySkills.length} compétence(s) déclarée(s).`,
              'Quels objectifs me fixer pour réussir mon semestre actuel ?',
            )
          }
        >
          <SparklesIcon size={16} />
          Planifier mon semestre
        </button>
      </div>

      <div className="grid-2">
        <div className="list-stack">
          <div className="card">
            <div className="card-title">
              <span>Carte étudiante</span>
              <span className="badge success">{student.active ? 'Inscription active' : 'Compte inactif'}</span>
            </div>
            <div className="list-stack" style={{ fontSize: '0.92rem' }}>
              <div className="item-row">
                <span className="muted-sm">Identité complète</span>
                <strong>{student.firstName} {student.lastName}</strong>
              </div>
              <div className="item-row">
                <span className="muted-sm">Matricule universitaire</span>
                <strong>{student.matricule}</strong>
              </div>
              <div className="item-row">
                <span className="muted-sm">Email académique</span>
                <strong>{student.email}</strong>
              </div>
              <div className="item-row">
                <span className="muted-sm">Parcours & Semestre</span>
                <strong>{student.major} · {student.academicLevel} (S{student.semester})</strong>
              </div>
            </div>
          </div>

          <div className="card">
            <div className="card-title">
              <span>Mes compétences UniSkills ({mySkills.length})</span>
              <button type="button" className="btn btn-secondary btn-sm" onClick={() => onNavigate('skills')}>
                <RepeatIcon size={14} /> Gérer
              </button>
            </div>
            <div className="list-stack">
              {mySkills.map((sk) => (
                <div key={sk.id} className="item-row">
                  <div>
                    <span className={`badge ${sk.direction === 'OFFER' ? 'success' : 'sky'}`} style={{ marginBottom: '0.2rem' }}>
                      {sk.direction === 'OFFER' ? 'Je transmets' : 'Je recherche'}
                    </span>
                    <div style={{ fontWeight: 700 }}>{sk.skillName}</div>
                    <div className="muted-sm">{sk.category} • {sk.availability}</div>
                  </div>
                </div>
              ))}
              {mySkills.length === 0 && (
                <p className="muted-sm">Vous n’avez pas encore publié de compétence d’échange.</p>
              )}
            </div>
          </div>
        </div>

        <div className="card">
          <div className="card-title">
            <span>Mettre à jour mon profil</span>
            <UserIcon size={18} style={{ color: 'var(--brand)' }} />
          </div>
          {message && <div className="alert success">{message}</div>}
          {error && <div className="alert error">{error}</div>}
          <form onSubmit={handleSave}>
            <div className="form-grid">
              <div className="field">
                <label>Prénom</label>
                <input value={firstName} onChange={(e) => setFirstName(e.target.value)} required />
              </div>
              <div className="field">
                <label>Nom</label>
                <input value={lastName} onChange={(e) => setLastName(e.target.value)} required />
              </div>
            </div>
            <div className="form-grid">
              <div className="field">
                <label>Filière</label>
                <input value={major} onChange={(e) => setMajor(e.target.value)} required />
              </div>
              <div className="field">
                <label>Niveau</label>
                <select value={academicLevel} onChange={(e) => setAcademicLevel(e.target.value)}>
                  {['L1', 'L2', 'L3', 'M1', 'M2', 'ING1', 'ING2', 'ING3'].map((lvl) => (
                    <option key={lvl} value={lvl}>{lvl}</option>
                  ))}
                </select>
              </div>
              <div className="field">
                <label>Semestre</label>
                <input
                  type="number"
                  min={1}
                  max={10}
                  value={semester}
                  onChange={(e) => setSemester(Number(e.target.value))}
                  required
                />
              </div>
            </div>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Enregistrement...' : 'Enregistrer les modifications'}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
