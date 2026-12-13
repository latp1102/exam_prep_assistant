import React, { FormEvent, useCallback, useEffect, useState } from 'react';
import { Search, UserRound, UserX } from 'lucide-react';
import { apiClient, extractErrorMessage } from '../../../services/apiClient';
import { ApiResponse, PageResponse, User } from '../../../types/api';

const formatDate = (date: string) => new Date(date).toLocaleDateString('vi-VN');

export const AdminUsersPage: React.FC = () => {
  const [result, setResult] = useState<PageResponse<User> | null>(null);
  const [queryInput, setQueryInput] = useState('');
  const [query, setQuery] = useState('');
  const [status, setStatus] = useState('');
  const [page, setPage] = useState(0);
  const [busyUserId, setBusyUserId] = useState<number | null>(null);
  const [error, setError] = useState('');

  const loadUsers = useCallback(() => {
    setError('');
    apiClient.get<ApiResponse<PageResponse<User>>>('/admin/users', {
      params: { q: query || undefined, status: status || undefined, page, size: 15 },
    })
      .then((response) => setResult(response.data.data))
      .catch((cause) => setError(extractErrorMessage(cause)));
  }, [page, query, status]);

  useEffect(() => { loadUsers(); }, [loadUsers]);

  const search = (event: FormEvent) => {
    event.preventDefault();
    setPage(0);
    setQuery(queryInput.trim());
  };

  const toggleStatus = async (user: User) => {
    const nextStatus = user.status === 'ACTIVE' ? 'LOCKED' : 'ACTIVE';
    setBusyUserId(user.id);
    setError('');
    try {
      await apiClient.put(`/admin/users/${user.id}/status`, { status: nextStatus });
      loadUsers();
    } catch (cause) {
      setError(extractErrorMessage(cause));
    } finally {
      setBusyUserId(null);
    }
  };

  return (
    <div className="space-y-5">
      <header>
        <p className="text-sm font-semibold text-indigo-600">QUẢN TRỊ HỆ THỐNG</p>
        <h1 className="mt-1 text-2xl font-bold text-slate-900">Quản lý tài khoản người dùng</h1>
        <p className="mt-1 text-sm text-slate-500">Tìm kiếm, theo dõi vai trò và khóa/mở khóa tài khoản.</p>
      </header>

      <form onSubmit={search} className="flex flex-col gap-3 rounded-xl border border-slate-200 bg-white p-4 sm:flex-row">
        <label className="relative min-w-0 flex-1">
          <span className="sr-only">Tìm theo email hoặc họ tên</span>
          <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
          <input value={queryInput} onChange={(event) => setQueryInput(event.target.value)} placeholder="Tìm email hoặc họ tên..." className="w-full rounded-lg border border-slate-300 py-2 pl-9 pr-3 text-sm outline-none focus:border-indigo-500 focus:ring-2 focus:ring-indigo-100" />
        </label>
        <select value={status} onChange={(event) => { setStatus(event.target.value); setPage(0); }} aria-label="Lọc theo trạng thái" className="rounded-lg border border-slate-300 px-3 py-2 text-sm">
          <option value="">Mọi trạng thái</option>
          <option value="ACTIVE">Đang hoạt động</option>
          <option value="LOCKED">Đã khóa</option>
        </select>
        <button type="submit" className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700">Tìm kiếm</button>
      </form>

      {error && <div role="alert" className="rounded-lg border border-rose-200 bg-rose-50 p-3 text-sm text-rose-700">{error}</div>}

      <section className="overflow-hidden rounded-xl border border-slate-200 bg-white">
        <div className="overflow-x-auto">
          <table className="w-full min-w-[720px] text-left text-sm">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500">
              <tr><th className="px-4 py-3">Người dùng</th><th className="px-4 py-3">Vai trò</th><th className="px-4 py-3">Trạng thái</th><th className="px-4 py-3">Ngày tạo</th><th className="px-4 py-3">Thao tác</th></tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {result?.items.map((user) => (
                <tr key={user.id}>
                  <td className="px-4 py-3">
                    <p className="font-medium text-slate-800">{user.fullName}</p>
                    <p className="text-xs text-slate-500">{user.email}</p>
                  </td>
                  <td className="px-4 py-3 text-slate-600">{user.role}</td>
                  <td className="px-4 py-3">
                    <span className={`rounded-full px-2.5 py-1 text-xs font-medium ${user.status === 'ACTIVE' ? 'bg-emerald-50 text-emerald-700' : 'bg-rose-50 text-rose-700'}`}>
                      {user.status === 'ACTIVE' ? 'Đang hoạt động' : 'Đã khóa'}
                    </span>
                  </td>
                  <td className="px-4 py-3 text-slate-500">{formatDate(user.createdAt)}</td>
                  <td className="px-4 py-3">
                    {user.role === 'ADMIN' ? <span className="text-xs text-slate-400">Tài khoản quản trị</span> : (
                      <button type="button" onClick={() => void toggleStatus(user)} disabled={busyUserId === user.id} className={`inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-medium disabled:opacity-50 ${user.status === 'ACTIVE' ? 'bg-rose-50 text-rose-700 hover:bg-rose-100' : 'bg-emerald-50 text-emerald-700 hover:bg-emerald-100'}`}>
                        {user.status === 'ACTIVE' ? <UserX className="h-3.5 w-3.5" /> : <UserRound className="h-3.5 w-3.5" />}
                        {user.status === 'ACTIVE' ? 'Khóa' : 'Mở khóa'}
                      </button>
                    )}
                  </td>
                </tr>
              ))}
              {result?.items.length === 0 && <tr><td colSpan={5} className="px-4 py-10 text-center text-slate-500">Không tìm thấy tài khoản phù hợp.</td></tr>}
              {!result && !error && <tr><td colSpan={5} className="px-4 py-10 text-center text-slate-500">Đang tải tài khoản...</td></tr>}
            </tbody>
          </table>
        </div>
        <footer className="flex flex-wrap items-center justify-between gap-3 border-t border-slate-200 px-4 py-3 text-sm text-slate-500">
          <span>{result ? `${result.totalItems} tài khoản · Trang ${result.totalPages ? result.page + 1 : 0}/${result.totalPages}` : ''}</span>
          <div className="flex gap-2">
            <button type="button" disabled={!result || page <= 0} onClick={() => setPage((value) => value - 1)} className="rounded-lg border border-slate-300 px-3 py-1.5 disabled:opacity-40">Trước</button>
            <button type="button" disabled={!result || page + 1 >= result.totalPages} onClick={() => setPage((value) => value + 1)} className="rounded-lg border border-slate-300 px-3 py-1.5 disabled:opacity-40">Sau</button>
          </div>
        </footer>
      </section>
    </div>
  );
};
