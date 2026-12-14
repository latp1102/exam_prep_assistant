import assert from 'node:assert/strict';
import test from 'node:test';
import { selectStudyGuidance } from '../src/features/dashboard/utils/selectStudyGuidance.js';

const exam = (examId, status, wrongCount) => ({ examId, status, wrongCount });

test('study guidance prioritizes an unfinished exam and finds completed wrong answers', () => {
  const active = exam(1, 'IN_PROGRESS', 0);
  const review = exam(2, 'SUBMITTED', 3);

  assert.deepEqual(selectStudyGuidance([active, review]), {
    activeExam: active,
    reviewExam: review,
  });
});

test('study guidance does not offer a review for unanswered or correct-only exams', () => {
  assert.deepEqual(
    selectStudyGuidance([
      exam(1, 'IN_PROGRESS', 0),
      exam(2, 'SUBMITTED', 0),
    ]),
    { activeExam: exam(1, 'IN_PROGRESS', 0), reviewExam: null }
  );
});
