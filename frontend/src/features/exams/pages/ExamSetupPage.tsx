import React, { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { Play } from 'lucide-react';
import { apiClient, extractErrorMessage } from '../../../services/apiClient';
import { ApiResponse, Chapter, Difficulty, ExamDetail, PageResponse, Subject } from '../../../types/api';

export const ExamSetupPage: React.FC = () => {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  const [subjects, setSubjects] = useState<Subject[]>([]);
  const [chapters, setChapters] = useState<Chapter[]>([]);
  const [subjectId, setSubjectId] = useState<number | ''>(
    searchParams.get('subjectId') ? Number(searchParams.get('subjectId')) : ''
  );
  const [chapterId, setChapterId] = useState<number | ''>(
    searchParams.get('chapterId') ? Number(searchParams.get('chapterId')) : ''
  );
  const [title, setTitle] = useState(searchParams.get('title') || '');
  const [questionCount, setQuestionCount] = useState(10);
  const [difficulty, setDifficulty] = useState<Difficulty | ''>('');
  const [durationMinutes, setDurationMinutes] = useState(15);
  const [loadingSubjects, setLoadingSubjects] = useState(true);
  const [loadingChapters, setLoadingChapters] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    apiClient
      .get<ApiResponse<PageResponse<Subject>>>('/subjects', { params: { size: 100 } })
      .then((res) => setSubjects(res.data.data.items))
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoadingSubjects(false));
  }, []);

  useEffect(() => {
    if (!subjectId) {
      setChapters([]);
      setLoadingChapters(false);
      return;
    }
    setLoadingChapters(true);
    apiClient
      .get<ApiResponse<Chapter[]>>('/chapters', { params: { subjectId } })
      .then((res) => setChapters(res.data.data))
      .catch((err) => {
        setChapters([]);
        setError(extractErrorMessage(err));
      })
      .finally(() => setLoadingChapters(false));
  }, [subjectId]);

  const handleStart = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!subjectId) return;
    setError('');
    setLoading(true);
    try {
      const res = await apiClient.post<ApiResponse<ExamDetail>>('/exams', {
        subjectId: Number(subjectId),
        chapterId: chapterId ? Number(chapterId) : null,
        title: title || null,
        questionCount,
        difficulty: difficulty || null,
        durationMinutes,
      });
      navigate(`/exams/${res.data.data.examId}/take`);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-xl space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">Tạo bài thi thử</h1>
      {error && <div className="rounded-lg bg-rose-50 border border-rose-200 p-3 text-sm text-rose-700">{error}</div>}

      <form onSubmit={handleStart} className="bg-white rounded-xl border border-slate-200 p-6 space-y-4">
        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1">Môn học</label>
          <select
            required
            value={subjectId}
            onChange={(e) => {
              setSubjectId(e.target.value ? Number(e.target.value) : '');
              setChapterId('');
            }}
            className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white"
          >
            <option value="">{loadingSubjects ? 'Đang tải môn học...' : '-- Chọn môn học --'}</option>
            {subjects.map((s) => (
              <option key={s.id} value={s.id}>
                {s.name}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1">Chương (tùy chọn)</label>
          <select
            value={chapterId}
            onChange={(e) => setChapterId(e.target.value ? Number(e.target.value) : '')}
            disabled={!subjectId}
            className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white disabled:bg-slate-50"
          >
            <option value="">{loadingChapters ? 'Đang tải chương...' : 'Tất cả các chương'}</option>
            {chapters.map((c) => (
              <option key={c.id} value={c.id}>
                {c.name}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1">Tiêu đề bài thi (tùy chọn)</label>
          <input
            type="text"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="Ví dụ: Đề ôn tập giữa kỳ"
            className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
          />
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Số câu hỏi</label>
            <input
              type="number"
              min={1}
              max={100}
              value={questionCount}
              onChange={(e) => setQuestionCount(Number(e.target.value))}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Độ khó</label>
            <select
              value={difficulty}
              onChange={(e) => setDifficulty(e.target.value as Difficulty | '')}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white"
            >
              <option value="">Trộn tất cả</option>
              <option value="EASY">EASY</option>
              <option value="MEDIUM">MEDIUM</option>
              <option value="HARD">HARD</option>
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Thời gian (phút)</label>
            <input
              type="number"
              min={1}
              max={180}
              value={durationMinutes}
              onChange={(e) => setDurationMinutes(Number(e.target.value))}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
        </div>

        <button
          type="submit"
          disabled={loading || loadingSubjects || !subjects.length}
          className="w-full inline-flex items-center justify-center gap-2 rounded-lg bg-indigo-600 hover:bg-indigo-700 disabled:opacity-50 text-white py-2.5 text-sm font-medium"
        >
          <Play className="w-4 h-4" />
          {loading ? 'Đang tạo đề...' : 'Bắt đầu làm bài'}
        </button>
        {!loadingSubjects && !subjects.length && <p className="text-sm text-slate-500">Tạo môn học và ngân hàng câu hỏi trước khi bắt đầu thi.</p>}
      </form>
    </div>
  );
};
