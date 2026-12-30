export interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data: T;
  error?: {
    code: string;
    message: string;
    details?: Record<string, string> | string | null;
  };
  timestamp: string;
}

export interface PageResponse<T> {
  items: T[];
  page: number;
  size: number;
  totalItems: number;
  totalPages: number;
}

export interface User {
  id: number;
  email: string;
  fullName: string;
  role: 'STUDENT' | 'TEACHER' | 'ADMIN';
  status: 'ACTIVE' | 'LOCKED';
  createdAt: string;
}

export interface AuthData {
  accessToken: string;
  refreshToken: string;
  user: User;
}

export interface Chapter {
  id: number;
  subjectId: number;
  name: string;
  description?: string;
  studyNotes?: string;
  orderIndex: number;
  createdAt: string;
  updatedAt: string;
}

export interface Lesson {
  id: number;
  chapterId: number;
  name: string;
  learningObjective: string;
  videoUrl?: string;
  content?: string;
  orderIndex: number;
  createdAt: string;
  updatedAt: string;
}

export interface Subject {
  id: number;
  name: string;
  description?: string;
  chapterCount: number;
  materialCount: number;
  chapters?: Chapter[];
  createdAt: string;
  updatedAt: string;
}

export interface Material {
  id: number;
  subjectId: number;
  subjectName: string;
  chapterId?: number;
  chapterName?: string;
  originalFilename: string;
  fileType: string;
  fileSize: number;
  status: 'PROCESSING' | 'READY' | 'FAILED';
  errorMessage?: string;
  extractedCharCount: number;
  createdAt: string;
  updatedAt: string;
}

export type Difficulty = 'EASY' | 'MEDIUM' | 'HARD';

export interface QuestionOption {
  id?: number;
  content: string;
  isCorrect: boolean;
  optionOrder?: number;
}

export interface Question {
  id: number;
  subjectId: number;
  subjectName: string;
  chapterId?: number;
  chapterName?: string;
  materialId?: number;
  content: string;
  explanation?: string;
  difficulty: Difficulty;
  source: 'MANUAL' | 'AI';
  status: 'ACTIVE' | 'DELETED';
  options: QuestionOption[];
  createdAt: string;
}

export interface PreviewQuestion {
  content: string;
  options: { content: string; isCorrect: boolean }[];
  difficulty: Difficulty;
  explanation: string;
}

export interface AiPreviewData {
  subjectId: number;
  materialId: number;
  chapterId?: number;
  preview: PreviewQuestion[];
  totalPresented: number;
  validationWarnings: string[];
  note: string;
}

export interface AiExplainData {
  correctExplanation: string;
  wrongExplanations: { option: string; reason: string }[];
  keyPoints: string[];
  grounded: boolean;
  disclaimer: string;
}

export interface ExamOption {
  id: number;
  content: string;
  optionOrder: number;
  isCorrect?: boolean | null;
}

export interface ExamQuestionItem {
  questionId: number;
  questionOrder: number;
  content: string;
  difficulty: Difficulty;
  chapterId?: number;
  chapterName?: string;
  selectedOptionId?: number | null;
  flagged: boolean;
  isCorrect?: boolean | null;
  explanation?: string | null;
  options: ExamOption[];
}

export interface ExamDetail {
  examId: number;
  subjectId: number;
  subjectName: string;
  title: string;
  difficulty?: Difficulty | null;
  totalQuestions: number;
  durationMinutes: number;
  remainingSeconds: number;
  status: 'IN_PROGRESS' | 'SUBMITTED' | 'EXPIRED';
  score?: number | null;
  correctCount: number;
  wrongCount: number;
  startedAt: string;
  submittedAt?: string | null;
  questions: ExamQuestionItem[];
}

export interface ExamSummary {
  examId: number;
  subjectId: number;
  subjectName: string;
  title: string;
  difficulty?: Difficulty | null;
  totalQuestions: number;
  durationMinutes: number;
  status: 'IN_PROGRESS' | 'SUBMITTED' | 'EXPIRED';
  score?: number | null;
  correctCount: number;
  wrongCount: number;
  startedAt: string;
  submittedAt?: string | null;
}

export interface DashboardData {
  totalSubjects: number;
  totalMaterials: number;
  totalQuestions: number;
  totalExams: number;
  completedExams: number;
  averageScore: number;
  completionRate: number;
  progressHistory: {
    examId: number;
    title: string;
    subjectName: string;
    score: number;
    submittedAt: string;
  }[];
  weakTopics: {
    subjectId: number;
    subjectName: string;
    chapterId: number;
    chapterName: string;
    totalAnswered: number;
    correctAnswered: number;
    accuracyPercent: number;
  }[];
  recommendations: {
    subjectId: number;
    chapterId: number;
    topicName: string;
    advice: string;
    suggestedQuestionCount: number;
  }[];
}

export interface AdminDashboardData {
  totalUsers: number;
  activeUsers: number;
  lockedUsers: number;
  administratorCount: number;
  registrationsLast7Days: number;
  recentAuditLogs: AuditLog[];
}

export interface AuditLog {
  id: number;
  actorUserId: number | null;
  actorEmail: string;
  action: string;
  targetType: string;
  targetId: number | null;
  details: string | null;
  createdAt: string;
}
