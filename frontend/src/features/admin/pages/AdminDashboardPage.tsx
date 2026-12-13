import React, { useEffect, useState } from 'react';
import { Activity, ShieldCheck, UserCheck, UserRound, UserX } from 'lucide-react';
import { apiClient, extractErrorMessage } from '../../../services/apiClient';
import { AdminDashboardData, ApiResponse } from '../../../types/api';

const formatDate = (date: string) => new Date(date).toLocaleString('vi-VN');

export const AdminDashboardPage: React.FC = () => {
  const [data, setData] = useState<AdminDashboardData | null>(null);
  const [error, setError] = useState('');

  useEffect(() => {
    apiClient.get<ApiResponse<AdminDashboardData>>('/admin/dashboard')
      .then((response) => setData(response.data.data))
      .catch((cause) => setError(extractErrorMessage(cause)));
  }, []);

  if (error) {
    return <div role="alert" className="rounded-xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-700">{error}</div>;
  }
  if (!data) {
    return <div className="p-8 text-center text-slate-500">Đang tải tổng quan quản trị...</div>;
  }

  const stats = [
    { label: 'Tổng tài khoản', value: data.totalUsers, icon: UserRound, color: 'bg-indigo-50 text-indigo-600' },
    { label: 'Đang hoạt động', value: data.activeUsers, icon: UserCheck, color: 'bg-emerald-50 text-emerald-600' },
    { label: 'Đã khóa', value: data.lockedUsers, icon: UserX, color: 'bg-rose-50 text-rose-600' },
    { label: 'Quản trị viên', value: data.administratorCount, icon: ShieldCheck, color: 'bg-amber-50 text-amber-600' },
  ];

  return (
    <div className="space-y-6">
      <header>
        <p className="text-sm font-semibold text-indigo-600">QUẢN TRỊ HỆ THỐNG</p>
        <h1 className="mt-1 text-2xl font-bold text-slate-900">Dashboard quản trị</h1>
        <p className="mt-1 text-sm text-slate-500">Theo dõi tài khoản và hoạt động gần đây của hệ thống.</p>
      </header>

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {stats.map(({ label, value, icon: Icon, color }) => (
          <section key={label} className="flex items-center gap-4 rounded-xl border border-slate-200 bg-white p-5">
            <span className={`rounded-xl p-3 ${color}`}><Icon className="h-6 w-6" /></span>
            <div><p className="text-xs font-medium uppercase text-slate-500">{label}</p><p className="mt-1 text-2xl font-bold text-slate-900">{value}</p></div>
          </section>
        ))}
      </div>

      <section className="rounded-xl border border-slate-200 bg-white p-5">
        <div className="mb-4 flex items-center gap-2">
          <Activity className="h-5 w-5 text-indigo-600" />
          <h2 className="font-semibold text-slate-900">Đăng ký mới trong 7 ngày</h2>
        </div>
        <p className="text-3xl font-bold text-indigo-700">{data.registrationsLast7Days}</p>
      </section>

      <section className="overflow-hidden rounded-xl border border-slate-200 bg-white">
        <div className="border-b border-slate-200 px-5 py-4">
          <h2 className="font-semibold text-slate-900">Hoạt động quản trị gần đây</h2>
        </div>
        {data.recentAuditLogs.length === 0 ? (
          <p className="p-5 text-sm text-slate-500">Chưa có hoạt động được ghi nhận.</p>
        ) : (
          <div className="divide-y divide-slate-100">
            {data.recentAuditLogs.map((log) => (
              <div key={log.id} className="flex flex-wrap items-start justify-between gap-2 px-5 py-3">
                <div className="min-w-0">
                  <p className="text-sm font-medium text-slate-800">{log.action.replace(/_/g, ' ')}</p>
                  <p className="mt-0.5 break-all text-xs text-slate-500">{log.actorEmail}{log.details ? ` · ${log.details}` : ''}</p>
                </div>
                <time className="shrink-0 text-xs text-slate-400">{formatDate(log.createdAt)}</time>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  );
};
