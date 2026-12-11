import React, { useEffect, useRef, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { Clock, Flag, Send } from 'lucide-react';
import { apiClient, extractErrorMessage } from '../../../services/apiClient';
import { ApiResponse, ExamDetail } from '../../../types/api';

export const ExamTakePage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const [exam, setExam] = useState<ExamDetail | null>(null);
  const [currentIdx, setCurrentIdx] = useState(0);
  const [secondsLeft, setSecondsLeft] = useState(0);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const examRef = useRef<ExamDetail | null>(null);
  const saveQueue = useRef<Promise<void>>(Promise.resolve());
  const submittingRef = useRef(false);
  const deadlineRef = useRef<number | null>(null);

  useEffect(() => {
    apiClient
      .get<ApiResponse<ExamDetail>>(`/exams/${id}`)
      .then((res) => {
        const data = res.data.data;
        if (data.status !== 'IN_PROGRESS') {
          navigate(`/exams/${id}/result`, { replace: true });
          return;
        }
        examRef.current = data;
        setExam(data);
        setSecondsLeft(data.remainingSeconds);
        deadlineRef.current = Date.now() + data.remainingSeconds * 1000;
      })
      .catch((err) => setError(extractErrorMessage(err)));
  }, [id, navigate]);

  useEffect(() => {
    if (!exam || exam.status !== 'IN_PROGRESS') return;
    const timer = setInterval(() => {
      const deadline = deadlineRef.current;
      if (deadline === null) return;
      const remaining = Math.max(0, Math.ceil((deadline - Date.now()) / 1000));
      setSecondsLeft(remaining);
      if (remaining === 0) {
        clearInterval(timer);
        void handleSubmit(true);
      }
    }, 1000);
    return () => clearInterval(timer);
  }, [exam?.examId]);

  const handleSaveAnswer = async (questionId: number, selectedOptionId?: number | null, flagged?: boolean) => {
    const currentExam = examRef.current;
    if (!currentExam || submittingRef.current) return;
    const updatedExam = {
      ...currentExam,
      questions: currentExam.questions.map((question) => question.questionId === questionId
        ? {
            ...question,
            ...(selectedOptionId !== undefined ? { selectedOptionId } : {}),
            ...(flagged !== undefined ? { flagged } : {}),
          }
        : question),
    };
    examRef.current = updatedExam;
    setExam(updatedExam);
    setError('');

    const request = saveQueue.current.then(async () => {
      await apiClient.put<ApiResponse<ExamDetail>>(`/exams/${currentExam.examId}/answers`, {
        questionId,
        selectedOptionId: selectedOptionId !== undefined ? selectedOptionId : undefined,
        flagged: flagged !== undefined ? flagged : undefined,
      });
    });
    saveQueue.current = request.catch(async (err) => {
      setError(extractErrorMessage(err));
      try {
        const res = await apiClient.get<ApiResponse<ExamDetail>>(`/exams/${currentExam.examId}`);
        examRef.current = res.data.data;
        setExam(res.data.data);
      } catch (refreshError) {
        setError(extractErrorMessage(refreshError));
      }
    });
    try {
      await saveQueue.current;
    } catch {
      // The queue handles and displays save failures.
    }
  };

  const handleSubmit = async (auto = false) => {
    const currentExam = examRef.current;
    if (!currentExam || submittingRef.current) return;
    if (!auto && !window.confirm('Bạn có chắc muốn nộp bài thi? Sau khi nộp sẽ không thể chỉnh sửa.')) return;
    submittingRef.current = true;
    setSubmitting(true);
    try {
      await saveQueue.current;
      await apiClient.post(`/exams/${currentExam.examId}/submit`);
      navigate(`/exams/${currentExam.examId}/result`, { replace: true });
    } catch (err) {
      setError(extractErrorMessage(err));
      submittingRef.current = false;
      setSubmitting(false);
    }
  };

  if (!exam) return error
    ? <div role="alert" className="rounded-lg bg-rose-50 border border-rose-200 p-4 text-sm text-rose-700">{error}</div>
    : <div className="p-8 text-center text-slate-500">Đang tải đề thi...</div>;

  if (!exam.questions.length) {
    return <div className="rounded-lg bg-amber-50 border border-amber-200 p-4 text-sm text-amber-800">Đề thi không có câu hỏi để hiển thị. Hãy xem lịch sử hoặc liên hệ hỗ trợ.</div>;
  }
  const q = exam.questions[currentIdx];
  const mins = Math.floor(secondsLeft / 60);
  const secs = secondsLeft % 60;

  return (
    <div className="space-y-6">
      <div className="bg-white rounded-xl border border-slate-200 p-4 flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-lg font-bold text-slate-900">{exam.title}</h1>
          <p className="text-xs text-slate-500">
            {exam.subjectName} · Câu {currentIdx + 1} / {exam.totalQuestions}
          </p>
        </div>
        <div className="flex items-center gap-3">
          <div className="inline-flex items-center gap-1.5 rounded-lg bg-amber-50 border border-amber-200 px-3 py-1.5 text-sm font-semibold text-amber-800">
            <Clock className="w-4 h-4" />
            {String(mins).padStart(2, '0')}:{String(secs).padStart(2, '0')}
          </div>
          <button
            onClick={() => handleSubmit(false)}
            disabled={submitting}
            className="inline-flex items-center gap-1.5 rounded-lg bg-emerald-600 hover:bg-emerald-700 text-white px-4 py-2 text-sm font-medium"
          >
            <Send className="w-4 h-4" />
            Nộp bài
          </button>
        </div>
      </div>
      {error && <div role="alert" className="rounded-lg bg-rose-50 border border-rose-200 p-3 text-sm text-rose-700">{error}</div>}

      <div className="grid grid-cols-1 lg:grid-cols-4 gap-6">
        <div className="lg:col-span-3 bg-white rounded-xl border border-slate-200 p-6 space-y-5">
          <div className="flex items-start justify-between gap-3">
            <p className="text-base font-semibold text-slate-900">
              Câu {q.questionOrder}: {q.content}
            </p>
            <button
              onClick={() => void handleSaveAnswer(q.questionId, q.selectedOptionId, !q.flagged)}
              className={`inline-flex items-center gap-1 px-2.5 py-1 rounded-lg text-xs font-medium border ${
                q.flagged
                  ? 'bg-amber-100 border-amber-300 text-amber-800'
                  : 'border-slate-300 text-slate-600 hover:bg-slate-50'
              }`}
            >
              <Flag className="w-3.5 h-3.5" />
              {q.flagged ? 'Đã đánh dấu' : 'Xem lại'}
            </button>
          </div>

          <div className="space-y-2.5">
            {q.options.map((opt) => {
              const selected = q.selectedOptionId === opt.id;
              return (
                <button
                  key={opt.id}
                  onClick={() => void handleSaveAnswer(q.questionId, opt.id, q.flagged)}
                  className={`w-full text-left p-3.5 rounded-xl border text-sm transition ${
                    selected
                      ? 'border-indigo-500 bg-indigo-50 text-indigo-900 font-medium'
                      : 'border-slate-200 hover:bg-slate-50 text-slate-700'
                  }`}
                >
                  {opt.content}
                </button>
              );
            })}
          </div>

          <div className="flex justify-between pt-4 border-t border-slate-100">
            <button
              disabled={currentIdx === 0}
              onClick={() => setCurrentIdx((i) => Math.max(0, i - 1))}
              className="px-4 py-2 rounded-lg border border-slate-300 text-sm disabled:opacity-40"
            >
              ← Câu trước
            </button>
            <button
              disabled={currentIdx === exam.questions.length - 1}
              onClick={() => setCurrentIdx((i) => Math.min(exam.questions.length - 1, i + 1))}
              className="px-4 py-2 rounded-lg bg-slate-800 text-white text-sm disabled:opacity-40"
            >
              Câu tiếp →
            </button>
          </div>
        </div>

        <div className="bg-white rounded-xl border border-slate-200 p-4 h-fit">
          <h2 className="text-sm font-semibold text-slate-800 mb-3">Danh sách câu hỏi</h2>
          <div className="grid grid-cols-5 gap-2">
            {exam.questions.map((item, idx) => {
              const active = idx === currentIdx;
              const answered = item.selectedOptionId != null;
              return (
                <button
                  key={item.questionId}
                  onClick={() => setCurrentIdx(idx)}
                  className={`relative h-9 rounded-lg text-xs font-semibold border ${
                    active
                      ? 'ring-2 ring-indigo-500 border-indigo-600'
                      : answered
                      ? 'bg-indigo-600 text-white border-indigo-600'
                      : 'bg-slate-50 text-slate-700 border-slate-200'
                  }`}
                >
                  {item.questionOrder}
                  {item.flagged && (
                    <span className="absolute -top-1 -right-1 w-2.5 h-2.5 rounded-full bg-amber-400" />
                  )}
                </button>
              );
            })}
          </div>
        </div>
      </div>
    </div>
  );
};
