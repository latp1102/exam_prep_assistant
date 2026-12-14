import type { ExamSummary } from '../../../types/api';

export function selectStudyGuidance(exams: ExamSummary[]): {
  activeExam: ExamSummary | null;
  reviewExam: ExamSummary | null;
};
