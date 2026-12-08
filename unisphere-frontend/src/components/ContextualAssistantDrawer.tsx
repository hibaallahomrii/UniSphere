import { useEffect, useState, type FormEvent } from 'react';
import { api } from '../services/apiClient';
import type { ContextualAiResponse, ModuleKey } from '../types';
import { CloseIcon, SparklesIcon } from './Icons';

interface Props {
  open: boolean;
  moduleKey: ModuleKey;
  contextSummary: string;
  initialPrompt?: string;
  onClose: () => void;
}

const MODULE_META: Record<ModuleKey, { title: string; subtitle: string; suggestions: string[] }> = {
  dashboard: {
    title: 'Assistant d’organisation',
    subtitle: 'Priorisez votre journée et vos échéances.',
    suggestions: [
      'Quelles tâches dois-je traiter en priorité cette semaine ?',
      'Propose-moi un emploi du temps équilibré pour aujourd’hui.',
    ],
  },
  study: {
    title: 'Coach Révisions UniStudy',
    subtitle: 'Méthodes, planning et préparation d’examens.',
    suggestions: [
      'Comment organiser mes révisions selon mes échéances ?',
      'Donne-moi une méthode en 45 minutes pour avancer sur un TP ou TD.',
    ],
  },
  career: {
    title: 'Conseiller Carrière & Stage',
    subtitle: 'Candidature, note de motivation et entretien.',
    suggestions: [
      'Comment rédiger une note de motivation percutante pour ce stage ?',
      'Quelles questions préparer pour un entretien PFE technique ?',
    ],
  },
  skills: {
    title: 'Guide d’échange UniSkills',
    subtitle: 'Trouvez des synergies avec d’autres étudiants.',
    suggestions: [
      'Aide-moi à rédiger un message sympathique pour proposer un échange.',
      'Quelles compétences complémentaires valoriser avec mon parcours ?',
    ],
  },
  community: {
    title: 'Aide Entraide UniCommunity',
    subtitle: 'Formulez des questions claires et constructives.',
    suggestions: [
      'Aide-moi à structurer une question claire pour obtenir des réponses rapides.',
      'Comment résumer un blocage technique ou mathématique efficacement ?',
    ],
  },
  campus: {
    title: 'Orientation Campus',
    subtitle: 'Services, vie associative et démarches.',
    suggestions: [
      'Quelles démarches anticiper pour une convention de stage ou bourse ?',
      'Comment tirer parti des événements et clubs du campus ?',
    ],
  },
  profile: {
    title: 'Planification Semestrielle',
    subtitle: 'Objectifs académiques et équilibre personnel.',
    suggestions: [
      'Quels objectifs me fixer pour réussir mon semestre actuel ?',
      'Comment mieux répartir mes cours et compétences à développer ?',
    ],
  },
};

export function ContextualAssistantDrawer({
  open,
  moduleKey,
  contextSummary,
  initialPrompt,
  onClose,
}: Props) {
  const meta = MODULE_META[moduleKey];
  const [prompt, setPrompt] = useState(initialPrompt || meta.suggestions[0]);
  const [loading, setLoading] = useState(false);
  const [response, setResponse] = useState<ContextualAiResponse | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (initialPrompt) {
      setPrompt(initialPrompt);
    } else {
      setPrompt(MODULE_META[moduleKey].suggestions[0]);
    }
    setResponse(null);
    setError(null);
  }, [moduleKey, initialPrompt]);

  if (!open) {
    return null;
  }

  async function submitPrompt(textToSend: string) {
    if (!textToSend.trim()) return;
    setLoading(true);
    setError(null);
    try {
      const res = await api.askContextualAi(moduleKey, contextSummary, textToSend);
      setResponse(res);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Impossible de joindre l’assistant.');
    } finally {
      setLoading(false);
    }
  }

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    void submitPrompt(prompt);
  }

  return (
    <div className="drawer-backdrop" onClick={onClose} role="presentation">
      <aside
        className="assistant-drawer"
        onClick={(e) => e.stopPropagation()}
        aria-label="Assistant contextuel UniSphere"
      >
        <div className="drawer-header">
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem' }}>
            <span className="icon-pill brand">
              <SparklesIcon size={18} />
            </span>
            <div>
              <h3>{meta.title}</h3>
              <p className="muted-sm">{meta.subtitle}</p>
            </div>
          </div>
          <button type="button" className="icon-btn" onClick={onClose} aria-label="Fermer l’assistant">
            <CloseIcon size={18} />
          </button>
        </div>

        <div className="drawer-body">
          {contextSummary && (
            <div className="context-chip-box">
              <span className="muted-xs">Contexte actif</span>
              <p>{contextSummary}</p>
            </div>
          )}

          <div className="suggestion-list">
            <span className="muted-xs">Suggestions rapides</span>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.45rem' }}>
              {meta.suggestions.map((s) => (
                <button
                  key={s}
                  type="button"
                  className="suggestion-pill"
                  onClick={() => {
                    setPrompt(s);
                    void submitPrompt(s);
                  }}
                >
                  {s}
                </button>
              ))}
            </div>
          </div>

          <form onSubmit={handleSubmit} className="drawer-form">
            <div className="field" style={{ marginBottom: '0.5rem' }}>
              <label htmlFor="contextual-ai-input">Votre question</label>
              <textarea
                id="contextual-ai-input"
                rows={3}
                value={prompt}
                onChange={(e) => setPrompt(e.target.value)}
                placeholder="Décrivez votre besoin..."
                required
              />
            </div>
            <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={loading}>
              <SparklesIcon size={16} />
              {loading ? 'Réflexion en cours...' : 'Demander un conseil'}
            </button>
          </form>

          {error && <div className="alert error" style={{ marginTop: '0.75rem' }}>{error}</div>}

          {response && (
            <div className="assistant-result fade-in">
              {response.notice && (
                <div className="alert warning" style={{ marginBottom: '0.75rem' }}>
                  {response.notice}
                </div>
              )}

              {response.modelAvailable && response.answer && (
                <div className="assistant-answer-box">
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
                    <span className="badge success">Réponse générée</span>
                    <span className="muted-xs">{response.model}</span>
                  </div>
                  <p style={{ whiteSpace: 'pre-line', fontSize: '0.92rem' }}>{response.answer}</p>
                </div>
              )}

              {response.highlights.length > 0 && (
                <div className="context-highlights">
                  <span className="muted-xs">Repères de votre espace</span>
                  <ul>
                    {response.highlights.map((item, idx) => (
                      <li key={idx}>{item}</li>
                    ))}
                  </ul>
                </div>
              )}

              {response.suggestedAction && (
                <div className="suggested-action-box">
                  <strong>Action conseillée :</strong> {response.suggestedAction}
                </div>
              )}
            </div>
          )}
        </div>
      </aside>
    </div>
  );
}
