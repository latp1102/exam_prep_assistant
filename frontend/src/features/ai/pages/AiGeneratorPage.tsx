import React, { useEffect, useState } from 'react';
import { Sparkles, CheckCircle2 } from 'lucide-react';
import { apiClient, extractErrorMessage } from '../../../services/apiClient';
import {
  AiPreviewData,
  ApiResponse,
  Chapter,
  Difficulty,
  Material,
  PageResponse,
  PreviewQuestion,
  Subject,
} from '../../../types/api';
import { StatusBadge } from '../../../shared/components/StatusBadge';

interface ReviewItem extends PreviewQuestion {
  selected: boolean;
}

export const AiGeneratorPage: React.FC = () => {
  const [subjects, setSubjects] = useState<Subject[]>([]);
  const [chapters, setChapters] = useState<Chapter[]>([]);
  const [materials, setMaterials] = useState<Material[]>([]);

  const [subjectId, setSubjectId] = useState<number | ''>('');
  const [materialId, setMaterialId] = useState<number | ''>('');
  const [chapterId, setChapterId] = useState<number | ''>('');
  const [questionCount, setQuestionCount] = useState(5);
  const [difficulty, setDifficulty] = useState<'EASY' | 'MEDIUM' | 'HARD' | 'MIXED'>('MEDIUM');

  const [generating, setGenerating] = useState(false);
  const [saving, setSaving] = useState(false);
  const [loadingOptions, setLoadingOptions] = useState(true);
  const [error, setError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');
  const [warnings, setWarnings] = useState<string[]>([]);
  const [items, setItems] = useState<ReviewItem[]>([]);

  useEffect(() => {
    apiClient
      .get<ApiResponse<PageResponse<Subject>>>('/subjects', { params: { size: 100 } })
      .then((res) => setSubjects(res.data.data.items))
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoadingOptions(false));
  }, []);

  useEffect(() => {
    if (!subjectId) {
      setChapters([]);
      setMaterials([]);
      return;
    }
    apiClient
      .get<ApiResponse<Chapter[]>>('/chapters', { params: { subjectId } })
      .then((res) => setChapters(res.data.data))
      .catch((err) => {
        setChapters([]);
        setError(extractErrorMessage(err));
      });
    apiClient
      .get<ApiResponse<PageResponse<Material>>>('/materials', {
        params: { subjectId, status: 'READY', size: 100 },
      })
      .then((res) => setMaterials(res.data.data.items))
      .catch((err) => {
        setMaterials([]);
        setError(extractErrorMessage(err));
      });
  }, [subjectId]);

  const handleGenerate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!subjectId || !materialId) return;
    setError('');
    setSuccessMsg('');
    setItems([]);
    setWarnings([]);
    setGenerating(true);
    try {
      const res = await apiClient.post<ApiResponse<AiPreviewData>>('/ai/questions/generate', {
        subjectId: Number(subjectId),
        materialId: Number(materialId),
        chapterId: chapterId ? Number(chapterId) : null,
        questionCount,
        difficulty,
      });
      setWarnings(res.data.data.validationWarnings || []);
      setItems(res.data.data.preview.map((q) => ({ ...q, selected: true })));
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setGenerating(false);
    }
  };

  const handleApprove = async () => {
    const selectedItems = items.filter((i) => i.selected);
    if (selectedItems.length === 0) {
      setError('Vui lòng chọn ít nhất 1 câu hỏi để lưu');
      return;
    }
    if (selectedItems.some((item) => !item.content.trim() || item.options.length < 2 || item.options.some((option) => !option.content.trim()) || item.options.filter((option) => option.isCorrect).length !== 1)) {
      setError('Mỗi câu được duyệt cần nội dung, ít nhất hai phương án không rỗng và đúng một đáp án đúng.');
      return;
    }
    setError('');
    setSaving(true);
    try {
      const res = await apiClient.post<ApiResponse<{ savedCount: number }>>('/ai/questions/approve', {
        subjectId: Number(subjectId),
        materialId: Number(materialId),
        chapterId: chapterId ? Number(chapterId) : null,
        questions: selectedItems.map(({ content, explanation, difficulty: diff, options }) => ({
          content,
          explanation,
          difficulty: diff,
          options,
        })),
      });
      setSuccessMsg(`Đã lưu thành công ${res.data.data.savedCount} câu hỏi vào ngân hàng câu hỏi!`);
      setItems([]);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">AI Sinh câu hỏi từ tài liệu</h1>
        <p className="text-sm text-slate-500">
          AI tạo câu hỏi ở chế độ xem trước. Bạn kiểm tra, chỉnh sửa và duyệt trước khi lưu vào ngân hàng.
        </p>
      </div>

      {error && <div className="rounded-lg bg-rose-50 border border-rose-200 p-3 text-sm text-rose-700">{error}</div>}
      {successMsg && (
        <div className="rounded-lg bg-emerald-50 border border-emerald-200 p-3 text-sm text-emerald-700">
          {successMsg}
        </div>
      )}

      <form onSubmit={handleGenerate} className="bg-white rounded-xl border border-slate-200 p-5 space-y-4">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
          <select
            required
            value={subjectId}
            onChange={(e) => {
              setSubjectId(e.target.value ? Number(e.target.value) : '');
              setMaterialId('');
              setChapterId('');
            }}
            className="rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white"
          >
            <option value="">{loadingOptions ? 'Đang tải môn học...' : '-- Chọn môn học --'}</option>
            {subjects.map((s) => (
              <option key={s.id} value={s.id}>
                {s.name}
              </option>
            ))}
          </select>

          <select
            required
            value={materialId}
            onChange={(e) => setMaterialId(e.target.value ? Number(e.target.value) : '')}
            disabled={!subjectId}
            className="rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white disabled:bg-slate-50"
          >
            <option value="">-- Chọn tài liệu READY --</option>
            {materials.map((m) => (
              <option key={m.id} value={m.id}>
                {m.originalFilename}
              </option>
            ))}
          </select>

          <select
            value={chapterId}
            onChange={(e) => setChapterId(e.target.value ? Number(e.target.value) : '')}
            disabled={!subjectId}
            className="rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white disabled:bg-slate-50"
          >
            <option value="">-- Gắn chương (tùy chọn) --</option>
            {chapters.map((c) => (
              <option key={c.id} value={c.id}>
                {c.name}
              </option>
            ))}
          </select>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-3 gap-3 items-center">
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Số câu hỏi (1–20)</label>
            <input
              type="number"
              min={1}
              max={20}
              value={questionCount}
              onChange={(e) => setQuestionCount(Number(e.target.value))}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Độ khó</label>
            <select
              value={difficulty}
              onChange={(e) => setDifficulty(e.target.value as 'EASY' | 'MEDIUM' | 'HARD' | 'MIXED')}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white"
            >
              <option value="EASY">EASY</option>
              <option value="MEDIUM">MEDIUM</option>
              <option value="HARD">HARD</option>
              <option value="MIXED">MIXED (Trộn)</option>
            </select>
          </div>
          <div className="pt-5">
            <button
              type="submit"
              disabled={generating || loadingOptions || !subjects.length || !materials.length}
              className="w-full inline-flex items-center justify-center gap-2 rounded-lg bg-indigo-600 hover:bg-indigo-700 disabled:opacity-50 text-white px-4 py-2 text-sm font-medium"
            >
              <Sparkles className="w-4 h-4" />
              {generating ? 'AI đang sinh câu hỏi...' : 'Sinh câu hỏi xem trước'}
            </button>
          </div>
        </div>
      </form>

      {warnings.length > 0 && (
        <div className="rounded-lg bg-amber-50 border border-amber-200 p-3 text-xs text-amber-800 space-y-1">
          {warnings.map((w, i) => (
            <p key={i}>• {w}</p>
          ))}
        </div>
      )}

      {!loadingOptions && !subjects.length && <p className="rounded-lg bg-amber-50 border border-amber-200 p-3 text-sm text-amber-800">Bạn cần tạo môn học trước khi sinh câu hỏi.</p>}
      {subjectId && !materials.length && <p className="rounded-lg bg-amber-50 border border-amber-200 p-3 text-sm text-amber-800">Môn học này chưa có tài liệu READY. Tải tài liệu và chờ xử lý hoàn tất trước khi sinh câu hỏi.</p>}
      {items.length > 0 && (
        <div className="space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-3 bg-indigo-50 border border-indigo-200 rounded-xl p-4">
            <p className="text-sm font-medium text-indigo-900">
              Xem trước {items.length} câu hỏi · Đã chọn {items.filter((i) => i.selected).length} câu để lưu
            </p>
            <button
              onClick={handleApprove}
              disabled={saving}
              className="inline-flex items-center gap-2 rounded-lg bg-emerald-600 hover:bg-emerald-700 disabled:opacity-50 text-white px-4 py-2 text-sm font-medium"
            >
              <CheckCircle2 className="w-4 h-4" />
              {saving ? 'Đang lưu...' : 'Duyệt & Lưu vào ngân hàng'}
            </button>
          </div>

          {items.map((q, qIdx) => (
            <div key={qIdx} className="bg-white rounded-xl border border-slate-200 p-5 space-y-3">
              <div className="flex items-center justify-between gap-2">
                <label className="inline-flex items-center gap-2 text-sm font-semibold text-slate-800 cursor-pointer">
                  <input
                    type="checkbox"
                    checked={q.selected}
                    onChange={(e) => {
                      const next = [...items];
                      next[qIdx] = { ...next[qIdx], selected: e.target.checked };
                      setItems(next);
                    }}
                  />
                  Câu #{qIdx + 1}
                </label>
                <div className="flex items-center gap-2">
                  <StatusBadge label={q.difficulty} />
                  <select
                    value={q.difficulty}
                    onChange={(e) => {
                      const next = [...items];
                      next[qIdx] = { ...next[qIdx], difficulty: e.target.value as Difficulty };
                      setItems(next);
                    }}
                    className="rounded border border-slate-300 text-xs px-2 py-1"
                  >
                    <option value="EASY">EASY</option>
                    <option value="MEDIUM">MEDIUM</option>
                    <option value="HARD">HARD</option>
                  </select>
                </div>
              </div>

              <textarea
                rows={2}
                value={q.content}
                onChange={(e) => {
                  const next = [...items];
                  next[qIdx] = { ...next[qIdx], content: e.target.value };
                  setItems(next);
                }}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
              />

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                {q.options.map((opt, oIdx) => (
                  <div key={oIdx} className="flex items-center gap-2">
                    <input
                      type="radio"
                      name={`ai-correct-${qIdx}`}
                      checked={opt.isCorrect}
                      onChange={() => {
                        const next = [...items];
                        next[qIdx] = {
                          ...next[qIdx],
                          options: next[qIdx].options.map((o, idx) => ({ ...o, isCorrect: idx === oIdx })),
                        };
                        setItems(next);
                      }}
                    />
                    <input
                      type="text"
                      value={opt.content}
                      onChange={(e) => {
                        const next = [...items];
                        const opts = [...next[qIdx].options];
                        opts[oIdx] = { ...opts[oIdx], content: e.target.value };
                        next[qIdx] = { ...next[qIdx], options: opts };
                        setItems(next);
                      }}
                      className={`flex-1 rounded-lg border px-2.5 py-1.5 text-xs ${
                        opt.isCorrect ? 'border-emerald-400 bg-emerald-50' : 'border-slate-300'
                      }`}
                    />
                  </div>
                ))}
              </div>

              <input
                type="text"
                value={q.explanation}
                onChange={(e) => {
                  const next = [...items];
                  next[qIdx] = { ...next[qIdx], explanation: e.target.value };
                  setItems(next);
                }}
                placeholder="Giải thích đáp án"
                className="w-full rounded-lg border border-slate-200 bg-slate-50 px-3 py-1.5 text-xs"
              />
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
