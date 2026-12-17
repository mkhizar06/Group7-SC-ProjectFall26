import { ReactNode, useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { Plus, X } from 'lucide-react';
import { AdminApplicationsView } from './components/AdminApplicationsView';
import { AdminOverview } from './components/AdminOverview';
import { AdminScholarshipsView } from './components/AdminScholarshipsView';
import { AppShell } from './components/AppShell';
import { ApplyForScholarshipView } from './components/ApplyForScholarshipView';
import { FeedbackView } from './components/FeedbackView';
import { LoginScreen } from './components/LoginScreen';
import { NotificationsView } from './components/NotificationsView';
import { ScholarshipAdsView } from './components/ScholarshipAdsView';
import { StudentOverview } from './components/StudentOverview';
import {
  AdminView,
  ApplicationStatus,
  ApplyPrefill,
  Scholarship,
  ScholarshipApplication,
  ScholarshipDraft,
  StudentNotification,
  StudentView,
  ToastNotice,
  UserAccount,
} from './types';
import {
  loadAccounts,
  loadApplications,
  loadDrafts,
  loadNotifications,
  loadScholarships,
  loadSessionUserId,
  saveAccounts,
  saveApplications,
  saveDrafts,
  saveNotifications,
  saveScholarships,
  saveSessionUserId,
} from './utils/storage';
import {
  formatDate,
  generateTrackingId,
  getScholarshipWindow,
  getTodayIso,
  normalizeEmail,
} from './utils/validation';

const STUDENT_PAGE_TITLES: Record<StudentView, string> = {
  overview: 'Overview',
  scholarships: 'Scholarship Advertisements',
  apply: 'Apply for Scholarship',
  feedback: 'Application Feedback',
  notifications: 'Notifications',
};

const ADMIN_PAGE_TITLES: Record<AdminView, string> = {
  overview: 'Overview',
  applications: 'Applications Review',
  scholarships: 'Manage Scholarships',
};

export default function App() {
  const [accounts, setAccounts] = useState<UserAccount[]>(loadAccounts);
  const [scholarships, setScholarships] = useState<Scholarship[]>(loadScholarships);
  const [applications, setApplications] =
    useState<ScholarshipApplication[]>(loadApplications);
  const [notifications, setNotifications] =
    useState<StudentNotification[]>(loadNotifications);
  const [drafts, setDrafts] = useState<Record<string, ScholarshipDraft>>(loadDrafts);
  const [sessionUserId, setSessionUserId] = useState<string | null>(loadSessionUserId);

  const [studentView, setStudentView] = useState<StudentView>('overview');
  const [adminView, setAdminView] = useState<AdminView>('overview');
  const [applyReturnView, setApplyReturnView] = useState<StudentView>('overview');
  const [applyPrefill, setApplyPrefill] = useState<ApplyPrefill | null>(null);
  const [selectedScholarshipId, setSelectedScholarshipId] = useState<string | null>(
    null
  );
  const [selectedTrackingId, setSelectedTrackingId] = useState<string | null>(null);
  const [selectedAdminAppId, setSelectedAdminAppId] = useState<string | null>(null);
  const [createScholarshipSignal, setCreateScholarshipSignal] = useState(0);
  const [toast, setToast] = useState<ToastNotice | null>(null);

  const lastStudentIdRef = useRef<string | null>(null);
  const toastTimerRef = useRef<number | null>(null);

  const showToast = useCallback(
    (message: string, tone: ToastNotice['tone'] = 'neutral') => {
      if (toastTimerRef.current) window.clearTimeout(toastTimerRef.current);
      setToast({ id: String(Date.now()), message, tone });
      toastTimerRef.current = window.setTimeout(() => setToast(null), 3600);
    },
    []
  );

  useEffect(() => {
    saveAccounts(accounts);
  }, [accounts]);

  useEffect(() => {
    saveScholarships(scholarships);
  }, [scholarships]);

  useEffect(() => {
    saveApplications(applications);
  }, [applications]);

  useEffect(() => {
    saveNotifications(notifications);
  }, [notifications]);

  useEffect(() => {
    saveDrafts(drafts);
  }, [drafts]);

  useEffect(() => {
    saveSessionUserId(sessionUserId);
  }, [sessionUserId]);

  const currentUser = useMemo(
    () => accounts.find((a) => a.id === sessionUserId) ?? null,
    [accounts, sessionUserId]
  );

  useEffect(() => {
    if (currentUser?.role === 'Student') {
      lastStudentIdRef.current = currentUser.id;
    }
  }, [currentUser]);

  const openScholarshipCount = useMemo(
    () =>
      scholarships.filter(
        (s) => getScholarshipWindow(s.openingDate, s.deadline) === 'open'
      ).length,
    [scholarships]
  );

  const studentApplications = useMemo(() => {
    if (!currentUser || currentUser.role !== 'Student') return [];
    return applications
      .filter((a) => a.registrationNumber === currentUser.registrationNumber)
      .sort((a, b) => b.submittedAt.localeCompare(a.submittedAt));
  }, [applications, currentUser]);

  const studentNotifications = useMemo(() => {
    if (!currentUser || currentUser.role !== 'Student') return [];
    return notifications
      .filter(
        (n) =>
          n.recipientRegistration === 'ALL' ||
          n.recipientRegistration === currentUser.registrationNumber
      )
      .sort((a, b) => b.date.localeCompare(a.date));
  }, [notifications, currentUser]);

  const unreadCount = useMemo(
    () => studentNotifications.filter((n) => !n.read).length,
    [studentNotifications]
  );

  const pendingReviewCount = useMemo(
    () =>
      applications.filter(
        (a) => a.status === 'Submitted' || a.status === 'Under Review'
      ).length,
    [applications]
  );

  const currentDraft =
    currentUser && currentUser.role === 'Student'
      ? drafts[currentUser.registrationNumber] ?? null
      : null;

  const handleLoginSuccess = (user: UserAccount) => {
    setSessionUserId(user.id);
    setApplyPrefill(null);
    setSelectedScholarshipId(null);
    setSelectedTrackingId(null);
    setSelectedAdminAppId(null);
    if (user.role === 'Student') {
      setStudentView('overview');
    } else {
      setAdminView('overview');
    }
    window.scrollTo({ top: 0 });
  };

  const handleRegisterAccount = (
    payload: Omit<UserAccount, 'id' | 'role' | 'department'>
  ): { ok: boolean; message: string } => {
    const normalized = normalizeEmail(payload.email);
    const trimmedReg = payload.registrationNumber.trim();

    if (accounts.some((a) => normalizeEmail(a.email) === normalized)) {
      return {
        ok: false,
        message: 'An account with this university email already exists.',
      };
    }
    if (
      accounts.some(
        (a) => a.registrationNumber.toLowerCase() === trimmedReg.toLowerCase()
      )
    ) {
      return {
        ok: false,
        message: 'An account with this registration number already exists.',
      };
    }

    const created: UserAccount = {
      id: `usr-${Date.now()}`,
      fullName: payload.fullName.trim(),
      email: normalized,
      registrationNumber: trimmedReg,
      department: 'Enrolled Student',
      role: 'Student',
      passcode: payload.passcode,
    };
    setAccounts((prev) => [...prev, created]);
    return {
      ok: true,
      message: 'Account created. Sign in with your university email and password.',
    };
  };

  const handleSignOut = () => {
    setSessionUserId(null);
    setApplyPrefill(null);
    window.scrollTo({ top: 0 });
  };

  const handleSwitchRole = () => {
    if (!currentUser) return;
    if (currentUser.role === 'Student') {
      const admin = accounts.find((a) => a.role === 'Admin');
      if (admin) {
        handleLoginSuccess(admin);
        showToast(`Switched to admin view (${admin.fullName}).`);
      }
    } else {
      const target =
        accounts.find(
          (a) => a.id === lastStudentIdRef.current && a.role === 'Student'
        ) ?? accounts.find((a) => a.role === 'Student');
      if (target) {
        handleLoginSuccess(target);
        showToast(`Switched to student view (${target.fullName}).`);
      }
    }
  };

  const navigateStudent = (view: StudentView) => {
    if (view === 'apply') {
      if (studentView !== 'apply') setApplyReturnView(studentView);
      setApplyPrefill(null);
    }
    setStudentView(view);
    window.scrollTo({ top: 0 });
  };

  const navigateAdmin = (view: AdminView) => {
    setAdminView(view);
    window.scrollTo({ top: 0 });
  };

  const handleOpenScholarship = (scholarshipId: string) => {
    setSelectedScholarshipId(scholarshipId);
    setStudentView('scholarships');
    window.scrollTo({ top: 0 });
  };

  const handleApplyFromAd = (scholarship: Scholarship) => {
    setApplyReturnView('scholarships');
    setApplyPrefill({
      category: scholarship.category,
      scholarshipTitle: scholarship.title,
    });
    setStudentView('apply');
    window.scrollTo({ top: 0 });
  };

  const handleResumeDraft = () => {
    if (!currentDraft) return;
    setApplyReturnView(studentView === 'apply' ? 'overview' : studentView);
    setApplyPrefill({
      category: currentDraft.category,
      scholarshipTitle: currentDraft.scholarshipTitle,
    });
    setStudentView('apply');
    window.scrollTo({ top: 0 });
  };

  const handleOpenFeedback = (trackingId: string) => {
    setSelectedTrackingId(trackingId);
    setStudentView('feedback');
    window.scrollTo({ top: 0 });
  };

  const handleSaveDraft = useCallback((draft: ScholarshipDraft): boolean => {
    if (!draft.registrationNumber) return false;
    setDrafts((prev) => ({
      ...prev,
      [draft.registrationNumber]: draft,
    }));
    return true;
  }, []);

  const handleDeleteDraft = useCallback((registrationNumber: string) => {
    setDrafts((prev) => {
      if (!(registrationNumber in prev)) return prev;
      const next = { ...prev };
      delete next[registrationNumber];
      return next;
    });
  }, []);

  const handleSubmitApplication = (
    payload: Omit<
      ScholarshipApplication,
      'id' | 'trackingId' | 'submittedAt' | 'status' | 'feedback'
    >
  ): ScholarshipApplication => {
    const trackingId = generateTrackingId(applications.map((a) => a.trackingId));
    const created: ScholarshipApplication = {
      ...payload,
      id: `app-${Date.now()}`,
      trackingId,
      submittedAt: new Date().toISOString(),
      status: 'Submitted',
      feedback: '',
    };

    setApplications((prev) => [created, ...prev]);
    handleDeleteDraft(payload.registrationNumber);

    const confirmationNote: StudentNotification = {
      id: `not-${Date.now()}`,
      recipientRegistration: payload.registrationNumber,
      date: getTodayIso(),
      type: 'Application',
      message: `Application received for ${payload.scholarshipTitle}. Keep Tracking ID ${trackingId} for future correspondence.`,
      read: false,
      linkedTrackingId: trackingId,
    };
    setNotifications((prev) => [confirmationNote, ...prev]);
    showToast(`Application submitted · ${trackingId}`, 'success');
    window.scrollTo({ top: 0 });
    return created;
  };

  const handleToggleNotificationRead = (id: string) => {
    setNotifications((prev) =>
      prev.map((n) => (n.id === id ? { ...n, read: !n.read } : n))
    );
  };

  const handleMarkAllRead = () => {
    if (!currentUser) return;
    setNotifications((prev) =>
      prev.map((n) =>
        n.recipientRegistration === 'ALL' ||
        n.recipientRegistration === currentUser.registrationNumber
          ? { ...n, read: true }
          : n
      )
    );
    showToast('All notifications marked as read.');
  };

  const handleAdminInspectApplication = (applicationId: string) => {
    setSelectedAdminAppId(applicationId);
    setAdminView('applications');
    window.scrollTo({ top: 0 });
  };

  const handleAdminUpdateDecision = (
    applicationId: string,
    status: ApplicationStatus,
    feedback: string
  ) => {
    const target = applications.find((a) => a.id === applicationId);
    if (!target) return;

    setApplications((prev) =>
      prev.map((app) =>
        app.id === applicationId
          ? { ...app, status, feedback, reviewedAt: new Date().toISOString() }
          : app
      )
    );

    const statusChanged = target.status !== status;
    const note: StudentNotification = {
      id: `not-${Date.now()}`,
      recipientRegistration: target.registrationNumber,
      date: getTodayIso(),
      type: 'Status Update',
      message: statusChanged
        ? `Your ${target.scholarshipTitle} application (${target.trackingId}) status changed to ${status}. View Application Feedback for details.`
        : `Committee feedback was updated for your ${target.scholarshipTitle} application (${target.trackingId}).`,
      read: false,
      linkedTrackingId: target.trackingId,
    };
    setNotifications((prev) => [note, ...prev]);
    showToast(`Decision saved for ${target.applicantName}.`, 'success');
  };

  const handleAdminSaveScholarship = (scholarship: Scholarship, isNew: boolean) => {
    if (isNew) {
      setScholarships((prev) => [scholarship, ...prev]);
      const announcement: StudentNotification = {
        id: `not-${Date.now()}`,
        recipientRegistration: 'ALL',
        date: getTodayIso(),
        type: 'Announcement',
        message: `${scholarship.title} (${scholarship.category}-based, ${scholarship.program}) has been posted. Deadline: ${formatDate(scholarship.deadline)}.`,
        read: false,
        linkedScholarshipId: scholarship.id,
      };
      setNotifications((prev) => [announcement, ...prev]);
      showToast('Scholarship advertisement published.', 'success');
    } else {
      const previous = scholarships.find((s) => s.id === scholarship.id);
      setScholarships((prev) =>
        prev.map((s) => (s.id === scholarship.id ? scholarship : s))
      );
      if (previous && previous.title !== scholarship.title) {
        setApplications((prev) =>
          prev.map((app) =>
            app.scholarshipTitle === previous.title
              ? { ...app, scholarshipTitle: scholarship.title }
              : app
          )
        );
        setDrafts((prev) => {
          const next: Record<string, ScholarshipDraft> = {};
          for (const [key, draft] of Object.entries(prev)) {
            next[key] =
              draft.scholarshipTitle === previous.title
                ? { ...draft, scholarshipTitle: scholarship.title }
                : draft;
          }
          return next;
        });
      }
      showToast('Scholarship advertisement updated.', 'success');
    }
  };

  const clearSelectedScholarship = useCallback(() => setSelectedScholarshipId(null), []);
  const clearSelectedTracking = useCallback(() => setSelectedTrackingId(null), []);
  const clearSelectedAdminApp = useCallback(() => setSelectedAdminAppId(null), []);

  if (!currentUser) {
    return (
      <LoginScreen
        accounts={accounts}
        openScholarshipCount={openScholarshipCount}
        onLoginSuccess={handleLoginSuccess}
        onRegisterAccount={handleRegisterAccount}
      />
    );
  }

  const pageTitle =
    currentUser.role === 'Student'
      ? STUDENT_PAGE_TITLES[studentView]
      : ADMIN_PAGE_TITLES[adminView];

  let topAction: ReactNode = undefined;
  if (
    currentUser.role === 'Student' &&
    studentView !== 'apply' &&
    studentView !== 'scholarships'
  ) {
    topAction = (
      <button
        type="button"
        onClick={() => navigateStudent('apply')}
        className="h-9 px-4 rounded-lg bg-forest text-white text-sm font-medium hover:bg-forest-hover transition-colors whitespace-nowrap shrink-0"
      >
        {currentDraft ? 'Resume application' : 'Apply now'}
      </button>
    );
  } else if (currentUser.role === 'Admin' && adminView === 'scholarships') {
    topAction = (
      <button
        type="button"
        onClick={() => setCreateScholarshipSignal((n) => n + 1)}
        className="h-9 px-4 rounded-lg bg-forest text-white text-sm font-medium hover:bg-forest-hover transition-colors inline-flex items-center gap-1.5 whitespace-nowrap shrink-0"
      >
        <Plus className="h-4 w-4" />
        New scholarship
      </button>
    );
  } else if (currentUser.role === 'Admin' && adminView === 'overview') {
    topAction = (
      <button
        type="button"
        onClick={() => navigateAdmin('applications')}
        className="h-9 px-4 rounded-lg bg-forest text-white text-sm font-medium hover:bg-forest-hover transition-colors whitespace-nowrap shrink-0"
      >
        Review applications
      </button>
    );
  }

  const sortedAllApplications = [...applications].sort((a, b) =>
    b.submittedAt.localeCompare(a.submittedAt)
  );

  return (
    <>
      <AppShell
        user={currentUser}
        activeView={currentUser.role === 'Student' ? studentView : adminView}
        pageTitle={pageTitle}
        unreadCount={unreadCount}
        pendingReviewCount={pendingReviewCount}
        hasDraft={Boolean(currentDraft)}
        onNavigateStudent={navigateStudent}
        onNavigateAdmin={navigateAdmin}
        onSwitchRole={handleSwitchRole}
        onSignOut={handleSignOut}
        topAction={topAction}
      >
        {currentUser.role === 'Student' ? (
          <>
            {studentView === 'overview' && (
              <StudentOverview
                user={currentUser}
                scholarships={scholarships}
                applications={studentApplications}
                notifications={studentNotifications}
                draft={currentDraft}
                onNavigate={navigateStudent}
                onOpenScholarship={handleOpenScholarship}
                onResumeDraft={handleResumeDraft}
                onOpenFeedback={handleOpenFeedback}
              />
            )}
            {studentView === 'scholarships' && (
              <ScholarshipAdsView
                scholarships={scholarships}
                studentApplications={studentApplications}
                savedDraft={currentDraft}
                initialSelectedId={selectedScholarshipId}
                onClearInitialSelected={clearSelectedScholarship}
                onApply={handleApplyFromAd}
                onViewFeedback={handleOpenFeedback}
              />
            )}
            {studentView === 'apply' && (
              <ApplyForScholarshipView
                key={`${currentUser.id}-${applyPrefill?.scholarshipTitle ?? 'default'}`}
                user={currentUser}
                scholarships={scholarships}
                prefill={applyPrefill}
                savedDraft={currentDraft}
                studentApplications={studentApplications}
                onSaveDraft={handleSaveDraft}
                onDeleteDraft={handleDeleteDraft}
                onSubmitApplication={handleSubmitApplication}
                onBack={() => navigateStudent(applyReturnView)}
                onViewFeedback={handleOpenFeedback}
                onBrowseScholarships={() => navigateStudent('scholarships')}
              />
            )}
            {studentView === 'feedback' && (
              <FeedbackView
                applications={studentApplications}
                initialTrackingId={selectedTrackingId}
                onClearInitialTracking={clearSelectedTracking}
                onBrowseScholarships={() => navigateStudent('scholarships')}
              />
            )}
            {studentView === 'notifications' && (
              <NotificationsView
                notifications={studentNotifications}
                onToggleRead={handleToggleNotificationRead}
                onMarkAllRead={handleMarkAllRead}
                onOpenFeedback={handleOpenFeedback}
                onOpenScholarship={handleOpenScholarship}
              />
            )}
          </>
        ) : (
          <>
            {adminView === 'overview' && (
              <AdminOverview
                user={currentUser}
                scholarships={scholarships}
                applications={sortedAllApplications}
                onNavigate={navigateAdmin}
                onInspectApplication={handleAdminInspectApplication}
              />
            )}
            {adminView === 'applications' && (
              <AdminApplicationsView
                applications={sortedAllApplications}
                initialSelectedId={selectedAdminAppId}
                onClearInitialSelected={clearSelectedAdminApp}
                onUpdateDecision={handleAdminUpdateDecision}
              />
            )}
            {adminView === 'scholarships' && (
              <AdminScholarshipsView
                scholarships={scholarships}
                applications={sortedAllApplications}
                openCreateSignal={createScholarshipSignal}
                onSaveScholarship={handleAdminSaveScholarship}
              />
            )}
          </>
        )}
      </AppShell>

      {toast && (
        <div
          role="status"
          aria-live="polite"
          className="fixed bottom-5 right-5 z-50 max-w-sm bg-ink text-white text-sm rounded-lg px-4 py-3 shadow-lg flex items-center gap-3"
        >
          <span className="leading-snug">{toast.message}</span>
          <button
            type="button"
            onClick={() => setToast(null)}
            aria-label="Dismiss message"
            className="text-white/70 hover:text-white shrink-0"
          >
            <X className="h-4 w-4" />
          </button>
        </div>
      )}
    </>
  );
}
