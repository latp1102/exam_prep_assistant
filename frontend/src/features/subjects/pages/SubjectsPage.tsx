import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Plus, Trash2, Edit2, Search } from 'lucide-react';
import { apiClient, extractErrorMessage } from '../../../services/apiClient';
import { ApiResponse, Chapter, Lesson, PageResponse, Subject } from '../../../types/api';

export const SubjectsPage: React.FC = () => {
  const navigate = useNavigate();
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

      <div className="space-y-4">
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
                <div key={sub.id} className="p-4 flex items-center justify-between gap-4 hover:bg-slate-50">
                  <button
                    type="button"
                    onClick={() => navigate(`/subjects/${sub.id}`)}
                    className="min-w-0 flex-1 text-left"
                  >
                    <span className="block truncate font-semibold text-slate-900 hover:text-indigo-700">{sub.name}</span>
                    {sub.description && <span className="block truncate text-xs text-slate-500">{sub.description}</span>}
                    <span className="mt-1 block text-xs text-slate-400">
                      {sub.chapterCount} chương · {sub.materialCount} tài liệu
                    </span>
                  </button>
                  <div className="flex items-center gap-1.5 shrink-0">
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
    </div>
  );
};
