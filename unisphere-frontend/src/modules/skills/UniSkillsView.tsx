import { useEffect, useState, type FormEvent } from 'react';
import { CloseIcon, PlusIcon, RepeatIcon, SearchIcon, SparklesIcon, StarIcon } from '../../components/Icons';
import { api } from '../../services/apiClient';
import type { PeerSkillProfile, SkillExchange, Student, StudentSkill } from '../../types';

interface Props {
  student: Student;
  onOpenAssistant: (contextSummary: string, initialPrompt?: string) => void;
}

const CATEGORIES = [
  { key: 'INFORMATIQUE', label: 'Informatique' },
  { key: 'CREATIVITE', label: 'Créativité' },
  { key: 'LANGUES', label: 'Langues' },
  { key: 'ACADEMIQUE', label: 'Académique' },
  { key: 'PERSONNEL', label: 'Compétences personnelles' },
];

const LEVEL_LABELS: Record<string, string> = {
  BEGINNER: 'Débutant',
  INTERMEDIATE: 'Intermédiaire',
  ADVANCED: 'Avancé',
};

const STATUS_LABELS: Record<string, { label: string; cls: string }> = {
  PENDING: { label: 'En attente', cls: 'warning' },
  ACCEPTED: { label: 'Accepté', cls: 'sky' },
  REJECTED: { label: 'Refusé', cls: 'danger' },
  CANCELLED: { label: 'Annulé', cls: 'neutral' },
  COMPLETED: { label: 'Terminé', cls: 'success' },
};

export function UniSkillsView({ student, onOpenAssistant }: Props) {
  const [tab, setTab] = useState<'explore' | 'mine' | 'exchanges'>('explore');
  const [skills, setSkills] = useState<StudentSkill[]>([]);
  const [mySkills, setMySkills] = useState<StudentSkill[]>([]);
  const [exchanges, setExchanges] = useState<SkillExchange[]>([]);

  const [categoryFilter, setCategoryFilter] = useState('');
  const [directionFilter, setDirectionFilter] = useState('');
  const [levelFilter, setLevelFilter] = useState('');
  const [query, setQuery] = useState('');

  const [skillName, setSkillName] = useState('');
  const [category, setCategory] = useState('INFORMATIQUE');
  const [direction, setDirection] = useState('OFFER');
  const [proficiencyLevel, setProficiencyLevel] = useState('INTERMEDIATE');
  const [availability, setAvailability] = useState('Mardi & Jeudi après-midi');
  const [description, setDescription] = useState('');

  const [peerProfile, setPeerProfile] = useState<PeerSkillProfile | null>(null);
  const [exchangeTargetSkill, setExchangeTargetSkill] = useState<StudentSkill | null>(null);
  const [offeredSkillInput, setOfferedSkillInput] = useState('');
  const [requestedSkillInput, setRequestedSkillInput] = useState('');
  const [proposedSchedule, setProposedSchedule] = useState('Cette semaine après les cours');
  const [exchangeMessage, setExchangeMessage] = useState('');

  const [reviewExchangeTarget, setReviewExchangeTarget] = useState<SkillExchange | null>(null);
  const [rating, setRating] = useState(5);
  const [reviewText, setReviewText] = useState('');

  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  async function loadAll(overrides?: Partial<{ cat: string; dir: string; lvl: string; q: string }>) {
    try {
      const cat = overrides?.cat !== undefined ? overrides.cat : categoryFilter;
      const dir = overrides?.dir !== undefined ? overrides.dir : directionFilter;
      const lvl = overrides?.lvl !== undefined ? overrides.lvl : levelFilter;
      const q = overrides?.q !== undefined ? overrides.q : query;
      const [allSkills, mine, myEx] = await Promise.all([
        api.getSkills({
          category: cat || undefined,
          direction: dir || undefined,
          level: lvl || undefined,
          q: q || undefined,
        }),
        api.getMySkills(),
        api.getMyExchanges(),
      ]);
      setSkills(allSkills);
      setMySkills(mine);
      setExchanges(myEx);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors du chargement de UniSkills.');
    }
  }

  useEffect(() => {
    void loadAll();
  }, [student.id]);

  async function handlePublishSkill(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setMessage(null);
    try {
      await api.createSkill({
        skillName,
        category,
        direction,
        proficiencyLevel,
        availability,
        description,
      });
      setSkillName('');
      setDescription('');
      setMessage('Votre compétence a été ajoutée au répertoire étudiant.');
      await loadAll();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Impossible de publier cette compétence.');
    }
  }

  async function handleDeleteSkill(id: number) {
    setError(null);
    try {
      await api.deleteSkill(id);
      setMessage('Compétence retirée.');
      await loadAll();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors de la suppression.');
    }
  }

  async function openPeerModal(targetStudentId: number, clickedSkill?: StudentSkill) {
    setError(null);
    try {
      const profile = await api.getPeerSkillProfile(targetStudentId);
      setPeerProfile(profile);
      if (clickedSkill) {
        setExchangeTargetSkill(clickedSkill);
        setRequestedSkillInput(clickedSkill.skillName);
        const firstOffer = mySkills.find((s) => s.direction === 'OFFER');
        setOfferedSkillInput(firstOffer ? firstOffer.skillName : '');
      } else {
        setExchangeTargetSkill(null);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Impossible de charger le profil étudiant.');
    }
  }

  async function handleCreateExchange(e: FormEvent) {
    e.preventDefault();
    if (!peerProfile) return;
    setError(null);
    setMessage(null);
    try {
      await api.createExchange({
        providerId: peerProfile.id,
        offeredSkill: offeredSkillInput,
        requestedSkill: requestedSkillInput,
        message: exchangeMessage,
        proposedSchedule,
      });
      setPeerProfile(null);
      setExchangeTargetSkill(null);
      setExchangeMessage('');
      setTab('exchanges');
      setMessage('Proposition d’échange envoyée avec succès !');
      await loadAll();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors de l’envoi de la proposition.');
    }
  }

  async function handleExchangeAction(id: number, status: string) {
    setError(null);
    setMessage(null);
    try {
      await api.updateExchangeStatus(id, status);
      setMessage('Statut de l’échange mis à jour.');
      await loadAll();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Impossible de modifier cet échange.');
    }
  }

  async function handleSubmitReview(e: FormEvent) {
    e.preventDefault();
    if (!reviewExchangeTarget) return;
    setError(null);
    try {
      await api.reviewExchange(reviewExchangeTarget.id, rating, reviewText);
      setReviewExchangeTarget(null);
      setReviewText('');
      setRating(5);
      setMessage('Merci pour votre avis !');
      await loadAll();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Impossible d’enregistrer votre avis.');
    }
  }

  const pendingIncomingCount = exchanges.filter(
    (ex) => ex.providerId === student.id && ex.status === 'PENDING',
  ).length;

  return (
    <div className="fade-in">
      <section className="hero-banner skills">
        <div>
          <h2>UniSkills — Échange de compétences entre étudiants</h2>
          <p>
            Partagez ce que vous maîtrisez, apprenez une nouvelle compétence auprès d’un pair et construisez votre réseau sur le campus.
          </p>
        </div>
        <button
          type="button"
          className="btn btn-white"
          onClick={() =>
            onOpenAssistant(
              `UniSkills — ${mySkills.length} compétence(s) publiées, ${exchanges.length} échange(s) dans votre historique.`,
              'Aide-moi à rédiger un message sympathique pour proposer un échange.',
            )
          }
        >
          <SparklesIcon size={16} />
          Idée d’échange
        </button>
      </section>

      {message && <div className="alert success">{message}</div>}
      {error && <div className="alert error">{error}</div>}

      <div className="tab-bar">
        <button type="button" className={`tab-btn ${tab === 'explore' ? 'active' : ''}`} onClick={() => setTab('explore')}>
          Explorer les talents ({skills.length})
        </button>
        <button type="button" className={`tab-btn ${tab === 'mine' ? 'active' : ''}`} onClick={() => setTab('mine')}>
          Mes compétences ({mySkills.length})
        </button>
        <button type="button" className={`tab-btn ${tab === 'exchanges' ? 'active' : ''}`} onClick={() => setTab('exchanges')}>
          Mes échanges & avis ({exchanges.length}){pendingIncomingCount > 0 ? ` • ${pendingIncomingCount} nouveau(x)` : ''}
        </button>
      </div>

      {tab === 'explore' && (
        <>
          <div className="card" style={{ marginBottom: '1.15rem' }}>
            <div className="chip-row" style={{ marginBottom: '0.85rem' }}>
              <button
                type="button"
                className={`filter-chip ${categoryFilter === '' ? 'active' : ''}`}
                onClick={() => {
                  setCategoryFilter('');
                  void loadAll({ cat: '' });
                }}
              >
                Toutes catégories
              </button>
              {CATEGORIES.map((c) => (
                <button
                  key={c.key}
                  type="button"
                  className={`filter-chip ${categoryFilter === c.key ? 'active' : ''}`}
                  onClick={() => {
                    const next = categoryFilter === c.key ? '' : c.key;
                    setCategoryFilter(next);
                    void loadAll({ cat: next });
                  }}
                >
                  {c.label}
                </button>
              ))}
            </div>

            <div className="form-grid" style={{ alignItems: 'end' }}>
              <div className="field" style={{ marginBottom: 0 }}>
                <label>Rechercher une compétence ou un étudiant</label>
                <div className="search-input-wrap">
                  <SearchIcon size={16} />
                  <input
                    value={query}
                    onChange={(e) => {
                      setQuery(e.target.value);
                      void loadAll({ q: e.target.value });
                    }}
                    placeholder="Figma, Anglais, Python, Stats..."
                  />
                </div>
              </div>
              <div className="field" style={{ marginBottom: 0 }}>
                <label>Type</label>
                <select
                  value={directionFilter}
                  onChange={(e) => {
                    setDirectionFilter(e.target.value);
                    void loadAll({ dir: e.target.value });
                  }}
                >
                  <option value="">Proposées & Recherchées</option>
                  <option value="OFFER">Compétences proposées</option>
                  <option value="WANT">Compétences recherchées</option>
                </select>
              </div>
              <div className="field" style={{ marginBottom: 0 }}>
                <label>Niveau</label>
                <select
                  value={levelFilter}
                  onChange={(e) => {
                    setLevelFilter(e.target.value);
                    void loadAll({ lvl: e.target.value });
                  }}
                >
                  <option value="">Tous niveaux</option>
                  <option value="BEGINNER">Débutant</option>
                  <option value="INTERMEDIATE">Intermédiaire</option>
                  <option value="ADVANCED">Avancé</option>
                </select>
              </div>
              <button
                type="button"
                className="btn btn-secondary btn-sm"
                onClick={() => {
                  setCategoryFilter('');
                  setDirectionFilter('');
                  setLevelFilter('');
                  setQuery('');
                  void loadAll({ cat: '', dir: '', lvl: '', q: '' });
                }}
              >
                Réinitialiser
              </button>
            </div>
          </div>

          {skills.length === 0 ? (
            <div className="empty-state">
              <h4>Aucun résultat dans cette catégorie</h4>
              <p>Modifiez vos filtres ou publiez la première compétence sur ce thème.</p>
            </div>
          ) : (
            <div className="grid-3">
              {skills.map((sk) => (
                <article key={sk.id} className="card interactive" style={{ display: 'flex', flexDirection: 'column', gap: '0.6rem' }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '0.4rem', flexWrap: 'wrap' }}>
                    <span className={`badge ${sk.direction === 'OFFER' ? 'success' : 'sky'}`}>
                      {sk.direction === 'OFFER' ? 'Propose d’enseigner' : 'Cherche à apprendre'}
                    </span>
                    <span className="badge neutral">
                      {CATEGORIES.find((c) => c.key === sk.category)?.label ?? sk.category}
                    </span>
                  </div>

                  <h3 style={{ fontSize: '1.03rem', fontWeight: 800 }}>{sk.skillName}</h3>
                  <div className="muted-sm">
                    <strong>{sk.studentName}</strong> • {sk.studentMajor} ({sk.studentLevel})
                  </div>
                  <div className="muted-sm">
                    Niveau : {LEVEL_LABELS[sk.proficiencyLevel] ?? sk.proficiencyLevel} · Dispo : {sk.availability}
                  </div>
                  {sk.description && <p style={{ fontSize: '0.86rem', color: 'var(--ink-secondary)' }}>{sk.description}</p>}

                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: 'auto', paddingTop: '0.5rem', borderTop: '1px solid var(--border)' }}>
                    <button
                      type="button"
                      className="btn btn-secondary btn-sm"
                      onClick={() => void openPeerModal(sk.studentId)}
                    >
                      Voir le profil
                    </button>
                    {sk.studentId !== student.id && (
                      <button
                        type="button"
                        className="btn btn-primary btn-sm"
                        onClick={() => void openPeerModal(sk.studentId, sk)}
                      >
                        <RepeatIcon size={14} /> Proposer échange
                      </button>
                    )}
                  </div>
                </article>
              ))}
            </div>
          )}
        </>
      )}

      {tab === 'mine' && (
        <div className="layout-split-sidebar">
          <div className="card">
            <div className="card-title"><span>Mes compétences déclarées ({mySkills.length})</span></div>
            <div className="list-stack">
              {mySkills.map((sk) => (
                <div key={sk.id} className="item-row">
                  <div>
                    <div style={{ display: 'flex', gap: '0.35rem', flexWrap: 'wrap', marginBottom: '0.2rem' }}>
                      <span className={`badge ${sk.direction === 'OFFER' ? 'success' : 'sky'}`}>
                        {sk.direction === 'OFFER' ? 'J’enseigne' : 'Je recherche'}
                      </span>
                      <span className="badge neutral">{CATEGORIES.find((c) => c.key === sk.category)?.label ?? sk.category}</span>
                      <span className="badge">{LEVEL_LABELS[sk.proficiencyLevel] ?? sk.proficiencyLevel}</span>
                    </div>
                    <strong>{sk.skillName}</strong>
                    <div className="muted-sm">{sk.availability}</div>
                    {sk.description && <div className="muted-sm">{sk.description}</div>}
                  </div>
                  <button type="button" className="btn btn-danger btn-sm" onClick={() => void handleDeleteSkill(sk.id)}>
                    Supprimer
                  </button>
                </div>
              ))}
              {mySkills.length === 0 && (
                <div className="empty-state">
                  <h4>Aucune compétence publiée</h4>
                  <p>Ajoutez ce que vous savez faire ou ce que vous voulez apprendre à droite.</p>
                </div>
              )}
            </div>
          </div>

          <div className="card">
            <div className="card-title">
              <span>Publier une compétence</span>
              <PlusIcon size={17} style={{ color: 'var(--brand)' }} />
            </div>
            <form onSubmit={handlePublishSkill}>
              <div className="field">
                <label>Intitulé de la compétence</label>
                <input
                  value={skillName}
                  onChange={(e) => setSkillName(e.target.value)}
                  placeholder="Ex : Python Data Science, Anglais oral, Figma..."
                  required
                />
              </div>
              <div className="form-grid">
                <div className="field">
                  <label>Catégorie</label>
                  <select value={category} onChange={(e) => setCategory(e.target.value)}>
                    {CATEGORIES.map((c) => <option key={c.key} value={c.key}>{c.label}</option>)}
                  </select>
                </div>
                <div className="field">
                  <label>Intention</label>
                  <select value={direction} onChange={(e) => setDirection(e.target.value)}>
                    <option value="OFFER">Je peux enseigner</option>
                    <option value="WANT">Je souhaite apprendre</option>
                  </select>
                </div>
              </div>
              <div className="form-grid">
                <div className="field">
                  <label>Niveau</label>
                  <select value={proficiencyLevel} onChange={(e) => setProficiencyLevel(e.target.value)}>
                    <option value="BEGINNER">Débutant</option>
                    <option value="INTERMEDIATE">Intermédiaire</option>
                    <option value="ADVANCED">Avancé</option>
                  </select>
                </div>
                <div className="field">
                  <label>Disponibilités</label>
                  <input value={availability} onChange={(e) => setAvailability(e.target.value)} required />
                </div>
              </div>
              <div className="field">
                <label>Description</label>
                <textarea
                  rows={3}
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  placeholder="Précisez comment vous aimez échanger (visio, bibliothèque, binôme...)"
                />
              </div>
              <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
                Publier sur UniSkills
              </button>
            </form>
          </div>
        </div>
      )}

      {tab === 'exchanges' && (
        <div className="card">
          <div className="card-title"><span>Suivi et historique de mes échanges ({exchanges.length})</span></div>
          <div className="list-stack">
            {exchanges.map((ex) => {
              const isProvider = ex.providerId === student.id;
              const isRequester = ex.requesterId === student.id;
              const statusMeta = STATUS_LABELS[ex.status] ?? { label: ex.status, cls: 'neutral' };
              return (
                <div key={ex.id} className="item-row">
                  <div style={{ flex: 1 }}>
                    <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap', marginBottom: '0.25rem' }}>
                      <span className={`badge ${statusMeta.cls}`}>{statusMeta.label}</span>
                      <span className="badge neutral">{isProvider ? `Reçu de ${ex.requesterName}` : `Envoyé à ${ex.providerName}`}</span>
                      <span className="muted-sm">Créneau : {ex.proposedSchedule}</span>
                    </div>
                    <div style={{ fontWeight: 700 }}>
                      {ex.offeredSkill} ↔ {ex.requestedSkill}
                    </div>
                    <p style={{ fontSize: '0.86rem', color: 'var(--ink-secondary)', marginTop: '0.2rem' }}>{ex.message}</p>

                    {ex.rating != null && (
                      <div style={{ marginTop: '0.45rem', padding: '0.5rem 0.75rem', background: '#fffbeb', borderRadius: '8px', border: '1px solid #fde68a' }}>
                        <div style={{ display: 'inline-flex', alignItems: 'center', gap: '0.2rem', color: '#d97706', fontWeight: 700, fontSize: '0.84rem' }}>
                          {Array.from({ length: ex.rating }).map((_, idx) => (
                            <StarIcon key={idx} size={14} filled />
                          ))}
                          <span style={{ marginLeft: '0.35rem' }}>{ex.rating}/5</span>
                        </div>
                        {ex.review && <div className="muted-sm">{ex.review}</div>}
                      </div>
                    )}
                  </div>

                  <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
                    {isProvider && ex.status === 'PENDING' && (
                      <>
                        <button type="button" className="btn btn-success btn-sm" onClick={() => void handleExchangeAction(ex.id, 'ACCEPTED')}>
                          Accepter
                        </button>
                        <button type="button" className="btn btn-danger btn-sm" onClick={() => void handleExchangeAction(ex.id, 'REJECTED')}>
                          Refuser
                        </button>
                      </>
                    )}
                    {isRequester && (ex.status === 'PENDING' || ex.status === 'ACCEPTED') && (
                      <button type="button" className="btn btn-secondary btn-sm" onClick={() => void handleExchangeAction(ex.id, 'CANCELLED')}>
                        Annuler
                      </button>
                    )}
                    {ex.status === 'ACCEPTED' && (
                      <button type="button" className="btn btn-primary btn-sm" onClick={() => void handleExchangeAction(ex.id, 'COMPLETED')}>
                        Marquer terminé
                      </button>
                    )}
                    {ex.status === 'COMPLETED' && ex.rating == null && (
                      <button
                        type="button"
                        className="btn btn-primary btn-sm"
                        onClick={() => {
                          setReviewExchangeTarget(ex);
                          setRating(5);
                          setReviewText('');
                        }}
                      >
                        Noter & laisser un avis
                      </button>
                    )}
                  </div>
                </div>
              );
            })}
            {exchanges.length === 0 && (
              <div className="empty-state">
                <h4>Aucun échange en cours</h4>
                <p>Parcourez les compétences des étudiants pour initier votre premier échange.</p>
              </div>
            )}
          </div>
        </div>
      )}

      {peerProfile && (
        <div className="modal-backdrop" onClick={() => setPeerProfile(null)} role="presentation">
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '0.9rem' }}>
              <div>
                <h3 style={{ fontSize: '1.18rem', fontWeight: 800 }}>
                  {peerProfile.firstName} {peerProfile.lastName}
                </h3>
                <p className="muted-sm">
                  {peerProfile.major} · {peerProfile.academicLevel} (Semestre {peerProfile.semester})
                  {peerProfile.completedReviewsCount > 0 && ` · ★ ${peerProfile.averageRating}/5 (${peerProfile.completedReviewsCount} avis)`}
                </p>
              </div>
              <button type="button" className="icon-btn" onClick={() => setPeerProfile(null)} aria-label="Fermer">
                <CloseIcon size={18} />
              </button>
            </div>

            <div className="grid-2" style={{ marginBottom: '1rem' }}>
              <div>
                <span className="muted-xs">Compétences proposées</span>
                <div className="list-stack" style={{ marginTop: '0.4rem' }}>
                  {peerProfile.offeredSkills.map((sk) => (
                    <div key={sk.id} className="item-row">
                      <div>
                        <strong>{sk.skillName}</strong>
                        <div className="muted-sm">{sk.availability}</div>
                      </div>
                    </div>
                  ))}
                  {peerProfile.offeredSkills.length === 0 && <p className="muted-sm">Aucune compétence offerte listée.</p>}
                </div>
              </div>
              <div>
                <span className="muted-xs">Compétences recherchées</span>
                <div className="list-stack" style={{ marginTop: '0.4rem' }}>
                  {peerProfile.wantedSkills.map((sk) => (
                    <div key={sk.id} className="item-row">
                      <div>
                        <strong>{sk.skillName}</strong>
                        <div className="muted-sm">{sk.availability}</div>
                      </div>
                    </div>
                  ))}
                  {peerProfile.wantedSkills.length === 0 && <p className="muted-sm">Aucune demande spécifique.</p>}
                </div>
              </div>
            </div>

            {peerProfile.id !== student.id && (
              <form onSubmit={handleCreateExchange} style={{ borderTop: '1px solid var(--border)', paddingTop: '1rem' }}>
                <h4 style={{ marginBottom: '0.6rem' }}>
                  {exchangeTargetSkill ? `Proposer un échange autour de « ${exchangeTargetSkill.skillName} »` : 'Proposer un échange'}
                </h4>
                <div className="form-grid">
                  <div className="field">
                    <label>Ce que je propose en retour</label>
                    <input
                      value={offeredSkillInput}
                      onChange={(e) => setOfferedSkillInput(e.target.value)}
                      placeholder="Ex : Java, Maths, Relecture CV..."
                      required
                    />
                  </div>
                  <div className="field">
                    <label>Compétence demandée</label>
                    <input
                      value={requestedSkillInput}
                      onChange={(e) => setRequestedSkillInput(e.target.value)}
                      placeholder="Ex : Design Figma, Anglais..."
                      required
                    />
                  </div>
                </div>
                <div className="field">
                  <label>Créneau proposé</label>
                  <input value={proposedSchedule} onChange={(e) => setProposedSchedule(e.target.value)} required />
                </div>
                <div className="field">
                  <label>Message d’accompagnement (min. 8 caractères)</label>
                  <textarea
                    rows={3}
                    value={exchangeMessage}
                    onChange={(e) => setExchangeMessage(e.target.value)}
                    placeholder="Présentez brièvement votre objectif d’apprentissage..."
                    minLength={8}
                    required
                  />
                </div>
                <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.5rem' }}>
                  <button type="button" className="btn btn-secondary" onClick={() => setPeerProfile(null)}>
                    Fermer
                  </button>
                  <button type="submit" className="btn btn-primary">
                    Envoyer la proposition
                  </button>
                </div>
              </form>
            )}
          </div>
        </div>
      )}

      {reviewExchangeTarget && (
        <div className="modal-backdrop" onClick={() => setReviewExchangeTarget(null)} role="presentation">
          <div className="modal-card" onClick={(e) => e.stopPropagation()} style={{ maxWidth: '480px' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.85rem' }}>
              <h3>Évaluer votre échange</h3>
              <button type="button" className="icon-btn" onClick={() => setReviewExchangeTarget(null)} aria-label="Fermer">
                <CloseIcon size={18} />
              </button>
            </div>
            <p className="muted-sm" style={{ marginBottom: '0.9rem' }}>
              {reviewExchangeTarget.offeredSkill} ↔ {reviewExchangeTarget.requestedSkill}
            </p>
            <form onSubmit={handleSubmitReview}>
              <div className="field">
                <label>Note sur 5 étoiles</label>
                <div style={{ display: 'flex', gap: '0.35rem' }}>
                  {[1, 2, 3, 4, 5].map((star) => (
                    <button
                      key={star}
                      type="button"
                      className="icon-btn"
                      style={{ color: star <= rating ? '#f59e0b' : '#cbd5e1' }}
                      onClick={() => setRating(star)}
                    >
                      <StarIcon size={18} filled={star <= rating} />
                    </button>
                  ))}
                </div>
              </div>
              <div className="field">
                <label>Votre avis</label>
                <textarea
                  rows={3}
                  value={reviewText}
                  onChange={(e) => setReviewText(e.target.value)}
                  placeholder="Partagez votre retour sur la qualité de l’échange..."
                  minLength={4}
                  required
                />
              </div>
              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.5rem' }}>
                <button type="button" className="btn btn-secondary" onClick={() => setReviewExchangeTarget(null)}>
                  Annuler
                </button>
                <button type="submit" className="btn btn-primary">
                  Publier mon avis
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
