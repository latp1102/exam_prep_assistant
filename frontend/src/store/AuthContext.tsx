import React, { createContext, useContext, useState } from 'react';
import { apiClient, tokenStorage } from '../services/apiClient';
import { ApiResponse, AuthData, User } from '../types/api';

interface AuthContextValue {
  user: User | null;
  isAuthenticated: boolean;
  login: (email: string, password: string) => Promise<void>;
  loginWithGoogle: (credential: string) => Promise<void>;
  loginWithFacebook: (accessToken: string) => Promise<void>;
  register: (email: string, fullName: string, password: string, confirmPassword: string) => Promise<void>;
  logout: () => Promise<void>;
  refreshUser: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<User | null>(() => tokenStorage.getUser());

  const login = async (email: string, password: string) => {
    const res = await apiClient.post<ApiResponse<AuthData>>('/auth/login', { email, password });
    tokenStorage.setAuth(res.data.data);
    setUser(res.data.data.user);
  };

  const loginWithGoogle = async (credential: string) => {
    const res = await apiClient.post<ApiResponse<AuthData>>('/auth/google', { credential });
    tokenStorage.setAuth(res.data.data);
    setUser(res.data.data.user);
  };

  const loginWithFacebook = async (accessToken: string) => {
    const res = await apiClient.post<ApiResponse<AuthData>>('/auth/facebook', { accessToken });
    tokenStorage.setAuth(res.data.data);
    setUser(res.data.data.user);
  };

  const register = async (email: string, fullName: string, password: string, confirmPassword: string) => {
    await apiClient.post('/auth/register', { email, fullName, password, confirmPassword });
  };

  const logout = async () => {
    const refreshToken = tokenStorage.getRefresh();
    try {
      if (refreshToken) {
        await apiClient.post('/auth/logout', { refreshToken });
      }
    } finally {
      tokenStorage.clear();
      setUser(null);
    }
  };

  const refreshUser = async () => {
    const res = await apiClient.get<ApiResponse<User>>('/users/me');
    setUser(res.data.data);
    localStorage.setItem('ep_user', JSON.stringify(res.data.data));
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        isAuthenticated: Boolean(user && tokenStorage.getAccess()),
        login,
        loginWithGoogle,
        loginWithFacebook,
        register,
        logout,
        refreshUser,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
