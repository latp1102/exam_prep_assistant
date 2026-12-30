import React, { lazy, Suspense } from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from '../store/AuthContext';
import { ProtectedRoute } from '../shared/components/ProtectedRoute';
import { AppLayout } from '../shared/layouts/AppLayout';

const LandingPage = lazy(() => import('../features/home/pages/LandingPage').then((module) => ({ default: module.LandingPage })));
const LoginPage = lazy(() => import('../features/auth/pages/LoginPage').then((module) => ({ default: module.LoginPage })));
const RegisterPage = lazy(() => import('../features/auth/pages/RegisterPage').then((module) => ({ default: module.RegisterPage })));
const ProfilePage = lazy(() => import('../features/auth/pages/ProfilePage').then((module) => ({ default: module.ProfilePage })));
const LegalPage = lazy(() => import('../features/auth/pages/LegalPage').then((module) => ({ default: module.LegalPage })));
const DashboardPage = lazy(() => import('../features/dashboard/pages/DashboardPage').then((module) => ({ default: module.DashboardPage })));
const SubjectsPage = lazy(() => import('../features/subjects/pages/SubjectsPage').then((module) => ({ default: module.SubjectsPage })));
const SubjectDetailPage = lazy(() => import('../features/subjects/pages/SubjectDetailPage').then((module) => ({ default: module.SubjectDetailPage })));
const MaterialsPage = lazy(() => import('../features/materials/pages/MaterialsPage').then((module) => ({ default: module.MaterialsPage })));
const QuestionsPage = lazy(() => import('../features/questions/pages/QuestionsPage').then((module) => ({ default: module.QuestionsPage })));
const AiGeneratorPage = lazy(() => import('../features/ai/pages/AiGeneratorPage').then((module) => ({ default: module.AiGeneratorPage })));
const ExamSetupPage = lazy(() => import('../features/exams/pages/ExamSetupPage').then((module) => ({ default: module.ExamSetupPage })));
const ExamTakePage = lazy(() => import('../features/exams/pages/ExamTakePage').then((module) => ({ default: module.ExamTakePage })));
const ExamResultPage = lazy(() => import('../features/exams/pages/ExamResultPage').then((module) => ({ default: module.ExamResultPage })));
const ExamHistoryPage = lazy(() => import('../features/exams/pages/ExamHistoryPage').then((module) => ({ default: module.ExamHistoryPage })));
const ProjectPlannerPage = lazy(() => import('../features/project-planner/pages/ProjectPlannerPage').then((module) => ({ default: module.ProjectPlannerPage })));
const AdminDashboardPage = lazy(() => import('../features/admin/pages/AdminDashboardPage').then((module) => ({ default: module.AdminDashboardPage })));
const AdminUsersPage = lazy(() => import('../features/admin/pages/AdminUsersPage').then((module) => ({ default: module.AdminUsersPage })));
const AdminAuditLogsPage = lazy(() => import('../features/admin/pages/AdminAuditLogsPage').then((module) => ({ default: module.AdminAuditLogsPage })));

export const App: React.FC = () => {
  return (
    <AuthProvider>
      <BrowserRouter future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
        <Suspense fallback={<div className="p-8 text-center text-slate-500" role="status">Loading page...</div>}>
          <Routes>
            <Route path="/" element={<LandingPage />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
            <Route path="/terms" element={<LegalPage />} />
            <Route path="/privacy" element={<LegalPage />} />

            <Route element={<ProtectedRoute />}>
              <Route element={<AppLayout />}>
                <Route path="/dashboard" element={<DashboardPage />} />
                <Route path="/project-planner" element={<ProjectPlannerPage />} />
                <Route path="/subjects" element={<SubjectsPage />} />
                <Route path="/subjects/:subjectId" element={<SubjectDetailPage />} />
                <Route path="/materials" element={<MaterialsPage />} />
                <Route path="/questions" element={<QuestionsPage />} />
                <Route path="/ai-generator" element={<AiGeneratorPage />} />
                <Route path="/exams/new" element={<ExamSetupPage />} />
                <Route path="/exams/history" element={<ExamHistoryPage />} />
                <Route path="/exams/:id/take" element={<ExamTakePage />} />
                <Route path="/exams/:id/result" element={<ExamResultPage />} />
                <Route path="/profile" element={<ProfilePage />} />
              </Route>
            </Route>

            <Route element={<ProtectedRoute requiredRole="ADMIN" />}>
              <Route element={<AppLayout />}>
                <Route path="/admin/dashboard" element={<AdminDashboardPage />} />
                <Route path="/admin/users" element={<AdminUsersPage />} />
                <Route path="/admin/audit-logs" element={<AdminAuditLogsPage />} />
              </Route>
            </Route>

            <Route path="*" element={<Navigate to="/dashboard" replace />} />
          </Routes>
        </Suspense>
      </BrowserRouter>
    </AuthProvider>
  );
};

export default App;
