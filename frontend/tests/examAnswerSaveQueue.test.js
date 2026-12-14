import assert from 'node:assert/strict';
import test from 'node:test';
import { ExamAnswerSaveQueue } from '../src/features/exams/utils/ExamAnswerSaveQueue.js';

test('flush rejects after the latest answer save fails', async () => {
  const queue = new ExamAnswerSaveQueue();
  const saveError = new Error('answer was not saved');
  let submitted = false;

  await assert.rejects(queue.enqueue(() => Promise.reject(saveError)), saveError);
  await assert.rejects(queue.runWhenSaved(async () => {
    submitted = true;
  }), saveError);
  assert.equal(submitted, false);
});

test('a later successful answer save clears the failure before submit', async () => {
  const queue = new ExamAnswerSaveQueue();
  let submitted = false;

  await assert.rejects(queue.enqueue(() => Promise.reject(new Error('temporary failure'))));
  await queue.enqueue(() => Promise.resolve());

  await queue.runWhenSaved(async () => {
    submitted = true;
  });
  assert.equal(submitted, true);
});
