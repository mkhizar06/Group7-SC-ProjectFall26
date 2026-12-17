import { FormEvent, useEffect, useState } from 'react';
import { X } from 'lucide-react';
import {
  AcademicProgram,
  Scholarship,
  ScholarshipApplication,
  ScholarshipCategory,
} from '../types';
import { formatDate, getScholarshipWindow, getTodayIso } from '../utils/validation';
import { WindowStatusText } from './StatusText';

interface AdminScholarshipsViewProps {
  scholarships: Scholarship[];
  applications: ScholarshipApplication[];
  openCreateSignal: number;
  onSaveScholarship: (scholarship: Scholarship, isNew: boolean) => void;
}

interface FormState {
  id: string;
  title: string;
  category: ScholarshipCategory;
  program: AcademicProgram;
  openingDate: string;
  deadline: string;
  coverage: string;
  seats: string;
  departmentScope: string;
  description: string;
  eligibility: string;
}

function createEmptyForm(): FormState {
  const today = getTodayIso();
  const nextMonth = new Date(`${today}T00:00:00`);
  nextMonth.setDate(nextMonth.getDate() + 35);
  const deadlineIso = `${nextMonth.getFullYear()}-${String(
    nextMonth.getMonth() + 1
  ).padStart(2, '0')}-${String(nextMonth.getDate()).padStart(2, '0')}`;
  return {
    id: `sch-${Date.now()}`,
    title: '',
    category: 'Need',
    program: 'BS',
    openingDate: today,
    deadline: deadlineIso,
    coverage: '',
    seats: '25',
    departmentScope: 'All university faculties',
    description: '',
    eligibility: '',
  };
}

export function AdminScholarshipsView({
  scholarships,
  applications,
  openCreateSignal,
  onSaveScholarship,
}: AdminScholarshipsViewProps) {
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [isNew, setIsNew] = useState(true);
  const [form, setForm] = useState<FormState>(createEmptyForm);
  const [error, setError] = useState('');

  useEffect(() => {
    if (openCreateSignal > 0) {
      setIsNew(true);
      setForm(createEmptyForm());
      setError('');
      setDrawerOpen(true);
    }
  }, [openCreateSignal]);

  useEffect(() => {
    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') setDrawerOpen(false);
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, []);

  const openEdit = (item: Scholarship) => {
    setIsNew(false);
    setForm({
      id: item.id,
      title: item.title,
      category: item.category,
      program: item.program,
      openingDate: item.openingDate,
      deadline: item.deadline,
      coverage: item.coverage,
      seats: String(item.seats),
      departmentScope: item.departmentScope,
      description: item.description,
      eligibility: item.eligibility,
    });
    setError('');
    setDrawerOpen(true);
  };

  const handleSubmit = (event: FormEvent) => {
    event.preventDefault();
    if (
      !form.title.trim() ||
      !form.openingDate ||
      !form.deadline ||
      !form.coverage.trim() ||
      !form.description.trim() ||
      !form.eligibility.trim()
    ) {
      setError('Complete all required scholarship fields.');
      return;
    }
    if (form.deadline < form.openingDate) {
      setError('Deadline cannot be earlier than the opening date.');
      return;
    }
    const seats = Number(form.seats);
    if (!Number.isInteger(seats) || seats < 1) {
      setError('Enter a valid positive number of seats.');
      return;
    }

    onSaveScholarship(
      {
        id: form.id,
        title: form.title.trim(),
        category: form.category,
        program: form.program,
        openingDate: form.openingDate,
        deadline: form.deadline,
        coverage: form.coverage.trim(),
        seats,
        departmentScope: form.departmentScope.trim() || 'All university faculties',
        description: form.description.trim(),
        eligibility: form.eligibility.trim(),
      },
      isNew
    );
    setDrawerOpen(false);
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="font-display text-2xl sm:text-[28px] font-semibold tracking-tight text-ink">
          Manage Scholarships
        </h1>
        <p className="text-sm text-ink-muted mt-1">
          Publish new scholarship advertisements or adjust application windows and
          eligibility criteria.
        </p>
      </div>

      <section className="bg-surface border border-line rounded-xl overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-sm text-left">
            <thead>
              <tr className="bg-forest text-white text-xs font-medium">
                <th className="py-3 pl-5 pr-3 font-medium">Title</th>
                <th className="py-3 px-3 font-medium whitespace-nowrap">Category</th>
                <th className="py-3 px-3 font-medium whitespace-nowrap">Program</th>
                <th className="py-3 px-3 font-medium whitespace-nowrap">Opening Date</th>
                <th className="py-3 px-3 font-medium whitespace-nowrap">Deadline</th>
                <th className="py-3 px-3 font-medium text-right whitespace-nowrap">
                  Applicants
                </th>
                <th className="py-3 px-3 font-medium text-right whitespace-nowrap">
                  Status
                </th>
                <th className="py-3 pl-3 pr-5 font-medium text-right whitespace-nowrap">
                  Action
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-line-soft">
              {scholarships.map((item) => {
                const win = getScholarshipWindow(item.openingDate, item.deadline);
                const applicants = applications.filter(
                  (a) => a.scholarshipTitle === item.title
                ).length;
                return (
                  <tr key={item.id} className="hover:bg-subtle/50 transition-colors">
                    <td className="py-3.5 pl-5 pr-3 min-w-[200px]">
                      <p className="font-medium text-ink">{item.title}</p>
                      <p className="text-xs text-ink-muted mt-0.5">{item.coverage}</p>
                    </td>
                    <td className="py-3.5 px-3 text-ink-secondary whitespace-nowrap">
                      {item.category}
                    </td>
                    <td className="py-3.5 px-3 text-ink-secondary whitespace-nowrap">
                      {item.program}
                    </td>
                    <td className="py-3.5 px-3 font-mono text-xs tabular-nums text-ink-secondary whitespace-nowrap">
                      {formatDate(item.openingDate)}
                    </td>
                    <td className="py-3.5 px-3 font-mono text-xs tabular-nums text-ink-secondary whitespace-nowrap">
                      {formatDate(item.deadline)}
                    </td>
                    <td className="py-3.5 px-3 text-right font-mono text-xs tabular-nums text-ink">
                      {applicants}
                    </td>
                    <td className="py-3.5 px-3 text-right text-xs whitespace-nowrap">
                      <WindowStatusText status={win} />
                    </td>
                    <td className="py-3.5 pl-3 pr-5 text-right whitespace-nowrap">
                      <button
                        type="button"
                        onClick={() => openEdit(item)}
                        className="text-xs font-medium text-sage hover:text-forest"
                      >
                        Edit
                      </button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </section>

      {drawerOpen && (
        <div className="fixed inset-0 z-50 flex justify-end">
          <button
            type="button"
            aria-label="Close scholarship editor"
            onClick={() => setDrawerOpen(false)}
            className="fixed inset-0 bg-ink/35"
          />
          <aside
            role="dialog"
            aria-modal="true"
            aria-label={isNew ? 'New scholarship' : 'Edit scholarship'}
            className="relative z-10 w-full max-w-lg h-full bg-surface border-l border-line shadow-xl flex flex-col"
          >
            <div className="px-6 py-4 border-b border-line-soft flex items-center justify-between gap-4 shrink-0">
              <h2 className="font-display text-lg font-semibold text-ink">
                {isNew ? 'New scholarship advertisement' : 'Edit scholarship'}
              </h2>
              <button
                type="button"
                onClick={() => setDrawerOpen(false)}
                aria-label="Close drawer"
                className="h-9 w-9 flex items-center justify-center rounded-lg text-ink-muted hover:bg-subtle"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            <form
              onSubmit={handleSubmit}
              className="flex-1 overflow-y-auto px-6 py-5 space-y-4"
            >
              <div>
                <label
                  htmlFor="sch-title"
                  className="block text-sm font-medium text-ink-secondary mb-1"
                >
                  Title
                </label>
                <input
                  id="sch-title"
                  type="text"
                  value={form.title}
                  onChange={(e) => setForm({ ...form, title: e.target.value })}
                  placeholder="e.g. Vice Chancellor Distinction Award"
                  className="w-full h-10 px-3 rounded-lg border border-line bg-surface text-sm text-ink focus:border-forest"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label
                    htmlFor="sch-category"
                    className="block text-sm font-medium text-ink-secondary mb-1"
                  >
                    Category
                  </label>
                  <select
                    id="sch-category"
                    value={form.category}
                    onChange={(e) =>
                      setForm({ ...form, category: e.target.value as ScholarshipCategory })
                    }
                    className="w-full h-10 px-3 rounded-lg border border-line bg-surface text-sm text-ink focus:border-forest"
                  >
                    <option value="Need">Need</option>
                    <option value="Merit">Merit</option>
                  </select>
                </div>
                <div>
                  <label
                    htmlFor="sch-program"
                    className="block text-sm font-medium text-ink-secondary mb-1"
                  >
                    Program
                  </label>
                  <select
                    id="sch-program"
                    value={form.program}
                    onChange={(e) =>
                      setForm({ ...form, program: e.target.value as AcademicProgram })
                    }
                    className="w-full h-10 px-3 rounded-lg border border-line bg-surface text-sm text-ink focus:border-forest"
                  >
                    <option value="BS">BS</option>
                    <option value="MS/MPhil">MS/MPhil</option>
                    <option value="PhD">PhD</option>
                  </select>
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label
                    htmlFor="sch-open"
                    className="block text-sm font-medium text-ink-secondary mb-1"
                  >
                    Opening date
                  </label>
                  <input
                    id="sch-open"
                    type="date"
                    value={form.openingDate}
                    onChange={(e) => setForm({ ...form, openingDate: e.target.value })}
                    className="w-full h-10 px-3 rounded-lg border border-line bg-surface text-sm font-mono tabular-nums text-ink focus:border-forest"
                  />
                </div>
                <div>
                  <label
                    htmlFor="sch-deadline"
                    className="block text-sm font-medium text-ink-secondary mb-1"
                  >
                    Deadline
                  </label>
                  <input
                    id="sch-deadline"
                    type="date"
                    value={form.deadline}
                    onChange={(e) => setForm({ ...form, deadline: e.target.value })}
                    className="w-full h-10 px-3 rounded-lg border border-line bg-surface text-sm font-mono tabular-nums text-ink focus:border-forest"
                  />
                </div>
              </div>

              <div className="grid grid-cols-3 gap-3">
                <div className="col-span-2">
                  <label
                    htmlFor="sch-coverage"
                    className="block text-sm font-medium text-ink-secondary mb-1"
                  >
                    Coverage
                  </label>
                  <input
                    id="sch-coverage"
                    type="text"
                    value={form.coverage}
                    onChange={(e) => setForm({ ...form, coverage: e.target.value })}
                    placeholder="e.g. 75% tuition waiver"
                    className="w-full h-10 px-3 rounded-lg border border-line bg-surface text-sm text-ink focus:border-forest"
                  />
                </div>
                <div>
                  <label
                    htmlFor="sch-seats"
                    className="block text-sm font-medium text-ink-secondary mb-1"
                  >
                    Seats
                  </label>
                  <input
                    id="sch-seats"
                    type="number"
                    min={1}
                    value={form.seats}
                    onChange={(e) => setForm({ ...form, seats: e.target.value })}
                    className="w-full h-10 px-3 rounded-lg border border-line bg-surface text-sm font-mono tabular-nums text-ink focus:border-forest"
                  />
                </div>
              </div>

              <div>
                <label
                  htmlFor="sch-scope"
                  className="block text-sm font-medium text-ink-secondary mb-1"
                >
                  Eligible faculties
                </label>
                <input
                  id="sch-scope"
                  type="text"
                  value={form.departmentScope}
                  onChange={(e) => setForm({ ...form, departmentScope: e.target.value })}
                  className="w-full h-10 px-3 rounded-lg border border-line bg-surface text-sm text-ink focus:border-forest"
                />
              </div>

              <div>
                <label
                  htmlFor="sch-desc"
                  className="block text-sm font-medium text-ink-secondary mb-1"
                >
                  Description
                </label>
                <textarea
                  id="sch-desc"
                  rows={3}
                  value={form.description}
                  onChange={(e) => setForm({ ...form, description: e.target.value })}
                  className="w-full p-2.5 rounded-lg border border-line bg-surface text-sm text-ink focus:border-forest resize-y"
                />
              </div>

              <div>
                <label
                  htmlFor="sch-elig"
                  className="block text-sm font-medium text-ink-secondary mb-1"
                >
                  Eligibility criteria
                </label>
                <textarea
                  id="sch-elig"
                  rows={3}
                  value={form.eligibility}
                  onChange={(e) => setForm({ ...form, eligibility: e.target.value })}
                  className="w-full p-2.5 rounded-lg border border-line bg-surface text-sm text-ink focus:border-forest resize-y"
                />
              </div>

              {error && (
                <p className="text-xs text-err bg-err-bg border border-err-line rounded-lg px-3 py-2">
                  {error}
                </p>
              )}

              <div className="pt-3 border-t border-line-soft flex justify-end gap-2.5">
                <button
                  type="button"
                  onClick={() => setDrawerOpen(false)}
                  className="h-10 px-4 rounded-lg border border-line bg-surface text-sm font-medium text-ink-secondary hover:bg-subtle"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="h-10 px-5 rounded-lg bg-forest text-white text-sm font-medium hover:bg-forest-hover"
                >
                  {isNew ? 'Publish scholarship' : 'Save changes'}
                </button>
              </div>
            </form>
          </aside>
        </div>
      )}
    </div>
  );
}
