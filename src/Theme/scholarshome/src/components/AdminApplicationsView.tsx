import { FormEvent, useEffect, useMemo, useState } from 'react';
import { FileText, Search } from 'lucide-react';
import { ApplicationStatus, ScholarshipApplication } from '../types';
import { formatDate, formatFileSize } from '../utils/validation';
import { ApplicationStatusText } from './StatusText';

type StatusFilter = 'All' | ApplicationStatus;

const STATUS_OPTIONS: ApplicationStatus[] = [
  'Submitted',
  'Under Review',
  'Shortlisted',
  'Approved',
  'Rejected',
];

const FILTERS: StatusFilter[] = ['All', ...STATUS_OPTIONS];

interface AdminApplicationsViewProps {
  applications: ScholarshipApplication[];
  initialSelectedId: string | null;
  onClearInitialSelected: () => void;
  onUpdateDecision: (
    applicationId: string,
    status: ApplicationStatus,
    feedback: string
  ) => void;
}

export function AdminApplicationsView({
  applications,
  initialSelectedId,
  onClearInitialSelected,
  onUpdateDecision,
}: AdminApplicationsViewProps) {
  const [statusFilter, setStatusFilter] = useState<StatusFilter>('All');
  const [search, setSearch] = useState('');
  const [selectedId, setSelectedId] = useState<string | null>(
    initialSelectedId ?? applications[0]?.id ?? null
  );
  const [draftStatus, setDraftStatus] = useState<ApplicationStatus>('Submitted');
  const [draftFeedback, setDraftFeedback] = useState('');

  useEffect(() => {
    if (initialSelectedId) {
      setStatusFilter('All');
      setSearch('');
      setSelectedId(initialSelectedId);
      onClearInitialSelected();
    }
  }, [initialSelectedId, onClearInitialSelected]);

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    return applications.filter((app) => {
      if (statusFilter !== 'All' && app.status !== statusFilter) return false;
      if (!q) return true;
      return (
        app.applicantName.toLowerCase().includes(q) ||
        app.registrationNumber.toLowerCase().includes(q) ||
        app.trackingId.toLowerCase().includes(q) ||
        app.scholarshipTitle.toLowerCase().includes(q)
      );
    });
  }, [applications, statusFilter, search]);

  useEffect(() => {
    if (filtered.length === 0) {
      setSelectedId(null);
      return;
    }
    if (!selectedId || !filtered.some((a) => a.id === selectedId)) {
      setSelectedId(filtered[0].id);
    }
  }, [filtered, selectedId]);

  const selected = applications.find((a) => a.id === selectedId) ?? null;

  useEffect(() => {
    if (!selected) return;
    setDraftStatus(selected.status);
    setDraftFeedback(selected.feedback);
  }, [selected]);

  const conflictingApproval = selected
    ? applications.find(
        (a) =>
          a.id !== selected.id &&
          a.registrationNumber === selected.registrationNumber &&
          a.status === 'Approved'
      )
    : undefined;

  const isApprovalBlocked = Boolean(
    conflictingApproval && draftStatus === 'Approved'
  );

  const handleSave = (event: FormEvent) => {
    event.preventDefault();
    if (!selected || isApprovalBlocked) return;
    onUpdateDecision(selected.id, draftStatus, draftFeedback.trim());
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="font-display text-2xl sm:text-[28px] font-semibold tracking-tight text-ink">
          Applications Review
        </h1>
        <p className="text-sm text-ink-muted mt-1">
          Inspect student submissions, record review statuses, and publish committee
          feedback. Saving updates the student&apos;s feedback and notifications
          immediately.
        </p>
      </div>

      <div className="flex flex-wrap items-center justify-between gap-3">
        <div
          role="group"
          aria-label="Filter applications by status"
          className="inline-flex flex-wrap items-center p-1 bg-subtle rounded-lg gap-0.5"
        >
          {FILTERS.map((item) => (
            <button
              key={item}
              type="button"
              onClick={() => setStatusFilter(item)}
              aria-pressed={statusFilter === item}
              className={`px-3 py-1.5 rounded-md text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
                statusFilter === item
                  ? 'bg-surface text-forest shadow-xs'
                  : 'text-ink-muted hover:text-ink'
              }`}
            >
              {item}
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
            placeholder="Search student, reg. no., ID..."
            aria-label="Search applications"
            className="w-full h-9 pl-9 pr-3 rounded-lg border border-line bg-surface text-sm text-ink placeholder:text-ink-faint focus:border-forest transition-colors"
          />
        </div>
      </div>

      <div className="grid xl:grid-cols-[1.45fr_1fr] gap-6 items-start">
        <section className="min-w-0 bg-surface border border-line rounded-xl overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-sm text-left">
              <thead>
                <tr className="bg-forest text-white text-xs font-medium">
                  <th className="py-3 pl-4 pr-3 font-medium whitespace-nowrap">
                    Submitted
                  </th>
                  <th className="py-3 px-3 font-medium">Applicant</th>
                  <th className="py-3 px-3 font-medium">Scholarship</th>
                  <th className="py-3 px-3 font-medium text-right whitespace-nowrap">
                    CGPA
                  </th>
                  <th className="py-3 pl-3 pr-4 font-medium text-right whitespace-nowrap">
                    Status
                  </th>
                </tr>
              </thead>
              <tbody className="divide-y divide-line-soft">
                {filtered.length === 0 ? (
                  <tr>
                    <td colSpan={5} className="px-6 py-12 text-center text-sm text-ink-muted">
                      No applications match your filters.
                    </td>
                  </tr>
                ) : (
                  filtered.map((app) => {
                    const active = app.id === selectedId;
                    return (
                      <tr
                        key={app.id}
                        onClick={() => setSelectedId(app.id)}
                        tabIndex={0}
                        aria-selected={active}
                        onKeyDown={(e) => {
                          if (e.key === 'Enter' || e.key === ' ') {
                            e.preventDefault();
                            setSelectedId(app.id);
                          }
                        }}
                        className={`cursor-pointer transition-colors ${
                          active
                            ? 'bg-select text-forest'
                            : 'bg-surface hover:bg-subtle/60 text-ink'
                        }`}
                      >
                        <td className="py-3 pl-4 pr-3 font-mono text-xs tabular-nums whitespace-nowrap">
                          {formatDate(app.submittedAt)}
                        </td>
                        <td className="py-3 px-3 min-w-[160px]">
                          <p className="font-medium leading-snug">{app.applicantName}</p>
                          <p
                            className={`text-xs font-mono tabular-nums mt-0.5 ${
                              active ? 'text-forest/80' : 'text-ink-muted'
                            }`}
                          >
                            {app.trackingId}
                          </p>
                        </td>
                        <td className="py-3 px-3 min-w-[180px]">
                          {app.scholarshipTitle}
                        </td>
                        <td className="py-3 px-3 text-right font-mono text-xs tabular-nums whitespace-nowrap">
                          {app.cgpa}
                        </td>
                        <td className="py-3 pl-3 pr-4 text-right text-xs whitespace-nowrap">
                          <ApplicationStatusText status={app.status} />
                        </td>
                      </tr>
                    );
                  })
                )}
              </tbody>
            </table>
          </div>
          <div className="px-4 py-2.5 border-t border-line-soft bg-canvas/50 text-xs text-ink-muted tabular-nums">
            Showing {filtered.length} of {applications.length} applications
          </div>
        </section>

        <aside className="min-w-0 xl:sticky xl:top-20 bg-surface border border-line rounded-xl p-6">
          {!selected ? (
            <p className="py-12 text-center text-sm text-ink-muted">
              Select an application to review its details.
            </p>
          ) : (
            <div className="space-y-5">
              <div>
                <p className="text-xs text-ink-muted font-mono tabular-nums">
                  {selected.trackingId} · {selected.category}-based
                </p>
                <h2 className="font-display text-lg font-semibold text-ink mt-1">
                  {selected.applicantName}
                </h2>
                <p className="text-sm text-sage mt-0.5">{selected.scholarshipTitle}</p>
              </div>

              <dl className="grid grid-cols-2 gap-x-4 gap-y-2.5 py-4 border-y border-line-soft text-xs">
                <div>
                  <dt className="text-ink-muted">Registration no.</dt>
                  <dd className="font-mono tabular-nums text-ink mt-0.5">
                    {selected.registrationNumber}
                  </dd>
                </div>
                <div>
                  <dt className="text-ink-muted">Current CGPA</dt>
                  <dd className="font-mono tabular-nums text-ink font-medium mt-0.5">
                    {selected.cgpa}
                  </dd>
                </div>
                <div>
                  <dt className="text-ink-muted">Email</dt>
                  <dd className="text-ink-secondary break-all mt-0.5">{selected.email}</dd>
                </div>
                <div>
                  <dt className="text-ink-muted">Phone</dt>
                  <dd className="font-mono tabular-nums text-ink-secondary mt-0.5">
                    {selected.phoneNumber}
                  </dd>
                </div>
                {selected.category === 'Need' && selected.incomeRange && (
                  <div className="col-span-2">
                    <dt className="text-ink-muted">Monthly family income</dt>
                    <dd className="text-ink font-medium mt-0.5">
                      {selected.incomeRange}
                    </dd>
                  </div>
                )}
              </dl>

              {selected.statementOfPurpose.trim() && (
                <div>
                  <h3 className="font-display text-xs font-semibold text-ink mb-1">
                    Statement of purpose
                  </h3>
                  <p className="text-sm text-ink-secondary leading-relaxed max-h-36 overflow-y-auto pr-1 whitespace-pre-line">
                    {selected.statementOfPurpose}
                  </p>
                </div>
              )}

              <div>
                <h3 className="font-display text-xs font-semibold text-ink mb-1.5">
                  Documents ({selected.documents.length})
                </h3>
                <ul className="divide-y divide-line-soft border-y border-line-soft">
                  {selected.documents.map((doc) => (
                    <li
                      key={doc.id}
                      className="py-2 flex items-center justify-between gap-2 text-xs"
                    >
                      <span className="flex items-center gap-2 min-w-0">
                        <FileText className="h-3.5 w-3.5 text-ink-muted shrink-0" />
                        <span className="text-ink truncate">{doc.name}</span>
                      </span>
                      <span className="font-mono tabular-nums text-ink-muted shrink-0">
                        {formatFileSize(doc.sizeBytes)}
                      </span>
                    </li>
                  ))}
                </ul>
              </div>

              <form
                onSubmit={handleSave}
                className="pt-3 border-t border-line-soft space-y-3.5"
              >
                <div>
                  <label
                    htmlFor="admin-status"
                    className="block text-xs font-medium text-ink-secondary mb-1"
                  >
                    Decision status
                  </label>
                  <select
                    id="admin-status"
                    value={draftStatus}
                    onChange={(e) => setDraftStatus(e.target.value as ApplicationStatus)}
                    className="w-full h-9 px-3 rounded-lg border border-line bg-surface text-sm text-ink focus:border-forest"
                  >
                    {STATUS_OPTIONS.map((opt) => (
                      <option key={opt} value={opt}>
                        {opt}
                      </option>
                    ))}
                  </select>
                </div>

                {isApprovalBlocked && conflictingApproval && (
                  <p className="text-xs text-err bg-err-bg border border-err-line rounded-lg px-3 py-2">
                    This student already has an approved award (
                    {conflictingApproval.scholarshipTitle}, {conflictingApproval.trackingId}
                    ). Revoke it before approving another.
                  </p>
                )}

                <div>
                  <label
                    htmlFor="admin-feedback"
                    className="block text-xs font-medium text-ink-secondary mb-1"
                  >
                    Committee feedback
                  </label>
                  <textarea
                    id="admin-feedback"
                    rows={3}
                    value={draftFeedback}
                    onChange={(e) => setDraftFeedback(e.target.value)}
                    placeholder="Write clear feedback visible to the student..."
                    className="w-full p-2.5 rounded-lg border border-line bg-surface text-sm text-ink placeholder:text-ink-faint focus:border-forest resize-y"
                  />
                </div>

                <button
                  type="submit"
                  disabled={isApprovalBlocked}
                  className="w-full h-10 px-4 rounded-lg bg-forest text-white text-sm font-medium hover:bg-forest-hover disabled:opacity-45 disabled:cursor-not-allowed transition-colors"
                >
                  Save decision
                </button>
              </form>
            </div>
          )}
        </aside>
      </div>
    </div>
  );
}
