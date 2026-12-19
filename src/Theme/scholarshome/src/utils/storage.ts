import {
  Scholarship,
  ScholarshipApplication,
  ScholarshipDraft,
  StudentNotification,
  UserAccount,
} from '../types';

const KEYS = {
  accounts: 'scholarshome_accounts_v1',
  scholarships: 'scholarshome_scholarships_v1',
  applications: 'scholarshome_applications_v1',
  notifications: 'scholarshome_notifications_v1',
  drafts: 'scholarshome_drafts_v1',
  sessionUserId: 'scholarshome_session_user_v1',
} as const;

const LEGACY_SEEDED_IDS = {
  accounts: new Set(['usr-student-1', 'usr-student-2', 'usr-admin-1']),
  scholarships: new Set(['sch-01', 'sch-02', 'sch-03', 'sch-04', 'sch-05', 'sch-06', 'sch-07']),
  applications: new Set(['app-101', 'app-102', 'app-103', 'app-104', 'app-105']),
  notifications: new Set(['not-01', 'not-02', 'not-03', 'not-04', 'not-05']),
} as const;

function readJson<T>(key: string, emptyValue: T): T {
  try {
    const raw = window.localStorage.getItem(key);
    if (!raw) return emptyValue;
    return JSON.parse(raw) as T;
  } catch {
    return emptyValue;
  }
}

function writeJson<T>(key: string, value: T): boolean {
  try {
    window.localStorage.setItem(key, JSON.stringify(value));
    return true;
  } catch {
    return false;
  }
}

export function loadAccounts(): UserAccount[] {
  return readJson<UserAccount[]>(KEYS.accounts, [])
    .filter((account) => !LEGACY_SEEDED_IDS.accounts.has(account.id));
}

export function saveAccounts(accounts: UserAccount[]): void {
  writeJson(KEYS.accounts, accounts);
}

export function loadScholarships(): Scholarship[] {
  return readJson<Scholarship[]>(KEYS.scholarships, [])
    .filter((scholarship) => !LEGACY_SEEDED_IDS.scholarships.has(scholarship.id));
}

export function saveScholarships(scholarships: Scholarship[]): void {
  writeJson(KEYS.scholarships, scholarships);
}

export function loadApplications(): ScholarshipApplication[] {
  return readJson<ScholarshipApplication[]>(KEYS.applications, [])
    .filter((application) => !LEGACY_SEEDED_IDS.applications.has(application.id));
}

export function saveApplications(applications: ScholarshipApplication[]): void {
  writeJson(KEYS.applications, applications);
}

export function loadNotifications(): StudentNotification[] {
  return readJson<StudentNotification[]>(KEYS.notifications, [])
    .filter((notification) => !LEGACY_SEEDED_IDS.notifications.has(notification.id));
}

export function saveNotifications(notifications: StudentNotification[]): void {
  writeJson(KEYS.notifications, notifications);
}

export function loadDrafts(): Record<string, ScholarshipDraft> {
  return readJson<Record<string, ScholarshipDraft>>(KEYS.drafts, {});
}

export function saveDrafts(drafts: Record<string, ScholarshipDraft>): boolean {
  return writeJson(KEYS.drafts, drafts);
}

export function loadSessionUserId(): string | null {
  try {
    const raw = window.localStorage.getItem(KEYS.sessionUserId);
    if (raw === null || raw === 'SIGNED_OUT' || LEGACY_SEEDED_IDS.accounts.has(raw)) return null;
    return raw;
  } catch {
    return null;
  }
}

export function saveSessionUserId(userId: string | null): void {
  try {
    window.localStorage.setItem(KEYS.sessionUserId, userId ?? 'SIGNED_OUT');
  } catch {
    // Ignore storage quota errors in restricted sandboxes
  }
}
