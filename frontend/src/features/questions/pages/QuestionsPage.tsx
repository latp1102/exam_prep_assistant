import React, { useEffect, useState } from 'react';
import { Plus, Trash2, Edit2, Search } from 'lucide-react';
import { apiClient, extractErrorMessage } from '../../../services/apiClient';
import { ApiResponse, Chapter, Difficulty, PageResponse, Question, Subject } from '../../../types/api';
import { StatusBadge } from '../../../shared/components/StatusBadge';

export const QuestionsPage: React.FC = () => {
  const [subjects, setSubjects] = useState<Subject[]>([]);
  const [chapters, setChapters] = useState<Chapter[]>([]);
  const [questions, setQuestions] = useState<Question[]>([]);
  const [filterSubject, setFilterSubject] = useState<string>('');
  const [filterChapter, setFilterChapter] = useState<string>('');
  const [filterChapters, setFilterChapters] = useState<Chapter[]>([]);
  const [filterDifficulty, setFilterDifficulty] = useState<string>('');
  const [keyword, setKeyword] = useState('');
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  // Modal / Form state
  const [showForm, setShowForm] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [subjectId, setSubjectId] = useState<number | ''>('');
  const [chapterId, setChapterId] = useState<number | ''>('');
  const [materialId, setMaterialId] = useState<number | null>(null);
  const [content, setContent] = useState('');
  const [explanation, setExplanation] = useState('');
  const [difficulty, setDifficulty] = useState<Difficulty>('MEDIUM');
  const [options, setOptions] = useState([
    { content: '', isCorrect: true },
    { content: '', isCorrect: false },
    { content: '', isCorrect: false },
    { content: '', isCorrect: false },
  ]);

  const loadQuestions = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await apiClient.get<ApiResponse<PageResponse<Question>>>('/questions', {
        params: {
          subjectId: filterSubject || undefined,
          chapterId: filterChapter || undefined,
          difficulty: filterDifficulty || undefined,
          q: keyword.trim() || undefined,
          size: 100,
        },
      });
      setQuestions(res.data.data.items);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    apiClient
      .get<ApiResponse<PageResponse<Subject>>>('/subjects', { params: { size: 100 } })
      .then((res) => setSubjects(res.data.data.items))
      .catch((err) => setError(extractErrorMessage(err)));
    loadQuestions();
  }, []);

  useEffect(() => {
    if (!filterSubject) {
      setFilterChapters([]);
      setFilterChapter('');
      return;
    }
    apiClient
      .get<ApiResponse<Chapter[]>>('/chapters', { params: { subjectId: filterSubject } })
      .then((res) => setFilterChapters(res.data.data))
      .catch((err) => {
        setFilterChapters([]);
        setError(extractErrorMessage(err));
      });
  }, [filterSubject]);

  useEffect(() => {
    if (!subjectId) {
      setChapters([]);
      return;
    }
    apiClient
      .get<ApiResponse<Chapter[]>>('/chapters', { params: { subjectId } })
      .then((res) => setChapters(res.data.data))
      .catch(() => setChapters([]));
  }, [subjectId]);

  const openCreate = () => {
    setEditingId(null);
    setSubjectId(subjects[0]?.id || '');
    setChapterId('');
    setMaterialId(null);
    setContent('');
    setExplanation('');
    setDifficulty('MEDIUM');
    setOptions([
      { content: '', isCorrect: true },
      { content: '', isCorrect: false },
      { content: '', isCorrect: false },
      { content: '', isCorrect: false },
    ]);
    setShowForm(true);
  };

  const openEdit = (q: Question) => {
    setEditingId(q.id);
    setSubjectId(q.subjectId);
    setChapterId(q.chapterId || '');
    setMaterialId(q.materialId ?? null);
    setContent(q.content);
    setExplanation(q.explanation || '');
    setDifficulty(q.difficulty);
    setOptions(q.options.map((o) => ({ content: o.content, isCorrect: o.isCorrect })));
    setShowForm(true);
  };

  const setCorrectIndex = (idx: number) => {
    setOptions(options.map((o, i) => ({ ...o, isCorrect: i === idx })));
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    if (options.some((option) => !option.content.trim())) {
      setError('Vui lòng nhập nội dung cho tất cả phương án.');
      return;
    }
    setSaving(true);
    try {
      const payload = {
        subjectId: Number(subjectId),
        chapterId: chapterId ? Number(chapterId) : null,
        materialId,
        content,
        explanation,
        difficulty,
        options,
      };
      if (editingId) {
        await apiClient.put(`/questions/${editingId}`, payload);
      } else {
        await apiClient.post('/questions', payload);
      }
      setShowForm(false);
      await loadQuestions();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Xóa câu hỏi này?')) return;
    setError('');
    try {
      await apiClient.delete(`/questions/${id}`);
      await loadQuestions();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-bold text-slate-900">Ngân hàng câu hỏi</h1>
        <button
          onClick={openCreate}
          disabled={!subjects.length}
          className="inline-flex items-center gap-1.5 rounded-lg bg-indigo-600 hover:bg-indigo-700 text-white px-4 py-2 text-sm font-medium"
        >
          <Plus className="w-4 h-4" />
          Thêm câu hỏi
        </button>
      </div>

      {error && (
        <div className="rounded-lg bg-rose-50 border border-rose-200 p-3 text-sm text-rose-700">{error}</div>
      )}

      {/* Filters */}
      <div className="bg-white rounded-xl border border-slate-200 p-4 flex flex-wrap gap-3">
        <select
          value={filterSubject}
          onChange={(e) => {
            setFilterSubject(e.target.value);
            setFilterChapter('');
          }}
          className="rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white"
        >
          <option value="">Tất cả môn học</option>
          {subjects.map((s) => (
            <option key={s.id} value={s.id}>
              {s.name}
            </option>
          ))}
        </select>
        <select
          value={filterChapter}
          onChange={(e) => setFilterChapter(e.target.value)}
          disabled={!filterSubject}
          className="rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white disabled:bg-slate-50"
        >
          <option value="">Tất cả chương</option>
          {filterChapters.map((chapter) => <option key={chapter.id} value={chapter.id}>{chapter.name}</option>)}
        </select>
        <select
          value={filterDifficulty}
          onChange={(e) => setFilterDifficulty(e.target.value)}
          className="rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white"
        >
          <option value="">Tất cả độ khó</option>
          <option value="EASY">EASY</option>
          <option value="MEDIUM">MEDIUM</option>
          <option value="HARD">HARD</option>
        </select>
        <div className="relative flex-1 min-w-[200px]">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
          <input
            type="text"
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
            placeholder="Tìm nội dung câu hỏi..."
            className="w-full pl-9 pr-3 py-2 rounded-lg border border-slate-300 text-sm"
          />
        </div>
        <button
          onClick={() => void loadQuestions()}
          disabled={loading}
          className="px-4 py-2 rounded-lg bg-slate-800 text-white text-sm font-medium"
        >
          Lọc
        </button>
      </div>

      {/* Create / Edit Modal */}
      {showForm && (
        <form onSubmit={handleSave} className="bg-white rounded-xl border-2 border-indigo-200 p-6 space-y-4">
          <h2 className="text-base font-semibold text-slate-900">
            {editingId ? 'Chỉnh sửa câu hỏi' : 'Tạo câu hỏi mới'}
          </h2>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
            <select
              required
              value={subjectId}
              onChange={(e) => setSubjectId(e.target.value ? Number(e.target.value) : '')}
              className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
            >
              <option value="">-- Chọn môn học --</option>
              {subjects.map((s) => (
                <option key={s.id} value={s.id}>
                  {s.name}
                </option>
              ))}
            </select>
            <select
              value={chapterId}
              onChange={(e) => setChapterId(e.target.value ? Number(e.target.value) : '')}
              className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
            >
              <option value="">-- Chương (tùy chọn) --</option>
              {chapters.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>
            <select
              value={difficulty}
              onChange={(e) => setDifficulty(e.target.value as Difficulty)}
              className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
            >
              <option value="EASY">EASY</option>
              <option value="MEDIUM">MEDIUM</option>
              <option value="HARD">HARD</option>
            </select>
          </div>
          <textarea
            required
            rows={2}
            value={content}
            onChange={(e) => setContent(e.target.value)}
            placeholder="Nội dung câu hỏi..."
            className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
          />
          <div className="space-y-2">
            <p className="text-xs font-medium text-slate-600">Phương án trả lời (chọn radio cho đáp án đúng):</p>
            {options.map((opt, idx) => (
              <div key={idx} className="flex items-center gap-2">
                <input
                  type="radio"
                  name="correctOption"
                  checked={opt.isCorrect}
                  onChange={() => setCorrectIndex(idx)}
                />
                <input
                  type="text"
                  required
                  value={opt.content}
                  onChange={(e) => {
                    const next = [...options];
                    next[idx] = { ...next[idx], content: e.target.value };
                    setOptions(next);
                  }}
                  placeholder={`Phương án ${idx + 1}`}
                  className="flex-1 rounded-lg border border-slate-300 px-3 py-1.5 text-sm"
                />
              </div>
            ))}
          </div>
          <input
            type="text"
            value={explanation}
            onChange={(e) => setExplanation(e.target.value)}
            placeholder="Giải thích đáp án (tùy chọn)"
            className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
          />
          <div className="flex gap-2">
            <button type="submit" disabled={saving} className="rounded-lg bg-indigo-600 disabled:opacity-50 text-white px-4 py-2 text-sm font-medium">
            {saving ? 'Đang lưu...' : 'Lưu câu hỏi'}
            </button>
            <button
              type="button"
              onClick={() => setShowForm(false)}
              className="rounded-lg border border-slate-300 px-4 py-2 text-sm"
            >
              Hủy
            </button>
          </div>
        </form>
      )}

      {/* List */}
      <div className="space-y-3">
        {loading ? (
          <div className="bg-white rounded-xl border border-slate-200 p-8 text-center text-sm text-slate-500">Đang tải câu hỏi...</div>
        ) : questions.length === 0 ? (
          <div className="bg-white rounded-xl border border-slate-200 p-8 text-center text-sm text-slate-400">
            Không tìm thấy câu hỏi phù hợp. Hãy tạo câu hỏi hoặc thay đổi bộ lọc.
          </div>
        ) : (
          questions.map((q) => (
            <div key={q.id} className="bg-white rounded-xl border border-slate-200 p-5">
              <div className="flex items-start justify-between gap-4">
                <div className="space-y-1">
                  <div className="flex flex-wrap items-center gap-2">
                    <StatusBadge label={q.difficulty} />
                    <StatusBadge label={q.source} />
                    <span className="text-xs text-slate-500">
                      {q.subjectName} {q.chapterName ? `· ${q.chapterName}` : ''}
                    </span>
                  </div>
                  <p className="font-medium text-slate-900 pt-1">{q.content}</p>
                </div>
                <div className="flex gap-1 shrink-0">
                  <button onClick={() => openEdit(q)} className="p-1.5 rounded-lg text-slate-500 hover:bg-slate-100">
                    <Edit2 className="w-4 h-4" />
                  </button>
                  <button onClick={() => handleDelete(q.id)} className="p-1.5 rounded-lg text-rose-500 hover:bg-rose-50">
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              </div>
              <div className="mt-3 grid grid-cols-1 sm:grid-cols-2 gap-2">
                {q.options.map((o, idx) => (
                  <div
                    key={idx}
                    className={`px-3 py-1.5 rounded-lg text-xs border ${
                      o.isCorrect
                        ? 'bg-emerald-50 border-emerald-300 text-emerald-800 font-medium'
                        : 'bg-slate-50 border-slate-200 text-slate-600'
                    }`}
                  >
                    {o.isCorrect ? '✓ ' : ''}
                    {o.content}
                  </div>
                ))}
              </div>
              {q.explanation && <p className="mt-2 text-xs text-slate-500">Giải thích: {q.explanation}</p>}
            </div>
          ))
        )}
      </div>
    </div>
  );
};
