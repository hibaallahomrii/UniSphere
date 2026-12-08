export interface Student {
  id: number;
  matricule: string;
  firstName: string;
  lastName: string;
  email: string;
  major: string;
  academicLevel: string;
  semester: number;
  role: string;
  active: boolean;
  createdAt?: string;
  updatedAt?: string;
}

export interface AuthResponse {
  token: string;
  student: Student;
}

export interface Course {
  id: number;
  code: string;
  title: string;
  semester: number;
  credits: number;
  studentId: number;
  createdAt?: string;
}

export interface StudyTask {
  id: number;
  title: string;
  description: string;
  dueDate: string | null;
  priority: 'LOW' | 'MEDIUM' | 'HIGH';
  status: 'TODO' | 'IN_PROGRESS' | 'DONE';
  courseId: number | null;
  studentId: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface StudyDashboard {
  totalCourses: number;
  totalTasks: number;
  todoCount: number;
  inProgressCount: number;
  doneCount: number;
  highPriorityPendingCount: number;
  completionRate: number;
}

export interface InternshipOffer {
  id: number;
  title: string;
  companyName: string;
  companySector?: string;
  companyWebsite?: string;
  offerType: 'STAGE' | 'PFE';
  offerCategory?: string;
  domain?: string;
  location: string;
  city?: string;
  durationLabel?: string;
  description: string;
  skillsRequired?: string;
  requiredLevel: string;
  deadline: string;
  status: 'OPEN' | 'CLOSED';
  demo?: boolean;
  sourceNote?: string;
}

export interface JobApplication {
  id: number;
  studentId: number;
  offerId: number;
  offerTitle: string;
  companyName: string;
  offerType: string;
  status: string;
  motivationNote: string;
  appliedAt: string;
}

export interface CommunityReply {
  id: number;
  postId: number;
  content: string;
  authorId: number;
  authorName: string;
  authorMatricule: string;
  accepted: boolean;
  createdAt: string;
}

export interface CommunityPost {
  id: number;
  title: string;
  content: string;
  category: 'QUESTION' | 'ENTRAIDE' | 'PROJET' | 'CONSEIL';
  subject: string;
  authorId: number;
  authorName: string;
  authorMatricule: string;
  resolved: boolean;
  votesCount: number;
  repliesCount: number;
  createdAt: string;
  replies?: CommunityReply[];
}

export interface CampusAnnouncement {
  id: number;
  title: string;
  content: string;
  category: string;
  publishedAt: string;
}

export interface CampusServiceItem {
  id: number;
  name: string;
  category: string;
  location: string;
  hours: string;
  contactEmail: string;
  description: string;
}

export interface CampusEvent {
  id: number;
  title: string;
  eventDate: string;
  location: string;
  category: string;
  capacity: number;
  description: string;
  registeredCount: number;
  registeredByMe: boolean;
}

export type SkillCategory = 'INFORMATIQUE' | 'CREATIVITE' | 'LANGUES' | 'ACADEMIQUE' | 'PERSONNEL';
export type SkillDirection = 'OFFER' | 'WANT';
export type SkillLevel = 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED';
export type ExchangeStatus = 'PENDING' | 'ACCEPTED' | 'REJECTED' | 'CANCELLED' | 'COMPLETED';

export interface StudentSkill {
  id: number;
  studentId: number;
  studentName?: string;
  studentMatricule?: string;
  studentMajor?: string;
  studentLevel?: string;
  skillName: string;
  category: SkillCategory;
  direction: SkillDirection;
  proficiencyLevel: SkillLevel;
  availability: string;
  description: string;
  createdAt?: string;
}

export interface SkillExchange {
  id: number;
  requesterId: number;
  requesterName?: string;
  requesterMatricule?: string;
  providerId: number;
  providerName?: string;
  providerMatricule?: string;
  offeredSkill: string;
  requestedSkill: string;
  message: string;
  proposedSchedule: string;
  status: ExchangeStatus;
  rating: number | null;
  review: string | null;
  createdAt?: string;
  updatedAt?: string;
}

export interface PeerSkillProfile {
  id: number;
  firstName: string;
  lastName: string;
  matricule: string;
  major: string;
  academicLevel: string;
  semester: number;
  offeredSkills: StudentSkill[];
  wantedSkills: StudentSkill[];
  completedReviewsCount: number;
  averageRating: number;
}

export interface AiRecommendation {
  type: 'RESOURCE' | 'OFFER';
  targetId: number;
  title: string;
  subtitle: string;
  score: number;
  reason: string;
}

export interface AiStudyPlanItem {
  taskId: number;
  title: string;
  priority: string;
  status: string;
  dueDate: string | null;
  urgencyScore: number;
  recommendedAction: string;
}

export interface ContextualAiResponse {
  aiConfigured: boolean;
  modelAvailable: boolean;
  provider: string;
  model: string;
  module: string;
  answer: string;
  highlights: string[];
  suggestedAction: string;
  notice?: string | null;
}

export type ModuleKey = 'dashboard' | 'study' | 'career' | 'skills' | 'community' | 'campus' | 'profile';
