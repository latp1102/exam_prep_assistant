import React, { useCallback, useEffect, useState } from 'react';
import { ClipboardList } from 'lucide-react';
import { apiClient, extractErrorMessage } from '../../../services/apiClient';
import { ApiResponse, AuditLog, PageResponse } from '../../../types/api';

const formatDate = (date: string) => new Date(date).toLocaleString('vi-VN');

export const AdminAuditLogsPage: React.FC = () => {
  const [result, setResult] = useState<PageResponse<AuditLog> | null>(null);
  const [page, setPage] = useState(0);
  const [error, setError] = useState('');

  const loadLogs = useCallback(() => {
    setError('');
    apiClient.get<ApiResponse<PageResponse<AuditLog>>>('/admin/audit-logs', { params: { page, size: 20 } })
      .then((response) => setResult(response.data.data))
      .catch((cause) => setError(extractErrorMessage(cause)));
  }, [page]);

  useEffect(() => { loadLogs(); }, [loadLogs]);

  return (
    <div className="space-y-5">
      <header>
        <p className="text-sm font-semibold text-indigo-600">QUẢN TRỊ HỆ THỐNG</p>
        <h1 className="mt-1 text-2xl font-bold text-slate-900">Audit logs</h1>
        <p className="mt-1 text-sm text-slate-500">Nhật ký đăng ký, đăng nhập, đăng xuất và thao tác khóa tài khoản.</p>
      </header>

      {error && <div role="alert" className="rounded-lg border border-rose-200 bg-rose-50 p-3 text-sm text-rose-700">{error}</div>}

      <section className="overflow-hidden rounded-xl border border-slate-200 bg-white">
        <div className="overflow-x-auto">
          <table className="w-full min-w-[760px] text-left text-sm">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500">
              <tr><th className="px-4 py-3">Thời gian</th><th className="px-4 py-3">Người thực hiện</th><th className="px-4 py-3">Hoạt động</th><th className="px-4 py-3">Đối tượng</th><th className="px-4 py-3">Chi tiết</th></tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {result?.items.map((log) => (
                <tr key={log.id}>
                  <td className="whitespace-nowrap px-4 py-3 text-slate-500">{formatDate(log.createdAt)}</td>
                  <td className="px-4 py-3 text-slate-700">{log.actorEmail}</td>
                  <td className="px-4 py-3"><span className="rounded-full bg-indigo-50 px-2.5 py-1 text-xs font-medium text-indigo-700">{log.action.replace(/_/g, ' ')}</span></td>
                  <td className="px-4 py-3 text-slate-600">{log.targetType}{log.targetId ? ` #${log.targetId}` : ''}</td>
                  <td className="max-w-sm px-4 py-3 text-slate-500">{log.details || '—'}</td>
                </tr>
              ))}
              {result?.items.length === 0 && <tr><td colSpan={5} className="px-4 py-10 text-center text-slate-500">Chưa có nhật ký hoạt động.</td></tr>}
              {!result && !error && <tr><td colSpan={5} className="px-4 py-10 text-center text-slate-500">Đang tải nhật ký...</td></tr>}
            </tbody>
          </table>
        </div>
        <footer className="flex items-center justify-between gap-3 border-t border-slate-200 px-4 py-3 text-sm text-slate-500">
          <span><ClipboardList className="mr-1 inline h-4 w-4" />{result ? `${result.totalItems} sự kiện · Trang ${result.totalPages ? result.page + 1 : 0}/${result.totalPages}` : ''}</span>
          <div className="flex gap-2">
            <button type="button" disabled={!result || page <= 0} onClick={() => setPage((value) => value - 1)} className="rounded-lg border border-slate-300 px-3 py-1.5 disabled:opacity-40">Trước</button>
            <button type="button" disabled={!result || page + 1 >= result.totalPages} onClick={() => setPage((value) => value + 1)} className="rounded-lg border border-slate-300 px-3 py-1.5 disabled:opacity-40">Sau</button>
          </div>
        </footer>
      </section>
    </div>
  );
};
