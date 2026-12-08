import { useEffect, useState } from 'react';
import { BuildingIcon, CalendarIcon, ClockIcon, MapPinIcon, SparklesIcon } from '../../components/Icons';
import { api } from '../../services/apiClient';
import type { CampusAnnouncement, CampusEvent, CampusServiceItem } from '../../types';

interface Props {
  onOpenAssistant: (contextSummary: string, initialPrompt?: string) => void;
}

const ANN_CATEGORIES = ['', 'ACADEMIQUE', 'BOURSE', 'EXAMEN', 'VIE_ETUDIANTE'];

const ANN_LABELS: Record<string, string> = {
  '': 'Toutes',
  ACADEMIQUE: 'Académique',
  BOURSE: 'Bourses & Mobilité',
  EXAMEN: 'Examens',
  VIE_ETUDIANTE: 'Vie étudiante',
};

export function UniCampusView({ onOpenAssistant }: Props) {
  const [tab, setTab] = useState<'events' | 'announcements' | 'services'>('events');
  const [announcements, setAnnouncements] = useState<CampusAnnouncement[]>([]);
  const [services, setServices] = useState<CampusServiceItem[]>([]);
  const [events, setEvents] = useState<CampusEvent[]>([]);
  const [annCategory, setAnnCategory] = useState('');
  const [error, setError] = useState<string | null>(null);

  async function loadCampus() {
    try {
      const [ann, srv, evt] = await Promise.all([
        api.getAnnouncements(),
        api.getServices(),
        api.getEvents(),
      ]);
      setAnnouncements(ann);
      setServices(srv);
      setEvents(evt);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur chargement UniCampus');
    }
  }

  useEffect(() => {
    void loadCampus();
  }, []);

  async function toggleEventRegistration(evt: CampusEvent) {
    setError(null);
    try {
      const updated = evt.registeredByMe
        ? await api.unregisterEvent(evt.id)
        : await api.registerEvent(evt.id);
      setEvents((prev) => prev.map((e) => (e.id === updated.id ? updated : e)));
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors de l’inscription à l’événement.');
    }
  }

  const filteredAnnouncements = annCategory
    ? announcements.filter((a) => a.category === annCategory)
    : announcements;

  return (
    <div className="fade-in">
      <section className="hero-banner campus">
        <div>
          <h2>UniCampus — Vie Universitaire & Services</h2>
          <p>
            Inscrivez-vous aux événements et clubs, consultez les annonces de votre établissement et retrouvez les coordonnées des services étudiants.
          </p>
        </div>
        <button
          type="button"
          className="btn btn-white"
          onClick={() =>
            onOpenAssistant(
              `UniCampus — ${events.length} événement(s), ${announcements.length} annonce(s), ${services.length} service(s).`,
              'Quelles démarches anticiper pour une convention de stage ou bourse ?',
            )
          }
        >
          <SparklesIcon size={16} />
          Orientation campus
        </button>
      </section>

      {error && <div className="alert error">{error}</div>}

      <div className="tab-bar">
        <button type="button" className={`tab-btn ${tab === 'events' ? 'active' : ''}`} onClick={() => setTab('events')}>
          Événements & Clubs ({events.length})
        </button>
        <button type="button" className={`tab-btn ${tab === 'announcements' ? 'active' : ''}`} onClick={() => setTab('announcements')}>
          Annonces ({announcements.length})
        </button>
        <button type="button" className={`tab-btn ${tab === 'services' ? 'active' : ''}`} onClick={() => setTab('services')}>
          Annuaire des services ({services.length})
        </button>
      </div>

      {tab === 'events' && (
        <div className="grid-2">
          {events.map((e) => {
            const pct = e.capacity > 0 ? Math.min(100, Math.round((e.registeredCount * 100) / e.capacity)) : 0;
            return (
              <article key={e.id} className="card interactive" style={{ display: 'flex', flexDirection: 'column', gap: '0.6rem' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '0.5rem' }}>
                  <span className="badge warning">{e.category}</span>
                  {e.registeredByMe && <span className="badge success">Inscrit(e)</span>}
                </div>
                <h3 style={{ fontSize: '1.05rem', fontWeight: 800 }}>{e.title}</h3>
                <div style={{ display: 'flex', gap: '0.9rem', flexWrap: 'wrap', fontSize: '0.82rem', color: 'var(--muted)' }}>
                  <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.3rem' }}>
                    <CalendarIcon size={14} /> {e.eventDate?.slice(0, 10)}
                  </span>
                  <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.3rem' }}>
                    <MapPinIcon size={14} /> {e.location}
                  </span>
                </div>
                <p style={{ fontSize: '0.87rem', color: 'var(--ink-secondary)' }}>{e.description}</p>
                <div>
                  <div className="muted-xs">Places occupées : {e.registeredCount} / {e.capacity}</div>
                  <div className="progress-track">
                    <div className="progress-fill" style={{ width: `${pct}%` }} />
                  </div>
                </div>
                <div style={{ marginTop: 'auto', paddingTop: '0.4rem' }}>
                  <button
                    type="button"
                    className={`btn btn-sm ${e.registeredByMe ? 'btn-secondary' : 'btn-primary'}`}
                    onClick={() => void toggleEventRegistration(e)}
                  >
                    {e.registeredByMe ? 'Se désinscrire' : 'Réserver ma place'}
                  </button>
                </div>
              </article>
            );
          })}
        </div>
      )}

      {tab === 'announcements' && (
        <div className="card">
          <div className="card-title">
            <span>Annonces officielles ({filteredAnnouncements.length})</span>
            <div className="chip-row">
              {ANN_CATEGORIES.map((cat) => (
                <button
                  key={cat || 'all'}
                  type="button"
                  className={`filter-chip ${annCategory === cat ? 'active' : ''}`}
                  onClick={() => setAnnCategory(cat)}
                >
                  {ANN_LABELS[cat] ?? cat}
                </button>
              ))}
            </div>
          </div>
          <div className="list-stack">
            {filteredAnnouncements.map((a) => (
              <div key={a.id} className="item-row">
                <div>
                  <span className="badge" style={{ marginBottom: '0.25rem' }}>{ANN_LABELS[a.category] ?? a.category}</span>
                  <div style={{ fontWeight: 800, fontSize: '0.96rem' }}>{a.title}</div>
                  <div className="muted-sm" style={{ marginTop: '0.2rem' }}>{a.content}</div>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {tab === 'services' && (
        <div className="grid-2">
          {services.map((s) => (
            <article key={s.id} className="card interactive">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.45rem' }}>
                <span className="badge sky">{s.category}</span>
                <BuildingIcon size={17} style={{ color: 'var(--brand)' }} />
              </div>
              <h3 style={{ fontSize: '1.03rem', fontWeight: 800, marginBottom: '0.35rem' }}>{s.name}</h3>
              <p style={{ fontSize: '0.87rem', color: 'var(--ink-secondary)', marginBottom: '0.65rem' }}>{s.description}</p>
              <div className="list-stack" style={{ gap: '0.3rem', fontSize: '0.83rem', color: 'var(--muted)' }}>
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}>
                  <MapPinIcon size={14} /> {s.location}
                </span>
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}>
                  <ClockIcon size={14} /> {s.hours}
                </span>
                <a href={`mailto:${s.contactEmail}`} style={{ color: 'var(--brand)', fontWeight: 600, textDecoration: 'none' }}>
                  {s.contactEmail}
                </a>
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
