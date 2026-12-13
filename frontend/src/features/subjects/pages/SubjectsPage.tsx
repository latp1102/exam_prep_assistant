import React, { useEffect, useState } from 'react';
import { Plus, Trash2, Edit2, FolderOpen, Search, X, BookOpen } from 'lucide-react';
import { apiClient, extractErrorMessage } from '../../../services/apiClient';
import { ApiResponse, Chapter, Lesson, PageResponse, Subject } from '../../../types/api';

export const SubjectsPage: React.FC = () => {
  const [subjects, setSubjects] = useState<Subject[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Subject form
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [editingId, setEditingId] = useState<number | null>(null);

  // Selected subject chapters
  const [selectedSubject, setSelectedSubject] = useState<Subject | null>(null);
  const [chapters, setChapters] = useState<Chapter[]>([]);
  const [lessonsByChapter, setLessonsByChapter] = useState<Record<number, Lesson[]>>({});
  const [expandedChapterId, setExpandedChapterId] = useState<number | null>(null);
  const [lessonsLoadingId, setLessonsLoadingId] = useState<number | null>(null);
  const [chName, setChName] = useState('');
  const [chOrder, setChOrder] = useState(1);
  const [chapterEditingId, setChapterEditingId] = useState<number | null>(null);
  const [chaptersLoading, setChaptersLoading] = useState(false);
  const [saving, setSaving] = useState(false);

  const fetchSubjects = async (q = search, targetPage = page) => {
    setLoading(true);
    setError('');
    try {
      const res = await apiClient.get<ApiResponse<PageResponse<Subject>>>('/subjects', {
        params: { q: q || undefined, page: targetPage, size: 20 },
      });
      setSubjects(res.data.data.items);
      setPage(res.data.data.page);
      setTotalPages(res.data.data.totalPages);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchSubjects();
  }, []);

  const handleSaveSubject = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setSaving(true);
    try {
      if (editingId) {
        await apiClient.put(`/subjects/${editingId}`, { name, description });
      } else {
        await apiClient.post('/subjects', { name, description });
      }
      setName('');
      setDescription('');
      setEditingId(null);
      await fetchSubjects();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleDeleteSubject = async (id: number) => {
    if (!window.confirm('Xóa môn học này? Máy chủ sẽ áp dụng chính sách xóa dữ liệu liên quan và từ chối nếu không thể xóa an toàn.')) return;
    try {
      await apiClient.delete(`/subjects/${id}`);
      if (selectedSubject?.id === id) {
        setSelectedSubject(null);
        setChapters([]);
      }
      await fetchSubjects();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const loadChapters = async (sub: Subject) => {
    setSelectedSubject(sub);
    setExpandedChapterId(null);
    setChaptersLoading(true);
    setError('');
    try {
      const res = await apiClient.get<ApiResponse<Chapter[]>>('/chapters', {
        params: { subjectId: sub.id },
      });
      setChapters(res.data.data);
      setChOrder(res.data.data.length + 1);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setChaptersLoading(false);
    }
  };

  const toggleLessons = async (chapterId: number) => {
    if (expandedChapterId === chapterId) {
      setExpandedChapterId(null);
      return;
    }

    setExpandedChapterId(chapterId);
    if (lessonsByChapter[chapterId]) return;

    setLessonsLoadingId(chapterId);
    setError('');
    try {
      const res = await apiClient.get<ApiResponse<Lesson[]>>('/lessons', {
        params: { chapterId },
      });
      setLessonsByChapter((current) => ({ ...current, [chapterId]: res.data.data }));
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLessonsLoadingId(null);
    }
  };

  const handleAddChapter = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedSubject) return;
    setError('');
    setSaving(true);
    try {
      const payload = { subjectId: selectedSubject.id, name: chName, orderIndex: chOrder };
      if (chapterEditingId) await apiClient.put(`/chapters/${chapterEditingId}`, payload);
      else await apiClient.post('/chapters', payload);
      setChName('');
      setChapterEditingId(null);
      await loadChapters(selectedSubject);
      await fetchSubjects();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleDeleteChapter = async (chapterId: number) => {
    if (!selectedSubject || !window.confirm('Xóa chương này?')) return;
    try {
      await apiClient.delete(`/chapters/${chapterId}`);
      if (chapterEditingId === chapterId) {
        setChapterEditingId(null);
        setChName('');
      }
      await loadChapters(selectedSubject);
      await fetchSubjects();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-bold text-slate-900">Môn học & Chương học</h1>
        <form
          onSubmit={(e) => {
            e.preventDefault();
            fetchSubjects(search, 0);
          }}
          className="flex gap-2"
        >
          <div className="relative">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
            <input
              type="text"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Tìm môn học..."
              className="pl-9 pr-3 py-2 rounded-lg border border-slate-300 text-sm bg-white"
            />
          </div>
          <button type="submit" className="px-3 py-2 rounded-lg bg-slate-800 text-white text-sm">
            Tìm
          </button>
        </form>
      </div>

      {error && (
        <div className="rounded-lg bg-rose-50 border border-rose-200 p-3 text-sm text-rose-700">{error}</div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Subject Form & List */}
        <div className="lg:col-span-2 space-y-4">
          <form onSubmit={handleSaveSubject} className="bg-white rounded-xl border border-slate-200 p-5 space-y-3">
            <h2 className="text-sm font-semibold text-slate-800">
              {editingId ? 'Chỉnh sửa môn học' : 'Thêm môn học mới'}
            </h2>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <input
                type="text"
                required
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="Tên môn học (vd: Mạng máy tính)"
                className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
              />
              <input
                type="text"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                placeholder="Mô tả ngắn (tùy chọn)"
                className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
              />
            </div>
            <div className="flex gap-2">
              <button
                type="submit"
                disabled={saving}
                className="inline-flex items-center gap-1.5 rounded-lg bg-indigo-600 hover:bg-indigo-700 text-white px-4 py-2 text-sm font-medium"
              >
                <Plus className="w-4 h-4" />
                {saving ? 'Đang lưu...' : editingId ? 'Cập nhật' : 'Tạo môn học'}
              </button>
              {editingId && (
                <button
                  type="button"
                  onClick={() => {
                    setEditingId(null);
                    setName('');
                    setDescription('');
                  }}
                  className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
                >
                  Hủy
                </button>
              )}
            </div>
          </form>

          <div className="bg-white rounded-xl border border-slate-200 divide-y divide-slate-100">
            {loading ? (
              <div className="p-6 text-center text-sm text-slate-500">Đang tải...</div>
            ) : subjects.length === 0 ? (
              <div className="p-6 text-center text-sm text-slate-400">Chưa có môn học nào.</div>
            ) : (
              subjects.map((sub) => (
                <div
                  key={sub.id}
                  className={`p-4 flex items-center justify-between gap-4 hover:bg-slate-50 ${
                    selectedSubject?.id === sub.id ? 'bg-indigo-50/50' : ''
                  }`}
                >
                  <div className="min-w-0">
                    <p className="font-semibold text-slate-900 truncate">{sub.name}</p>
                    {sub.description && <p className="text-xs text-slate-500 truncate">{sub.description}</p>}
                    <p className="text-xs text-slate-400 mt-1">
                      {sub.chapterCount} chương · {sub.materialCount} tài liệu
                    </p>
                  </div>
                  <div className="flex items-center gap-1.5 shrink-0">
                    <button
                      onClick={() => loadChapters(sub)}
                      className="inline-flex items-center gap-1 px-2.5 py-1.5 rounded-lg text-xs font-medium bg-indigo-50 text-indigo-700 hover:bg-indigo-100"
                    >
                      <FolderOpen className="w-3.5 h-3.5" />
                      Chương
                    </button>
                    <button
                      onClick={() => {
                        setEditingId(sub.id);
                        setName(sub.name);
                        setDescription(sub.description || '');
                      }}
                      className="p-1.5 rounded-lg text-slate-500 hover:bg-slate-100"
                      title="Sửa"
                    >
                      <Edit2 className="w-4 h-4" />
                    </button>
                    <button
                      onClick={() => handleDeleteSubject(sub.id)}
                      className="p-1.5 rounded-lg text-rose-500 hover:bg-rose-50"
                      title="Xóa"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                </div>
              ))
            )}
            {!loading && totalPages > 1 && (
              <div className="flex items-center justify-between p-3 text-sm">
                <span className="text-slate-500">Trang {page + 1} / {totalPages}</span>
                <div className="flex gap-2">
                  <button type="button" disabled={page === 0} onClick={() => fetchSubjects(search, page - 1)} className="rounded border px-3 py-1.5 disabled:opacity-40">Trước</button>
                  <button type="button" disabled={page + 1 >= totalPages} onClick={() => fetchSubjects(search, page + 1)} className="rounded border px-3 py-1.5 disabled:opacity-40">Sau</button>
                </div>
              </div>
            )}
          </div>
        </div>

        {/* Chapters Panel */}
        <div className="bg-white rounded-xl border border-slate-200 p-5 h-fit">
          <h2 className="text-base font-semibold text-slate-900 mb-3">
            {selectedSubject ? `Chương của: ${selectedSubject.name}` : 'Chọn môn học để quản lý chương'}
          </h2>
          <p className="text-xs text-slate-500 mb-3">
            Khung tham khảo; nội dung có thể khác theo bộ sách hoặc đề cương của trường.
          </p>
          {selectedSubject && (
            <>
              <form onSubmit={handleAddChapter} className="space-y-2.5 mb-4">
                <input
                  type="text"
                  required
                  value={chName}
                  onChange={(e) => setChName(e.target.value)}
                  placeholder="Tên chương (vd: Chương 1: Giới thiệu)"
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                />
                <div className="flex gap-2">
                  <input
                    type="number"
                    min={0}
                    value={chOrder}
                    onChange={(e) => setChOrder(Number(e.target.value))}
                    className="w-24 rounded-lg border border-slate-300 px-3 py-2 text-sm"
                    placeholder="Thứ tự"
                  />
                  <button
                    type="submit"
                    disabled={saving}
                    className="flex-1 rounded-lg bg-indigo-600 hover:bg-indigo-700 disabled:opacity-50 text-white text-sm font-medium py-2"
                  >
                    {saving ? 'Đang lưu...' : chapterEditingId ? 'Cập nhật chương' : '+ Thêm chương'}
                  </button>
                  {chapterEditingId && <button type="button" onClick={() => { setChapterEditingId(null); setChName(''); }} aria-label="Hủy sửa chương" className="rounded-lg border border-slate-300 px-2 text-slate-600"><X className="w-4 h-4" /></button>}
                </div>
              </form>

              <div className="space-y-2">
                {chaptersLoading ? (
                  <p className="text-xs text-slate-500">Đang tải chương...</p>
                ) : chapters.length === 0 ? (
                  <p className="text-xs text-slate-400">Chưa có chương nào.</p>
                ) : (
                  chapters.map((ch) => (
                    <div key={ch.id} className="p-2.5 rounded-lg bg-slate-50 border border-slate-200">
                      <div className="flex items-start justify-between gap-2">
                        <div className="min-w-0">
                          <p className="text-sm font-medium text-slate-800">{ch.name}</p>
                          {ch.description && <p className="text-xs text-slate-600 mt-1">{ch.description}</p>}
                          <p className="text-xs text-slate-400 mt-1">Thứ tự: {ch.orderIndex}</p>
                        </div>
                        <div className="flex gap-1 shrink-0">
                          <button
                            type="button"
                            onClick={() => toggleLessons(ch.id)}
                            aria-expanded={expandedChapterId === ch.id}
                            className="inline-flex items-center gap-1 px-2 py-1 text-xs text-indigo-700 hover:bg-indigo-50 rounded"
                          >
                            <BookOpen className="w-3.5 h-3.5" />
                            Bài học
                          </button>
                          <button onClick={() => { setChapterEditingId(ch.id); setChName(ch.name); setChOrder(ch.orderIndex); }} className="p-1 text-slate-500 hover:bg-white rounded" title="Sửa chương"><Edit2 className="w-4 h-4" /></button>
                          <button onClick={() => handleDeleteChapter(ch.id)} className="p-1 text-rose-500 hover:bg-rose-50 rounded" title="Xóa chương"><Trash2 className="w-4 h-4" /></button>
                        </div>
                      </div>
                      {expandedChapterId === ch.id && (
                        <div className="mt-3 border-t border-slate-200 pt-2 space-y-2">
                          {ch.studyNotes && (
                            <section className="rounded-md border border-indigo-100 bg-indigo-50/70 p-3">
                              <p className="text-xs font-semibold text-indigo-900">Ghi chú ôn tập tham khảo</p>
                              <p className="mt-2 whitespace-pre-line text-xs leading-5 text-slate-700">{ch.studyNotes}</p>
                            </section>
                          )}
                          {lessonsLoadingId === ch.id ? (
                            <p className="text-xs text-slate-500">Đang tải bài học...</p>
                          ) : (lessonsByChapter[ch.id] || []).length === 0 ? (
                            <p className="text-xs text-slate-400">Chưa có bài học trong chương này.</p>
                          ) : (
                            lessonsByChapter[ch.id].map((lesson) => (
                              <div key={lesson.id} className="rounded-md bg-white p-2">
                                <p className="text-xs font-medium text-slate-800">
                                  {lesson.orderIndex}. {lesson.name}
                                </p>
                                <p className="text-xs text-slate-500 mt-1">{lesson.learningObjective}</p>
                              </div>
                            ))
                          )}
                        </div>
                      )}
                    </div>
                  ))
                )}
              </div>
            </>
          )}
        </div>
      </div>
    </div>
  );
};
