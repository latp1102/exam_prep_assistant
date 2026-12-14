import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  BookOpen,
  FileText,
  ClipboardCheck,
  Award,
  TrendingUp,
  AlertTriangle,
  Sparkles,
  RotateCcw,
} from 'lucide-react';
import {
  ResponsiveContainer,
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
} from 'recharts';
import { apiClient, extractErrorMessage } from '../../../services/apiClient';
import { ApiResponse, DashboardData, ExamSummary, PageResponse } from '../../../types/api';
import { selectStudyGuidance } from '../utils/selectStudyGuidance.js';

export const DashboardPage: React.FC = () => {
  const [data, setData] = useState<DashboardData | null>(null);
  const [recentExams, setRecentExams] = useState<ExamSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [historyLoading, setHistoryLoading] = useState(true);
  const [error, setError] = useState('');
  const [historyError, setHistoryError] = useState('');

  useEffect(() => {
    apiClient
      .get<ApiResponse<DashboardData>>('/analytics/dashboard')
      .then((res) => setData(res.data.data))
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));

    apiClient
      .get<ApiResponse<PageResponse<ExamSummary>>>('/exams/history', {
        params: { page: 0, size: 10 },
      })
      .then((res) => setRecentExams(res.data.data.items))
      .catch((err) => setHistoryError(extractErrorMessage(err)))
      .finally(() => setHistoryLoading(false));
  }, []);

  if (loading) {
    return <div className="p-8 text-center text-slate-500">Đang tải thống kê...</div>;
  }

  if (error) {
    return (
      <div className="rounded-xl bg-rose-50 border border-rose-200 p-4 text-rose-700 text-sm">
        {error}
      </div>
    );
  }

  const stats = [
    { label: 'Môn học', value: data?.totalSubjects ?? 0, icon: BookOpen, color: 'text-indigo-600 bg-indigo-50' },
    { label: 'Tài liệu', value: data?.totalMaterials ?? 0, icon: FileText, color: 'text-sky-600 bg-sky-50' },
    { label: 'Bài thi đã làm', value: data?.completedExams ?? 0, icon: ClipboardCheck, color: 'text-emerald-600 bg-emerald-50' },
    {
      label: 'Điểm trung bình',
      value: data?.averageScore != null ? Number(data.averageScore).toFixed(2) : '0.00',
      icon: Award,
      color: 'text-amber-600 bg-amber-50',
    },
  ];

  const chartData = (data?.progressHistory || []).map((p, idx) => ({
    name: `#${idx + 1} ${p.title.slice(0, 14)}`,
    score: Number(p.score),
    subject: p.subjectName,
  }));
  const { activeExam, reviewExam } = selectStudyGuidance(recentExams);

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Dashboard học tập</h1>
          <p className="text-sm text-slate-500">
            Tổng quan tiến độ ôn thi · Ngân hàng hiện có {data?.totalQuestions ?? 0} câu hỏi · Tỷ lệ hoàn thành {data?.completionRate ?? 0}%
          </p>
        </div>
        <div className="flex gap-2">
          <Link
            to="/ai-generator"
            className="inline-flex items-center gap-1.5 rounded-lg bg-indigo-600 hover:bg-indigo-700 text-white px-4 py-2 text-sm font-medium"
          >
            <Sparkles className="w-4 h-4" />
            Sinh câu hỏi AI
          </Link>
          <Link
            to="/exams/new"
            className="inline-flex items-center gap-1.5 rounded-lg bg-emerald-600 hover:bg-emerald-700 text-white px-4 py-2 text-sm font-medium"
          >
            <ClipboardCheck className="w-4 h-4" />
            Làm bài thi
          </Link>
        </div>
      </div>

      {/* Stat Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {stats.map((s) => {
          const Icon = s.icon;
          return (
            <div key={s.label} className="bg-white rounded-xl border border-slate-200 p-5 flex items-center gap-4">
              <div className={`p-3 rounded-xl ${s.color}`}>
                <Icon className="w-6 h-6" />
              </div>
              <div>
                <p className="text-xs font-medium text-slate-500 uppercase">{s.label}</p>
                <p className="text-2xl font-bold text-slate-900 mt-0.5">{s.value}</p>
              </div>
            </div>
          );
        })}
      </div>

      <section className="rounded-xl border border-slate-200 bg-white p-5">
        <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
          <div>
            <h2 className="text-base font-semibold text-slate-900">Tiếp tục học</h2>
            <p className="mt-1 text-sm text-slate-500">Tiếp tục bài thi còn dang dở hoặc xem lại câu trả lời chưa đúng.</p>
          </div>
          <Link to="/exams/history" className="text-sm font-medium text-indigo-600 hover:underline">
            Lịch sử thi
          </Link>
        </div>
        {historyLoading ? (
          <p className="text-sm text-slate-500">Đang tải bài thi gần đây...</p>
        ) : historyError ? (
          <p role="status" className="text-sm text-rose-700">Không thể tải lịch sử thi: {historyError}</p>
        ) : (
          <div className="grid grid-cols-1 gap-3 md:grid-cols-2">
            {activeExam && (
              <div className="rounded-lg border border-emerald-200 bg-emerald-50 p-4">
                <p className="text-xs font-semibold uppercase tracking-wide text-emerald-800">Bài thi đang làm</p>
                <p className="mt-1 font-semibold text-slate-900">{activeExam.title}</p>
                <p className="mt-1 text-sm text-slate-600">{activeExam.subjectName} · {activeExam.totalQuestions} câu</p>
                <Link
                  to={`/exams/${activeExam.examId}/take`}
                  className="mt-3 inline-flex items-center gap-1.5 rounded-lg bg-emerald-700 px-3 py-2 text-sm font-medium text-white hover:bg-emerald-800"
                >
                  <ClipboardCheck className="h-4 w-4" />
                  Tiếp tục bài thi
                </Link>
              </div>
            )}
            {reviewExam && (
              <div className="rounded-lg border border-amber-200 bg-amber-50 p-4">
                <p className="text-xs font-semibold uppercase tracking-wide text-amber-800">Ôn câu trả lời sai</p>
                <p className="mt-1 font-semibold text-slate-900">{reviewExam.title}</p>
                <p className="mt-1 text-sm text-slate-600">
                  {reviewExam.subjectName} · {reviewExam.wrongCount} câu sai
                </p>
                <Link
                  to={`/exams/${reviewExam.examId}/result`}
                  className="mt-3 inline-flex items-center gap-1.5 rounded-lg bg-amber-700 px-3 py-2 text-sm font-medium text-white hover:bg-amber-800"
                >
                  <RotateCcw className="h-4 w-4" />
                  Xem lại đáp án
                </Link>
              </div>
            )}
            {!activeExam && !reviewExam && (
              <div className="rounded-lg border border-slate-200 bg-slate-50 p-4">
                <p className="text-sm text-slate-600">Chưa có bài thi đang làm hoặc câu sai gần đây để ôn lại.</p>
                <Link to="/exams/new" className="mt-3 inline-block text-sm font-semibold text-indigo-600 hover:underline">
                  Tạo bài thi luyện tập →
                </Link>
              </div>
            )}
          </div>
        )}
      </section>

      {/* Progress Chart + Weak Topics */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 bg-white rounded-xl border border-slate-200 p-5">
          <div className="flex items-center gap-2 mb-4">
            <TrendingUp className="w-5 h-5 text-indigo-600" />
            <h2 className="text-base font-semibold text-slate-900">Biểu đồ tiến bộ điểm số</h2>
          </div>
          {chartData.length === 0 ? (
            <div className="h-64 flex items-center justify-center text-sm text-slate-400">
              Chưa có bài thi nào hoàn thành. Hãy tạo đề và làm bài thử đầu tiên!
            </div>
          ) : (
            <div className="h-64">
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={chartData}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                  <XAxis dataKey="name" tick={{ fontSize: 12 }} />
                  <YAxis domain={[0, 10]} tick={{ fontSize: 12 }} />
                  <Tooltip />
                  <Line type="monotone" dataKey="score" stroke="#4f46e5" strokeWidth={2.5} dot={{ r: 4 }} />
                </LineChart>
              </ResponsiveContainer>
            </div>
          )}
        </div>

        <div className="bg-white rounded-xl border border-slate-200 p-5">
          <div className="flex items-center gap-2 mb-4">
            <AlertTriangle className="w-5 h-5 text-amber-600" />
            <h2 className="text-base font-semibold text-slate-900">Chủ đề cần cải thiện</h2>
          </div>
          {!data?.weakTopics?.length ? (
            <p className="text-sm text-slate-400">
              Chưa phát hiện chủ đề yếu (cần ít nhất 2 câu trả lời/chương với tỷ lệ đúng &lt; 60%).
            </p>
          ) : (
            <div className="space-y-3">
              {data.weakTopics.map((w) => (
                <div key={w.chapterId} className="p-3 rounded-lg bg-amber-50 border border-amber-200">
                  <div className="flex justify-between items-center text-sm font-semibold text-slate-800">
                    <span>{w.chapterName}</span>
                    <span className="text-amber-700">{w.accuracyPercent}%</span>
                  </div>
                  <p className="text-xs text-slate-600 mt-0.5">
                    {w.subjectName} · Đúng {w.correctAnswered}/{w.totalAnswered} câu
                  </p>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Recommendations */}
      <div className="bg-white rounded-xl border border-slate-200 p-5">
        <h2 className="text-base font-semibold text-slate-900 mb-3">Gợi ý ôn tập tiếp theo</h2>
        {!data?.recommendations?.length ? (
          <p className="text-sm text-slate-500">
            Tiếp tục duy trì luyện tập đều đặn các môn học hiện có hoặc tải thêm tài liệu mới để AI tạo đề ôn tập.
          </p>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            {data.recommendations.map((rec) => (
              <div key={rec.chapterId} className="p-4 rounded-lg border border-indigo-100 bg-indigo-50/50">
                <p className="text-sm font-semibold text-indigo-900">{rec.topicName}</p>
                <p className="text-xs text-slate-700 mt-1">{rec.advice}</p>
                <Link
                  to={`/exams/new?subjectId=${rec.subjectId}&chapterId=${rec.chapterId}`}
                  className="inline-block mt-2 text-xs font-semibold text-indigo-600 hover:underline"
                >
                  Luyện ngay {rec.suggestedQuestionCount} câu →
                </Link>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};
