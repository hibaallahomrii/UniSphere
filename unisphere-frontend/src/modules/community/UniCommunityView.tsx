import { useEffect, useState, type FormEvent } from 'react';
import { CloseIcon, PlusIcon, SearchIcon, SparklesIcon, UsersIcon } from '../../components/Icons';
import { api } from '../../services/apiClient';
import type { CommunityPost, Student } from '../../types';

interface Props {
  student: Student;
  onOpenAssistant: (contextSummary: string, initialPrompt?: string) => void;
}

const CATEGORIES = [
  { key: '', label: 'Toutes' },
  { key: 'QUESTION', label: 'Questions' },
  { key: 'ENTRAIDE', label: 'Entraide' },
  { key: 'PROJET', label: 'Projets & Clubs' },
  { key: 'CONSEIL', label: 'Conseils & Méthode' },
];

export function UniCommunityView({ student, onOpenAssistant }: Props) {
  const [posts, setPosts] = useState<CommunityPost[]>([]);
  const [selectedPost, setSelectedPost] = useState<CommunityPost | null>(null);
  const [categoryFilter, setCategoryFilter] = useState('');
  const [searchQuery, setSearchQuery] = useState('');
  const [showComposer, setShowComposer] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const [title, setTitle] = useState('');
  const [subject, setSubject] = useState('Mathématiques & Statistiques');
  const [category, setCategory] = useState('QUESTION');
  const [content, setContent] = useState('');
  const [replyText, setReplyText] = useState('');

  async function loadPosts(cat = categoryFilter, q = searchQuery) {
    try {
      const list = await api.getPosts({ category: cat || undefined, q: q || undefined });
      setPosts(list);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors du chargement des discussions.');
    }
  }

  useEffect(() => {
    void loadPosts();
  }, []);

  async function openPost(id: number) {
    try {
      const detail = await api.getPostDetail(id);
      setSelectedPost(detail);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors de la lecture de la discussion.');
    }
  }

  async function handleCreatePost(e: FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      const created = await api.createPost({ title, content, category, subject });
      setTitle('');
      setContent('');
      setShowComposer(false);
      await loadPosts();
      setSelectedPost(created);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors de la publication.');
    }
  }

  async function handleAddReply(e: FormEvent) {
    e.preventDefault();
    if (!selectedPost) return;
    try {
      await api.addReply(selectedPost.id, replyText);
      setReplyText('');
      await openPost(selectedPost.id);
      await loadPosts();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors de l’envoi de votre réponse.');
    }
  }

  async function handleToggleVote(postId: number) {
    setError(null);
    try {
      await api.toggleVote(postId);
      await loadPosts();
      if (selectedPost && selectedPost.id === postId) {
        await openPost(postId);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors du vote.');
    }
  }

  async function handleResolvePost(post: CommunityPost) {
    setError(null);
    try {
      const updated = await api.resolvePost(post.id, !post.resolved);
      setSelectedPost(updated);
      await loadPosts();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors de la mise à jour du statut.');
    }
  }

  async function handleDeletePost(postId: number) {
    setError(null);
    try {
      await api.deletePost(postId);
      setSelectedPost(null);
      await loadPosts();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur lors de la suppression.');
    }
  }

  return (
    <div className="fade-in">
      <section className="hero-banner community">
        <div>
          <h2>UniCommunity — Entraide & Discussions</h2>
          <p>
            Posez vos questions sur les cours, trouvez un binôme de révision, partagez vos fiches méthode ou échangez sur la vie étudiante.
          </p>
        </div>
        <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
          <button
            type="button"
            className="btn btn-white"
            onClick={() =>
              onOpenAssistant(
                selectedPost ? `Discussion ouverte : ${selectedPost.title} (${selectedPost.subject})` : `Forum UniCommunity (${posts.length} discussions)`,
                'Aide-moi à structurer une question claire pour obtenir des réponses rapides.',
              )
            }
          >
            <SparklesIcon size={16} />
            Aide rédaction
          </button>
          <button type="button" className="btn btn-secondary" onClick={() => setShowComposer(true)}>
            <PlusIcon size={16} />
            Nouvelle discussion
          </button>
        </div>
      </section>

      {error && <div className="alert error">{error}</div>}

      <div className="card" style={{ marginBottom: '1.15rem' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '0.85rem', flexWrap: 'wrap' }}>
          <div className="chip-row">
            {CATEGORIES.map((c) => (
              <button
                key={c.key || 'all'}
                type="button"
                className={`filter-chip ${categoryFilter === c.key ? 'active' : ''}`}
                onClick={() => {
                  setCategoryFilter(c.key);
                  void loadPosts(c.key, searchQuery);
                }}
              >
                {c.label}
              </button>
            ))}
          </div>

          <div className="search-input-wrap" style={{ minWidth: '250px', flex: '0 1 320px' }}>
            <SearchIcon size={16} />
            <input
              value={searchQuery}
              onChange={(e) => {
                setSearchQuery(e.target.value);
                void loadPosts(categoryFilter, e.target.value);
              }}
              placeholder="Rechercher maths, logement, stage..."
            />
          </div>
        </div>
      </div>

      <div className="layout-split-sidebar">
        <div className="card">
          <div className="card-title">
            <span>Fils d’entraide ({posts.length})</span>
            <UsersIcon size={18} style={{ color: 'var(--brand)' }} />
          </div>
          <div className="list-stack">
            {posts.map((p) => (
              <div
                key={p.id}
                className={`item-row clickable ${selectedPost?.id === p.id ? 'selected' : ''}`}
                onClick={() => void openPost(p.id)}
              >
                <div style={{ flex: 1 }}>
                  <div style={{ display: 'flex', gap: '0.35rem', flexWrap: 'wrap', marginBottom: '0.25rem' }}>
                    <span className="badge">{p.category}</span>
                    <span className="badge sky">{p.subject}</span>
                    {p.resolved && <span className="badge success">Résolu</span>}
                  </div>
                  <strong>{p.title}</strong>
                  <div className="muted-sm">
                    Par {p.authorName} • {p.repliesCount} réponse(s)
                  </div>
                </div>
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  onClick={(e) => {
                    e.stopPropagation();
                    void handleToggleVote(p.id);
                  }}
                >
                  ▲ {p.votesCount}
                </button>
              </div>
            ))}
            {posts.length === 0 && (
              <div className="empty-state">
                <h4>Aucune discussion trouvée</h4>
                <p>Lancez le sujet avec le bouton « Nouvelle discussion ».</p>
              </div>
            )}
          </div>
        </div>

        <div className="card">
          {selectedPost ? (
            <>
              <div className="card-title">
                <span>{selectedPost.title}</span>
                {selectedPost.resolved && <span className="badge success">Résolu</span>}
              </div>
              <div style={{ display: 'flex', gap: '0.35rem', marginBottom: '0.7rem', flexWrap: 'wrap' }}>
                <span className="badge">{selectedPost.category}</span>
                <span className="badge sky">{selectedPost.subject}</span>
                <span className="muted-sm">Par {selectedPost.authorName}</span>
              </div>
              <p style={{ marginBottom: '0.9rem', fontSize: '0.94rem' }}>{selectedPost.content}</p>

              {selectedPost.authorId === student.id && (
                <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1rem' }}>
                  <button
                    type="button"
                    className="btn btn-success btn-sm"
                    onClick={() => void handleResolvePost(selectedPost)}
                  >
                    {selectedPost.resolved ? 'Rouvrir' : 'Marquer comme résolu'}
                  </button>
                  <button
                    type="button"
                    className="btn btn-danger btn-sm"
                    onClick={() => void handleDeletePost(selectedPost.id)}
                  >
                    Supprimer
                  </button>
                </div>
              )}

              <h4 style={{ marginBottom: '0.55rem' }}>Réponses ({selectedPost.replies?.length ?? 0})</h4>
              <div className="list-stack" style={{ marginBottom: '1rem' }}>
                {(selectedPost.replies ?? []).map((r) => (
                  <div key={r.id} className="item-row">
                    <div>
                      <strong>{r.authorName}</strong>
                      <div style={{ fontSize: '0.9rem', marginTop: '0.15rem' }}>{r.content}</div>
                    </div>
                  </div>
                ))}
                {(selectedPost.replies ?? []).length === 0 && (
                  <p className="muted-sm">Aucune réponse pour le moment. Soyez le premier à aider !</p>
                )}
              </div>

              <form onSubmit={handleAddReply}>
                <div className="field">
                  <label>Votre contribution</label>
                  <textarea
                    rows={3}
                    value={replyText}
                    onChange={(e) => setReplyText(e.target.value)}
                    placeholder="Partagez votre explication ou conseil..."
                    required
                  />
                </div>
                <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
                  Publier ma réponse
                </button>
              </form>
            </>
          ) : (
            <div className="empty-state">
              <h4>Sélectionnez une discussion</h4>
              <p>Cliquez sur un fil à gauche pour consulter les réponses et participer.</p>
            </div>
          )}
        </div>
      </div>

      {showComposer && (
        <div className="modal-backdrop" onClick={() => setShowComposer(false)} role="presentation">
          <div className="modal-card" onClick={(e) => e.stopPropagation()} style={{ maxWidth: '540px' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.9rem' }}>
              <h3>Démarrer une discussion</h3>
              <button type="button" className="icon-btn" onClick={() => setShowComposer(false)} aria-label="Fermer">
                <CloseIcon size={18} />
              </button>
            </div>
            <form onSubmit={handleCreatePost}>
              <div className="field">
                <label>Titre clair</label>
                <input
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  placeholder="Ex : Méthode de résolution d’équations différentielles..."
                  required
                  minLength={4}
                />
              </div>
              <div className="form-grid">
                <div className="field">
                  <label>Catégorie</label>
                  <select value={category} onChange={(e) => setCategory(e.target.value)}>
                    {['QUESTION', 'ENTRAIDE', 'PROJET', 'CONSEIL'].map((c) => (
                      <option key={c} value={c}>{c}</option>
                    ))}
                  </select>
                </div>
                <div className="field">
                  <label>Thème / Matière</label>
                  <input value={subject} onChange={(e) => setSubject(e.target.value)} required />
                </div>
              </div>
              <div className="field">
                <label>Message détaillé</label>
                <textarea
                  rows={4}
                  value={content}
                  onChange={(e) => setContent(e.target.value)}
                  placeholder="Expliquez votre question, votre projet ou votre proposition..."
                  required
                  minLength={8}
                />
              </div>
              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.5rem' }}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowComposer(false)}>
                  Annuler
                </button>
                <button type="submit" className="btn btn-primary">
                  Publier
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
