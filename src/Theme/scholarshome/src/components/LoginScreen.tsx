import { FormEvent, useRef, useState } from 'react';
import { ArrowRight } from 'lucide-react';
import { UserAccount, UserRole } from '../types';
import { isValidEmailSyntax, normalizeEmail } from '../utils/validation';
import { BrandMark } from './BrandMark';

const MAX_FAILED_ATTEMPTS = 5;

interface LoginScreenProps {
  accounts: UserAccount[];
  openScholarshipCount: number;
  onLoginSuccess: (user: UserAccount) => void;
  onRegisterAccount: (account: Omit<UserAccount, 'id' | 'role' | 'department'>) => {
    ok: boolean;
    message: string;
  };
}

type AuthMode = 'login' | 'signup';

interface StatusMessage {
  text: string;
  tone: 'error' | 'success';
}

export function LoginScreen({
  accounts,
  openScholarshipCount,
  onLoginSuccess,
  onRegisterAccount,
}: LoginScreenProps) {
  const [mode, setMode] = useState<AuthMode>('login');

  // Login fields
  const [role, setRole] = useState<UserRole>('Student');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [failedAttempts, setFailedAttempts] = useState(0);
  const [loginMessage, setLoginMessage] = useState<StatusMessage | null>(null);

  // Signup fields
  const [fullName, setFullName] = useState('');
  const [signupEmail, setSignupEmail] = useState('');
  const [registrationNumber, setRegistrationNumber] = useState('');
  const [signupPassword, setSignupPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [showSignupPasswords, setShowSignupPasswords] = useState(false);
  const [signupMessage, setSignupMessage] = useState<StatusMessage | null>(null);

  const loginEmailRef = useRef<HTMLInputElement>(null);
  const locked = failedAttempts >= MAX_FAILED_ATTEMPTS;

  const switchToLogin = (prefillEmail?: string, notice?: StatusMessage) => {
    setMode('login');
    setSignupMessage(null);
    setLoginMessage(notice ?? null);
    if (prefillEmail !== undefined) {
      setEmail(prefillEmail);
    }
  };

  const switchToSignup = () => {
    setMode('signup');
    setLoginMessage(null);
    setSignupMessage(null);
  };

  const handleClearLogin = () => {
    setEmail('');
    setPassword('');
    setLoginMessage(null);
    loginEmailRef.current?.focus();
  };

  const handleUnlock = () => {
    setFailedAttempts(0);
    setLoginMessage(null);
    setPassword('');
    loginEmailRef.current?.focus();
  };

  const handleLoginSubmit = (event: FormEvent) => {
    event.preventDefault();
    if (locked) return;

    const normalized = normalizeEmail(email);
    if (!normalized || !password) {
      setLoginMessage({
        text: 'Enter both your university email and password.',
        tone: 'error',
      });
      return;
    }

    const matched = accounts.find(
      (account) =>
        normalizeEmail(account.email) === normalized &&
        account.role === role &&
        account.passcode === password
    );

    if (!matched) {
      const nextAttempts = failedAttempts + 1;
      setFailedAttempts(nextAttempts);
      setPassword('');
      if (nextAttempts >= MAX_FAILED_ATTEMPTS) {
        setLoginMessage({
          text: 'Too many failed attempts. Sign-in has been temporarily locked.',
          tone: 'error',
        });
      } else {
        const remaining = MAX_FAILED_ATTEMPTS - nextAttempts;
        const roleMismatch = accounts.some(
          (account) =>
            normalizeEmail(account.email) === normalized &&
            account.role !== role
        );
        setLoginMessage({
          text: roleMismatch
            ? `No ${role.toLowerCase()} account matches this email. Check the selected role (${remaining} left).`
            : `Invalid email or password. ${remaining} attempt${remaining === 1 ? '' : 's'} remaining.`,
          tone: 'error',
        });
      }
      return;
    }

    setFailedAttempts(0);
    setEmail('');
    setPassword('');
    setLoginMessage(null);
    onLoginSuccess(matched);
  };

  const handleSignupSubmit = (event: FormEvent) => {
    event.preventDefault();
    const trimmedName = fullName.trim();
    const normalized = normalizeEmail(signupEmail);
    const trimmedReg = registrationNumber.trim();

    if (!trimmedName || !normalized || !trimmedReg || !signupPassword || !confirmPassword) {
      setSignupMessage({
        text: 'Complete every field before creating your account.',
        tone: 'error',
      });
      return;
    }

    if (!isValidEmailSyntax(normalized)) {
      setSignupMessage({
        text: 'Enter a valid university email address.',
        tone: 'error',
      });
      return;
    }

    if (signupPassword.length < 6) {
      setSignupMessage({
        text: 'Password must be at least 6 characters long.',
        tone: 'error',
      });
      return;
    }

    if (signupPassword !== confirmPassword) {
      setSignupMessage({
        text: 'Passwords do not match. Re-enter both fields.',
        tone: 'error',
      });
      return;
    }

    const result = onRegisterAccount({
      fullName: trimmedName,
      email: normalized,
      registrationNumber: trimmedReg,
      passcode: signupPassword,
    });

    if (!result.ok) {
      setSignupMessage({ text: result.message, tone: 'error' });
      return;
    }

    setFullName('');
    setSignupEmail('');
    setRegistrationNumber('');
    setSignupPassword('');
    setConfirmPassword('');
    setRole('Student');
    switchToLogin(normalized, { text: result.message, tone: 'success' });
  };

  const demoStudent = accounts.find((a) => a.role === 'Student');
  const demoAdmin = accounts.find((a) => a.role === 'Admin');

  return (
    <div className="min-h-screen grid lg:grid-cols-12 bg-canvas">
      {/* Left institutional panel */}
      <aside className="hidden lg:flex lg:col-span-5 bg-forest-deep text-white flex-col justify-between p-12 relative overflow-hidden">
        {/* Subtle architectural line grid (no text watermarks) */}
        <svg
          className="absolute inset-0 h-full w-full opacity-[0.07] pointer-events-none"
          xmlns="http://www.w3.org/2000/svg"
          aria-hidden="true"
        >
          <defs>
            <pattern
              id="sh-grid"
              width="56"
              height="56"
              patternUnits="userSpaceOnUse"
            >
              <path
                d="M 56 0 L 0 0 0 56"
                fill="none"
                stroke="#FFFFFF"
                strokeWidth="1"
              />
            </pattern>
          </defs>
          <rect width="100%" height="100%" fill="url(#sh-grid)" />
        </svg>

        <div className="relative z-10 flex items-center gap-3">
          <BrandMark className="h-9 w-9 text-sage" />
          <div>
            <p className="font-display text-xl font-bold tracking-tight leading-none text-white">
              ScholarsHome
            </p>
            <p className="text-xs text-white/75 mt-1 tracking-wide">
              Scholarship management system
            </p>
          </div>
        </div>

        <div className="relative z-10 max-w-md space-y-6">
          <h1 className="font-display text-4xl font-semibold tracking-tight leading-[1.14] text-white">
            Manage every scholarship cycle from one clear portal.
          </h1>
          <p className="text-[15px] leading-relaxed text-white/80">
            Browse need-based and merit-based university awards, save draft
            applications automatically, upload supporting documents, and follow
            committee feedback as decisions are released.
          </p>
        </div>

        <dl className="relative z-10 border-t border-white/15 pt-6 grid grid-cols-1 gap-4 text-sm">
          <div className="flex items-baseline justify-between gap-4 border-b border-white/10 pb-3">
            <dt className="text-white/70">Academic cycle</dt>
            <dd className="font-medium text-white tabular-nums">2026–2027</dd>
          </div>
          <div className="flex items-baseline justify-between gap-4 border-b border-white/10 pb-3">
            <dt className="text-white/70">Open scholarships</dt>
            <dd className="font-medium text-white tabular-nums">
              {openScholarshipCount} active advertisements
            </dd>
          </div>
          <div className="flex items-baseline justify-between gap-4">
            <dt className="text-white/70">Award policy</dt>
            <dd className="font-medium text-white">One approved award per student</dd>
          </div>
        </dl>
      </aside>

      {/* Right auth panel */}
      <main className="lg:col-span-7 flex flex-col justify-between px-5 py-8 sm:px-10 lg:px-16">
        <div className="flex items-center justify-between gap-4">
          <div className="flex items-center gap-2.5 lg:invisible">
            <BrandMark className="h-7 w-7 text-forest" />
            <span className="font-display text-lg font-bold tracking-tight text-ink whitespace-nowrap">
              ScholarsHome
            </span>
          </div>
          <span className="text-sm font-medium text-ink-muted whitespace-nowrap">
            {mode === 'login' ? 'Login' : 'Create account'}
          </span>
        </div>

        <div className="w-full max-w-[440px] mx-auto my-8">
          <div className="bg-surface border border-line rounded-xl p-6 sm:p-8">
            <div className="mb-6">
              <h2 className="font-display text-2xl font-semibold tracking-tight text-ink">
                {mode === 'login' ? 'Sign in to your account' : 'Create student account'}
              </h2>
              <p className="text-sm text-ink-muted mt-1.5">
                {mode === 'login'
                  ? 'Select your role and enter your university credentials.'
                  : 'Register with your university email and registration number.'}
              </p>
            </div>

            {mode === 'login' ? (
              <form onSubmit={handleLoginSubmit} noValidate className="space-y-4">
                <fieldset>
                  <legend className="block text-sm font-medium text-ink-secondary mb-2">
                    Login as
                  </legend>
                  <div className="grid grid-cols-2 gap-1 p-1 bg-subtle rounded-lg">
                    {(['Student', 'Admin'] as const).map((option) => {
                      const active = role === option;
                      return (
                        <label
                          key={option}
                          className={`flex items-center justify-center gap-2 py-2 px-3 rounded-md text-sm font-medium transition-colors duration-150 whitespace-nowrap ${
                            active
                              ? 'bg-surface text-forest shadow-xs'
                              : 'text-ink-muted hover:text-ink'
                          }`}
                        >
                          <input
                            type="radio"
                            name="role"
                            value={option}
                            checked={active}
                            onChange={() => {
                              setRole(option);
                              setLoginMessage(null);
                            }}
                            className="sr-only"
                          />
                          {option}
                        </label>
                      );
                    })}
                  </div>
                </fieldset>

                <div>
                  <label
                    htmlFor="login-email"
                    className="block text-sm font-medium text-ink-secondary mb-1.5"
                  >
                    University email
                  </label>
                  <input
                    ref={loginEmailRef}
                    id="login-email"
                    type="email"
                    autoComplete="email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder={
                      role === 'Student'
                        ? 'name@student.qau.edu.pk'
                        : 'scholarships@qau.edu.pk'
                    }
                    className="w-full h-10 px-3 rounded-lg border border-line bg-surface text-sm text-ink placeholder:text-ink-faint focus:border-forest transition-colors"
                  />
                </div>

                <div>
                  <label
                    htmlFor="login-password"
                    className="block text-sm font-medium text-ink-secondary mb-1.5"
                  >
                    Password
                  </label>
                  <input
                    id="login-password"
                    type={showPassword ? 'text' : 'password'}
                    autoComplete="current-password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    placeholder="Enter your password"
                    className="w-full h-10 px-3 rounded-lg border border-line bg-surface text-sm text-ink placeholder:text-ink-faint focus:border-forest transition-colors"
                  />
                </div>

                <div className="flex items-center justify-between gap-3">
                  <label
                    htmlFor="login-show-password"
                    className="inline-flex items-center gap-2 text-sm text-ink-secondary select-none"
                  >
                    <input
                      id="login-show-password"
                      type="checkbox"
                      checked={showPassword}
                      onChange={(e) => setShowPassword(e.target.checked)}
                      className="h-4 w-4 rounded border-line accent-forest"
                    />
                    Show password
                  </label>
                  {locked && (
                    <button
                      type="button"
                      onClick={handleUnlock}
                      className="text-xs font-medium text-sage hover:text-forest underline underline-offset-2 whitespace-nowrap"
                    >
                      Reset lockout
                    </button>
                  )}
                </div>

                {loginMessage && (
                  <p
                    role="alert"
                    className={`text-sm rounded-lg px-3 py-2 border ${
                      loginMessage.tone === 'success'
                        ? 'bg-ok-bg border-ok-line text-ok'
                        : 'bg-err-bg border-err-line text-err'
                    }`}
                  >
                    {loginMessage.text}
                  </p>
                )}

                <div className="pt-1 flex items-center gap-2.5">
                  <button
                    type="submit"
                    disabled={locked}
                    className="flex-1 h-10 px-4 rounded-lg bg-forest text-white text-sm font-medium hover:bg-forest-hover disabled:opacity-50 disabled:cursor-not-allowed transition-colors duration-150 whitespace-nowrap"
                  >
                    Login
                  </button>
                  <button
                    type="button"
                    onClick={handleClearLogin}
                    className="h-10 px-4 rounded-lg border border-line bg-surface text-sm font-medium text-ink-secondary hover:bg-subtle transition-colors duration-150 whitespace-nowrap"
                  >
                    Clear
                  </button>
                </div>

                <div className="pt-2 text-center">
                  <button
                    type="button"
                    onClick={switchToSignup}
                    className="text-sm font-medium text-sage hover:text-forest transition-colors whitespace-nowrap"
                  >
                    New student? Create account
                  </button>
                </div>
              </form>
            ) : (
              <form onSubmit={handleSignupSubmit} noValidate className="space-y-3.5">
                <div>
                  <label
                    htmlFor="signup-name"
                    className="block text-sm font-medium text-ink-secondary mb-1.5"
                  >
                    Full name
                  </label>
                  <input
                    id="signup-name"
                    type="text"
                    autoComplete="name"
                    value={fullName}
                    onChange={(e) => setFullName(e.target.value)}
                    placeholder="e.g. Zainab Farooq"
                    className="w-full h-10 px-3 rounded-lg border border-line bg-surface text-sm text-ink placeholder:text-ink-faint focus:border-forest transition-colors"
                  />
                </div>

                <div>
                  <label
                    htmlFor="signup-email"
                    className="block text-sm font-medium text-ink-secondary mb-1.5"
                  >
                    University email
                  </label>
                  <input
                    id="signup-email"
                    type="email"
                    autoComplete="email"
                    value={signupEmail}
                    onChange={(e) => setSignupEmail(e.target.value)}
                    placeholder="name@student.qau.edu.pk"
                    className="w-full h-10 px-3 rounded-lg border border-line bg-surface text-sm text-ink placeholder:text-ink-faint focus:border-forest transition-colors"
                  />
                </div>

                <div>
                  <label
                    htmlFor="signup-reg"
                    className="block text-sm font-medium text-ink-secondary mb-1.5"
                  >
                    Registration number
                  </label>
                  <input
                    id="signup-reg"
                    type="text"
                    value={registrationNumber}
                    onChange={(e) => setRegistrationNumber(e.target.value)}
                    placeholder="e.g. 04072413052"
                    className="w-full h-10 px-3 rounded-lg border border-line bg-surface text-sm font-mono tabular-nums text-ink placeholder:font-sans placeholder:text-ink-faint focus:border-forest transition-colors"
                  />
                </div>

                <div className="grid sm:grid-cols-2 gap-3">
                  <div>
                    <label
                      htmlFor="signup-password"
                      className="block text-sm font-medium text-ink-secondary mb-1.5"
                    >
                      Password
                    </label>
                    <input
                      id="signup-password"
                      type={showSignupPasswords ? 'text' : 'password'}
                      autoComplete="new-password"
                      value={signupPassword}
                      onChange={(e) => setSignupPassword(e.target.value)}
                      placeholder="Min. 6 characters"
                      className="w-full h-10 px-3 rounded-lg border border-line bg-surface text-sm text-ink placeholder:text-ink-faint focus:border-forest transition-colors"
                    />
                  </div>
                  <div>
                    <label
                      htmlFor="signup-confirm"
                      className="block text-sm font-medium text-ink-secondary mb-1.5"
                    >
                      Confirm password
                    </label>
                    <input
                      id="signup-confirm"
                      type={showSignupPasswords ? 'text' : 'password'}
                      autoComplete="new-password"
                      value={confirmPassword}
                      onChange={(e) => setConfirmPassword(e.target.value)}
                      placeholder="Repeat password"
                      className="w-full h-10 px-3 rounded-lg border border-line bg-surface text-sm text-ink placeholder:text-ink-faint focus:border-forest transition-colors"
                    />
                  </div>
                </div>

                <label
                  htmlFor="signup-show-passwords"
                  className="inline-flex items-center gap-2 text-sm text-ink-secondary select-none pt-0.5"
                >
                  <input
                    id="signup-show-passwords"
                    type="checkbox"
                    checked={showSignupPasswords}
                    onChange={(e) => setShowSignupPasswords(e.target.checked)}
                    className="h-4 w-4 rounded border-line accent-forest"
                  />
                  Show passwords
                </label>

                {signupMessage && (
                  <p
                    role="alert"
                    className={`text-sm rounded-lg px-3 py-2 border ${
                      signupMessage.tone === 'success'
                        ? 'bg-ok-bg border-ok-line text-ok'
                        : 'bg-err-bg border-err-line text-err'
                    }`}
                  >
                    {signupMessage.text}
                  </p>
                )}

                <div className="pt-1.5 flex items-center gap-2.5">
                  <button
                    type="submit"
                    className="flex-1 h-10 px-4 rounded-lg bg-forest text-white text-sm font-medium hover:bg-forest-hover transition-colors duration-150 whitespace-nowrap"
                  >
                    Create account
                  </button>
                  <button
                    type="button"
                    onClick={() => switchToLogin()}
                    className="h-10 px-4 rounded-lg border border-line bg-surface text-sm font-medium text-ink-secondary hover:bg-subtle transition-colors duration-150 whitespace-nowrap"
                  >
                    Back to login
                  </button>
                </div>
              </form>
            )}

            {/* Quick sample portal entry for testing both roles */}
            {mode === 'login' && (demoStudent || demoAdmin) && (
              <div className="mt-6 pt-5 border-t border-line-soft">
                <p className="text-xs font-medium text-ink-muted mb-3">
                  Explore with a sample account
                </p>
                <div className="space-y-2">
                  {demoStudent && (
                    <button
                      type="button"
                      onClick={() => onLoginSuccess(demoStudent)}
                      className="w-full flex items-center justify-between gap-3 px-3 py-2.5 rounded-lg bg-canvas hover:bg-subtle text-left transition-colors duration-150"
                    >
                      <div className="min-w-0">
                        <p className="text-sm font-medium text-ink truncate">
                          {demoStudent.fullName}{' '}
                          <span className="font-normal text-ink-muted">· Student</span>
                        </p>
                        <p className="text-xs text-ink-muted truncate font-mono">
                          {demoStudent.email}
                        </p>
                      </div>
                      <ArrowRight className="h-4 w-4 text-ink-muted shrink-0" />
                    </button>
                  )}
                  {demoAdmin && (
                    <button
                      type="button"
                      onClick={() => onLoginSuccess(demoAdmin)}
                      className="w-full flex items-center justify-between gap-3 px-3 py-2.5 rounded-lg bg-canvas hover:bg-subtle text-left transition-colors duration-150"
                    >
                      <div className="min-w-0">
                        <p className="text-sm font-medium text-ink truncate">
                          {demoAdmin.fullName}{' '}
                          <span className="font-normal text-ink-muted">· Admin</span>
                        </p>
                        <p className="text-xs text-ink-muted truncate font-mono">
                          {demoAdmin.email}
                        </p>
                      </div>
                      <ArrowRight className="h-4 w-4 text-ink-muted shrink-0" />
                    </button>
                  )}
                </div>
              </div>
            )}
          </div>
        </div>

        <p className="text-xs text-ink-muted text-center">
          Office of Student Financial Assistance · ScholarsHome
        </p>
      </main>
    </div>
  );
}
