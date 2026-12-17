export type UserRole = 'Student' | 'Admin';

export type ScholarshipCategory = 'Need' | 'Merit';

export type AcademicProgram = 'BS' | 'MS/MPhil' | 'PhD';

export type ApplicationStatus =
  | 'Submitted'
  | 'Under Review'
  | 'Shortlisted'
  | 'Approved'
  | 'Rejected';

export type NotificationType =
  | 'Application'
  | 'Status Update'
  | 'Deadline'
  | 'Announcement';

export interface UserAccount {
  id: string;
  fullName: string;
  email: string;
  registrationNumber: string;
  department: string;
  role: UserRole;
  /** Stored only for the local interactive UI prototype */
  passcode: string;
}

export interface Scholarship {
  id: string;
  title: string;
  category: ScholarshipCategory;
  program: AcademicProgram;
  openingDate: string; // YYYY-MM-DD
  deadline: string; // YYYY-MM-DD
  coverage: string;
  seats: number;
  departmentScope: string;
  description: string;
  eligibility: string;
}

export interface SubmittedDocument {
  id: string;
  name: string;
  sizeBytes: number;
  extension: string;
}

export interface ScholarshipDraft {
  registrationNumber: string;
  applicantName: string;
  email: string;
  phoneNumber: string;
  cgpa: string;
  category: ScholarshipCategory;
  scholarshipTitle: string;
  incomeRange: string;
  statementOfPurpose: string;
  documents: SubmittedDocument[];
  updatedAt: string; // ISO timestamp
}

export interface ScholarshipApplication {
  id: string;
  trackingId: string;
  submittedAt: string; // ISO timestamp
  applicantName: string;
  registrationNumber: string;
  email: string;
  phoneNumber: string;
  cgpa: string;
  category: ScholarshipCategory;
  scholarshipTitle: string;
  incomeRange: string;
  statementOfPurpose: string;
  documents: SubmittedDocument[];
  status: ApplicationStatus;
  feedback: string;
  reviewedAt?: string;
}

export interface StudentNotification {
  id: string;
  recipientRegistration: string; // registrationNumber or 'ALL'
  date: string; // YYYY-MM-DD
  type: NotificationType;
  message: string;
  read: boolean;
  linkedTrackingId?: string;
  linkedScholarshipId?: string;
}

export type StudentView =
  | 'overview'
  | 'scholarships'
  | 'apply'
  | 'feedback'
  | 'notifications';

export type AdminView = 'overview' | 'applications' | 'scholarships';

export interface ApplyPrefill {
  category: ScholarshipCategory;
  scholarshipTitle: string;
}

export interface ToastNotice {
  id: string;
  message: string;
  tone: 'neutral' | 'success' | 'error';
}
