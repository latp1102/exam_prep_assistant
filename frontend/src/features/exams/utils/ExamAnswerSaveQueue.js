export class ExamAnswerSaveQueue {
  constructor() {
    this.tail = Promise.resolve();
    this.lastError = null;
    this.hasError = false;
  }

  enqueue(save) {
    const request = this.tail.then(save);
    this.tail = request.then(
      () => {
        this.lastError = null;
        this.hasError = false;
      },
      (error) => {
        this.lastError = error;
        this.hasError = true;
      }
    );
    return request;
  }

  async flush() {
    await this.tail;
    if (this.hasError) {
      throw this.lastError;
    }
  }

  async runWhenSaved(action) {
    await this.flush();
    return action();
  }
}
