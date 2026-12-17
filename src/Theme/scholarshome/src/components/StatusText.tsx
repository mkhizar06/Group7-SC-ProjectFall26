import { ApplicationStatus } from '../types';
import { ScholarshipWindow } from '../utils/validation';

const APPLICATION_STATUS_CLASS: Record<ApplicationStatus, string> = {
  Submitted: 'text-ink-secondary font-medium',
  'Under Review': 'text-warn font-medium',
  Shortlisted: 'text-forest font-semibold',
  Approved: 'text-ok font-semibold',
  Rejected: 'text-err font-medium',
};

export function ApplicationStatusText({ status }: { status: ApplicationStatus }) {
  return (
    <span className={`whitespace-nowrap ${APPLICATION_STATUS_CLASS[status]}`}>
      {status}
    </span>
  );
}

const WINDOW_STATUS_META: Record<
  ScholarshipWindow,
  { label: string; className: string }
> = {
  open: { label: 'Open', className: 'text-ok font-medium' },
  upcoming: { label: 'Upcoming', className: 'text-warn font-medium' },
  closed: { label: 'Closed', className: 'text-ink-muted font-normal' },
};

export function WindowStatusText({ status }: { status: ScholarshipWindow }) {
  const meta = WINDOW_STATUS_META[status];
  return (
    <span className={`whitespace-nowrap ${meta.className}`}>{meta.label}</span>
  );
}
