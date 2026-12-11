import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Sparkles } from 'lucide-react';
import { apiClient, extractErrorMessage } from '../../../services/apiClient';
import { AiExplainData, ApiResponse, ExamDetail, ExamQuestionItem } from '../../../types/api';
import { StatusBadge } from '../../../shared/components/StatusBadge';

export const ExamResultPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [exam, setExam] = useState<ExamDetail | null>(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);
  const [explanations, setExplanations] = useState<Record<number, AiExplainData>>({});
  const [loadingExplainId, setLoadingExplainId] = useState<number | null>(null);

  useEffect(() => {
    setLoading(true);
    setError('');
    apiClient
      .get<ApiResponse<ExamDetail>>(`/exams/${id}`)
      .then((res) => {
        const result = res.data.data;
        if (result.status === 'IN_PROGRESS') {
          navigate(`/exams/${id}/take`, { replace: true });
          return;
        }
        setExam(result);
      })
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  }, [id, navigate]);

  const handleExplain = async (q: ExamQuestionItem) => {
    const correctOpt = q.options.find((o) => o.isCorrect);
    const selectedOpt = q.options.find((o) => o.id === q.selectedOptionId);
    if (!correctOpt) return;

    setLoadingExplainId(q.questionId);
    setError('');
    try {
      const res = await apiClient.post<ApiResponse<AiExplainData>>('/ai/explain', {
        questionId: q.questionId,
        questionContent: q.content,
        options: q.options.map((o) => o.content),
        correctAnswer: correctOpt.content,
        selectedAnswer: selectedOpt?.content || null,
      });
      setExplanations((prev) => ({ ...prev, [q.questionId]: res.data.data }));
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoadingExplainId(null);
    }
  };

  if (loading) return <div className="p-8 text-center text-slate-500">Đang tải kết quả...</div>;
  if (error && !exam) {
    return <div className="rounded-lg bg-rose-50 border border-rose-200 p-4 text-sm text-rose-700">{error}</div>;
  }
  if (!exam) return <div className="p-8 text-center text-slate-500">Đang chuyển đến bài thi...</div>;

  return (
    <div className="space-y-6">
      <div className="bg-white rounded-xl border border-slate-200 p-6 flex flex-wrap items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2">
            <h1 className="text-2xl font-bold text-slate-900">{exam.title}</h1>
            <StatusBadge label={exam.status} />
          </div>
          <p className="text-sm text-slate-500 mt-1">
            Môn: {exam.subjectName} · Đúng {exam.correctCount}/{exam.totalQuestions} câu
          </p>
        </div>
        <div className="text-right">
          <p className="text-xs uppercase text-slate-500 font-medium">Điểm số</p>
          <p className="text-4xl font-bold text-indigo-600">{exam.score != null ? Number(exam.score).toFixed(2) : '—'}</p>
        </div>
      </div>

      {error && <div className="rounded-lg bg-rose-50 border border-rose-200 p-3 text-sm text-rose-700">{error}</div>}

      <div className="space-y-4">
        {exam.questions.map((q) => {
          const aiExp = explanations[q.questionId];
          return (
            <div key={q.questionId} className="bg-white rounded-xl border border-slate-200 p-5 space-y-3">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <p className="font-semibold text-slate-900">
                  Câu {q.questionOrder}: {q.content}
                </p>
                <span
                  className={`text-xs font-semibold px-2.5 py-1 rounded-full ${
                    q.isCorrect ? 'bg-emerald-100 text-emerald-700' : 'bg-rose-100 text-rose-700'
                  }`}
                >
                  {q.isCorrect ? 'Đúng' : q.isCorrect === false ? 'Sai' : 'Chưa chấm'}
                </span>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                {q.options.map((opt) => {
                  const isUserPick = q.selectedOptionId === opt.id;
                  const isTrue = Boolean(opt.isCorrect);
                  let cls = 'bg-slate-50 border-slate-200 text-slate-700';
                  if (isTrue) cls = 'bg-emerald-50 border-emerald-400 text-emerald-800 font-medium';
                  else if (isUserPick && !isTrue) cls = 'bg-rose-50 border-rose-400 text-rose-800';

                  return (
                    <div key={opt.id} className={`px-3 py-2 rounded-lg border text-xs ${cls}`}>
                      {isTrue ? '✓ ' : isUserPick ? '✗ ' : ''}
                      {opt.content}
                    </div>
                  );
                })}
              </div>

              {q.explanation && (
                <p className="text-xs text-slate-600 bg-slate-50 p-2.5 rounded-lg">
                  <strong>Giải thích sẵn có:</strong> {q.explanation}
                </p>
              )}

              <div>
                <button
                  onClick={() => handleExplain(q)}
                  disabled={loadingExplainId === q.questionId}
                  className="inline-flex items-center gap-1.5 text-xs font-medium px-3 py-1.5 rounded-lg bg-indigo-50 text-indigo-700 hover:bg-indigo-100"
                >
                  <Sparkles className="w-3.5 h-3.5" />
                  {loadingExplainId === q.questionId ? 'AI đang giải thích...' : 'AI Giải thích chi tiết'}
                </button>
              </div>

              {aiExp && (
                <div className="rounded-lg bg-indigo-50/60 border border-indigo-200 p-3.5 text-xs space-y-2">
                  <p className="text-slate-800">
                    <strong>Vì sao đúng:</strong> {aiExp.correctExplanation}
                  </p>
                  {aiExp.wrongExplanations.length > 0 && (
                    <div>
                      <strong>Các phương án khác sai vì:</strong>
                      <ul className="list-disc pl-4 mt-1 space-y-0.5 text-slate-700">
                        {aiExp.wrongExplanations.map((w, i) => (
                          <li key={i}>
                            <span className="font-medium">{w.option}:</span> {w.reason}
                          </li>
                        ))}
                      </ul>
                    </div>
                  )}
                  {aiExp.keyPoints.length > 0 && (
                    <p className="text-slate-700">
                      <strong>Ghi nhớ:</strong> {aiExp.keyPoints.join(' · ')}
                    </p>
                  )}
                  <p className="text-[11px] text-slate-500 italic">{aiExp.disclaimer}</p>
                </div>
              )}
            </div>
          );
        })}
      </div>

      <div className="flex gap-3">
        <Link to="/exams/history" className="px-4 py-2 rounded-lg border border-slate-300 text-sm bg-white">
          Xem lịch sử thi
        </Link>
        <Link to="/dashboard" className="px-4 py-2 rounded-lg bg-indigo-600 text-white text-sm">
          Về Dashboard
        </Link>
      </div>
    </div>
  );
};
