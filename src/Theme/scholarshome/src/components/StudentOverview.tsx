import { ArrowRight } from 'lucide-react';
import {
  Scholarship,
  ScholarshipApplication,
  ScholarshipDraft,
  StudentNotification,
  StudentView,
  UserAccount,
} from '../types';
import {
  SINGLE_AWARD_NOTE,
  formatDate,
  formatTimeShort,
  getDaysRemaining,
  getScholarshipWindow,
} from '../utils/validation';
import { ApplicationStatusText } from './StatusText';

interface StudentOverviewProps {
  user: UserAccount;
  scholarships: Scholarship[];
  applications: ScholarshipApplication[];
  notifications: StudentNotification[];
  draft: ScholarshipDraft | null;
  onNavigate: (view: StudentView) => void;
  onOpenScholarship: (scholarshipId: string) => void;
  onResumeDraft: () => void;
  onOpenFeedback: (trackingId: string) => void;
}

export function StudentOverview({
  user,
  scholarships,
  applications,
  notifications,
  draft,
  onNavigate,
  onOpenScholarship,
  onResumeDraft,
  onOpenFeedback,
}: StudentOverviewProps) {
  const firstName = user.fullName.trim().split(/\s+/)[0] || user.fullName;

  const openScholarships = scholarships
    .filter((s) => getScholarshipWindow(s.openingDate, s.deadline) === 'open')
    .sort((a, b) => a.deadline.localeCompare(b.deadline));

  const unreadCount = notifications.filter((n) => !n.read).length;
  const approvedApp = applications.find((a) => a.status === 'Approved');
  const recentNotifications = notifications.slice(0, 4);
  const recentApplications = applications.slice(0, 3);

  const metrics = [
    {
      label: 'Open scholarships',
      value: String(openScholarships.length),
      hint: 'Accepting applications',
      onClick: () => onNavigate('scholarships'),
    },
    {
      label: 'Submitted applications',
      value: String(applications.length),
      hint: approvedApp ? '1 award approved' : 'Current & past cycles',
      onClick: () => onNavigate('feedback'),
    },
    {
      label: 'Saved draft',
      value: draft ? '1' : '0',
      hint: draft ? `Updated ${formatTimeShort(draft.updatedAt)}` : 'None in progress',
      onClick: () => (draft ? onResumeDraft() : onNavigate('apply')),
    },
    {
      label: 'Unread notifications',
      value: String(unreadCount),
      hint: unreadCount === 0 ? 'All caught up' : 'Pending review',
      onClick: () => onNavigate('notifications'),
    },
  ];

  return (
    <div className="space-y-6">
      {/* Page header */}
      <div>
        <h1 className="font-display text-2xl sm:text-[28px] font-semibold tracking-tight text-ink">
          Welcome back, {firstName}
        </h1>
        <p className="text-sm text-ink-muted mt-1">
          {user.department} · Reg.{' '}
          <span className="font-mono tabular-nums">{user.registrationNumber}</span> ·
          2026–27 cycle
        </p>
      </div>

      {/* Contextual notices */}
      {approvedApp && (
        <div className="bg-ok-bg border border-ok-line rounded-xl px-5 py-3.5 flex flex-wrap items-center justify-between gap-3">
          <div className="text-sm text-ok">
            <span className="font-semibold">
              {approvedApp.scholarshipTitle} approved.
            </span>{' '}
            <span className="text-ink-secondary">{SINGLE_AWARD_NOTE}</span>
          </div>
          <button
            type="button"
            onClick={() => onOpenFeedback(approvedApp.trackingId)}
            className="text-sm font-medium text-ok hover:underline underline-offset-2 whitespace-nowrap shrink-0"
          >
            View decision
          </button>
        </div>
      )}

      {draft && (
        <div className="bg-forest-soft border border-sage-line rounded-xl px-5 py-3.5 flex flex-wrap items-center justify-between gap-3">
          <div className="min-w-0">
            <p className="text-sm font-medium text-ink">
              Draft saved for {draft.scholarshipTitle || 'scholarship application'}
            </p>
            <p className="text-xs text-ink-muted mt-0.5 tabular-nums">
              {draft.category}-based · Last saved {formatDate(draft.updatedAt)} at{' '}
              {formatTimeShort(draft.updatedAt)}
            </p>
          </div>
          <button
            type="button"
            onClick={onResumeDraft}
            className="h-9 px-4 rounded-lg bg-forest text-white text-sm font-medium hover:bg-forest-hover transition-colors duration-150 inline-flex items-center gap-1.5 whitespace-nowrap shrink-0"
          >
            Resume draft
            <ArrowRight className="h-4 w-4" />
          </button>
        </div>
      )}

      {/* 4-column flat hairline KPI strip */}
      <section
        aria-label="Account summary"
        className="grid grid-cols-2 lg:grid-cols-4 gap-px bg-line-soft border border-line rounded-xl overflow-hidden"
      >
        {metrics.map((metric) => (
          <button
            key={metric.label}
            type="button"
            onClick={metric.onClick}
            className="bg-surface hover:bg-canvas px-5 py-5 text-left transition-colors duration-150 focus-visible:relative focus-visible:z-10"
          >
            <p className="text-xs font-medium text-ink-muted">{metric.label}</p>
            <p className="font-display text-3xl font-semibold tracking-tight text-ink tabular-nums mt-2">
              {metric.value}
            </p>
            <p className="text-xs text-ink-muted mt-1.5 truncate">{metric.hint}</p>
          </button>
        ))}
      </section>

      {/* Main 2-column content */}
      <div className="grid lg:grid-cols-12 gap-6 items-start">
        {/* Closing soon table */}
        <section className="lg:col-span-7 bg-surface border border-line rounded-xl overflow-hidden">
          <div className="px-5 py-4 border-b border-line-soft flex items-center justify-between gap-4">
            <h2 className="font-display text-base font-semibold text-ink">
              Open scholarships
            </h2>
            <button
              type="button"
              onClick={() => onNavigate('scholarships')}
              className="text-xs font-medium text-sage hover:text-forest transition-colors whitespace-nowrap shrink-0"
            >
              View all
            </button>
          </div>

          {openScholarships.length === 0 ? (
            <div className="px-5 py-12 text-center">
              <p className="text-sm text-ink-muted">
                No scholarships are currently open for submission.
              </p>
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left">
                <thead>
                  <tr className="border-b border-line-soft text-xs font-medium text-ink-muted bg-canvas/60">
                    <th className="py-2.5 pl-5 pr-3 font-medium">Title</th>
                    <th className="py-2.5 px-3 font-medium whitespace-nowrap">Program</th>
                    <th className="py-2.5 px-3 font-medium whitespace-nowrap">Deadline</th>
                    <th className="py-2.5 pl-3 pr-5 font-medium text-right whitespace-nowrap">
                      Remaining
                    </th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-line-soft">
                  {openScholarships.slice(0, 5).map((item) => {
                    const days = getDaysRemaining(item.deadline);
                    return (
                      <tr
                        key={item.id}
                        onClick={() => onOpenScholarship(item.id)}
                        tabIndex={0}
                        onKeyDown={(e) => {
                          if (e.key === 'Enter' || e.key === ' ') {
                            e.preventDefault();
                            onOpenScholarship(item.id);
                          }
                        }}
                        className="hover:bg-subtle/70 cursor-pointer transition-colors duration-100"
                      >
                        <td className="py-3 pl-5 pr-3">
                          <p className="font-medium text-ink leading-snug">{item.title}</p>
                          <p className="text-xs text-ink-muted mt-0.5">
                            {item.category}-based · {item.coverage}
                          </p>
                        </td>
                        <td className="py-3 px-3 text-ink-secondary whitespace-nowrap">
                          {item.program}
                        </td>
                        <td className="py-3 px-3 text-ink-secondary font-mono text-xs tabular-nums whitespace-nowrap">
                          {formatDate(item.deadline)}
                        </td>
                        <td
                          className={`py-3 pl-3 pr-5 text-right text-xs tabular-nums whitespace-nowrap ${
                            days <= 14 ? 'text-warn font-medium' : 'text-ink-muted'
                          }`}
                        >
                          {days === 0 ? 'Today' : `${days}d left`}
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}
        </section>

        {/* Right column: Recent updates & applications */}
        <div className="lg:col-span-5 space-y-6">
          <section className="bg-surface border border-line rounded-xl overflow-hidden">
            <div className="px-5 py-4 border-b border-line-soft flex items-center justify-between gap-4">
              <h2 className="font-display text-base font-semibold text-ink">
                Recent notifications
              </h2>
              <button
                type="button"
                onClick={() => onNavigate('notifications')}
                className="text-xs font-medium text-sage hover:text-forest transition-colors whitespace-nowrap shrink-0"
              >
                View all
              </button>
            </div>

            {recentNotifications.length === 0 ? (
              <p className="px-5 py-8 text-sm text-ink-muted text-center">
                No notifications right now.
              </p>
            ) : (
              <ul className="divide-y divide-line-soft">
                {recentNotifications.map((note) => (
                  <li key={note.id} className="px-5 py-3.5">
                    <div className="flex items-center justify-between gap-2 text-xs text-ink-muted mb-1">
                      <span className={note.read ? '' : 'text-forest font-medium'}>
                        {note.type}
                        {!note.read ? ' · Unread' : ''}
                      </span>
                      <span className="font-mono tabular-nums shrink-0">
                        {formatDate(note.date)}
                      </span>
                    </div>
                    <p
                      className={`text-sm leading-snug ${
                        note.read ? 'text-ink-secondary' : 'text-ink font-medium'
                      }`}
                    >
                      {note.message}
                    </p>
                  </li>
                ))}
              </ul>
            )}
          </section>

          <section className="bg-surface border border-line rounded-xl overflow-hidden">
            <div className="px-5 py-4 border-b border-line-soft flex items-center justify-between gap-4">
              <h2 className="font-display text-base font-semibold text-ink">
                My applications
              </h2>
              <button
                type="button"
                onClick={() => onNavigate('feedback')}
                className="text-xs font-medium text-sage hover:text-forest transition-colors whitespace-nowrap shrink-0"
              >
                View feedback
              </button>
            </div>

            {recentApplications.length === 0 ? (
              <div className="px-5 py-8 text-center">
                <p className="text-sm text-ink-muted">
                  No submitted scholarship applications yet.
                </p>
                <button
                  type="button"
                  onClick={() => onNavigate('scholarships')}
                  className="mt-3 text-sm font-medium text-sage hover:text-forest"
                >
                  Browse scholarships
                </button>
              </div>
            ) : (
              <ul className="divide-y divide-line-soft">
                {recentApplications.map((app) => (
                  <li key={app.id}>
                    <button
                      type="button"
                      onClick={() => onOpenFeedback(app.trackingId)}
                      className="w-full px-5 py-3.5 text-left hover:bg-subtle/70 transition-colors flex items-start justify-between gap-3"
                    >
                      <div className="min-w-0">
                        <p className="text-sm font-medium text-ink truncate">
                          {app.scholarshipTitle}
                        </p>
                        <p className="text-xs text-ink-muted mt-0.5 font-mono tabular-nums">
                          {app.trackingId} · {formatDate(app.submittedAt)}
                        </p>
                      </div>
                      <span className="text-xs shrink-0 pt-0.5">
                        <ApplicationStatusText status={app.status} />
                      </span>
                    </button>
                  </li>
                ))}
              </ul>
            )}
          </section>
        </div>
      </div>
    </div>
  );
}
