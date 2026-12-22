export const INCOME_RANGES = [
  'PKR 0 - 30,000',
  'PKR 30,001 - 60,000',
  'PKR 60,001 - 100,000',
  'PKR 100,001 - 150,000',
  'Above PKR 150,000',
] as const;

export const SUPPORTED_EXTENSIONS = ['pdf', 'docx', 'jpg', 'jpeg', 'png'] as const;

export const ELIGIBILITY_TEXT = {
  Need: 'Eligibility: monthly family income up to PKR 60,000',
  Merit: 'Eligibility: CGPA of at least 3.5',
} as const;

export const SINGLE_AWARD_NOTE =
  'Note: Once a scholarship application is approved, you cannot receive any other scholarship.';

/**
 * Reference "today" to the current local system date for scholarship windows.
 */
export function getTodayIso(): string {
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  const day = String(now.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

export type ScholarshipWindow = 'upcoming' | 'open' | 'closed';

export function getScholarshipWindow(
  openingDate: string,
  deadline: string,
  todayIso: string = getTodayIso()
): ScholarshipWindow {
  if (openingDate && todayIso < openingDate) return 'upcoming';
  if (!deadline || todayIso > deadline) return 'closed';
  return 'open';
}

export function getDaysRemaining(
  targetIso: string,
  todayIso: string = getTodayIso()
): number {
  const start = new Date(`${todayIso}T00:00:00`);
  const end = new Date(`${targetIso}T00:00:00`);
  const diffMs = end.getTime() - start.getTime();
  return Math.round(diffMs / (1000 * 60 * 60 * 24));
}

export function formatDate(isoOrDate: string): string {
  if (!isoOrDate) return '—';
  const datePart = isoOrDate.includes('T') ? isoOrDate.split('T')[0] : isoOrDate;
  const parsed = new Date(`${datePart}T00:00:00`);
  if (Number.isNaN(parsed.getTime())) return isoOrDate;
  return new Intl.DateTimeFormat('en-GB', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  }).format(parsed);
}

export function formatTimeShort(isoTimestamp: string): string {
  const parsed = new Date(isoTimestamp);
  if (Number.isNaN(parsed.getTime())) return '';
  return new Intl.DateTimeFormat('en-GB', {
    hour: '2-digit',
    minute: '2-digit',
  }).format(parsed);
}

export function normalizeEmail(email: string): string {
  return email.trim().toLowerCase();
}

export function isValidEmailSyntax(email: string): boolean {
  const trimmed = email.trim();
  if (!trimmed || trimmed.length > 254) return false;
  return /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(trimmed);
}

export function isValidUniversityEmail(email: string): boolean {
  const trimmed = email.trim();
  return isValidEmailSyntax(trimmed)
    && /^[^\s@]+@(?:[A-Z0-9-]+\.)+qau\.edu\.pk$/i.test(trimmed);
}

const KNOWN_VALID_TLDS = new Set([
  'pk',
  'edu',
  'com',
  'org',
  'net',
  'gov',
  'ac',
  'uk',
  'us',
  'ca',
  'au',
  'de',
  'io',
  'co',
  'info',
  'mil',
  'int',
  'eu',
]);

const REJECTED_DOMAINS = new Set([
  'invalid',
  'example.invalid',
  'test.invalid',
  'fake.local',
  'localhost',
]);

/**
 * Simulates the asynchronous MX/domain verification from ApplyForScholarshipView.java
 * deterministically so the checking/verified/error UX works offline.
 */
export function verifyEmailDomainAsync(domain: string): Promise<boolean> {
  const normalized = domain.trim().toLowerCase();
  return new Promise((resolve) => {
    window.setTimeout(() => {
      if (!normalized || REJECTED_DOMAINS.has(normalized)) {
        resolve(false);
        return;
      }
      const parts = normalized.split('.');
      const tld = parts[parts.length - 1];
      if (parts.length < 2 || parts.some((p) => p.length === 0)) {
        resolve(false);
        return;
      }
      resolve(KNOWN_VALID_TLDS.has(tld) && !normalized.includes('nonexistent'));
    }, 360);
  });
}

/**
 * Matches 03XXXXXXXXX or +92/0092 3XXXXXXXXX (tolerating spaces and hyphens).
 */
export function isValidPhone(phone: string): boolean {
  const compact = phone.trim().replace(/[\s-]/g, '');
  return /^(03\d{9}|\+923\d{9}|00923\d{9})$/.test(compact);
}

/**
 * Accepts numeric values from 0 to 4 inclusive (with optional decimal places).
 */
export function isValidCgpa(raw: string): boolean {
  const trimmed = raw.trim();
  if (!/^\d(\.\d{1,3})?$/.test(trimmed)) return false;
  const value = Number(trimmed);
  return Number.isFinite(value) && value >= 0 && value <= 4;
}

export function getFileExtension(fileName: string): string {
  const idx = fileName.lastIndexOf('.');
  if (idx < 0 || idx === fileName.length - 1) return '';
  return fileName.slice(idx + 1).toLowerCase();
}

export function isSupportedDocument(fileName: string): boolean {
  const ext = getFileExtension(fileName);
  return (SUPPORTED_EXTENSIONS as readonly string[]).includes(ext);
}

export function formatFileSize(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`;
  const kb = bytes / 1024;
  if (kb < 1024) return `${kb.toFixed(kb >= 100 ? 0 : 1)} KB`;
  return `${(kb / 1024).toFixed(2)} MB`;
}

export function generateTrackingId(existingIds: string[]): string {
  const year = new Date().getFullYear();
  const used = new Set(existingIds);
  for (let attempt = 0; attempt < 50; attempt++) {
    const code = Math.floor(1000 + Math.random() * 9000);
    const candidate = `SH-${year}-${code}`;
    if (!used.has(candidate)) return candidate;
  }
  return `SH-${year}-${Date.now().toString().slice(-5)}`;
}
