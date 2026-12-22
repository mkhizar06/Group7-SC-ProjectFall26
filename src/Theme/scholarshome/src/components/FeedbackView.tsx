import { useEffect, useMemo, useState } from 'react';
import { Check, Copy, FileText, Search, X } from 'lucide-react';
import { ApplicationStatus, ScholarshipApplication } from '../types';
import { formatDate, formatFileSize } from '../utils/validation';
import { ApplicationStatusText } from './StatusText';

type StatusFilter = 'All' | ApplicationStatus;

const STATUS_FILTERS: StatusFilter[] = [
  'All',
  'Submitted',
  'Under Review',
  'Shortlisted',
  'Approved',
  'Rejected',
];

const REVIEW_STAGES: ApplicationStatus[] = [
  'Submitted',
  'Under Review',
  'Shortlisted',
  'Approved',
];

interface FeedbackViewProps {
  applications: ScholarshipApplication[];
  initialTrackingId: string | null;
  onClearInitialTracking: () => void;
  onBrowseScholarships: () => void;
}

export function FeedbackView({
  applications,
  initialTrackingId,
  onClearInitialTracking,
  onBrowseScholarships,
}: FeedbackViewProps) {
  const [statusFilter, setStatusFilter] = useState<StatusFilter>('All');
  const [search, setSearch] = useState('');
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const [copiedId, setCopiedId] = useState(false);

  useEffect(() => {
    if (initialTrackingId) {
      const match = applications.find((a) => a.trackingId === initialTrackingId);
      if (match) {
        setStatusFilter('All');
        setSearch('');
        setSelectedId(match.id);
      }
      onClearInitialTracking();
    }
  }, [initialTrackingId, applications, onClearInitialTracking]);

  useEffect(() => {
    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') setSelectedId(null);
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, []);

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    return applications.filter((app) => {
      if (statusFilter !== 'All' && app.status !== statusFilter) return false;
      if (!q) return true;
      return (
        app.scholarshipTitle.toLowerCase().includes(q) ||
        app.trackingId.toLowerCase().includes(q) ||
        app.status.toLowerCase().includes(q) ||
        app.feedback.toLowerCase().includes(q)
      );
    });
  }, [applications, statusFilter, search]);

  const selected = applications.find((a) => a.id === selectedId) ?? null;

  const handleCopy = async (trackingId: string) => {
    try {
      await navigator.clipboard.writeText(trackingId);
      setCopiedId(true);
      window.setTimeout(() => setCopiedId(false), 1800);
    } catch {
      setCopiedId(false);
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="font-display text-2xl sm:text-[28px] font-semibold tracking-tight text-ink">
          Application Feedback
        </h1>
        <p className="text-sm text-ink-muted mt-1">
          Track the review status of your submitted scholarship applications and read
          committee feedback.
        </p>
      </div>

      {applications.length === 0 ? (
        <div className="bg-surface border border-line rounded-xl px-6 py-16 text-center">
          <p className="text-base font-medium text-ink">
            No submitted scholarship applications yet.
          </p>
          <p className="text-sm text-ink-muted mt-1.5 max-w-md mx-auto">
            Once you submit an application, its tracking ID, review status, and committee
            notes will appear here.
          </p>
          <button
            type="button"
            onClick={onBrowseScholarships}
            className="mt-5 h-10 px-5 rounded-lg bg-forest text-white text-sm font-medium hover:bg-forest-hover transition-colors whitespace-nowrap"
          >
            Browse scholarships
          </button>
        </div>
      ) : (
        <>
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div
              role="group"
              aria-label="Filter by status"
              className="inline-flex flex-wrap items-center p-1 bg-subtle rounded-lg gap-0.5"
            >
              {STATUS_FILTERS.map((status) => (
                <button
                  key={status}
                  type="button"
                  onClick={() => setStatusFilter(status)}
                  aria-pressed={statusFilter === status}
                  className={`px-3 py-1.5 rounded-md text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
                    statusFilter === status
                      ? 'bg-surface text-forest shadow-xs'
                      : 'text-ink-muted hover:text-ink'
                  }`}
                >
                  {status}
                </button>
              ))}
            </div>

            <div className="relative min-w-[220px] flex-1 max-w-xs">
              <Search
                className="h-4 w-4 text-ink-faint absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none"
                aria-hidden="true"
              />
              <input
                type="search"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="Search by title or tracking ID..."
                aria-label="Search applications"
                className="w-full h-9 pl-9 pr-3 rounded-lg border border-line bg-surface text-sm text-ink placeholder:text-ink-faint focus:border-forest transition-colors"
              />
            </div>
          </div>

          <section className="bg-surface border border-line rounded-xl overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left">
                <thead>
                  <tr className="bg-forest text-white text-xs font-medium">
                    <th className="py-3 pl-5 pr-3 font-medium whitespace-nowrap">
                      Submitted
                    </th>
                    <th className="py-3 px-3 font-medium">Scholarship</th>
                    <th className="py-3 px-3 font-medium whitespace-nowrap">
                      Tracking ID
                    </th>
                    <th className="py-3 px-3 font-medium whitespace-nowrap">Status</th>
                    <th className="py-3 pl-3 pr-5 font-medium">Feedback</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-line-soft">
                  {filtered.length === 0 ? (
                    <tr>
                      <td colSpan={5} className="px-6 py-12 text-center">
                        <p className="text-sm text-ink-muted">
                          No applications match your selected filters.
                        </p>
                        <button
                          type="button"
                          onClick={() => {
                            setStatusFilter('All');
                            setSearch('');
                          }}
                          className="mt-3 text-sm font-medium text-sage hover:text-forest"
                        >
                          Reset filters
                        </button>
                      </td>
                    </tr>
                  ) : (
                    filtered.map((app) => {
                      const feedbackText =
                        app.feedback.trim() || 'No feedback has been provided yet.';
                      return (
                        <tr
                          key={app.id}
                          onClick={() => setSelectedId(app.id)}
                          tabIndex={0}
                          onKeyDown={(e) => {
                            if (e.key === 'Enter' || e.key === ' ') {
                              e.preventDefault();
                              setSelectedId(app.id);
                            }
                          }}
                          className="hover:bg-subtle/60 cursor-pointer transition-colors duration-100"
                        >
                          <td className="py-3.5 pl-5 pr-3 font-mono text-xs tabular-nums text-ink-secondary whitespace-nowrap">
                            {formatDate(app.submittedAt)}
                          </td>
                          <td className="py-3.5 px-3 font-medium text-ink min-w-[200px]">
                            {app.scholarshipTitle}
                          </td>
                          <td className="py-3.5 px-3 font-mono text-xs tabular-nums text-ink-secondary whitespace-nowrap">
                            {app.trackingId}
                          </td>
                          <td className="py-3.5 px-3 text-xs whitespace-nowrap">
                            <ApplicationStatusText status={app.status} />
                          </td>
                          <td className="py-3.5 pl-3 pr-5 text-ink-secondary max-w-md">
                            <p
                              className={`truncate ${
                                app.feedback.trim() ? '' : 'text-ink-muted italic'
                              }`}
                            >
                              {feedbackText}
                            </p>
                          </td>
                        </tr>
                      );
                    })
                  )}
                </tbody>
              </table>
            </div>
            <div className="px-5 py-2.5 border-t border-line-soft bg-canvas/50 text-xs text-ink-muted">
              Select any row to inspect the complete application record and committee
              notes.
            </div>
          </section>
        </>
      )}

      {/* Detail slide-over drawer */}
      {selected && (
        <div className="fixed inset-0 z-50 flex justify-end">
          <button
            type="button"
            aria-label="Close application details"
            onClick={() => setSelectedId(null)}
            className="fixed inset-0 bg-ink/35"
          />
          <aside
            role="dialog"
            aria-modal="true"
            aria-label={selected.scholarshipTitle}
            className="relative z-10 w-full max-w-lg h-full bg-surface border-l border-line shadow-xl flex flex-col"
          >
            <div className="px-6 py-4 border-b border-line-soft flex items-start justify-between gap-4 shrink-0">
              <div className="min-w-0">
                <p className="text-xs text-ink-muted">
                  {selected.category}-based · Submitted {formatDate(selected.submittedAt)}
                </p>
                <h2 className="font-display text-lg font-semibold text-ink mt-0.5 leading-snug">
                  {selected.scholarshipTitle}
                </h2>
              </div>
              <button
                type="button"
                onClick={() => setSelectedId(null)}
                aria-label="Close drawer"
                className="h-9 w-9 flex items-center justify-center rounded-lg text-ink-muted hover:bg-subtle hover:text-ink shrink-0"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            <div className="flex-1 overflow-y-auto px-6 py-5 space-y-6">
              <div className="flex items-center justify-between gap-4">
                <div>
                  <p className="text-xs text-ink-muted">Tracking ID</p>
                  <div className="flex items-center gap-2 mt-0.5">
                    <span className="font-mono text-sm font-medium text-ink tabular-nums">
                      {selected.trackingId}
                    </span>
                    <button
                      type="button"
                      onClick={() => handleCopy(selected.trackingId)}
                      aria-label="Copy tracking ID"
                      className="text-ink-muted hover:text-ink"
                    >
                      {copiedId ? (
                        <Check className="h-3.5 w-3.5 text-ok" />
                      ) : (
                        <Copy className="h-3.5 w-3.5" />
                      )}
                    </button>
                  </div>
                </div>
                <div className="text-right">
                  <p className="text-xs text-ink-muted">Current status</p>
                  <p className="text-sm mt-0.5">
                    <ApplicationStatusText status={selected.status} />
                  </p>
                </div>
              </div>

              {/* Clean typographic review progression */}
              {selected.status !== 'Rejected' && (
                <ol className="grid grid-cols-4 gap-2 pt-1">
                  {REVIEW_STAGES.map((stage, idx) => {
                    const currentIdx = REVIEW_STAGES.indexOf(selected.status);
                    const reached = idx <= currentIdx;
                    return (
                      <li key={stage} className="space-y-1.5">
                        <div
                          className={`h-1 rounded-xs ${
                            reached ? 'bg-forest' : 'bg-line-soft'
                          }`}
                        />
                        <p
                          className={`text-[11px] leading-tight ${
                            reached ? 'text-ink font-medium' : 'text-ink-faint'
                          }`}
                        >
                          {stage}
                        </p>
                      </li>
                    );
                  })}
                </ol>
              )}

              <div className="bg-subtle rounded-lg p-4 space-y-1.5">
                <div className="flex items-baseline justify-between gap-2">
                  <h3 className="font-display text-xs font-semibold text-ink">
                    Committee feedback
                  </h3>
                  {selected.reviewedAt && (
                    <span className="text-xs font-mono tabular-nums text-ink-muted">
                      Updated {formatDate(selected.reviewedAt)}
                    </span>
                  )}
                </div>
                <p className="text-sm text-ink-secondary leading-relaxed">
                  {selected.feedback.trim() || 'No feedback has been provided yet.'}
                </p>
              </div>

              <dl className="grid grid-cols-2 gap-x-4 gap-y-3 text-sm pt-2 border-t border-line-soft">
                <div>
                  <dt className="text-xs text-ink-muted">Applicant</dt>
                  <dd className="text-ink mt-0.5">{selected.applicantName}</dd>
                </div>
                <div>
                  <dt className="text-xs text-ink-muted">Registration no.</dt>
                  <dd className="font-mono text-xs tabular-nums text-ink mt-1">
                    {selected.registrationNumber}
                  </dd>
                </div>
                <div>
                  <dt className="text-xs text-ink-muted">Email</dt>
                  <dd className="text-ink-secondary break-all text-xs mt-1">
                    {selected.email}
                  </dd>
                </div>
                <div>
                  <dt className="text-xs text-ink-muted">Phone</dt>
                  <dd className="font-mono text-xs tabular-nums text-ink-secondary mt-1">
                    {selected.phoneNumber}
                  </dd>
                </div>
                <div>
                  <dt className="text-xs text-ink-muted">CGPA</dt>
                  <dd className="font-mono text-xs tabular-nums text-ink mt-1">
                    {selected.cgpa}
                  </dd>
                </div>
                {selected.category === 'Need' && selected.incomeRange && (
                  <div>
                    <dt className="text-xs text-ink-muted">Monthly income</dt>
                    <dd className="text-xs text-ink mt-1">{selected.incomeRange}</dd>
                  </div>
                )}
              </dl>

              {selected.statementOfPurpose.trim() && (
                <div className="pt-2 border-t border-line-soft">
                  <h3 className="font-display text-xs font-semibold text-ink mb-1.5">
                    Statement of purpose
                  </h3>
                  <p className="text-sm text-ink-secondary leading-relaxed whitespace-pre-line">
                    {selected.statementOfPurpose}
                  </p>
                </div>
              )}

              <div className="pt-2 border-t border-line-soft">
                <h3 className="font-display text-xs font-semibold text-ink mb-2">
                  Attached documents ({selected.documents.length})
                </h3>
                <ul className="divide-y divide-line-soft">
                  {selected.documents.map((doc) => (
                    <li
                      key={doc.id}
                      className="py-2 flex items-center justify-between gap-3 text-sm"
                    >
                      <span className="flex items-center gap-2 min-w-0">
                        <FileText className="h-4 w-4 text-ink-muted shrink-0" />
                        <span className="text-ink truncate">{doc.name}</span>
                      </span>
                      <span className="font-mono text-xs tabular-nums text-ink-muted shrink-0">
                        {formatFileSize(doc.sizeBytes)}
                      </span>
                    </li>
                  ))}
                </ul>
              </div>
            </div>

            <div className="px-6 py-4 border-t border-line-soft flex justify-end shrink-0">
              <button
                type="button"
                onClick={() => setSelectedId(null)}
                className="h-9 px-4 rounded-lg border border-line bg-surface text-sm font-medium text-ink-secondary hover:bg-subtle transition-colors"
              >
                Close
              </button>
            </div>
          </aside>
        </div>
      )}
    </div>
  );
}
