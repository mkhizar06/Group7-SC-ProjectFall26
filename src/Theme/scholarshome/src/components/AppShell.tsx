import { ReactNode, useEffect, useState } from 'react';
import {
  ArrowLeftRight,
  Bell,
  BookOpen,
  ClipboardCheck,
  FilePenLine,
  LayoutDashboard,
  LogOut,
  Menu,
  X,
} from 'lucide-react';
import { AdminView, StudentView, UserAccount } from '../types';
import { BrandMark } from './BrandMark';

interface NavItem {
  id: string;
  label: string;
  icon: typeof LayoutDashboard;
  count?: number;
}

interface AppShellProps {
  user: UserAccount;
  activeView: StudentView | AdminView;
  pageTitle: string;
  unreadCount: number;
  pendingReviewCount: number;
  hasDraft: boolean;
  onNavigateStudent: (view: StudentView) => void;
  onNavigateAdmin: (view: AdminView) => void;
  onSwitchRole: () => void;
  onSignOut: () => void;
  topAction?: ReactNode;
  children: ReactNode;
}

function getInitials(name: string): string {
  const parts = name
    .replace(/^(Dr\.|Prof\.|Mr\.|Ms\.)\s+/i, '')
    .trim()
    .split(/\s+/);
  if (parts.length === 0) return 'SH';
  if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase();
  return `${parts[0][0]}${parts[parts.length - 1][0]}`.toUpperCase();
}

export function AppShell({
  user,
  activeView,
  pageTitle,
  unreadCount,
  pendingReviewCount,
  hasDraft,
  onNavigateStudent,
  onNavigateAdmin,
  onSwitchRole,
  onSignOut,
  topAction,
  children,
}: AppShellProps) {
  const [mobileOpen, setMobileOpen] = useState(false);

  useEffect(() => {
    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') setMobileOpen(false);
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, []);

  const navItems: NavItem[] =
    user.role === 'Student'
      ? [
          { id: 'overview', label: 'Dashboard', icon: LayoutDashboard },
          { id: 'scholarships', label: 'Scholarships', icon: BookOpen },
          {
            id: 'apply',
            label: 'Apply',
            icon: FilePenLine,
            count: hasDraft ? 1 : undefined,
          },
          { id: 'feedback', label: 'Feedback', icon: ClipboardCheck },
          {
            id: 'notifications',
            label: 'Notifications',
            icon: Bell,
            count: unreadCount > 0 ? unreadCount : undefined,
          },
        ]
      : [
          { id: 'overview', label: 'Dashboard', icon: LayoutDashboard },
          {
            id: 'applications',
            label: 'Applications',
            icon: ClipboardCheck,
            count: pendingReviewCount > 0 ? pendingReviewCount : undefined,
          },
          { id: 'scholarships', label: 'Scholarships', icon: BookOpen },
        ];

  const handleSelect = (id: string) => {
    setMobileOpen(false);
    if (user.role === 'Student') {
      onNavigateStudent(id as StudentView);
    } else {
      onNavigateAdmin(id as AdminView);
    }
  };

  const sidebarContent = (
    <div className="flex flex-col h-full bg-surface">
      {/* Brand zone */}
      <div className="h-14 px-5 flex items-center justify-between border-b border-line-soft shrink-0">
        <button
          type="button"
          onClick={() => handleSelect('overview')}
          className="flex items-center gap-2.5 text-left whitespace-nowrap shrink-0"
        >
          <BrandMark className="h-7 w-7 text-forest shrink-0" />
          <span className="font-display text-[17px] font-bold tracking-tight text-ink whitespace-nowrap">
            ScholarsHome
          </span>
        </button>
        <button
          type="button"
          onClick={() => setMobileOpen(false)}
          aria-label="Close navigation menu"
          className="lg:hidden h-9 w-9 flex items-center justify-center rounded-lg text-ink-muted hover:bg-subtle hover:text-ink"
        >
          <X className="h-5 w-5" />
        </button>
      </div>

      {/* Navigation links */}
      <nav aria-label="Main navigation" className="flex-1 px-3 py-4 space-y-1 overflow-y-auto">
        {navItems.map((item) => {
          const Icon = item.icon;
          const active = activeView === item.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => handleSelect(item.id)}
              aria-current={active ? 'page' : undefined}
              className={`w-full flex items-center justify-between gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-colors duration-150 whitespace-nowrap ${
                active
                  ? 'bg-select text-forest'
                  : 'text-ink-secondary hover:bg-subtle hover:text-ink'
              }`}
            >
              <span className="flex items-center gap-2.5 min-w-0">
                <Icon
                  className={`h-[18px] w-[18px] shrink-0 ${
                    active ? 'text-forest' : 'text-ink-muted'
                  }`}
                />
                <span className="truncate">{item.label}</span>
              </span>
              {item.count !== undefined && (
                <span
                  className={`text-xs tabular-nums font-mono shrink-0 ${
                    active ? 'text-forest font-medium' : 'text-ink-muted'
                  }`}
                >
                  {item.id === 'apply' ? 'Draft' : item.count}
                </span>
              )}
            </button>
          );
        })}
      </nav>

      {/* Account footer */}
      <div className="p-3 border-t border-line-soft space-y-1 shrink-0">
        <div className="flex items-center gap-2.5 px-2.5 py-2">
          <div
            className="h-9 w-9 rounded-lg bg-forest-soft text-forest font-display font-semibold text-xs flex items-center justify-center shrink-0"
            aria-hidden="true"
          >
            {getInitials(user.fullName)}
          </div>
          <div className="min-w-0">
            <p className="text-sm font-medium text-ink truncate leading-tight">
              {user.fullName}
            </p>
            <p className="text-xs text-ink-muted truncate mt-0.5 tabular-nums">
              {user.role} · {user.registrationNumber}
            </p>
          </div>
        </div>

        <button
          type="button"
          onClick={() => {
            setMobileOpen(false);
            onSwitchRole();
          }}
          className="w-full flex items-center gap-2.5 px-2.5 py-2 rounded-lg text-xs font-medium text-ink-secondary hover:bg-subtle hover:text-ink transition-colors duration-150 whitespace-nowrap"
        >
          <ArrowLeftRight className="h-3.5 w-3.5 text-ink-muted shrink-0" />
          Switch to {user.role === 'Student' ? 'admin' : 'student'} view
        </button>

        <button
          type="button"
          onClick={() => {
            setMobileOpen(false);
            onSignOut();
          }}
          className="w-full flex items-center gap-2.5 px-2.5 py-2 rounded-lg text-xs font-medium text-ink-secondary hover:bg-subtle hover:text-ink transition-colors duration-150 whitespace-nowrap"
        >
          <LogOut className="h-3.5 w-3.5 text-ink-muted shrink-0" />
          Sign out
        </button>
      </div>
    </div>
  );

  return (
    <div className="min-h-screen flex bg-canvas text-ink">
      {/* Desktop sidebar */}
      <aside className="hidden lg:block w-64 shrink-0 border-r border-line sticky top-0 h-screen">
        {sidebarContent}
      </aside>

      {/* Mobile slide-over drawer */}
      {mobileOpen && (
        <div className="fixed inset-0 z-40 lg:hidden flex">
          <button
            type="button"
            aria-label="Close navigation backdrop"
            onClick={() => setMobileOpen(false)}
            className="fixed inset-0 bg-ink/35 transition-opacity"
          />
          <aside className="relative z-10 w-64 max-w-[82vw] h-full border-r border-line shadow-lg">
            {sidebarContent}
          </aside>
        </div>
      )}

      {/* Main viewport */}
      <div className="flex-1 min-w-0 flex flex-col">
        <header className="sticky top-0 z-20 h-14 bg-canvas/95 backdrop-blur-xs border-b border-line px-4 sm:px-6 lg:px-8 flex items-center justify-between gap-4">
          <div className="flex items-center gap-2.5 min-w-0">
            <button
              type="button"
              onClick={() => setMobileOpen(true)}
              aria-label="Open navigation menu"
              className="lg:hidden h-10 w-10 -ml-2 flex items-center justify-center rounded-lg text-ink-secondary hover:bg-subtle hover:text-ink shrink-0"
            >
              <Menu className="h-5 w-5" />
            </button>

            <nav aria-label="Breadcrumb" className="flex items-center gap-2 text-sm min-w-0">
              <button
                type="button"
                onClick={() => handleSelect('overview')}
                className="text-ink-muted hover:text-ink transition-colors whitespace-nowrap shrink-0"
              >
                {user.role === 'Student' ? 'Student' : 'Admin'}
              </button>
              <span className="text-ink-faint select-none" aria-hidden="true">
                /
              </span>
              <span className="font-medium text-ink truncate">{pageTitle}</span>
            </nav>
          </div>

          {topAction && <div className="shrink-0">{topAction}</div>}
        </header>

        <main className="flex-1 px-4 py-6 sm:px-6 lg:px-8 lg:py-8 max-w-[1320px] w-full mx-auto">
          {children}
        </main>
      </div>
    </div>
  );
}
