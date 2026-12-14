import React, { useEffect, useRef, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Eye, EyeOff, GraduationCap } from 'lucide-react';
import { useAuth } from '../../../store/AuthContext';
import { extractErrorMessage } from '../../../services/apiClient';

type GoogleCredentialResponse = { credential: string };
type GoogleIdentitySdk = {
  accounts: {
    id: {
      initialize: (options: {
        client_id: string;
        callback: (response: GoogleCredentialResponse) => void;
      }) => void;
      renderButton: (
        parent: HTMLElement,
        options: { theme: 'outline'; size: 'large'; text: 'signin_with'; shape: 'rectangular'; width: number; locale: string },
      ) => void;
    };
  };
};

export const LoginPage: React.FC = () => {
  const { login, loginWithGoogle } = useAuth();
  const navigate = useNavigate();
  const googleButtonRef = useRef<HTMLDivElement>(null);
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState('');
  const [fieldErrors, setFieldErrors] = useState<{ email?: string; password?: string }>({});
  const [loading, setLoading] = useState(false);
  const googleClientId = import.meta.env.VITE_GOOGLE_CLIENT_ID;

  const handleGoogleCredential = async (credential: string) => {
    setError('');
    setLoading(true);
    try {
      await loginWithGoogle(credential);
      navigate('/dashboard');
    } catch (err) {
      setError(extractErrorMessage(err, 'Đăng nhập bằng Google thất bại'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    const buttonContainer = googleButtonRef.current;
    if (!googleClientId || !buttonContainer) return;

    let cancelled = false;
    const initializeGoogleSignIn = () => {
      if (cancelled) return;
      const google = (window as Window & { google?: GoogleIdentitySdk }).google;
      if (!google) {
        setError('Không thể tải dịch vụ đăng nhập Google');
        return;
      }

      google.accounts.id.initialize({
        client_id: googleClientId,
        callback: ({ credential }) => {
          void handleGoogleCredential(credential);
        },
      });
      google.accounts.id.renderButton(buttonContainer, {
        theme: 'outline',
        size: 'large',
        text: 'signin_with',
        shape: 'rectangular',
        width: Math.min(buttonContainer.clientWidth, 400),
        locale: 'vi',
      });
    };

    const scriptUrl = 'https://accounts.google.com/gsi/client';
    const script = document.querySelector<HTMLScriptElement>(`script[src="${scriptUrl}"]`);
    if ((window as Window & { google?: GoogleIdentitySdk }).google) {
      initializeGoogleSignIn();
    } else if (script) {
      script.addEventListener('load', initializeGoogleSignIn, { once: true });
    } else {
      const googleScript = document.createElement('script');
      googleScript.src = scriptUrl;
      googleScript.async = true;
      googleScript.defer = true;
      googleScript.addEventListener('load', initializeGoogleSignIn, { once: true });
      googleScript.addEventListener('error', () => {
        if (!cancelled) setError('Không thể tải dịch vụ đăng nhập Google');
      }, { once: true });
      document.head.appendChild(googleScript);
    }

    return () => {
      cancelled = true;
      buttonContainer.replaceChildren();
    };
  }, [googleClientId]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    const nextFieldErrors: { email?: string; password?: string } = {};
    if (!email.trim()) {
      nextFieldErrors.email = 'Vui lòng nhập email';
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())) {
      nextFieldErrors.email = 'Email không hợp lệ';
    }
    if (!password) nextFieldErrors.password = 'Vui lòng nhập mật khẩu';
    setFieldErrors(nextFieldErrors);
    if (Object.keys(nextFieldErrors).length > 0) return;

    setLoading(true);
    try {
      await login(email.trim(), password);
      navigate('/dashboard');
    } catch (err) {
      setError(extractErrorMessage(err, 'Đăng nhập thất bại'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page bg-gradient-to-br from-indigo-50 via-white to-slate-100">
      <div className="w-full max-w-md bg-white rounded-2xl shadow-sm border border-slate-200 p-8">
        <div className="flex items-center gap-3 mb-6">
          <div className="p-2.5 bg-indigo-100 rounded-xl">
            <GraduationCap className="w-7 h-7 text-indigo-600" />
          </div>
          <div>
            <h1 className="text-xl font-bold text-slate-900">AI Study Assistant</h1>
            <p className="text-sm text-slate-500">Đăng nhập để tiếp tục ôn thi</p>
          </div>
        </div>

        {error && (
          <div className="mb-4 rounded-lg bg-rose-50 border border-rose-200 p-3 text-sm text-rose-700">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4" noValidate>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Email</label>
            <input
              type="email"
              autoComplete="username"
              value={email}
              onChange={(e) => {
                setEmail(e.target.value);
                setFieldErrors((current) => ({ ...current, email: undefined }));
              }}
              aria-invalid={Boolean(fieldErrors.email)}
              aria-describedby={fieldErrors.email ? 'login-email-error' : undefined}
              placeholder="student@example.com"
              className="w-full rounded-lg border border-slate-300 px-3.5 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
            />
            {fieldErrors.email && <p id="login-email-error" className="mt-1 text-sm text-rose-600">{fieldErrors.email}</p>}
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Mật khẩu</label>
            <div className="relative">
              <input
                type={showPassword ? 'text' : 'password'}
                autoComplete="current-password"
                value={password}
                onChange={(e) => {
                  setPassword(e.target.value);
                  setFieldErrors((current) => ({ ...current, password: undefined }));
                }}
                aria-invalid={Boolean(fieldErrors.password)}
                aria-describedby={fieldErrors.password ? 'login-password-error' : undefined}
                placeholder="••••••••"
                className="w-full rounded-lg border border-slate-300 px-3.5 py-2.5 pr-10 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
              />
              <button
                type="button"
                aria-label={showPassword ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'}
                aria-pressed={showPassword}
                onClick={() => setShowPassword((visible) => !visible)}
                className="absolute inset-y-0 right-0 flex items-center px-3 text-slate-500 hover:text-indigo-600"
              >
                {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
              </button>
            </div>
            {fieldErrors.password && <p id="login-password-error" className="mt-1 text-sm text-rose-600">{fieldErrors.password}</p>}
          </div>
          <button
            type="submit"
            disabled={loading}
            className="w-full rounded-lg bg-indigo-600 hover:bg-indigo-700 disabled:opacity-50 text-white font-medium py-2.5 text-sm transition"
          >
            {loading ? 'Đang đăng nhập...' : 'Đăng nhập'}
          </button>
        </form>

        <div className="my-5 flex items-center gap-3 text-xs text-slate-400">
          <span className="h-px flex-1 bg-slate-200" />
          <span>HOẶC</span>
          <span className="h-px flex-1 bg-slate-200" />
        </div>
        {googleClientId ? (
          <div ref={googleButtonRef} className="flex min-h-10 justify-center" />
        ) : (
          <>
            <button
              type="button"
              disabled
              className="flex w-full items-center justify-center gap-3 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 opacity-75"
            >
              <svg aria-hidden="true" viewBox="0 0 48 48" className="h-5 w-5">
                <path fill="#4285F4" d="M43.611 20.083H42V20H24v8h11.303C33.653 32.657 29.223 36 24 36c-6.627 0-12-5.373-12-12s5.373-12 12-12c3.059 0 5.842 1.154 7.961 3.039l5.657-5.657C34.045 6.053 29.281 4 24 4 12.955 4 4 12.955 4 24s8.955 20 20 20 20-8.955 20-20c0-1.341-.138-2.65-.389-3.917Z" />
                <path fill="#34A853" d="M24 44c5.176 0 9.86-1.981 13.409-5.208l-6.19-5.238C29.14 35.1 26.715 36 24 36c-5.202 0-9.617-3.317-11.284-7.946l-6.525 5.03C9.507 39.836 16.243 44 24 44Z" />
                <path fill="#FBBC05" d="M12.716 28.054A11.94 11.94 0 0 1 12 24c0-1.563.3-3.055.84-4.43l-6.534-4.88A19.9 19.9 0 0 0 4 24c0 2.562.482 5.01 1.349 7.263l7.367-3.209Z" />
                <path fill="#EA4335" d="M24 12c3.059 0 5.842 1.154 7.961 3.039l5.657-5.657C34.045 6.053 29.281 4 24 4c-7.682 0-14.344 4.337-17.694 10.691l6.574 4.819C14.661 15.108 18.968 12 24 12Z" />
              </svg>
              <span>Đăng nhập bằng Google</span>
            </button>
            <p className="mt-2 text-center text-xs text-slate-500">
              Chưa cấu hình VITE_GOOGLE_CLIENT_ID
            </p>
          </>
        )}

        <p className="mt-6 text-center text-sm text-slate-600">
          Chưa có tài khoản?{' '}
          <Link to="/register" className="font-semibold text-indigo-600 hover:underline">
            Đăng ký ngay
          </Link>
        </p>
      </div>
    </div>
  );
};
