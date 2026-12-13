import React from 'react';
import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '../../store/AuthContext';

export const ProtectedRoute: React.FC<{ requiredRole?: 'ADMIN' | 'STUDENT' | 'TEACHER' }> = ({ requiredRole }) => {
  const { isAuthenticated, user } = useAuth();
  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }
  if (requiredRole && user?.role !== requiredRole) {
    return <Navigate to="/dashboard" replace />;
  }
  return <Outlet />;
};
