import type {
  AiRecommendation,
  AiStudyPlanItem,
  AuthResponse,
  CampusAnnouncement,
  CampusEvent,
  CampusServiceItem,
  CommunityPost,
  CommunityReply,
  ContextualAiResponse,
  Course,
  InternshipOffer,
  JobApplication,
  PeerSkillProfile,
  SkillExchange,
  Student,
  StudentSkill,
  StudyDashboard,
  StudyTask,
} from '../types';

const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/unisphere/api';
const TOKEN_STORAGE_KEY = 'unisphere_token';

let unauthorizedHandler: (() => void) | null = null;

export function setUnauthorizedHandler(handler: () => void) {
  unauthorizedHandler = handler;
}

export function getStoredToken(): string | null {
  return localStorage.getItem(TOKEN_STORAGE_KEY);
}

export function setStoredToken(token: string | null) {
  if (token) {
    localStorage.setItem(TOKEN_STORAGE_KEY, token);
  } else {
    localStorage.removeItem(TOKEN_STORAGE_KEY);
  }
}

async function request<T>(path: string, options: RequestInit = {}, authenticated = true): Promise<T> {
  const headers = new Headers(options.headers);
  headers.set('Accept', 'application/json');
  if (options.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json; charset=UTF-8');
  }
  if (authenticated) {
    const token = getStoredToken();
    if (token) {
      headers.set('Authorization', `Bearer ${token}`);
    }
  }

  const response = await fetch(`${API_BASE_URL}${path}`, { ...options, headers });

  if (response.status === 401 && authenticated && unauthorizedHandler) {
    unauthorizedHandler();
  }

  if (response.status === 204) {
    return undefined as T;
  }

  const text = await response.text();
  let data: Record<string, unknown> | null = null;
  if (text) {
    try {
      data = JSON.parse(text) as Record<string, unknown>;
    } catch {
      if (!response.ok) {
        throw new Error(`Erreur de communication (${response.status}).`);
      }
      throw new Error('Réponse reçue dans un format inattendu.');
    }
  }

  if (!response.ok) {
    const rawErr = data?.error;
    const msg = typeof rawErr === 'string' ? rawErr : `Erreur (${response.status})`;
    throw new Error(msg);
  }

  return data as T;
}

export interface CareerOfferFilters {
  type?: string;
  category?: string;
  domain?: string;
  city?: string;
  level?: string;
  company?: string;
  status?: string;
  q?: string;
  sort?: string;
}

export const api = {
  baseUrl: API_BASE_URL,

  register: (payload: {
    matricule: string;
    firstName: string;
    lastName: string;
    email: string;
    password: string;
    major: string;
    academicLevel: string;
    semester: number;
  }) => request<AuthResponse>('/auth/register', { method: 'POST', body: JSON.stringify(payload) }, false),

  login: (email: string, password: string) =>
    request<AuthResponse>('/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) }, false),

  getMe: () => request<Student>('/auth/me'),

  getProfile: () => request<Student>('/students/me'),
  updateProfile: (payload: {
    firstName: string;
    lastName: string;
    major: string;
    academicLevel: string;
    semester: number;
  }) => request<Student>('/students/me', { method: 'PUT', body: JSON.stringify(payload) }),

  // UniStudy
  getStudyDashboard: () => request<StudyDashboard>('/study/dashboard'),
  getCourses: () => request<Course[]>('/study/courses'),
  createCourse: (payload: Omit<Course, 'id' | 'studentId' | 'createdAt'>) =>
    request<Course>('/study/courses', { method: 'POST', body: JSON.stringify(payload) }),
  updateCourse: (id: number, payload: Omit<Course, 'id' | 'studentId' | 'createdAt'>) =>
    request<Course>(`/study/courses/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  deleteCourse: (id: number) => request<void>(`/study/courses/${id}`, { method: 'DELETE' }),

  getTasks: (filters?: { status?: string; priority?: string; courseId?: string }) => {
    const params = new URLSearchParams();
    if (filters?.status) params.set('status', filters.status);
    if (filters?.priority) params.set('priority', filters.priority);
    if (filters?.courseId) params.set('courseId', filters.courseId);
    const qs = params.toString();
    return request<StudyTask[]>(`/study/tasks${qs ? `?${qs}` : ''}`);
  },
  createTask: (payload: {
    title: string;
    description: string;
    dueDate: string;
    priority: string;
    status: string;
    courseId: number | null;
  }) => request<StudyTask>('/study/tasks', { method: 'POST', body: JSON.stringify(payload) }),
  updateTask: (
    id: number,
    payload: {
      title: string;
      description: string;
      dueDate: string;
      priority: string;
      status: string;
      courseId: number | null;
    },
  ) => request<StudyTask>(`/study/tasks/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  updateTaskStatus: (id: number, status: string) =>
    request<StudyTask>(`/study/tasks/${id}/status`, { method: 'PUT', body: JSON.stringify({ status }) }),
  deleteTask: (id: number) => request<void>(`/study/tasks/${id}`, { method: 'DELETE' }),

  // UniCareer
  getOffers: (filters?: CareerOfferFilters) => {
    const params = new URLSearchParams();
    if (filters?.type) params.set('type', filters.type);
    if (filters?.category) params.set('category', filters.category);
    if (filters?.domain) params.set('domain', filters.domain);
    if (filters?.city) params.set('city', filters.city);
    if (filters?.level) params.set('level', filters.level);
    if (filters?.company) params.set('company', filters.company);
    if (filters?.status) params.set('status', filters.status);
    if (filters?.q) params.set('q', filters.q);
    if (filters?.sort) params.set('sort', filters.sort);
    const qs = params.toString();
    return request<InternshipOffer[]>(`/career/offers${qs ? `?${qs}` : ''}`);
  },
  getMyApplications: () => request<JobApplication[]>('/career/applications'),
  applyToOffer: (offerId: number, motivationNote: string) =>
    request<JobApplication>('/career/apply', {
      method: 'POST',
      body: JSON.stringify({ offerId, motivationNote }),
    }),
  withdrawApplication: (id: number) => request<void>(`/career/applications/${id}`, { method: 'DELETE' }),

  // UniSkills
  getSkills: (filters?: {
    category?: string;
    direction?: string;
    level?: string;
    availability?: string;
    q?: string;
  }) => {
    const params = new URLSearchParams();
    if (filters?.category) params.set('category', filters.category);
    if (filters?.direction) params.set('direction', filters.direction);
    if (filters?.level) params.set('level', filters.level);
    if (filters?.availability) params.set('availability', filters.availability);
    if (filters?.q) params.set('q', filters.q);
    const qs = params.toString();
    return request<StudentSkill[]>(`/skills${qs ? `?${qs}` : ''}`);
  },
  getMySkills: () => request<StudentSkill[]>('/skills/mine'),
  getPeerSkillProfile: (studentId: number) => request<PeerSkillProfile>(`/skills/students/${studentId}`),
  createSkill: (payload: {
    skillName: string;
    category: string;
    direction: string;
    proficiencyLevel: string;
    availability: string;
    description: string;
  }) => request<StudentSkill>('/skills', { method: 'POST', body: JSON.stringify(payload) }),
  deleteSkill: (id: number) => request<void>(`/skills/${id}`, { method: 'DELETE' }),
  getMyExchanges: () => request<SkillExchange[]>('/skills/exchanges'),
  createExchange: (payload: {
    providerId: number;
    offeredSkill: string;
    requestedSkill: string;
    message: string;
    proposedSchedule: string;
  }) => request<SkillExchange>('/skills/exchanges', { method: 'POST', body: JSON.stringify(payload) }),
  updateExchangeStatus: (id: number, status: string) =>
    request<SkillExchange>(`/skills/exchanges/${id}/status`, {
      method: 'PUT',
      body: JSON.stringify({ status }),
    }),
  reviewExchange: (id: number, rating: number, review: string) =>
    request<SkillExchange>(`/skills/exchanges/${id}/review`, {
      method: 'POST',
      body: JSON.stringify({ rating, review }),
    }),

  // UniCommunity
  getPosts: (filters?: { category?: string; q?: string }) => {
    const params = new URLSearchParams();
    if (filters?.category) params.set('category', filters.category);
    if (filters?.q) params.set('q', filters.q);
    const qs = params.toString();
    return request<CommunityPost[]>(`/community/posts${qs ? `?${qs}` : ''}`);
  },
  getPostDetail: (id: number) => request<CommunityPost>(`/community/posts/${id}`),
  createPost: (payload: { title: string; content: string; category: string; subject: string }) =>
    request<CommunityPost>('/community/posts', { method: 'POST', body: JSON.stringify(payload) }),
  addReply: (postId: number, content: string) =>
    request<CommunityReply>(`/community/posts/${postId}/replies`, {
      method: 'POST',
      body: JSON.stringify({ content }),
    }),
  toggleVote: (postId: number) =>
    request<{ postId: number; votesCount: number }>(`/community/posts/${postId}/vote`, { method: 'POST' }),
  resolvePost: (postId: number, resolved: boolean) =>
    request<CommunityPost>(`/community/posts/${postId}/resolve`, {
      method: 'PUT',
      body: JSON.stringify({ resolved }),
    }),
  deletePost: (postId: number) => request<void>(`/community/posts/${postId}`, { method: 'DELETE' }),

  // UniCampus
  getAnnouncements: () => request<CampusAnnouncement[]>('/campus/announcements'),
  getServices: () => request<CampusServiceItem[]>('/campus/services'),
  getEvents: () => request<CampusEvent[]>('/campus/events'),
  registerEvent: (id: number) => request<CampusEvent>(`/campus/events/${id}/register`, { method: 'POST' }),
  unregisterEvent: (id: number) => request<CampusEvent>(`/campus/events/${id}/register`, { method: 'DELETE' }),

  // Contextual Assistant & Smart Recommendations
  getAiRecommendations: () => request<AiRecommendation[]>('/ai/recommendations'),
  getAiStudyPlan: () => request<AiStudyPlanItem[]>('/ai/study-plan'),
  askContextualAi: (module: string, contextSummary: string, prompt: string) =>
    request<ContextualAiResponse>('/ai/contextual', {
      method: 'POST',
      body: JSON.stringify({ module, contextSummary, prompt }),
    }),
};
