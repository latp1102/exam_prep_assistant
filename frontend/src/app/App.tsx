import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from '../store/AuthContext';
import { ProtectedRoute } from '../shared/components/ProtectedRoute';
import { AppLayout } from '../shared/layouts/AppLayout';
import { LoginPage } from '../features/auth/pages/LoginPage';
import { RegisterPage } from '../features/auth/pages/RegisterPage';
import { ProfilePage } from '../features/auth/pages/ProfilePage';
import { DashboardPage } from '../features/dashboard/pages/DashboardPage';
import { SubjectsPage } from '../features/subjects/pages/SubjectsPage';
import { MaterialsPage } from '../features/materials/pages/MaterialsPage';
import { QuestionsPage } from '../features/questions/pages/QuestionsPage';
import { AiGeneratorPage } from '../features/ai/pages/AiGeneratorPage';
import { ExamSetupPage } from '../features/exams/pages/ExamSetupPage';
import { ExamTakePage } from '../features/exams/pages/ExamTakePage';
import { ExamResultPage } from '../features/exams/pages/ExamResultPage';
import { ExamHistoryPage } from '../features/exams/pages/ExamHistoryPage';
import { LandingPage } from '../features/home/pages/LandingPage';
import { ProjectPlannerPage } from '../features/project-planner/pages/ProjectPlannerPage';
import { AdminDashboardPage } from '../features/admin/pages/AdminDashboardPage';
import { AdminUsersPage } from '../features/admin/pages/AdminUsersPage';
import { AdminAuditLogsPage } from '../features/admin/pages/AdminAuditLogsPage';

export const App: React.FC = () => {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<LandingPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />

          <Route element={<ProtectedRoute />}>
            <Route element={<AppLayout />}>
              <Route path="/dashboard" element={<DashboardPage />} />
              <Route path="/project-planner" element={<ProjectPlannerPage />} />
              <Route path="/subjects" element={<SubjectsPage />} />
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
      </BrowserRouter>
    </AuthProvider>
  );
};

export default App;
