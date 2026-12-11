import React, { useCallback, useEffect, useState } from 'react';
import { FileText, RefreshCw, Trash2, Upload } from 'lucide-react';
import { apiClient, extractErrorMessage } from '../../../services/apiClient';
import { ApiResponse, Chapter, Material, PageResponse, Subject } from '../../../types/api';
import { StatusBadge } from '../../../shared/components/StatusBadge';

const PAGE_SIZE = 20;

export const MaterialsPage: React.FC = () => {
  const [subjects, setSubjects] = useState<Subject[]>([]);
  const [chapters, setChapters] = useState<Chapter[]>([]);
  const [materials, setMaterials] = useState<Material[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [uploadSubjectId, setUploadSubjectId] = useState<number | ''>('');
  const [uploadChapterId, setUploadChapterId] = useState<number | ''>('');
  const [file, setFile] = useState<File | null>(null);
  const [filterSubjectId, setFilterSubjectId] = useState('');
  const [filterChapterId, setFilterChapterId] = useState('');
  const [filterStatus, setFilterStatus] = useState('');
  const [search, setSearch] = useState('');
  const [appliedSearch, setAppliedSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [uploading, setUploading] = useState(false);
  const [deletingId, setDeletingId] = useState<number | null>(null);
  const [error, setError] = useState('');
  const [subjectError, setSubjectError] = useState('');
  const [filterChapterOptions, setFilterChapterOptions] = useState<Chapter[]>([]);

  const loadMaterials = useCallback(async (targetPage = page, background = false) => {
    if (!background) setLoading(true);
    setError('');
    try {
      const res = await apiClient.get<ApiResponse<PageResponse<Material>>>('/materials', {
        params: {
          subjectId: filterSubjectId || undefined,
          chapterId: filterChapterId || undefined,
          status: filterStatus || undefined,
          q: appliedSearch || undefined,
          page: targetPage,
          size: PAGE_SIZE,
        },
      });
      setMaterials(res.data.data.items);
      setPage(res.data.data.page);
      setTotalPages(res.data.data.totalPages);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      if (!background) setLoading(false);
    }
  }, [appliedSearch, filterChapterId, filterStatus, filterSubjectId, page]);

  useEffect(() => {
    apiClient.get<ApiResponse<PageResponse<Subject>>>('/subjects', { params: { size: 100 } })
      .then((res) => setSubjects(res.data.data.items))
      .catch((err) => setSubjectError(extractErrorMessage(err)));
  }, []);

  useEffect(() => {
    if (!uploadSubjectId) {
      setChapters([]);
      setUploadChapterId('');
      return;
    }
    apiClient.get<ApiResponse<Chapter[]>>('/chapters', { params: { subjectId: uploadSubjectId } })
      .then((res) => setChapters(res.data.data))
      .catch((err) => {
        setChapters([]);
        setError(extractErrorMessage(err));
      });
  }, [uploadSubjectId]);

  useEffect(() => {
    if (!filterSubjectId) {
      setFilterChapterOptions([]);
      setFilterChapterId('');
      return;
    }
    apiClient.get<ApiResponse<Chapter[]>>('/chapters', { params: { subjectId: filterSubjectId } })
      .then((res) => setFilterChapterOptions(res.data.data))
      .catch((err) => {
        setFilterChapterOptions([]);
        setError(extractErrorMessage(err));
      });
  }, [filterSubjectId]);

  useEffect(() => {
    loadMaterials(0);
  }, [appliedSearch, filterChapterId, filterStatus, filterSubjectId]);

  useEffect(() => {
    if (!materials.some((material) => material.status === 'PROCESSING')) return;
    const timer = window.setInterval(() => loadMaterials(page, true), 3000);
    return () => window.clearInterval(timer);
  }, [loadMaterials, materials, page]);

  const handleUpload = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!file || !uploadSubjectId) return;
    const extension = file.name.split('.').pop()?.toLowerCase();
    if (!['pdf', 'docx'].includes(extension || '')) {
      setError('Chỉ hỗ trợ tệp PDF hoặc DOCX.');
      return;
    }
    if (file.size > 20 * 1024 * 1024) {
      setError('Tệp vượt quá giới hạn 20 MB.');
      return;
    }

    setError('');
    setUploading(true);
    try {
      const formData = new FormData();
      formData.append('file', file);
      formData.append('subjectId', String(uploadSubjectId));
      if (uploadChapterId) formData.append('chapterId', String(uploadChapterId));
      await apiClient.post('/materials/upload', formData);
      setFile(null);
      const input = document.getElementById('material-file') as HTMLInputElement | null;
      if (input) input.value = '';
      await loadMaterials(0);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setUploading(false);
    }
  };

  const handleDelete = async (material: Material) => {
    if (!window.confirm(`Xóa tài liệu “${material.originalFilename}”?`)) return;
    setDeletingId(material.id);
    setError('');
    try {
      await apiClient.delete(`/materials/${material.id}`);
      await loadMaterials(page);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setDeletingId(null);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Tài liệu học tập</h1>
          <p className="text-sm text-slate-500">Tải PDF/DOCX lên, theo dõi trích xuất và dùng tài liệu READY để sinh câu hỏi.</p>
        </div>
        <button onClick={() => loadMaterials()} disabled={loading} className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg border border-slate-300 bg-white text-sm hover:bg-slate-50 disabled:opacity-50">
          <RefreshCw className="w-4 h-4" /> Làm mới
        </button>
      </div>

      {error && <div role="alert" className="rounded-lg bg-rose-50 border border-rose-200 p-3 text-sm text-rose-700">{error}</div>}
      {subjectError && <div role="alert" className="rounded-lg bg-amber-50 border border-amber-200 p-3 text-sm text-amber-800">{subjectError}</div>}

      <form onSubmit={handleUpload} className="bg-white rounded-xl border border-slate-200 p-5 space-y-4">
        <h2 className="text-sm font-semibold text-slate-800">Tải lên tài liệu mới (tối đa 20 MB)</h2>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
          <select required value={uploadSubjectId} onChange={(e) => setUploadSubjectId(e.target.value ? Number(e.target.value) : '')} className="rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white">
            <option value="">-- Chọn môn học --</option>
            {subjects.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
          </select>
          <select value={uploadChapterId} onChange={(e) => setUploadChapterId(e.target.value ? Number(e.target.value) : '')} disabled={!uploadSubjectId} className="rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white disabled:bg-slate-50">
            <option value="">-- Chọn chương (tùy chọn) --</option>
            {chapters.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
          </select>
          <input id="material-file" type="file" required accept=".pdf,.docx,application/pdf,application/vnd.openxmlformats-officedocument.wordprocessingml.document" onChange={(e) => setFile(e.target.files?.[0] || null)} className="text-sm text-slate-600 file:mr-3 file:py-2 file:px-3 file:rounded-lg file:border-0 file:bg-indigo-50 file:text-indigo-700 file:font-medium" />
        </div>
        <button type="submit" disabled={uploading || !subjects.length} className="inline-flex items-center gap-2 rounded-lg bg-indigo-600 hover:bg-indigo-700 disabled:opacity-50 text-white px-4 py-2 text-sm font-medium">
          <Upload className="w-4 h-4" /> {uploading ? 'Đang tải lên...' : 'Tải lên & trích xuất'}
        </button>
        {!subjects.length && !subjectError && <p className="text-xs text-slate-500">Tạo môn học trước khi tải tài liệu.</p>}
      </form>

      <section className="bg-white rounded-xl border border-slate-200 p-4 space-y-3">
        <h2 className="text-sm font-semibold text-slate-800">Lọc tài liệu</h2>
        <form onSubmit={(e) => { e.preventDefault(); setAppliedSearch(search.trim()); }} className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3">
          <select value={filterSubjectId} onChange={(e) => setFilterSubjectId(e.target.value)} className="rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white">
            <option value="">Tất cả môn học</option>
            {subjects.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
          </select>
          <select value={filterChapterId} onChange={(e) => setFilterChapterId(e.target.value)} disabled={!filterSubjectId} className="rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white disabled:bg-slate-50">
            <option value="">Tất cả chương</option>
            {filterChapterOptions.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
          </select>
          <select value={filterStatus} onChange={(e) => setFilterStatus(e.target.value)} className="rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white">
            <option value="">Mọi trạng thái</option>
            <option value="PROCESSING">Đang xử lý</option>
            <option value="READY">Sẵn sàng</option>
            <option value="FAILED">Thất bại</option>
          </select>
          <div className="flex gap-2">
            <input value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Tìm theo tên tệp" className="min-w-0 flex-1 rounded-lg border border-slate-300 px-3 py-2 text-sm" />
            <button type="submit" className="rounded-lg bg-slate-800 px-3 py-2 text-sm text-white">Tìm</button>
          </div>
        </form>
      </section>

      <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
        <div className="divide-y divide-slate-100">
          {loading ? <div className="p-8 text-center text-sm text-slate-500">Đang tải tài liệu...</div>
            : materials.length === 0 ? <div className="p-8 text-center text-sm text-slate-500">Không tìm thấy tài liệu phù hợp. Hãy tải lên hoặc điều chỉnh bộ lọc.</div>
              : materials.map((m) => (
                <div key={m.id} className="p-4 flex flex-wrap items-center justify-between gap-4">
                  <div className="flex items-start gap-3 min-w-0">
                    <FileText className="w-5 h-5 text-indigo-500 mt-0.5 shrink-0" />
                    <div className="min-w-0">
                      <p className="font-medium text-slate-900 truncate">{m.originalFilename}</p>
                      <p className="text-xs text-slate-500">{m.subjectName}{m.chapterName ? ` · ${m.chapterName}` : ''} · {(m.fileSize / 1024).toFixed(1)} KB · {new Date(m.createdAt).toLocaleString()}</p>
                      {m.status === 'READY' && <p className="text-xs text-slate-500 mt-1">{m.extractedCharCount.toLocaleString()} ký tự đã trích xuất</p>}
                      {m.errorMessage && <p className="text-xs text-rose-600 mt-1">{m.errorMessage}</p>}
                      {m.status === 'PROCESSING' && <p className="text-xs text-amber-700 mt-1">Đang xử lý; trạng thái được tự động cập nhật.</p>}
                    </div>
                  </div>
                  <div className="flex items-center gap-3">
                    <StatusBadge label={m.status} />
                    <button onClick={() => handleDelete(m)} disabled={deletingId === m.id} className="p-1.5 rounded-lg text-rose-500 hover:bg-rose-50 disabled:opacity-50" title="Xóa tài liệu">
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                </div>
              ))}
        </div>
        {!loading && totalPages > 1 && <div className="flex items-center justify-between border-t border-slate-100 px-4 py-3 text-sm">
          <span className="text-slate-500">Trang {page + 1} / {totalPages}</span>
          <div className="flex gap-2">
            <button disabled={page === 0} onClick={() => loadMaterials(page - 1)} className="rounded border px-3 py-1.5 disabled:opacity-40">Trước</button>
            <button disabled={page + 1 >= totalPages} onClick={() => loadMaterials(page + 1)} className="rounded border px-3 py-1.5 disabled:opacity-40">Sau</button>
          </div>
        </div>}
      </div>
    </div>
  );
};
