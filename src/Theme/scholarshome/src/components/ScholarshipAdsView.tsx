import { useEffect, useMemo, useState } from 'react';
import { RefreshCw, Search, X } from 'lucide-react';
import {
  AcademicProgram,
  Scholarship,
  ScholarshipApplication,
  ScholarshipCategory,
  ScholarshipDraft,
} from '../types';
import {
  SINGLE_AWARD_NOTE,
  formatDate,
  getDaysRemaining,
  getScholarshipWindow,
} from '../utils/validation';
import { WindowStatusText } from './StatusText';

type CategoryFilter = 'All' | ScholarshipCategory;
type ProgramFilter = 'All' | AcademicProgram;

interface ScholarshipAdsViewProps {
  scholarships: Scholarship[];
  studentApplications: ScholarshipApplication[];
  savedDraft: ScholarshipDraft | null;
  initialSelectedId: string | null;
  onClearInitialSelected: () => void;
  onApply: (scholarship: Scholarship) => void;
  onViewFeedback: (trackingId: string) => void;
}

const CATEGORIES: CategoryFilter[] = ['All', 'Need', 'Merit'];
const PROGRAMS: ProgramFilter[] = ['All', 'BS', 'MS/MPhil', 'PhD'];

export function ScholarshipAdsView({
  scholarships,
  studentApplications,
  savedDraft,
  initialSelectedId,
  onClearInitialSelected,
  onApply,
  onViewFeedback,
}: ScholarshipAdsViewProps) {
  const [category, setCategory] = useState<CategoryFilter>('All');
  const [program, setProgram] = useState<ProgramFilter>('All');
  const [search, setSearch] = useState('');
  const [selectedId, setSelectedId] = useState<string | null>(
    initialSelectedId ?? scholarships[0]?.id ?? null
  );
  const [refreshing, setRefreshing] = useState(false);

  useEffect(() => {
    if (initialSelectedId) {
      setCategory('All');
      setProgram('All');
      setSearch('');
      setSelectedId(initialSelectedId);
      onClearInitialSelected();
    }
  }, [initialSelectedId, onClearInitialSelected]);

  const filtered = useMemo(() => {
    const query = search.trim().toLowerCase();
    return scholarships.filter((item) => {
      if (category !== 'All' && item.category !== category) return false;
      if (program !== 'All' && item.program !== program) return false;
      if (!query) return true;
      return (
        item.title.toLowerCase().includes(query) ||
        item.category.toLowerCase().includes(query) ||
        item.program.toLowerCase().includes(query) ||
        item.description.toLowerCase().includes(query) ||
        item.eligibility.toLowerCase().includes(query)
      );
    });
  }, [scholarships, category, program, search]);

  useEffect(() => {
    if (filtered.length === 0) {
      setSelectedId(null);
      return;
    }
    if (!selectedId || !filtered.some((s) => s.id === selectedId)) {
      setSelectedId(filtered[0].id);
    }
  }, [filtered, selectedId]);

  const selected = filtered.find((s) => s.id === selectedId) ?? null;

  const hasApprovedAward = studentApplications.some((a) => a.status === 'Approved');
  const existingSubmission = selected
    ? studentApplications.find((a) => a.scholarshipTitle === selected.title)
    : undefined;
  const hasMatchingDraft = Boolean(
    selected && savedDraft && savedDraft.scholarshipTitle === selected.title
  );

  const handleRefresh = () => {
    setRefreshing(true);
    window.setTimeout(() => setRefreshing(false), 320);
  };

  const resetFilters = () => {
    setCategory('All');
    setProgram('All');
    setSearch('');
  };

  const selectedWindow = selected
    ? getScholarshipWindow(selected.openingDate, selected.deadline)
    : null;

  let statusMessage = `Showing ${filtered.length} of ${scholarships.length} scholarship advertisements.`;
  let canApply = false;

  if (selected && selectedWindow) {
    if (selectedWindow === 'upcoming') {
      statusMessage = `Applications open on ${formatDate(selected.openingDate)}.`;
    } else if (selectedWindow === 'closed') {
      statusMessage = 'The application deadline for this scholarship has passed.';
    } else if (hasApprovedAward) {
      statusMessage = 'You already have an approved scholarship and cannot receive another.';
    } else if (existingSubmission) {
      statusMessage = `Submitted under tracking ID ${existingSubmission.trackingId}.`;
    } else {
      const days = getDaysRemaining(selected.deadline);
      statusMessage =
        days === 0
          ? 'Closes today. Submit before midnight.'
          : `${days} day${days === 1 ? '' : 's'} remaining before the deadline.`;
      canApply = true;
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="font-display text-2xl sm:text-[28px] font-semibold tracking-tight text-ink">
            Scholarship Advertisements
          </h1>
          <p className="text-sm text-ink-muted mt-1">
            Filter active awards by category or program, review eligibility criteria,
            and proceed to apply.
          </p>
        </div>
        <button
          type="button"
          onClick={handleRefresh}
          disabled={refreshing}
          className="h-9 px-3.5 rounded-lg border border-line bg-surface text-sm font-medium text-ink-secondary hover:bg-subtle disabled:opacity-60 transition-colors inline-flex items-center gap-2 whitespace-nowrap shrink-0"
        >
          <RefreshCw className={`h-4 w-4 ${refreshing ? 'animate-spin' : ''}`} />
          Refresh
        </button>
      </div>

      {/* Filter toolbar */}
      <div className="flex flex-wrap items-center gap-3">
        <div className="flex items-center gap-2">
          <span className="text-xs font-medium text-ink-muted whitespace-nowrap">
            Category
          </span>
          <div
            role="group"
            aria-label="Filter by category"
            className="inline-flex items-center p-1 bg-subtle rounded-lg gap-0.5"
          >
            {CATEGORIES.map((item) => (
              <button
                key={item}
                type="button"
                onClick={() => setCategory(item)}
                aria-pressed={category === item}
                className={`px-3 py-1.5 rounded-md text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
                  category === item
                    ? 'bg-surface text-forest shadow-xs'
                    : 'text-ink-muted hover:text-ink'
                }`}
              >
                {item}
              </button>
            ))}
          </div>
        </div>

        <div className="flex items-center gap-2">
          <span className="text-xs font-medium text-ink-muted whitespace-nowrap">
            Program
          </span>
          <div
            role="group"
            aria-label="Filter by program"
            className="inline-flex items-center p-1 bg-subtle rounded-lg gap-0.5"
          >
            {PROGRAMS.map((item) => (
              <button
                key={item}
                type="button"
                onClick={() => setProgram(item)}
                aria-pressed={program === item}
                className={`px-3 py-1.5 rounded-md text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
                  program === item
                    ? 'bg-surface text-forest shadow-xs'
                    : 'text-ink-muted hover:text-ink'
                }`}
              >
                {item}
              </button>
            ))}
          </div>
        </div>

        <div className="relative flex-1 min-w-[220px] max-w-sm ml-auto">
          <Search
            className="h-4 w-4 text-ink-faint absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none"
            aria-hidden="true"
          />
          <input
            type="search"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search scholarships..."
            aria-label="Search scholarships"
            className="w-full h-9 pl-9 pr-8 rounded-lg border border-line bg-surface text-sm text-ink placeholder:text-ink-faint focus:border-forest transition-colors"
          />
          {search && (
            <button
              type="button"
              onClick={() => setSearch('')}
              aria-label="Clear search"
              className="absolute right-2 top-1/2 -translate-y-1/2 h-6 w-6 flex items-center justify-center rounded text-ink-muted hover:text-ink"
            >
              <X className="h-3.5 w-3.5" />
            </button>
          )}
        </div>
      </div>

      {/* Master-detail split */}
      <div className="grid xl:grid-cols-[1.55fr_1fr] gap-6 items-start">
        {/* Table */}
        <section
          aria-label="Scholarship list"
          className="min-w-0 bg-surface border border-line rounded-xl overflow-hidden"
        >
          <div className="overflow-x-auto">
            <table className="w-full text-sm text-left">
              <thead>
                <tr className="bg-forest text-white text-xs font-medium">
                  <th className="py-3 pl-4 pr-2.5 font-medium">Title</th>
                  <th className="py-3 px-2.5 font-medium whitespace-nowrap">Category</th>
                  <th className="py-3 px-2.5 font-medium whitespace-nowrap">Program</th>
                  <th className="py-3 px-2.5 font-medium whitespace-nowrap">Opening Date</th>
                  <th className="py-3 px-2.5 font-medium whitespace-nowrap">Deadline</th>
                  <th className="py-3 pl-2.5 pr-4 font-medium text-right whitespace-nowrap">
                    Status
                  </th>
                </tr>
              </thead>
              <tbody className="divide-y divide-line-soft">
                {refreshing ? (
                  Array.from({ length: Math.max(filtered.length, 4) }).map((_, index) => (
                    <tr key={index} className="h-[52px]">
                      <td colSpan={6} className="px-4 py-3">
                        <div className="h-4 w-full bg-subtle rounded animate-pulse" />
                      </td>
                    </tr>
                  ))
                ) : filtered.length === 0 ? (
                  <tr>
                    <td colSpan={6} className="px-6 py-14 text-center">
                      <p className="text-sm font-medium text-ink">
                        No scholarships match your filters.
                      </p>
                      <p className="text-xs text-ink-muted mt-1">
                        Try clearing the search query or selecting another category.
                      </p>
                      <button
                        type="button"
                        onClick={resetFilters}
                        className="mt-4 h-9 px-4 rounded-lg border border-line bg-surface text-sm font-medium text-ink-secondary hover:bg-subtle transition-colors"
                      >
                        Reset filters
                      </button>
                    </td>
                  </tr>
                ) : (
                  filtered.map((item) => {
                    const active = item.id === selectedId;
                    const win = getScholarshipWindow(item.openingDate, item.deadline);
                    return (
                      <tr
                        key={item.id}
                        onClick={() => setSelectedId(item.id)}
                        tabIndex={0}
                        aria-selected={active}
                        onKeyDown={(e) => {
                          if (e.key === 'Enter' || e.key === ' ') {
                            e.preventDefault();
                            setSelectedId(item.id);
                          }
                        }}
                        className={`h-[52px] cursor-pointer transition-colors duration-100 ${
                          active
                            ? 'bg-select text-forest'
                            : 'bg-surface hover:bg-subtle/60 text-ink'
                        }`}
                      >
                        <td className="py-3 pl-4 pr-2.5 font-medium leading-snug">
                          {item.title}
                        </td>
                        <td
                          className={`py-3 px-2.5 text-xs whitespace-nowrap ${
                            active ? 'text-forest' : 'text-ink-secondary'
                          }`}
                        >
                          {item.category}
                        </td>
                        <td
                          className={`py-3 px-2.5 text-xs whitespace-nowrap ${
                            active ? 'text-forest' : 'text-ink-secondary'
                          }`}
                        >
                          {item.program}
                        </td>
                        <td
                          className={`py-3 px-2.5 font-mono text-xs tabular-nums whitespace-nowrap ${
                            active ? 'text-forest' : 'text-ink-secondary'
                          }`}
                        >
                          {formatDate(item.openingDate)}
                        </td>
                        <td
                          className={`py-3 px-2.5 font-mono text-xs tabular-nums whitespace-nowrap ${
                            active ? 'text-forest font-medium' : 'text-ink-secondary'
                          }`}
                        >
                          {formatDate(item.deadline)}
                        </td>
                        <td className="py-3 pl-2.5 pr-4 text-right text-xs whitespace-nowrap">
                          <WindowStatusText status={win} />
                        </td>
                      </tr>
                    );
                  })
                )}
              </tbody>
            </table>
          </div>
          <div className="px-4 py-2.5 border-t border-line-soft bg-canvas/50 text-xs text-ink-muted tabular-nums">
            Showing {filtered.length} of {scholarships.length} scholarships
          </div>
        </section>

        {/* Details panel */}
        <aside
          aria-label="Scholarship Details"
          className="min-w-0 xl:sticky xl:top-20 bg-surface border border-line rounded-xl p-6"
        >
          {!selected ? (
            <div className="py-12 text-center">
              <p className="text-sm text-ink-muted">
                {filtered.length === 0
                  ? 'No scholarships match your filters.'
                  : 'Select a scholarship to view details.'}
              </p>
            </div>
          ) : (
            <div className="space-y-5">
              <div>
                <p className="text-xs text-ink-muted tabular-nums">
                  {selected.category}-based · {selected.program} · {selected.seats} seats
                </p>
                <h2 className="font-display text-xl font-semibold tracking-tight text-ink mt-1.5">
                  {selected.title}
                </h2>
              </div>

              <dl className="grid grid-cols-2 gap-x-4 gap-y-3 py-4 border-y border-line-soft text-sm">
                <div>
                  <dt className="text-xs text-ink-muted">Opening date</dt>
                  <dd className="font-mono text-xs tabular-nums text-ink mt-1">
                    {formatDate(selected.openingDate)}
                  </dd>
                </div>
                <div>
                  <dt className="text-xs text-ink-muted">Deadline</dt>
                  <dd className="font-mono text-xs tabular-nums text-ink font-medium mt-1">
                    {formatDate(selected.deadline)}
                  </dd>
                </div>
                <div className="col-span-2">
                  <dt className="text-xs text-ink-muted">Coverage</dt>
                  <dd className="text-ink mt-0.5">{selected.coverage}</dd>
                </div>
                <div className="col-span-2">
                  <dt className="text-xs text-ink-muted">Eligible faculties</dt>
                  <dd className="text-ink-secondary mt-0.5">{selected.departmentScope}</dd>
                </div>
              </dl>

              <div className="space-y-4 text-sm">
                <div>
                  <h3 className="font-display text-xs font-semibold text-ink mb-1">
                    Description
                  </h3>
                  <p className="text-ink-secondary leading-relaxed">
                    {selected.description}
                  </p>
                </div>

                <div>
                  <h3 className="font-display text-xs font-semibold text-ink mb-1">
                    Eligibility criteria
                  </h3>
                  <p className="text-ink-secondary leading-relaxed">
                    {selected.eligibility}
                  </p>
                </div>
              </div>

              <p className="bg-subtle rounded-lg px-3.5 py-2.5 text-xs text-ink-secondary leading-relaxed">
                {SINGLE_AWARD_NOTE}
              </p>

              <div className="pt-2 border-t border-line-soft flex flex-wrap items-center justify-between gap-3">
                <p
                  className={`text-xs flex-1 min-w-[160px] ${
                    selectedWindow === 'closed' || hasApprovedAward
                      ? 'text-err'
                      : selectedWindow === 'upcoming'
                        ? 'text-warn'
                        : 'text-ink-muted'
                  }`}
                >
                  {statusMessage}
                </p>
                <div className="flex items-center gap-2 shrink-0">
                  {existingSubmission && (
                    <button
                      type="button"
                      onClick={() => onViewFeedback(existingSubmission.trackingId)}
                      className="h-10 px-4 rounded-lg border border-line bg-surface text-sm font-medium text-ink-secondary hover:bg-subtle transition-colors whitespace-nowrap"
                    >
                      View feedback
                    </button>
                  )}
                  <button
                    type="button"
                    disabled={!canApply}
                    onClick={() => onApply(selected)}
                    className="h-10 px-5 rounded-lg bg-forest text-white text-sm font-medium hover:bg-forest-hover disabled:opacity-45 disabled:cursor-not-allowed transition-colors duration-150 whitespace-nowrap"
                  >
                    {hasMatchingDraft ? 'Resume draft' : 'Apply'}
                  </button>
                </div>
              </div>
            </div>
          )}
        </aside>
      </div>
    </div>
  );
}
