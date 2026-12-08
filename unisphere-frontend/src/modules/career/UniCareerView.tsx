import { useEffect, useState, type FormEvent } from 'react';
import {
  BriefcaseIcon,
  ClockIcon,
  CloseIcon,
  ExternalLinkIcon,
  MapPinIcon,
  SearchIcon,
  SparklesIcon,
} from '../../components/Icons';
import { api } from '../../services/apiClient';
import type { InternshipOffer, JobApplication } from '../../types';

interface Props {
  onOpenAssistant: (contextSummary: string, initialPrompt?: string) => void;
}

const FEATURED_COMPANIES = [
  'Vermeg',
  'Telnet Holding',
  'Sofrecom Tunisie',
  'Ooredoo Tunisie',
  'Tunisie Telecom',
  'Orange Tunisie',
  'Sagemcom Tunisie',
  'InstaDeep',
  'Expensya',
];

const CITIES = ['Tunis', 'Sfax', 'Sousse', 'Ariana', 'Ben Arous', 'Monastir', 'Nabeul', 'Bizerte', 'Gabès'];

const DOMAINS = [
  'Génie Logiciel',
  'FinTech & Génie Logiciel',
  'Systèmes Embarqués & IoT',
  'Cloud & Développement Web',
  'Réseaux & Data Analytics',
  'Intelligence Artificielle & Data',
  'Cybersécurité & Réseaux',
  'Bases de Données & SI',
  'Développement Mobile',
  'Qualité Logicielle & DevOps',
];

const CATEGORY_LABELS: Record<string, string> = {
  PFE: 'PFE',
  STAGE_ETE: 'Stage d’été',
  STAGE_INITIATION: 'Stage d’initiation',
  STAGE_OBLIGATOIRE: 'Stage obligatoire',
  STAGE_OBSERVATION: 'Stage d’observation',
  STAGE: 'Stage',
};

const PAGE_SIZE = 6;

export function UniCareerView({ onOpenAssistant }: Props) {
  const [tab, setTab] = useState<'offers' | 'applications'>('offers');
  const [offers, setOffers] = useState<InternshipOffer[]>([]);
  const [applications, setApplications] = useState<JobApplication[]>([]);
  const [loading, setLoading] = useState(true);

  const [query, setQuery] = useState('');
  const [companyFilter, setCompanyFilter] = useState('');
  const [cityFilter, setCityFilter] = useState('');
  const [domainFilter, setDomainFilter] = useState('');
  const [categoryFilter, setCategoryFilter] = useState('');
  const [levelFilter, setLevelFilter] = useState('');
  const [statusFilter, setStatusFilter] = useState('OPEN');
  const [sortOrder, setSortOrder] = useState('relevance');
  const [visibleCount, setVisibleCount] = useState(PAGE_SIZE);

  const [detailOffer, setDetailOffer] = useState<InternshipOffer | null>(null);
  const [motivationNote, setMotivationNote] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  async function loadOffersAndApps(overrides?: Partial<{
    q: string;
    company: string;
    city: string;
    domain: string;
    category: string;
    level: string;
    status: string;
    sort: string;
  }>) {
    setLoading(true);
    try {
      const f = {
        q: overrides?.q !== undefined ? overrides.q : query,
        company: overrides?.company !== undefined ? overrides.company : companyFilter,
        city: overrides?.city !== undefined ? overrides.city : cityFilter,
        domain: overrides?.domain !== undefined ? overrides.domain : domainFilter,
        category: overrides?.category !== undefined ? overrides.category : categoryFilter,
        level: overrides?.level !== undefined ? overrides.level : levelFilter,
        status: overrides?.status !== undefined ? overrides.status : statusFilter,
        sort: overrides?.sort !== undefined ? overrides.sort : sortOrder,
      };
      const [offerList, appList] = await Promise.all([
        api.getOffers({
          q: f.q || undefined,
          company: f.company || undefined,
          city: f.city || undefined,
          domain: f.domain || undefined,
          category: f.category || undefined,
          level: f.level || undefined,
          status: f.status || undefined,
          sort: f.sort || undefined,
        }),
        api.getMyApplications(),
      ]);
      setOffers(offerList);
      setApplications(appList);
      setVisibleCount(PAGE_SIZE);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur chargement UniCareer');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void loadOffersAndApps();
  }, []);

  function clearFilters() {
    setQuery('');
    setCompanyFilter('');
    setCityFilter('');
    setDomainFilter('');
    setCategoryFilter('');
    setLevelFilter('');
    setStatusFilter('');
    setSortOrder('relevance');
    void loadOffersAndApps({
      q: '',
      company: '',
      city: '',
      domain: '',
      category: '',
      level: '',
      status: '',
      sort: 'relevance',
    });
  }

  async function handleApply(e: FormEvent) {
    e.preventDefault();
    if (!detailOffer) return;
    setSubmitting(true);
    setError(null);
    setMessage(null);
    try {
      await api.applyToOffer(detailOffer.id, motivationNote);
      setMotivationNote('');
      setDetailOffer(null);
      setMessage('Candidature enregistrée avec succès dans votre suivi UniCareer.');
      await loadOffersAndApps();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors de la candidature');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleWithdraw(applicationId: number) {
    setError(null);
    setMessage(null);
    try {
      await api.withdrawApplication(applicationId);
      setMessage('Candidature retirée avec succès.');
      await loadOffersAndApps();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors du retrait de candidature');
    }
  }

  const appliedOfferIds = new Set(applications.map((a) => a.offerId));
  const visibleOffers = offers.slice(0, visibleCount);

  return (
    <div className="fade-in">
      <section className="hero-banner career">
        <div>
          <h2>UniCareer — Stages & PFE en Tunisie</h2>
          <p>
            Explorez des parcours de stage (été, initiation, obligatoire, observation, PFE) inspirés des entreprises technologiques et télécoms présentes en Tunisie.
          </p>
        </div>
        <button
          type="button"
          className="btn btn-white"
          onClick={() =>
            onOpenAssistant(
              detailOffer
                ? `Offre consultée : ${detailOffer.title} chez ${detailOffer.companyName} (${detailOffer.city ?? detailOffer.location}).`
                : `Recherche UniCareer (${offers.length} offre(s) affichées, ${applications.length} candidature(s) soumises).`,
              'Comment rédiger une note de motivation percutante pour ce stage ?',
            )
          }
        >
          <SparklesIcon size={16} />
          Aide CV & Entretien
        </button>
      </section>

      <div className="alert info" style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: '0.75rem', flexWrap: 'wrap' }}>
        <span>
          <strong>Transparence :</strong> Les annonces badgées <span className="badge demo">Offre de démonstration</span> présentent des sujets modèles réalistes associés à de vraies entreprises opérant en Tunisie (site officiel indiqué), et non des offres d’emploi en direct.
        </span>
      </div>

      {message && <div className="alert success">{message}</div>}
      {error && <div className="alert error">{error}</div>}

      <div className="tab-bar">
        <button type="button" className={`tab-btn ${tab === 'offers' ? 'active' : ''}`} onClick={() => setTab('offers')}>
          Explorer les offres ({offers.length})
        </button>
        <button type="button" className={`tab-btn ${tab === 'applications' ? 'active' : ''}`} onClick={() => setTab('applications')}>
          Mes candidatures ({applications.length})
        </button>
      </div>

      {tab === 'offers' && (
        <>
          <div className="card" style={{ marginBottom: '1.15rem' }}>
            <div style={{ marginBottom: '0.85rem' }}>
              <span className="muted-xs" style={{ display: 'block', marginBottom: '0.45rem' }}>
                Entreprises opérant en Tunisie (clic rapide)
              </span>
              <div className="chip-row">
                <button
                  type="button"
                  className={`filter-chip ${companyFilter === '' ? 'active' : ''}`}
                  onClick={() => {
                    setCompanyFilter('');
                    void loadOffersAndApps({ company: '' });
                  }}
                >
                  Toutes
                </button>
                {FEATURED_COMPANIES.map((comp) => (
                  <button
                    key={comp}
                    type="button"
                    className={`filter-chip ${companyFilter === comp ? 'active' : ''}`}
                    onClick={() => {
                      const next = companyFilter === comp ? '' : comp;
                      setCompanyFilter(next);
                      void loadOffersAndApps({ company: next });
                    }}
                  >
                    {comp}
                  </button>
                ))}
              </div>
            </div>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                void loadOffersAndApps();
              }}
            >
              <div className="form-grid" style={{ alignItems: 'end' }}>
                <div className="field" style={{ marginBottom: 0 }}>
                  <label>Mots-clés (compétence, titre, sujet)</label>
                  <div className="search-input-wrap">
                    <SearchIcon size={16} />
                    <input
                      value={query}
                      onChange={(e) => setQuery(e.target.value)}
                      placeholder="Java, React, Python, Réseaux..."
                    />
                  </div>
                </div>
                <div className="field" style={{ marginBottom: 0 }}>
                  <label>Entreprise</label>
                  <input
                    value={companyFilter}
                    onChange={(e) => setCompanyFilter(e.target.value)}
                    placeholder="Ex : Vermeg, Telnet..."
                  />
                </div>
                <div className="field" style={{ marginBottom: 0 }}>
                  <label>Ville (Tunisie)</label>
                  <select
                    value={cityFilter}
                    onChange={(e) => {
                      setCityFilter(e.target.value);
                      void loadOffersAndApps({ city: e.target.value });
                    }}
                  >
                    <option value="">Toutes les villes</option>
                    {CITIES.map((c) => <option key={c} value={c}>{c}</option>)}
                  </select>
                </div>
                <div className="field" style={{ marginBottom: 0 }}>
                  <label>Domaine</label>
                  <select
                    value={domainFilter}
                    onChange={(e) => {
                      setDomainFilter(e.target.value);
                      void loadOffersAndApps({ domain: e.target.value });
                    }}
                  >
                    <option value="">Tous domaines</option>
                    {DOMAINS.map((d) => <option key={d} value={d}>{d}</option>)}
                  </select>
                </div>
                <div className="field" style={{ marginBottom: 0 }}>
                  <label>Type de stage</label>
                  <select
                    value={categoryFilter}
                    onChange={(e) => {
                      setCategoryFilter(e.target.value);
                      void loadOffersAndApps({ category: e.target.value });
                    }}
                  >
                    <option value="">Tous types</option>
                    <option value="PFE">PFE</option>
                    <option value="STAGE_ETE">Stage d’été</option>
                    <option value="STAGE_INITIATION">Stage d’initiation</option>
                    <option value="STAGE_OBLIGATOIRE">Stage obligatoire</option>
                    <option value="STAGE_OBSERVATION">Stage d’observation</option>
                  </select>
                </div>
                <div className="field" style={{ marginBottom: 0 }}>
                  <label>Niveau</label>
                  <select
                    value={levelFilter}
                    onChange={(e) => {
                      setLevelFilter(e.target.value);
                      void loadOffersAndApps({ level: e.target.value });
                    }}
                  >
                    <option value="">Tous niveaux</option>
                    {['L1', 'L2', 'L3', 'M1', 'M2', 'ING1', 'ING2', 'ING3'].map((l) => (
                      <option key={l} value={l}>{l}</option>
                    ))}
                  </select>
                </div>
                <div className="field" style={{ marginBottom: 0 }}>
                  <label>Statut</label>
                  <select
                    value={statusFilter}
                    onChange={(e) => {
                      setStatusFilter(e.target.value);
                      void loadOffersAndApps({ status: e.target.value });
                    }}
                  >
                    <option value="">Tous statuts</option>
                    <option value="OPEN">Ouverte</option>
                    <option value="CLOSED">Clôturée</option>
                  </select>
                </div>
                <div className="field" style={{ marginBottom: 0 }}>
                  <label>Trier par</label>
                  <select
                    value={sortOrder}
                    onChange={(e) => {
                      setSortOrder(e.target.value);
                      void loadOffersAndApps({ sort: e.target.value });
                    }}
                  >
                    <option value="relevance">Pertinence profil</option>
                    <option value="deadline_asc">Date limite (proche)</option>
                    <option value="deadline_desc">Date limite (lointaine)</option>
                    <option value="company_asc">Entreprise (A → Z)</option>
                    <option value="company_desc">Entreprise (Z → A)</option>
                  </select>
                </div>
              </div>

              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: '0.9rem', flexWrap: 'wrap', gap: '0.6rem' }}>
                <span className="muted-sm">
                  <strong>{offers.length}</strong> offre(s) trouvée(s)
                </span>
                <div style={{ display: 'flex', gap: '0.5rem' }}>
                  <button type="button" className="btn btn-secondary btn-sm" onClick={clearFilters}>
                    Effacer les filtres
                  </button>
                  <button type="submit" className="btn btn-primary btn-sm">
                    Appliquer les filtres
                  </button>
                </div>
              </div>
            </form>
          </div>

          {loading ? (
            <div className="card"><p className="muted-sm">Chargement des opportunités...</p></div>
          ) : offers.length === 0 ? (
            <div className="empty-state">
              <h4>Aucune offre ne correspond à ces critères</h4>
              <p style={{ marginBottom: '0.85rem' }}>
                Essayez d’élargir la ville, le domaine ou le niveau académique.
              </p>
              <button type="button" className="btn btn-primary btn-sm" onClick={clearFilters}>
                Réinitialiser la recherche
              </button>
            </div>
          ) : (
            <>
              <div className="grid-2">
                {visibleOffers.map((o) => {
                  const alreadyApplied = appliedOfferIds.has(o.id);
                  const categoryText = CATEGORY_LABELS[o.offerCategory ?? o.offerType] ?? o.offerType;
                  return (
                    <article key={o.id} className="card interactive" style={{ display: 'flex', flexDirection: 'column', gap: '0.65rem' }}>
                      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: '0.5rem', flexWrap: 'wrap' }}>
                        <div style={{ display: 'flex', gap: '0.35rem', flexWrap: 'wrap' }}>
                          <span className="badge">{categoryText}</span>
                          <span className="badge sky">{o.requiredLevel}</span>
                          <span className={`badge ${o.status === 'OPEN' ? 'success' : 'danger'}`}>
                            {o.status === 'OPEN' ? 'Ouverte' : 'Fermée'}
                          </span>
                          {o.demo !== false && <span className="badge demo">Offre de démonstration</span>}
                        </div>
                      </div>

                      <div>
                        <h3 style={{ fontSize: '1.05rem', fontWeight: 800, marginBottom: '0.2rem' }}>{o.title}</h3>
                        <div style={{ fontWeight: 700, color: 'var(--brand)', fontSize: '0.92rem' }}>
                          {o.companyName}
                          {o.companySector ? <span className="muted-sm"> • {o.companySector}</span> : null}
                        </div>
                      </div>

                      <div style={{ display: 'flex', gap: '0.9rem', flexWrap: 'wrap', fontSize: '0.82rem', color: 'var(--muted)' }}>
                        <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.3rem' }}>
                          <MapPinIcon size={14} /> {o.city ?? o.location}
                        </span>
                        <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.3rem' }}>
                          <ClockIcon size={14} /> {o.durationLabel ?? '2 à 6 mois'}
                        </span>
                        <span>Limite : {o.deadline}</span>
                      </div>

                      <p style={{ fontSize: '0.87rem', color: 'var(--ink-secondary)' }}>{o.description}</p>

                      {o.skillsRequired && (
                        <div className="chip-row">
                          {o.skillsRequired.split(',').slice(0, 4).map((skill) => (
                            <span key={skill.trim()} className="badge neutral">{skill.trim()}</span>
                          ))}
                        </div>
                      )}

                      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: 'auto', paddingTop: '0.5rem', borderTop: '1px solid var(--border)' }}>
                        {o.companyWebsite ? (
                          <a
                            href={o.companyWebsite}
                            target="_blank"
                            rel="noreferrer"
                            className="muted-sm"
                            style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem', color: 'var(--brand)', textDecoration: 'none', fontWeight: 600 }}
                          >
                            Site officiel <ExternalLinkIcon size={13} />
                          </a>
                        ) : <span />}

                        <div style={{ display: 'flex', gap: '0.45rem' }}>
                          <button
                            type="button"
                            className="btn btn-secondary btn-sm"
                            onClick={() => {
                              setDetailOffer(o);
                              setMotivationNote('');
                            }}
                          >
                            Voir détails
                          </button>
                          {o.status === 'OPEN' && !alreadyApplied && (
                            <button
                              type="button"
                              className="btn btn-primary btn-sm"
                              onClick={() => {
                                setDetailOffer(o);
                                setMotivationNote('');
                              }}
                            >
                              Postuler
                            </button>
                          )}
                          {alreadyApplied && <span className="badge success">Candidature envoyée</span>}
                        </div>
                      </div>
                    </article>
                  );
                })}
              </div>

              {visibleCount < offers.length && (
                <div style={{ textAlign: 'center', marginTop: '1.25rem' }}>
                  <button
                    type="button"
                    className="btn btn-secondary"
                    onClick={() => setVisibleCount((c) => c + PAGE_SIZE)}
                  >
                    Afficher plus d’offres ({offers.length - visibleCount} restantes)
                  </button>
                </div>
              )}
            </>
          )}
        </>
      )}

      {tab === 'applications' && (
        <div className="card">
          <div className="card-title">
            <span>Suivi de mes candidatures ({applications.length})</span>
            <BriefcaseIcon size={18} style={{ color: 'var(--brand)' }} />
          </div>
          <div className="list-stack">
            {applications.map((a) => (
              <div key={a.id} className="item-row">
                <div style={{ flex: 1 }}>
                  <div style={{ display: 'flex', gap: '0.4rem', marginBottom: '0.25rem', flexWrap: 'wrap' }}>
                    <span className="badge">{a.offerType}</span>
                    <span className={`badge ${a.status === 'VALIDATED' ? 'success' : 'warning'}`}>
                      {a.status === 'VALIDATED' ? 'Profil validé' : a.status === 'PENDING' ? 'En cours d’étude' : a.status}
                    </span>
                  </div>
                  <strong>{a.offerTitle}</strong> — {a.companyName}
                  <div className="muted-sm" style={{ marginTop: '0.2rem' }}>{a.motivationNote}</div>
                </div>
                <button
                  type="button"
                  className="btn btn-danger btn-sm"
                  onClick={() => void handleWithdraw(a.id)}
                >
                  Retirer
                </button>
              </div>
            ))}
            {applications.length === 0 && (
              <div className="empty-state">
                <h4>Aucune candidature soumise</h4>
                <p>Parcourez les offres pour déposer votre première candidature.</p>
              </div>
            )}
          </div>
        </div>
      )}

      {detailOffer && (
        <div className="modal-backdrop" onClick={() => setDetailOffer(null)} role="presentation">
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: '1rem', marginBottom: '0.9rem' }}>
              <div>
                <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap', marginBottom: '0.4rem' }}>
                  <span className="badge">{CATEGORY_LABELS[detailOffer.offerCategory ?? detailOffer.offerType] ?? detailOffer.offerType}</span>
                  <span className="badge sky">{detailOffer.requiredLevel}</span>
                  {detailOffer.demo !== false && <span className="badge demo">Offre de démonstration</span>}
                </div>
                <h3 style={{ fontSize: '1.2rem', fontWeight: 800 }}>{detailOffer.title}</h3>
                <div className="muted-sm">
                  {detailOffer.companyName} • {detailOffer.location} • Durée : {detailOffer.durationLabel ?? '2 à 6 mois'}
                </div>
              </div>
              <button type="button" className="icon-btn" onClick={() => setDetailOffer(null)} aria-label="Fermer">
                <CloseIcon size={18} />
              </button>
            </div>

            {detailOffer.sourceNote && (
              <div className="alert info">{detailOffer.sourceNote}</div>
            )}

            <div style={{ marginBottom: '1rem' }}>
              <span className="muted-xs">Description du sujet</span>
              <p style={{ marginTop: '0.3rem', fontSize: '0.92rem' }}>{detailOffer.description}</p>
            </div>

            {detailOffer.skillsRequired && (
              <div style={{ marginBottom: '1rem' }}>
                <span className="muted-xs">Compétences mobilisées</span>
                <div className="chip-row" style={{ marginTop: '0.35rem' }}>
                  {detailOffer.skillsRequired.split(',').map((s) => (
                    <span key={s.trim()} className="badge neutral">{s.trim()}</span>
                  ))}
                </div>
              </div>
            )}

            {detailOffer.status === 'OPEN' && !appliedOfferIds.has(detailOffer.id) ? (
              <form onSubmit={handleApply} style={{ borderTop: '1px solid var(--border)', paddingTop: '1rem' }}>
                <div className="field">
                  <label>Note de motivation (minimum 10 caractères)</label>
                  <textarea
                    rows={4}
                    value={motivationNote}
                    onChange={(e) => setMotivationNote(e.target.value)}
                    placeholder="Présentez votre motivation et vos projets pertinents..."
                    minLength={10}
                    required
                  />
                </div>
                <div style={{ display: 'flex', justifyContent: 'space-between', gap: '0.5rem', flexWrap: 'wrap' }}>
                  <button
                    type="button"
                    className="btn btn-secondary btn-sm"
                    onClick={() =>
                      onOpenAssistant(
                        `Préparation candidature : ${detailOffer.title} chez ${detailOffer.companyName}`,
                        `Aide-moi à rédiger une note de motivation courte pour le poste "${detailOffer.title}" chez ${detailOffer.companyName}.`,
                      )
                    }
                  >
                    <SparklesIcon size={14} /> Rédiger avec l’assistant
                  </button>
                  <div style={{ display: 'flex', gap: '0.5rem' }}>
                    <button type="button" className="btn btn-secondary" onClick={() => setDetailOffer(null)}>
                      Fermer
                    </button>
                    <button type="submit" className="btn btn-primary" disabled={submitting}>
                      {submitting ? 'Envoi...' : 'Envoyer ma candidature'}
                    </button>
                  </div>
                </div>
              </form>
            ) : (
              <div className="alert success">
                {appliedOfferIds.has(detailOffer.id)
                  ? 'Vous avez déjà déposé une candidature pour cette offre.'
                  : 'Cette offre est actuellement clôturée.'}
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
}
