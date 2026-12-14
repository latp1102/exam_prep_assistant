export function selectStudyGuidance(exams) {
  return {
    activeExam: exams.find((exam) => exam.status === 'IN_PROGRESS') || null,
    reviewExam: exams.find(
      (exam) => exam.status !== 'IN_PROGRESS' && exam.wrongCount > 0
    ) || null,
  };
}
