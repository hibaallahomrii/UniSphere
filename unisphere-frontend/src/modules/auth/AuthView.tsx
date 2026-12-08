import { useState, type FormEvent } from 'react';
import { BookIcon, BriefcaseIcon, BuildingIcon, RepeatIcon } from '../../components/Icons';
import { api, setStoredToken } from '../../services/apiClient';
import type { Student } from '../../types';

interface AuthViewProps {
  onAuthenticated: (student: Student) => void;
}

export function AuthView({ onAuthenticated }: AuthViewProps) {
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [matricule, setMatricule] = useState('UNI-2026-101');
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [major, setMajor] = useState('Génie Logiciel');
  const [academicLevel, setAcademicLevel] = useState('ING3');
  const [semester, setSemester] = useState(5);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const res =
        mode === 'login'
          ? await api.login(email, password)
          : await api.register({
              matricule,
              firstName,
              lastName,
              email,
              password,
              major,
              academicLevel,
              semester,
            });
      setStoredToken(res.token);
      onAuthenticated(res.student);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur d’authentification');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="auth-split">
      <section className="auth-showcase">
        <div>
          <span className="badge" style={{ background: 'rgba(255,255,255,0.16)', color: '#ffffff' }}>
            Espace Universitaire Unifié
          </span>
          <h1 style={{ fontSize: '2.25rem', fontWeight: 800, marginTop: '0.85rem', letterSpacing: '-0.03em' }}>
            UniSphere
          </h1>
          <p style={{ color: '#cbd5e1', fontSize: '1.05rem', marginTop: '0.45rem', maxWidth: '480px' }}>
            One Platform. Every Student Need. — Organisez vos cours, décrochez vos stages, échangez vos talents et vivez pleinement votre campus.
          </p>
        </div>

        <div className="auth-feature-grid">
          <div className="auth-feature-card">
            <BookIcon size={20} style={{ color: '#93c5fd', marginBottom: '0.4rem' }} />
            <h3 style={{ fontSize: '0.98rem', marginBottom: '0.2rem' }}>UniStudy</h3>
            <p style={{ fontSize: '0.83rem', color: '#cbd5e1' }}>
              Suivi de vos matières, tâches prioritaires et calendrier de révisions.
            </p>
          </div>
          <div className="auth-feature-card">
            <BriefcaseIcon size={20} style={{ color: '#6ee7b7', marginBottom: '0.4rem' }} />
            <h3 style={{ fontSize: '0.98rem', marginBottom: '0.2rem' }}>UniCareer</h3>
            <p style={{ fontSize: '0.83rem', color: '#cbd5e1' }}>
              Stages d’été, initiation, obligatoires et PFE auprès d’entreprises en Tunisie.
            </p>
          </div>
          <div className="auth-feature-card">
            <RepeatIcon size={20} style={{ color: '#fcd34d', marginBottom: '0.4rem' }} />
            <h3 style={{ fontSize: '0.98rem', marginBottom: '0.2rem' }}>UniSkills</h3>
            <p style={{ fontSize: '0.83rem', color: '#cbd5e1' }}>
              Échange de compétences entre étudiants en informatique, langues et créativité.
            </p>
          </div>
          <div className="auth-feature-card">
            <BuildingIcon size={20} style={{ color: '#f9a8d4', marginBottom: '0.4rem' }} />
            <h3 style={{ fontSize: '0.98rem', marginBottom: '0.2rem' }}>UniCampus & Entraide</h3>
            <p style={{ fontSize: '0.83rem', color: '#cbd5e1' }}>
              Annonces officielles, événements étudiants et discussions d’entraide.
            </p>
          </div>
        </div>
      </section>

      <section className="auth-panel">
        <div className="auth-card">
          <span className="badge">Portail Étudiant</span>
          <h2 style={{ marginTop: '0.5rem', fontSize: '1.45rem', fontWeight: 800 }}>
            {mode === 'login' ? 'Connexion à votre espace' : 'Créer un compte étudiant'}
          </h2>
          <p className="muted-sm" style={{ marginBottom: '1.25rem' }}>
            Accès exclusif pour les étudiants inscrits à l’université.
          </p>

          <div className="tab-bar" style={{ width: '100%', display: 'grid', gridTemplateColumns: '1fr 1fr' }}>
            <button
              type="button"
              className={`tab-btn ${mode === 'login' ? 'active' : ''}`}
              onClick={() => {
                setMode('login');
                setError(null);
              }}
            >
              Connexion
            </button>
            <button
              type="button"
              className={`tab-btn ${mode === 'register' ? 'active' : ''}`}
              onClick={() => {
                setMode('register');
                setError(null);
              }}
            >
              Inscription
            </button>
          </div>

          {error && <div className="alert error">{error}</div>}

          <form onSubmit={handleSubmit}>
            {mode === 'register' && (
              <>
                <div className="form-grid">
                  <div className="field">
                    <label>Matricule (UNI-AAAA-NNN)</label>
                    <input value={matricule} onChange={(e) => setMatricule(e.target.value)} required />
                  </div>
                  <div className="field">
                    <label>Niveau d’études</label>
                    <select value={academicLevel} onChange={(e) => setAcademicLevel(e.target.value)}>
                      {['L1', 'L2', 'L3', 'M1', 'M2', 'ING1', 'ING2', 'ING3'].map((lvl) => (
                        <option key={lvl} value={lvl}>
                          {lvl}
                        </option>
                      ))}
                    </select>
                  </div>
                </div>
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
              </>
            )}

            <div className="field">
              <label>Email universitaire</label>
              <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="prenom.nom@unisphere.edu"
                required
              />
            </div>

            <div className="field">
              <label>Mot de passe (min. 6 caractères)</label>
              <input
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                minLength={6}
                required
              />
            </div>

            <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={loading}>
              {loading
                ? 'Vérification en cours...'
                : mode === 'login'
                  ? 'Accéder à UniSphere'
                  : 'Finaliser mon inscription'}
            </button>
          </form>
        </div>
      </section>
    </div>
  );
}
