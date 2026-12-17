import { useMemo, useState } from 'react';
import { NotificationType, StudentNotification } from '../types';
import { formatDate } from '../utils/validation';

type NotificationFilter = 'All' | 'Unread' | NotificationType;

const FILTERS: NotificationFilter[] = [
  'All',
  'Unread',
  'Status Update',
  'Application',
  'Deadline',
  'Announcement',
];

interface NotificationsViewProps {
  notifications: StudentNotification[];
  onToggleRead: (id: string) => void;
  onMarkAllRead: () => void;
  onOpenFeedback: (trackingId: string) => void;
  onOpenScholarship: (scholarshipId: string) => void;
}

export function NotificationsView({
  notifications,
  onToggleRead,
  onMarkAllRead,
  onOpenFeedback,
  onOpenScholarship,
}: NotificationsViewProps) {
  const [filter, setFilter] = useState<NotificationFilter>('All');

  const unreadCount = notifications.filter((n) => !n.read).length;

  const filtered = useMemo(() => {
    return notifications.filter((item) => {
      if (filter === 'All') return true;
      if (filter === 'Unread') return !item.read;
      return item.type === filter;
    });
  }, [notifications, filter]);

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="font-display text-2xl sm:text-[28px] font-semibold tracking-tight text-ink">
            Notifications
          </h1>
          <p className="text-sm text-ink-muted mt-1">
            Status updates, application confirmations, upcoming deadlines, and office
            announcements.
          </p>
        </div>
        <button
          type="button"
          onClick={onMarkAllRead}
          disabled={unreadCount === 0}
          className="h-9 px-3.5 rounded-lg border border-line bg-surface text-sm font-medium text-ink-secondary hover:bg-subtle disabled:opacity-45 disabled:cursor-not-allowed transition-colors whitespace-nowrap shrink-0"
        >
          Mark all read
        </button>
      </div>

      {notifications.length === 0 ? (
        <div className="bg-surface border border-line rounded-xl px-6 py-16 text-center">
          <p className="text-base font-medium text-ink">No notifications right now.</p>
          <p className="text-sm text-ink-muted mt-1">
            Updates about your applications and new scholarship cycles will appear here.
          </p>
        </div>
      ) : (
        <>
          <div
            role="group"
            aria-label="Filter notifications"
            className="inline-flex flex-wrap items-center p-1 bg-subtle rounded-lg gap-0.5"
          >
            {FILTERS.map((item) => (
              <button
                key={item}
                type="button"
                onClick={() => setFilter(item)}
                aria-pressed={filter === item}
                className={`px-3 py-1.5 rounded-md text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
                  filter === item
                    ? 'bg-surface text-forest shadow-xs'
                    : 'text-ink-muted hover:text-ink'
                }`}
              >
                {item === 'Unread' && unreadCount > 0 ? `Unread (${unreadCount})` : item}
              </button>
            ))}
          </div>

          <section className="bg-surface border border-line rounded-xl overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left">
                <thead>
                  <tr className="bg-forest text-white text-xs font-medium">
                    <th className="py-3 pl-5 pr-3 font-medium whitespace-nowrap">Date</th>
                    <th className="py-3 px-3 font-medium whitespace-nowrap">Update</th>
                    <th className="py-3 px-3 font-medium">Details</th>
                    <th className="py-3 pl-3 pr-5 font-medium text-right whitespace-nowrap">
                      Action
                    </th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-line-soft">
                  {filtered.length === 0 ? (
                    <tr>
                      <td colSpan={4} className="px-6 py-12 text-center">
                        <p className="text-sm text-ink-muted">
                          No notifications match this filter.
                        </p>
                        <button
                          type="button"
                          onClick={() => setFilter('All')}
                          className="mt-3 text-sm font-medium text-sage hover:text-forest"
                        >
                          Show all notifications
                        </button>
                      </td>
                    </tr>
                  ) : (
                    filtered.map((item) => (
                      <tr
                        key={item.id}
                        className={`transition-colors duration-100 ${
                          item.read
                            ? 'bg-surface hover:bg-subtle/50'
                            : 'bg-forest-soft/55 hover:bg-forest-soft'
                        }`}
                      >
                        <td className="py-3.5 pl-5 pr-3 font-mono text-xs tabular-nums text-ink-secondary whitespace-nowrap align-top">
                          {formatDate(item.date)}
                        </td>
                        <td className="py-3.5 px-3 text-xs whitespace-nowrap align-top">
                          <span
                            className={
                              item.read
                                ? 'text-ink-secondary font-medium'
                                : 'text-forest font-semibold'
                            }
                          >
                            {item.type}
                          </span>
                          {!item.read && (
                            <span className="text-ink-muted"> · Unread</span>
                          )}
                        </td>
                        <td
                          className={`py-3.5 px-3 leading-relaxed align-top ${
                            item.read ? 'text-ink-secondary' : 'text-ink font-medium'
                          }`}
                        >
                          {item.message}
                        </td>
                        <td className="py-3.5 pl-3 pr-5 text-right whitespace-nowrap align-top">
                          <div className="inline-flex items-center gap-3 text-xs">
                            {item.linkedTrackingId && (
                              <button
                                type="button"
                                onClick={() => {
                                  if (!item.read) onToggleRead(item.id);
                                  onOpenFeedback(item.linkedTrackingId!);
                                }}
                                className="font-medium text-sage hover:text-forest whitespace-nowrap"
                              >
                                View feedback
                              </button>
                            )}
                            {item.linkedScholarshipId && (
                              <button
                                type="button"
                                onClick={() => {
                                  if (!item.read) onToggleRead(item.id);
                                  onOpenScholarship(item.linkedScholarshipId!);
                                }}
                                className="font-medium text-sage hover:text-forest whitespace-nowrap"
                              >
                                View ad
                              </button>
                            )}
                            <button
                              type="button"
                              onClick={() => onToggleRead(item.id)}
                              className="text-ink-muted hover:text-ink whitespace-nowrap"
                            >
                              {item.read ? 'Mark unread' : 'Mark read'}
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </section>
        </>
      )}
    </div>
  );
}
