import React, { useEffect, useState } from 'react';
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import {
  Activity,
  BookOpen,
  ClipboardCheck,
  FileText,
  FolderKanban,
  GraduationCap,
  HelpCircle,
  History,
  LayoutDashboard,
  LogOut,
  Menu,
  Shield,
  Sparkles,
  User as UserIcon,
  Users,
  X,
} from 'lucide-react';
import type { LucideIcon } from 'lucide-react';
import { useAuth } from '../../store/AuthContext';
import { AiChatWidget } from '../../features/ai/components/AiChatWidget';

type NavigationItem = {
  to: string;
  label: string;
  icon: LucideIcon;
};

const learningItems: NavigationItem[] = [
  { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/project-planner', label: 'Quản lý dự án', icon: FolderKanban },
  { to: '/subjects', label: 'Môn học & Chương', icon: BookOpen },
  { to: '/materials', label: 'Tài liệu học tập', icon: FileText },
  { to: '/questions', label: 'Ngân hàng câu hỏi', icon: HelpCircle },
  { to: '/ai-generator', label: 'AI Sinh câu hỏi', icon: Sparkles },
  { to: '/exams/new', label: 'Thi thử', icon: ClipboardCheck },
  { to: '/exams/history', label: 'Lịch sử thi', icon: History },
  { to: '/profile', label: 'Hồ sơ cá nhân', icon: UserIcon },
];

const adminItems: NavigationItem[] = [
  { to: '/admin/dashboard', label: 'Dashboard quản trị', icon: LayoutDashboard },
  { to: '/admin/users', label: 'Tài khoản người dùng', icon: Users },
  { to: '/admin/audit-logs', label: 'Audit logs', icon: Activity },
];

const Navigation: React.FC<{ isAdmin: boolean; onNavigate?: () => void }> = ({ isAdmin, onNavigate }) => {
  const linkClass = ({ isActive }: { isActive: boolean }) =>
    `flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition ${
      isActive ? 'bg-indigo-50 text-indigo-700' : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
    }`;

  return (
    <nav className="space-y-1">
      {learningItems.map(({ to, label, icon: Icon }) => (
        <NavLink key={to} to={to} onClick={onNavigate} className={linkClass}>
          <Icon className="h-4 w-4 shrink-0" />
          <span>{label}</span>
        </NavLink>
      ))}
      {isAdmin && (
        <section className="pt-4">
          <div className="mb-2 flex items-center gap-2 px-3 text-xs font-bold uppercase tracking-wide text-slate-400">
            <Shield className="h-4 w-4" />
            Quản trị hệ thống
          </div>
          <div className="space-y-1">
            {adminItems.map(({ to, label, icon: Icon }) => (
              <NavLink key={to} to={to} onClick={onNavigate} className={linkClass}>
                <Icon className="h-4 w-4 shrink-0" />
                <span>{label}</span>
              </NavLink>
            ))}
          </div>
        </section>
      )}
    </nav>
  );
};

export const AppLayout: React.FC = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [mobileOpen, setMobileOpen] = useState(false);

  useEffect(() => {
    setMobileOpen(false);
  }, [location.pathname]);

  useEffect(() => {
    if (!mobileOpen) return;
    const closeOnEscape = (event: KeyboardEvent) => {
      if (event.key === 'Escape') setMobileOpen(false);
    };
    window.addEventListener('keydown', closeOnEscape);
    return () => window.removeEventListener('keydown', closeOnEscape);
  }, [mobileOpen]);

  const handleLogout = async () => {
    setMobileOpen(false);
    await logout();
    navigate('/login');
  };

  return (
    <div className="flex min-h-screen w-full bg-slate-50">
      <aside className="hidden w-64 shrink-0 flex-col border-r border-slate-200 bg-white lg:flex">
        <button
          type="button"
          onClick={() => navigate('/dashboard')}
          aria-label="Về trang chính"
          className="flex h-16 items-center gap-2.5 border-b border-slate-200 px-6 text-left"
        >
          <GraduationCap className="h-7 w-7 text-indigo-600" />
          <div>
            <p className="font-bold leading-tight text-slate-900">AI Study</p>
            <p className="text-xs text-slate-500">Trợ lý ôn thi</p>
          </div>
        </button>
        <div className="flex-1 overflow-y-auto p-4">
          <Navigation isAdmin={user?.role === 'ADMIN'} />
        </div>
        <div className="border-t border-slate-200 p-4">
          <div className="mb-3 px-2">
            <p className="truncate text-sm font-semibold text-slate-800">{user?.fullName}</p>
            <p className="truncate text-xs text-slate-500">{user?.email}</p>
          </div>
          <button onClick={handleLogout} className="flex w-full items-center gap-2 rounded-lg px-3 py-2 text-sm font-medium text-rose-600 transition hover:bg-rose-50">
            <LogOut className="h-4 w-4" />
            Đăng xuất
          </button>
        </div>
      </aside>

      <div className="flex w-0 min-w-0 flex-1 flex-col">
        <header className="sticky top-0 z-30 flex h-14 items-center gap-3 border-b border-slate-200 bg-white px-3 sm:px-4 lg:hidden">
          <button
            type="button"
            onClick={() => setMobileOpen(true)}
            aria-label="Mở menu điều hướng"
            aria-expanded={mobileOpen}
            className="rounded-lg p-2 text-slate-700 hover:bg-slate-100 focus:outline-none focus:ring-2 focus:ring-indigo-500"
          >
            <Menu className="h-5 w-5" />
          </button>
          <button
            type="button"
            onClick={() => navigate('/dashboard')}
            aria-label="Về trang chính"
            className="flex min-w-0 items-center gap-2 text-left"
          >
            <GraduationCap className="h-6 w-6 shrink-0 text-indigo-600" />
            <span className="truncate font-bold text-slate-900">AI Study Assistant</span>
          </button>
        </header>

        {mobileOpen && (
          <div className="fixed inset-0 z-50 lg:hidden">
            <button type="button" aria-label="Đóng menu" onClick={() => setMobileOpen(false)} className="absolute inset-0 bg-slate-950/40" />
            <aside role="dialog" aria-modal="true" aria-label="Menu điều hướng" className="relative flex h-full w-[min(20rem,85vw)] flex-col bg-white shadow-2xl">
              <div className="flex h-16 items-center justify-between border-b border-slate-200 px-5">
                <button
                  type="button"
                  onClick={() => {
                    setMobileOpen(false);
                    navigate('/dashboard');
                  }}
                  aria-label="Về trang chính"
                  className="flex items-center gap-2 text-left"
                >
                  <GraduationCap className="h-7 w-7 text-indigo-600" />
                  <div>
                    <p className="font-bold leading-tight text-slate-900">AI Study</p>
                    <p className="text-xs text-slate-500">Trợ lý ôn thi</p>
                  </div>
                </button>
                <button type="button" onClick={() => setMobileOpen(false)} aria-label="Đóng menu" className="rounded-lg p-2 text-slate-500 hover:bg-slate-100">
                  <X className="h-5 w-5" />
                </button>
              </div>
              <div className="flex-1 overflow-y-auto p-4">
                <Navigation isAdmin={user?.role === 'ADMIN'} onNavigate={() => setMobileOpen(false)} />
              </div>
              <div className="border-t border-slate-200 p-4">
                <p className="truncate px-2 text-sm font-semibold text-slate-800">{user?.fullName}</p>
                <p className="mb-3 truncate px-2 text-xs text-slate-500">{user?.email}</p>
                <button onClick={handleLogout} className="flex w-full items-center gap-2 rounded-lg px-3 py-2 text-sm font-medium text-rose-600 hover:bg-rose-50">
                  <LogOut className="h-4 w-4" />
                  Đăng xuất
                </button>
              </div>
            </aside>
          </div>
        )}

        <main className="app-main mx-auto w-full max-w-[1600px] min-w-0 flex-1 p-4 sm:p-6 lg:p-8">
          <Outlet />
        </main>
      </div>
      <AiChatWidget />
    </div>
  );
};
