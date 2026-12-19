import { AdminView, Scholarship, ScholarshipApplication, UserAccount } from '../types';
import { formatDate, getDaysRemaining, getScholarshipWindow } from '../utils/validation';
import { ApplicationStatusText, WindowStatusText } from './StatusText';

interface AdminOverviewProps {
  user: UserAccount;
  scholarships: Scholarship[];
  applications: ScholarshipApplication[];
  onNavigate: (view: AdminView) => void;
  onInspectApplication: (applicationId: string) => void;
}

export function AdminOverview({
  user,
  scholarships,
  applications,
  onNavigate,
  onInspectApplication,
}: AdminOverviewProps) {
  const pending = applications.filter(
    (a) => a.status === 'Submitted' || a.status === 'Under Review'
  );
  const approved = applications.filter((a) => a.status === 'Approved');
  const openScholarships = scholarships.filter(
    (s) => getScholarshipWindow(s.openingDate, s.deadline) === 'open'
  );

  const metrics = [
    {
      label: 'Total applications',
      value: String(applications.length),
      hint: 'Across all scholarships',
      onClick: () => onNavigate('applications'),
    },
    {
      label: 'Pending review',
      value: String(pending.length),
      hint: 'Submitted or under review',
      onClick: () => onNavigate('applications'),
    },
    {
      label: 'Approved awards',
      value: String(approved.length),
      hint: 'Single-award policy active',
      onClick: () => onNavigate('applications'),
    },
    {
      label: 'Open scholarships',
      value: String(openScholarships.length),
      hint: `${scholarships.length} total posted`,
      onClick: () => onNavigate('scholarships'),
    },
  ];

  const sortedSchedule = [...scholarships].sort((a, b) =>
    a.deadline.localeCompare(b.deadline)
  );

  return (
    <div className="space-y-6">
      <div>
        <h1 className="font-display text-2xl sm:text-[28px] font-semibold tracking-tight text-ink">
          Administrator Dashboard
        </h1>
        <p className="text-sm text-ink-muted mt-1">
          {user.fullName} · {user.department}
        </p>
      </div>

      <section
        aria-label="Cycle metrics"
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

      <div className="grid lg:grid-cols-12 gap-6 items-start">
        <section className="lg:col-span-7 bg-surface border border-line rounded-xl overflow-hidden">
          <div className="px-5 py-4 border-b border-line-soft flex items-center justify-between gap-4">
            <h2 className="font-display text-base font-semibold text-ink">
              Review queue
            </h2>
            <button
              type="button"
              onClick={() => onNavigate('applications')}
              className="text-xs font-medium text-sage hover:text-forest whitespace-nowrap shrink-0"
            >
              All applications
            </button>
          </div>

          {pending.length === 0 ? (
            <p className="px-5 py-12 text-sm text-ink-muted text-center">
              All submitted applications have been processed.
            </p>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left">
                <thead>
                  <tr className="border-b border-line-soft bg-canvas/60 text-xs font-medium text-ink-muted">
                    <th className="py-2.5 pl-5 pr-3 font-medium">Applicant</th>
                    <th className="py-2.5 px-3 font-medium">Scholarship</th>
                    <th className="py-2.5 px-3 font-medium text-right whitespace-nowrap">
                      CGPA
                    </th>
                    <th className="py-2.5 pl-3 pr-5 font-medium text-right whitespace-nowrap">
                      Status
                    </th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-line-soft">
                  {pending.slice(0, 6).map((app) => (
                    <tr
                      key={app.id}
                      onClick={() => onInspectApplication(app.id)}
                      tabIndex={0}
                      onKeyDown={(e) => {
                        if (e.key === 'Enter' || e.key === ' ') {
                          e.preventDefault();
                          onInspectApplication(app.id);
                        }
                      }}
                      className="hover:bg-subtle/70 cursor-pointer transition-colors"
                    >
                      <td className="py-3 pl-5 pr-3">
                        <p className="font-medium text-ink leading-snug">
                          {app.applicantName}
                        </p>
                        <p className="text-xs font-mono tabular-nums text-ink-muted mt-0.5">
                          {app.trackingId}
                        </p>
                      </td>
                      <td className="py-3 px-3 text-ink-secondary min-w-[180px]">
                        {app.scholarshipTitle}
                      </td>
                      <td className="py-3 px-3 text-right font-mono text-xs tabular-nums text-ink">
                        {app.cgpa}
                      </td>
                      <td className="py-3 pl-3 pr-5 text-right text-xs whitespace-nowrap">
                        <ApplicationStatusText status={app.status} />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>

        <section className="lg:col-span-5 bg-surface border border-line rounded-xl overflow-hidden">
          <div className="px-5 py-4 border-b border-line-soft flex items-center justify-between gap-4">
            <h2 className="font-display text-base font-semibold text-ink">
              Scholarship schedule
            </h2>
            <button
              type="button"
              onClick={() => onNavigate('scholarships')}
              className="text-xs font-medium text-sage hover:text-forest whitespace-nowrap shrink-0"
            >
              Manage
            </button>
          </div>
          <ul className="divide-y divide-line-soft">
            {sortedSchedule.slice(0, 6).map((item) => {
              const win = getScholarshipWindow(item.openingDate, item.deadline);
              const count = applications.filter(
                (a) => a.scholarshipTitle === item.title
              ).length;
              const days = getDaysRemaining(item.deadline);
              return (
                <li
                  key={item.id}
                  className="px-5 py-3 flex items-start justify-between gap-3 text-sm"
                >
                  <div className="min-w-0">
                    <p className="font-medium text-ink truncate">{item.title}</p>
                    <p className="text-xs text-ink-muted mt-0.5 tabular-nums">
                      {count} applicant{count === 1 ? '' : 's'} · Closes{' '}
                      {formatDate(item.deadline)}
                      {win === 'open' && days >= 0 ? ` (${days}d)` : ''}
                    </p>
                  </div>
                  <span className="text-xs shrink-0 pt-0.5">
                    <WindowStatusText status={win} />
                  </span>
                </li>
              );
            })}
          </ul>
        </section>
      </div>
    </div>
  );
}
