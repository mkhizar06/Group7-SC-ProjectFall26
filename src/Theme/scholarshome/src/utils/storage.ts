import {
  SEED_ACCOUNTS,
  SEED_APPLICATIONS,
  SEED_NOTIFICATIONS,
  SEED_SCHOLARSHIPS,
} from '../data/seedData';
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

function readJson<T>(key: string, fallback: T): T {
  try {
    const raw = window.localStorage.getItem(key);
    if (!raw) return fallback;
    return JSON.parse(raw) as T;
  } catch {
    return fallback;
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
  return readJson<UserAccount[]>(KEYS.accounts, SEED_ACCOUNTS);
}

export function saveAccounts(accounts: UserAccount[]): void {
  writeJson(KEYS.accounts, accounts);
}

export function loadScholarships(): Scholarship[] {
  return readJson<Scholarship[]>(KEYS.scholarships, SEED_SCHOLARSHIPS);
}

export function saveScholarships(scholarships: Scholarship[]): void {
  writeJson(KEYS.scholarships, scholarships);
}

export function loadApplications(): ScholarshipApplication[] {
  return readJson<ScholarshipApplication[]>(KEYS.applications, SEED_APPLICATIONS);
}

export function saveApplications(applications: ScholarshipApplication[]): void {
  writeJson(KEYS.applications, applications);
}

export function loadNotifications(): StudentNotification[] {
  return readJson<StudentNotification[]>(KEYS.notifications, SEED_NOTIFICATIONS);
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
    if (raw === null) return SEED_ACCOUNTS[0].id; // Land in demo student workspace on first open
    return raw === 'SIGNED_OUT' ? null : raw;
  } catch {
    return SEED_ACCOUNTS[0].id;
  }
}

export function saveSessionUserId(userId: string | null): void {
  try {
    window.localStorage.setItem(KEYS.sessionUserId, userId ?? 'SIGNED_OUT');
  } catch {
    // Ignore storage quota errors in restricted sandboxes
  }
}
