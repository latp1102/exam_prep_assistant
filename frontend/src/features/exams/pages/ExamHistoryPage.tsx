import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { apiClient, extractErrorMessage } from '../../../services/apiClient';
import { ApiResponse, ExamSummary, PageResponse, Subject } from '../../../types/api';
import { StatusBadge } from '../../../shared/components/StatusBadge';

export const ExamHistoryPage: React.FC = () => {
  const [exams, setExams] = useState<ExamSummary[]>([]);
  const [subjects, setSubjects] = useState<Subject[]>([]);
  const [subjectId, setSubjectId] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadHistory = async (targetPage = page) => {
    setLoading(true);
    setError('');
    try {
      const res = await apiClient.get<ApiResponse<PageResponse<ExamSummary>>>('/exams/history', {
        params: { subjectId: subjectId || undefined, page: targetPage, size: 20 },
      });
      setExams(res.data.data.items);
      setPage(res.data.data.page);
      setTotalPages(res.data.data.totalPages);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    apiClient.get<ApiResponse<PageResponse<Subject>>>('/subjects', { params: { size: 100 } })
      .then((res) => setSubjects(res.data.data.items))
      .catch((err) => setError(extractErrorMessage(err)));
  }, []);

  useEffect(() => {
    loadHistory(0);
  }, [subjectId]);

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-slate-900">Lịch sử làm bài thi</h1>
        <Link to="/exams/new" className="rounded-lg bg-indigo-600 text-white px-4 py-2 text-sm font-medium">
          + Thi bài mới
        </Link>
      </div>

      {error && <div className="rounded-lg bg-rose-50 border border-rose-200 p-3 text-sm text-rose-700">{error}</div>}

      <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto">
        <div className="p-4 border-b border-slate-100">
          <label className="sr-only" htmlFor="history-subject">Lọc theo môn học</label>
          <select id="history-subject" value={subjectId} onChange={(e) => { setSubjectId(e.target.value); setPage(0); }} className="rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white">
            <option value="">Tất cả môn học</option>
            {subjects.map((subject) => <option key={subject.id} value={subject.id}>{subject.name}</option>)}
          </select>
        </div>
        {loading ? (
          <div className="p-8 text-center text-sm text-slate-500">Đang tải...</div>
        ) : exams.length === 0 ? (
          <div className="p-8 text-center text-sm text-slate-400">Bạn chưa làm bài thi nào.</div>
        ) : (
          <table className="w-full text-sm text-left">
            <thead className="bg-slate-50 text-slate-600 text-xs uppercase border-b border-slate-200">
              <tr>
                <th className="px-4 py-3">Bài thi</th>
                <th className="px-4 py-3">Môn học</th>
                <th className="px-4 py-3">Số câu</th>
                <th className="px-4 py-3">Trạng thái</th>
                <th className="px-4 py-3">Điểm</th>
                <th className="px-4 py-3 text-right">Thao tác</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {exams.map((ex) => (
                <tr key={ex.examId} className="hover:bg-slate-50">
                  <td className="px-4 py-3 font-medium text-slate-900">{ex.title}</td>
                  <td className="px-4 py-3 text-slate-600">{ex.subjectName}</td>
                  <td className="px-4 py-3 text-slate-600">
                    {ex.status === 'IN_PROGRESS' ? `${ex.totalQuestions} câu` : `${ex.correctCount}/${ex.totalQuestions}`}
                  </td>
                  <td className="px-4 py-3">
                    <StatusBadge label={ex.status} />
                  </td>
                  <td className="px-4 py-3 font-semibold text-indigo-600">
                    {ex.score != null ? Number(ex.score).toFixed(2) : '—'}
                  </td>
                  <td className="px-4 py-3 text-right">
                    <Link
                      to={ex.status === 'IN_PROGRESS' ? `/exams/${ex.examId}/take` : `/exams/${ex.examId}/result`}
                      className="text-indigo-600 hover:underline font-medium"
                    >
                      {ex.status === 'IN_PROGRESS' ? 'Tiếp tục' : 'Xem chi tiết'}
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
        {!loading && totalPages > 1 && <div className="flex items-center justify-between border-t border-slate-100 px-4 py-3 text-sm">
          <span className="text-slate-500">Trang {page + 1} / {totalPages}</span>
          <div className="flex gap-2">
            <button disabled={page === 0} onClick={() => loadHistory(page - 1)} className="rounded border px-3 py-1.5 disabled:opacity-40">Trước</button>
            <button disabled={page + 1 >= totalPages} onClick={() => loadHistory(page + 1)} className="rounded border px-3 py-1.5 disabled:opacity-40">Sau</button>
          </div>
        </div>}
      </div>
    </div>
  );
};
