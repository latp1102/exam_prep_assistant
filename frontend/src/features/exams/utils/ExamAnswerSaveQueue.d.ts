export class ExamAnswerSaveQueue {
  enqueue(save: () => Promise<void>): Promise<void>;
  flush(): Promise<void>;
  runWhenSaved<T>(action: () => Promise<T>): Promise<T>;
}
