import { ChangeEvent, DragEvent, FormEvent, useEffect, useMemo, useRef, useState } from 'react';
import {
  Check,
  CheckCircle2,
  Copy,
  FileText,
  Trash2,
  Upload,
} from 'lucide-react';
import {
  ApplyPrefill,
  Scholarship,
  ScholarshipApplication,
  ScholarshipCategory,
  ScholarshipDraft,
  SubmittedDocument,
  UserAccount,
} from '../types';
import {
  ELIGIBILITY_TEXT,
  INCOME_RANGES,
  SINGLE_AWARD_NOTE,
  formatDate,
  formatFileSize,
  formatTimeShort,
  getFileExtension,
  getScholarshipWindow,
  isSupportedDocument,
  isValidCgpa,
  isValidEmailSyntax,
  isValidPhone,
  verifyEmailDomainAsync,
} from '../utils/validation';

const CANONICAL_TITLES: Record<ScholarshipCategory, string[]> = {
  Need: ['Need Based Financial Aid', 'Zakat Fund Scholarship'],
  Merit: ['Rector Merit Scholarship (BS)', 'MS Research Excellence (MS)'],
};

type EmailCheckState = 'idle' | 'checking' | 'verified' | 'error';

interface FieldErrors {
  category?: string;
  scholarshipTitle?: string;
  applicantName?: string;
  registrationNumber?: string;
  email?: string;
  phoneNumber?: string;
  cgpa?: string;
  incomeRange?: string;
  statementOfPurpose?: string;
  documents?: string;
}

interface ApplyForScholarshipViewProps {
  user: UserAccount;
  scholarships: Scholarship[];
  prefill: ApplyPrefill | null;
  savedDraft: ScholarshipDraft | null;
  studentApplications: ScholarshipApplication[];
  onSaveDraft: (draft: ScholarshipDraft) => boolean;
  onDeleteDraft: (registrationNumber: string) => void;
  onSubmitApplication: (
    payload: Omit<ScholarshipApplication, 'id' | 'trackingId' | 'submittedAt' | 'status' | 'feedback'>
  ) => ScholarshipApplication;
  onBack: () => void;
  onViewFeedback: (trackingId: string) => void;
  onBrowseScholarships: () => void;
}

export function ApplyForScholarshipView({
  user,
  scholarships,
  prefill,
  savedDraft,
  studentApplications,
  onSaveDraft,
  onDeleteDraft,
  onSubmitApplication,
  onBack,
  onViewFeedback,
  onBrowseScholarships,
}: ApplyForScholarshipViewProps) {
  const shouldRestoreDraft = Boolean(
    savedDraft && (!prefill || prefill.scholarshipTitle === savedDraft.scholarshipTitle)
  );
  const hasOtherDraft = Boolean(
    savedDraft && prefill && prefill.scholarshipTitle !== savedDraft.scholarshipTitle
  );

  const initialCategory: ScholarshipCategory = shouldRestoreDraft
    ? savedDraft!.category
    : prefill?.category ?? 'Need';

  const getOptionsForCategory = (cat: ScholarshipCategory, extraTitle?: string): string[] => {
    const openFromCatalog = scholarships
      .filter(
        (s) =>
          s.category === cat &&
          getScholarshipWindow(s.openingDate, s.deadline) !== 'closed'
      )
      .map((s) => s.title);
    const merged = [...CANONICAL_TITLES[cat], ...openFromCatalog];
    if (extraTitle && !merged.includes(extraTitle)) {
      merged.unshift(extraTitle);
    }
    return Array.from(new Set(merged));
  };

  const initialTitle = shouldRestoreDraft
    ? savedDraft!.scholarshipTitle || getOptionsForCategory(initialCategory)[0]
    : prefill?.scholarshipTitle ?? getOptionsForCategory(initialCategory)[0];

  const [category, setCategory] = useState<ScholarshipCategory>(initialCategory);
  const [scholarshipTitle, setScholarshipTitle] = useState<string>(initialTitle);
  const [applicantName, setApplicantName] = useState<string>(user.fullName);
  const [registrationNumber, setRegistrationNumber] = useState<string>(
    user.registrationNumber
  );
  const [email, setEmail] = useState<string>(
    shouldRestoreDraft ? savedDraft!.email : user.email
  );
  const [phoneNumber, setPhoneNumber] = useState<string>(
    shouldRestoreDraft ? savedDraft!.phoneNumber : ''
  );
  const [cgpa, setCgpa] = useState<string>(shouldRestoreDraft ? savedDraft!.cgpa : '');
  const [incomeRange, setIncomeRange] = useState<string>(
    shouldRestoreDraft ? savedDraft!.incomeRange : ''
  );
  const [statementOfPurpose, setStatementOfPurpose] = useState<string>(
    shouldRestoreDraft ? savedDraft!.statementOfPurpose : ''
  );
  const [documents, setDocuments] = useState<SubmittedDocument[]>(
    shouldRestoreDraft ? savedDraft!.documents : []
  );

  const [errors, setErrors] = useState<FieldErrors>({});
  const [emailState, setEmailState] = useState<EmailCheckState>('idle');
  const [emailStatusText, setEmailStatusText] = useState<string>('');
  const verifiedDomainsRef = useRef<Set<string>>(new Set());
  const emailRequestIdRef = useRef<number>(0);

  const [isDirty, setIsDirty] = useState<boolean>(shouldRestoreDraft);
  const [draftStatus, setDraftStatus] = useState<string>(
    shouldRestoreDraft && savedDraft
      ? `Draft restored from ${formatDate(savedDraft.updatedAt)} at ${formatTimeShort(savedDraft.updatedAt)}.`
      : ''
  );
  const [isDragging, setIsDragging] = useState<boolean>(false);
  const [submittedRecord, setSubmittedRecord] = useState<ScholarshipApplication | null>(
    null
  );
  const [copiedId, setCopiedId] = useState<boolean>(false);

  const fileInputRef = useRef<HTMLInputElement>(null);
  const emailRef = useRef<HTMLInputElement>(null);
  const phoneRef = useRef<HTMLInputElement>(null);
  const cgpaRef = useRef<HTMLInputElement>(null);
  const incomeRef = useRef<HTMLSelectElement>(null);
  const statementRef = useRef<HTMLTextAreaElement>(null);

  const approvedAward = studentApplications.find((a) => a.status === 'Approved');
  const alreadySubmittedForTitle = studentApplications.find(
    (a) => a.scholarshipTitle === scholarshipTitle
  );

  const scholarshipOptions = useMemo(() => {
    const extraTitle =
      prefill && prefill.category === category
        ? prefill.scholarshipTitle
        : savedDraft && savedDraft.category === category
          ? savedDraft.scholarshipTitle
          : undefined;
    return getOptionsForCategory(category, extraTitle);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [
    category,
    scholarships,
    prefill?.category,
    prefill?.scholarshipTitle,
    savedDraft?.category,
    savedDraft?.scholarshipTitle,
  ]);

  const matchedScholarship = useMemo(
    () => scholarships.find((s) => s.title === scholarshipTitle) ?? null,
    [scholarships, scholarshipTitle]
  );

  // Sync if prefill arrives while mounted
  useEffect(() => {
    if (!prefill) return;
    if (savedDraft && savedDraft.scholarshipTitle === prefill.scholarshipTitle) {
      applyDraftToState(savedDraft);
      return;
    }
    setCategory(prefill.category);
    setScholarshipTitle(prefill.scholarshipTitle);
    setSubmittedRecord(null);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [prefill]);

  const applyDraftToState = (draft: ScholarshipDraft) => {
    setCategory(draft.category);
    setScholarshipTitle(draft.scholarshipTitle || getOptionsForCategory(draft.category)[0]);
    setApplicantName(user.fullName);
    setRegistrationNumber(user.registrationNumber);
    setEmail(draft.email);
    setPhoneNumber(draft.phoneNumber);
    setCgpa(draft.cgpa);
    setIncomeRange(draft.incomeRange);
    setStatementOfPurpose(draft.statementOfPurpose);
    setDocuments(draft.documents);
    setIsDirty(true);
    setErrors({});
    setDraftStatus(
      `Draft restored from ${formatDate(draft.updatedAt)} at ${formatTimeShort(draft.updatedAt)}.`
    );
  };

  // Debounced email domain check matching ApplyForScholarshipView.java (500ms)
  useEffect(() => {
    const trimmed = email.trim();
    if (!trimmed) {
      emailRequestIdRef.current += 1;
      setEmailState('idle');
      setEmailStatusText('');
      return;
    }
    if (!isValidEmailSyntax(trimmed)) {
      emailRequestIdRef.current += 1;
      setEmailState('error');
      setEmailStatusText('Enter a valid email address.');
      return;
    }

    const domain = trimmed.slice(trimmed.lastIndexOf('@') + 1).toLowerCase();
    if (verifiedDomainsRef.current.has(domain)) {
      setEmailState('verified');
      setEmailStatusText('Email domain verified.');
      return;
    }

    const requestId = ++emailRequestIdRef.current;
    setEmailState('checking');
    setEmailStatusText('Checking domain...');

    const timer = window.setTimeout(async () => {
      const exists = await verifyEmailDomainAsync(domain);
      if (requestId !== emailRequestIdRef.current) return;
      if (exists) {
        verifiedDomainsRef.current.add(domain);
        setEmailState('verified');
        setEmailStatusText('Email domain verified.');
        setErrors((prev) => ({ ...prev, email: undefined }));
      } else {
        setEmailState('error');
        setEmailStatusText(
          'Email domain could not be found. Check its spelling or connection.'
        );
      }
    }, 500);

    return () => window.clearTimeout(timer);
  }, [email]);

  const buildDraft = (): ScholarshipDraft => ({
    registrationNumber: registrationNumber.trim(),
    applicantName: applicantName.trim(),
    email: email.trim(),
    phoneNumber: phoneNumber.trim(),
    cgpa: cgpa.trim(),
    category,
    scholarshipTitle,
    incomeRange: category === 'Need' ? incomeRange : '',
    statementOfPurpose: statementOfPurpose.trim(),
    documents,
    updatedAt: new Date().toISOString(),
  });

  // 800ms debounced autosave matching ApplyForScholarshipView.java
  useEffect(() => {
    if (!isDirty || submittedRecord) return;
    const timer = window.setTimeout(() => {
      const saved = onSaveDraft(buildDraft());
      setDraftStatus(
        saved
          ? `Draft saved automatically at ${formatTimeShort(new Date().toISOString())}.`
          : 'Autosave failed.'
      );
    }, 800);
    return () => window.clearTimeout(timer);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [
    isDirty,
    category,
    scholarshipTitle,
    email,
    phoneNumber,
    cgpa,
    incomeRange,
    statementOfPurpose,
    documents,
    submittedRecord,
  ]);

  const markDirty = () => {
    if (!isDirty) setIsDirty(true);
  };

  const handleCategoryChange = (next: ScholarshipCategory) => {
    setCategory(next);
    const nextOptions = getOptionsForCategory(next);
    setScholarshipTitle(nextOptions[0] ?? '');
    setErrors((prev) => ({
      ...prev,
      category: undefined,
      scholarshipTitle: undefined,
      incomeRange: next === 'Merit' ? undefined : prev.incomeRange,
    }));
    markDirty();
  };

  const processFiles = (fileList: FileList | null) => {
    if (!fileList || fileList.length === 0) return;
    const accepted: SubmittedDocument[] = [];
    const rejected: string[] = [];

    Array.from(fileList).forEach((file) => {
      if (isSupportedDocument(file.name)) {
        accepted.push({
          id: `doc-${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
          name: file.name,
          sizeBytes: file.size,
          extension: getFileExtension(file.name),
        });
      } else {
        rejected.push(file.name);
      }
    });

    if (accepted.length > 0) {
      setDocuments((prev) => {
        const existingNames = new Set(prev.map((d) => d.name.toLowerCase()));
        const unique = accepted.filter(
          (d) => !existingNames.has(d.name.toLowerCase())
        );
        return [...prev, ...unique];
      });
      markDirty();
    }

    if (rejected.length > 0) {
      setErrors((prev) => ({
        ...prev,
        documents: `Unsupported file type: ${rejected.join(', ')}. Use PDF, DOCX, JPG, or PNG files.`,
      }));
    } else if (accepted.length > 0) {
      setErrors((prev) => ({ ...prev, documents: undefined }));
    }
  };

  const handleFileInputChange = (event: ChangeEvent<HTMLInputElement>) => {
    processFiles(event.target.files);
    event.target.value = '';
  };

  const handleDrop = (event: DragEvent<HTMLDivElement>) => {
    event.preventDefault();
    setIsDragging(false);
    processFiles(event.dataTransfer.files);
  };

  const removeDocument = (id: string) => {
    setDocuments((prev) => prev.filter((d) => d.id !== id));
    markDirty();
  };

  const handleSaveProgress = () => {
    setIsDirty(true);
    const saved = onSaveDraft(buildDraft());
    setDraftStatus(
      saved
        ? `Draft saved at ${formatTimeShort(new Date().toISOString())}.`
        : 'Unable to save progress.'
    );
  };

  const handleDiscardDraft = () => {
    onDeleteDraft(user.registrationNumber);
    setIsDirty(false);
    setEmail(user.email);
    setPhoneNumber('');
    setCgpa('');
    setIncomeRange('');
    setStatementOfPurpose('');
    setDocuments([]);
    setErrors({});
    setDraftStatus('Draft discarded.');
  };

  const handleBack = () => {
    if (isDirty && !submittedRecord) {
      onSaveDraft(buildDraft());
    }
    onBack();
  };

  const handleSubmit = (event: FormEvent) => {
    event.preventDefault();
    if (approvedAward || alreadySubmittedForTitle) return;

    const nextErrors: FieldErrors = {};
    let firstInvalid: HTMLElement | null = null;
    const setFirst = (el: HTMLElement | null) => {
      if (!firstInvalid && el) firstInvalid = el;
    };

    if (!category) nextErrors.category = 'Select a category.';
    if (!scholarshipTitle) nextErrors.scholarshipTitle = 'Select a scholarship.';
    if (!applicantName.trim()) nextErrors.applicantName = 'Name is required.';
    if (!registrationNumber.trim()) {
      nextErrors.registrationNumber = 'Registration number is required.';
    }

    const trimmedEmail = email.trim();
    if (!trimmedEmail) {
      nextErrors.email = 'Email is required.';
      setFirst(emailRef.current);
    } else if (!isValidEmailSyntax(trimmedEmail)) {
      nextErrors.email = 'Enter a valid email address.';
      setFirst(emailRef.current);
    } else if (emailState === 'checking') {
      nextErrors.email = 'Checking the email domain. Please wait, then submit again.';
      setFirst(emailRef.current);
    } else if (emailState === 'error') {
      nextErrors.email =
        'Email domain could not be found. Check its spelling or connection.';
      setFirst(emailRef.current);
    }

    if (!isValidPhone(phoneNumber)) {
      nextErrors.phoneNumber = 'Use 03XXXXXXXXX or +92/0092 3XXXXXXXXX format.';
      setFirst(phoneRef.current);
    }

    if (!isValidCgpa(cgpa)) {
      nextErrors.cgpa = 'Enter a number from 0 to 4.';
      setFirst(cgpaRef.current);
    }

    if (category === 'Need' && !incomeRange) {
      nextErrors.incomeRange = 'Select an income range.';
      setFirst(incomeRef.current);
    }

    if (!statementOfPurpose.trim()) {
      nextErrors.statementOfPurpose = 'Statement of purpose is required.';
      setFirst(statementRef.current);
    }

    if (documents.length === 0) {
      nextErrors.documents = 'Upload at least one supported document.';
    }

    setErrors(nextErrors);

    if (Object.keys(nextErrors).length > 0) {
      (firstInvalid as HTMLElement | null)?.focus();
      return;
    }

    const created = onSubmitApplication({
      applicantName: applicantName.trim(),
      registrationNumber: registrationNumber.trim(),
      email: trimmedEmail,
      phoneNumber: phoneNumber.trim(),
      cgpa: Number(cgpa.trim()).toFixed(2),
      category,
      scholarshipTitle,
      incomeRange: category === 'Need' ? incomeRange : '',
      statementOfPurpose: statementOfPurpose.trim(),
      documents,
    });

    setIsDirty(false);
    setDraftStatus('');
    setSubmittedRecord(created);
  };

  const handleCopyTrackingId = async () => {
    if (!submittedRecord) return;
    try {
      await navigator.clipboard.writeText(submittedRecord.trackingId);
      setCopiedId(true);
      window.setTimeout(() => setCopiedId(false), 1800);
    } catch {
      setCopiedId(false);
    }
  };

  const wordCount = statementOfPurpose.trim()
    ? statementOfPurpose.trim().split(/\s+/).length
    : 0;

  const cgpaNumeric = isValidCgpa(cgpa) ? Number(cgpa.trim()) : null;
  const cgpaBelowMerit =
    category === 'Merit' && cgpaNumeric !== null && cgpaNumeric < 3.5;
  const incomeAboveNeed =
    category === 'Need' &&
    Boolean(incomeRange) &&
    incomeRange !== 'PKR 0 - 30,000' &&
    incomeRange !== 'PKR 30,001 - 60,000';

  const checklist = [
    { label: 'Scholarship selected', done: Boolean(scholarshipTitle) },
    { label: 'Email domain verified', done: emailState === 'verified' },
    { label: 'Valid phone number', done: isValidPhone(phoneNumber) },
    { label: 'Current CGPA entered', done: isValidCgpa(cgpa) },
    ...(category === 'Need'
      ? [{ label: 'Monthly family income', done: Boolean(incomeRange) }]
      : []),
    { label: 'Statement of purpose', done: statementOfPurpose.trim().length > 0 },
    { label: 'Supporting document attached', done: documents.length > 0 },
  ];
  const completedCount = checklist.filter((c) => c.done).length;

  // Confirmation view after submission
  if (submittedRecord) {
    return (
      <div className="max-w-xl mx-auto py-8">
        <div className="bg-surface border border-line rounded-xl p-6 sm:p-8 text-center space-y-5">
          <div className="h-12 w-12 rounded-xl bg-ok-bg text-ok flex items-center justify-center mx-auto">
            <CheckCircle2 className="h-6 w-6" />
          </div>
          <div>
            <h1 className="font-display text-2xl font-semibold tracking-tight text-ink">
              Application submitted
            </h1>
            <p className="text-sm text-ink-muted mt-1.5">
              Your application for{' '}
              <span className="font-medium text-ink">
                {submittedRecord.scholarshipTitle}
              </span>{' '}
              has been recorded for {submittedRecord.applicantName}.
            </p>
          </div>

          <div className="bg-subtle rounded-lg px-5 py-4 flex items-center justify-between gap-4">
            <div className="text-left">
              <p className="text-xs text-ink-muted">Tracking ID</p>
              <p className="font-mono text-lg font-medium text-ink tabular-nums mt-0.5">
                {submittedRecord.trackingId}
              </p>
            </div>
            <button
              type="button"
              onClick={handleCopyTrackingId}
              className="h-9 px-3 rounded-lg border border-line bg-surface text-xs font-medium text-ink-secondary hover:bg-subtle inline-flex items-center gap-1.5 whitespace-nowrap shrink-0"
            >
              {copiedId ? (
                <>
                  <Check className="h-3.5 w-3.5 text-ok" />
                  Copied
                </>
              ) : (
                <>
                  <Copy className="h-3.5 w-3.5" />
                  Copy ID
                </>
              )}
            </button>
          </div>

          <p className="text-xs text-ink-muted">
            Submitted on {formatDate(submittedRecord.submittedAt)} ·{' '}
            {submittedRecord.documents.length} document
            {submittedRecord.documents.length === 1 ? '' : 's'} attached
          </p>

          <div className="pt-2 flex flex-wrap items-center justify-center gap-3">
            <button
              type="button"
              onClick={() => onViewFeedback(submittedRecord.trackingId)}
              className="h-10 px-5 rounded-lg bg-forest text-white text-sm font-medium hover:bg-forest-hover transition-colors whitespace-nowrap"
            >
              View application feedback
            </button>
            <button
              type="button"
              onClick={onBrowseScholarships}
              className="h-10 px-5 rounded-lg border border-line bg-surface text-sm font-medium text-ink-secondary hover:bg-subtle transition-colors whitespace-nowrap"
            >
              Browse scholarships
            </button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="font-display text-2xl sm:text-[28px] font-semibold tracking-tight text-ink">
          Apply for Scholarship
        </h1>
        <p className="text-sm text-ink-muted mt-1">
          Complete the form below. Changes are saved automatically as a draft on this
          device until you submit.
        </p>
      </div>

      {approvedAward && (
        <div className="bg-err-bg border border-err-line rounded-xl px-5 py-3.5 text-sm text-err flex flex-wrap items-center justify-between gap-3">
          <span>
            You already hold an approved award ({approvedAward.scholarshipTitle}).{' '}
            {SINGLE_AWARD_NOTE}
          </span>
          <button
            type="button"
            onClick={() => onViewFeedback(approvedAward.trackingId)}
            className="font-medium underline underline-offset-2 whitespace-nowrap shrink-0"
          >
            View decision
          </button>
        </div>
      )}

      {!approvedAward && alreadySubmittedForTitle && (
        <div className="bg-warn-bg border border-warn-line rounded-xl px-5 py-3.5 text-sm text-warn flex flex-wrap items-center justify-between gap-3">
          <span>
            You already submitted an application for {scholarshipTitle} (Tracking ID{' '}
            <span className="font-mono tabular-nums">
              {alreadySubmittedForTitle.trackingId}
            </span>
            ). Choose a different scholarship to submit a new application.
          </span>
          <button
            type="button"
            onClick={() => onViewFeedback(alreadySubmittedForTitle.trackingId)}
            className="font-medium underline underline-offset-2 whitespace-nowrap shrink-0"
          >
            View submission
          </button>
        </div>
      )}

      {hasOtherDraft && savedDraft && (
        <div className="bg-forest-soft border border-sage-line rounded-xl px-5 py-3.5 flex flex-wrap items-center justify-between gap-3 text-sm">
          <span className="text-ink-secondary">
            You have an older saved draft for{' '}
            <span className="font-medium text-ink">{savedDraft.scholarshipTitle}</span>.
          </span>
          <button
            type="button"
            onClick={() => applyDraftToState(savedDraft)}
            className="text-sm font-medium text-forest hover:underline underline-offset-2 whitespace-nowrap shrink-0"
          >
            Restore saved draft
          </button>
        </div>
      )}

      <div className="grid xl:grid-cols-12 gap-6 items-start">
        <form
          onSubmit={handleSubmit}
          noValidate
          className="xl:col-span-8 bg-surface border border-line rounded-xl divide-y divide-line-soft"
        >
          {/* Section 01: Program selection */}
          <section className="p-6 space-y-5">
            <h2 className="font-display text-base font-semibold text-ink">
              01. Program selection
            </h2>

            <fieldset>
              <legend className="block text-sm font-medium text-ink-secondary mb-2">
                Scholarship category
              </legend>
              <div className="grid sm:grid-cols-2 gap-1 p-1 bg-subtle rounded-lg max-w-md">
                {(['Need', 'Merit'] as const).map((option) => {
                  const active = category === option;
                  return (
                    <label
                      key={option}
                      className={`flex items-center justify-center py-2 px-3 rounded-md text-sm font-medium transition-colors whitespace-nowrap ${
                        active
                          ? 'bg-surface text-forest shadow-xs'
                          : 'text-ink-muted hover:text-ink'
                      }`}
                    >
                      <input
                        type="radio"
                        name="scholarshipCategory"
                        value={option}
                        checked={active}
                        onChange={() => handleCategoryChange(option)}
                        className="sr-only"
                      />
                      {option === 'Need' ? 'Need Based' : 'Merit Based'}
                    </label>
                  );
                })}
              </div>
              {errors.category && (
                <p className="text-xs text-err mt-1.5">{errors.category}</p>
              )}
            </fieldset>

            <div>
              <label
                htmlFor="apply-scholarship"
                className="block text-sm font-medium text-ink-secondary mb-1.5"
              >
                Scholarship
              </label>
              <select
                id="apply-scholarship"
                value={scholarshipTitle}
                onChange={(e) => {
                  setScholarshipTitle(e.target.value);
                  setErrors((prev) => ({ ...prev, scholarshipTitle: undefined }));
                  markDirty();
                }}
                className={`w-full h-10 px-3 rounded-lg border bg-surface text-sm text-ink focus:border-forest transition-colors ${
                  errors.scholarshipTitle ? 'border-err' : 'border-line'
                }`}
              >
                {scholarshipOptions.map((title) => (
                  <option key={title} value={title}>
                    {title}
                  </option>
                ))}
              </select>
              <p className="text-xs text-sage mt-1.5">{ELIGIBILITY_TEXT[category]}</p>
              {errors.scholarshipTitle && (
                <p className="text-xs text-err mt-1">{errors.scholarshipTitle}</p>
              )}
            </div>
          </section>

          {/* Section 02: Applicant details */}
          <section className="p-6 space-y-5">
            <h2 className="font-display text-base font-semibold text-ink">
              02. Applicant details
            </h2>

            <div className="grid sm:grid-cols-2 gap-4">
              <div>
                <label
                  htmlFor="apply-name"
                  className="block text-sm font-medium text-ink-secondary mb-1.5"
                >
                  Name
                </label>
                <input
                  id="apply-name"
                  type="text"
                  value={applicantName}
                  readOnly
                  className="w-full h-10 px-3 rounded-lg border border-line-soft bg-canvas text-sm text-ink-secondary cursor-not-allowed"
                />
              </div>

              <div>
                <label
                  htmlFor="apply-reg"
                  className="block text-sm font-medium text-ink-secondary mb-1.5"
                >
                  Registration no.
                </label>
                <input
                  id="apply-reg"
                  type="text"
                  value={registrationNumber}
                  readOnly
                  className="w-full h-10 px-3 rounded-lg border border-line-soft bg-canvas text-sm font-mono tabular-nums text-ink-secondary cursor-not-allowed"
                />
              </div>

              <div>
                <label
                  htmlFor="apply-email"
                  className="block text-sm font-medium text-ink-secondary mb-1.5"
                >
                  Email
                </label>
                <input
                  ref={emailRef}
                  id="apply-email"
                  type="email"
                  value={email}
                  onChange={(e) => {
                    setEmail(e.target.value);
                    setErrors((prev) => ({ ...prev, email: undefined }));
                    markDirty();
                  }}
                  placeholder="name@student.qau.edu.pk"
                  className={`w-full h-10 px-3 rounded-lg border bg-surface text-sm text-ink placeholder:text-ink-faint focus:border-forest transition-colors ${
                    errors.email || emailState === 'error' ? 'border-err' : 'border-line'
                  }`}
                />
                {errors.email ? (
                  <p className="text-xs text-err mt-1">{errors.email}</p>
                ) : emailStatusText ? (
                  <p
                    className={`text-xs mt-1 ${
                      emailState === 'verified'
                        ? 'text-sage'
                        : emailState === 'error'
                          ? 'text-err'
                          : 'text-ink-muted'
                    }`}
                  >
                    {emailStatusText}
                  </p>
                ) : null}
              </div>

              <div>
                <label
                  htmlFor="apply-phone"
                  className="block text-sm font-medium text-ink-secondary mb-1.5"
                >
                  Phone number
                </label>
                <input
                  ref={phoneRef}
                  id="apply-phone"
                  type="tel"
                  value={phoneNumber}
                  onChange={(e) => {
                    const value = e.target.value;
                    setPhoneNumber(value);
                    markDirty();
                    if (value.trim() && !isValidPhone(value)) {
                      setErrors((prev) => ({
                        ...prev,
                        phoneNumber: 'Use 03XXXXXXXXX or +92/0092 3XXXXXXXXX format.',
                      }));
                    } else {
                      setErrors((prev) => ({ ...prev, phoneNumber: undefined }));
                    }
                  }}
                  placeholder="0300-1234567 or +92 300 1234567"
                  className={`w-full h-10 px-3 rounded-lg border bg-surface text-sm font-mono tabular-nums text-ink placeholder:font-sans placeholder:text-ink-faint focus:border-forest transition-colors ${
                    errors.phoneNumber ? 'border-err' : 'border-line'
                  }`}
                />
                {errors.phoneNumber && (
                  <p className="text-xs text-err mt-1">{errors.phoneNumber}</p>
                )}
              </div>

              <div>
                <label
                  htmlFor="apply-cgpa"
                  className="block text-sm font-medium text-ink-secondary mb-1.5"
                >
                  Current CGPA
                </label>
                <input
                  ref={cgpaRef}
                  id="apply-cgpa"
                  type="text"
                  inputMode="decimal"
                  value={cgpa}
                  onChange={(e) => {
                    const value = e.target.value;
                    setCgpa(value);
                    markDirty();
                    if (value.trim() && !isValidCgpa(value)) {
                      setErrors((prev) => ({
                        ...prev,
                        cgpa: 'Enter a number from 0 to 4.',
                      }));
                    } else {
                      setErrors((prev) => ({ ...prev, cgpa: undefined }));
                    }
                  }}
                  placeholder="e.g. 3.65"
                  className={`w-full h-10 px-3 rounded-lg border bg-surface text-sm font-mono tabular-nums text-ink placeholder:font-sans placeholder:text-ink-faint focus:border-forest transition-colors ${
                    errors.cgpa ? 'border-err' : 'border-line'
                  }`}
                />
                {errors.cgpa ? (
                  <p className="text-xs text-err mt-1">{errors.cgpa}</p>
                ) : cgpaBelowMerit ? (
                  <p className="text-xs text-warn mt-1">
                    Note: Merit-based awards typically require a CGPA of at least 3.5.
                  </p>
                ) : null}
              </div>

              {category === 'Need' && (
                <div>
                  <label
                    htmlFor="apply-income"
                    className="block text-sm font-medium text-ink-secondary mb-1.5"
                  >
                    Monthly family income (PKR)
                  </label>
                  <select
                    ref={incomeRef}
                    id="apply-income"
                    value={incomeRange}
                    onChange={(e) => {
                      setIncomeRange(e.target.value);
                      setErrors((prev) => ({
                        ...prev,
                        incomeRange: e.target.value
                          ? undefined
                          : 'Select an income range.',
                      }));
                      markDirty();
                    }}
                    className={`w-full h-10 px-3 rounded-lg border bg-surface text-sm text-ink focus:border-forest transition-colors ${
                      errors.incomeRange ? 'border-err' : 'border-line'
                    }`}
                  >
                    <option value="">Select an income range</option>
                    {INCOME_RANGES.map((range) => (
                      <option key={range} value={range}>
                        {range}
                      </option>
                    ))}
                  </select>
                  {errors.incomeRange ? (
                    <p className="text-xs text-err mt-1">{errors.incomeRange}</p>
                  ) : incomeAboveNeed ? (
                    <p className="text-xs text-warn mt-1">
                      Note: Standard need-based eligibility covers income up to PKR
                      60,000.
                    </p>
                  ) : null}
                </div>
              )}
            </div>
          </section>

          {/* Section 03: Statement & Documents */}
          <section className="p-6 space-y-5">
            <h2 className="font-display text-base font-semibold text-ink">
              03. Statement and supporting documents
            </h2>

            <div>
              <div className="flex items-baseline justify-between gap-2 mb-1.5">
                <label
                  htmlFor="apply-statement"
                  className="block text-sm font-medium text-ink-secondary"
                >
                  Statement of purpose
                </label>
                <span className="text-xs text-ink-muted tabular-nums">
                  {wordCount} {wordCount === 1 ? 'word' : 'words'}
                </span>
              </div>
              <textarea
                ref={statementRef}
                id="apply-statement"
                rows={5}
                value={statementOfPurpose}
                onChange={(e) => {
                  const value = e.target.value;
                  setStatementOfPurpose(value);
                  markDirty();
                  if (value.trim()) {
                    setErrors((prev) => ({ ...prev, statementOfPurpose: undefined }));
                  }
                }}
                placeholder="Explain your academic goals, achievements, and why you are applying for this scholarship..."
                className={`w-full p-3 rounded-lg border bg-surface text-sm text-ink leading-relaxed placeholder:text-ink-faint focus:border-forest transition-colors resize-y ${
                  errors.statementOfPurpose ? 'border-err' : 'border-line'
                }`}
              />
              {errors.statementOfPurpose && (
                <p className="text-xs text-err mt-1">{errors.statementOfPurpose}</p>
              )}
            </div>

            <div>
              <span className="block text-sm font-medium text-ink-secondary mb-1.5">
                Documents (PDF, DOCX, JPG, PNG)
              </span>
              <input
                ref={fileInputRef}
                type="file"
                multiple
                accept=".pdf,.docx,.jpg,.jpeg,.png"
                onChange={handleFileInputChange}
                className="sr-only"
                aria-label="Upload supporting documents"
              />
              <div
                onDragOver={(e) => {
                  e.preventDefault();
                  setIsDragging(true);
                }}
                onDragLeave={() => setIsDragging(false)}
                onDrop={handleDrop}
                onClick={() => fileInputRef.current?.click()}
                role="button"
                tabIndex={0}
                onKeyDown={(e) => {
                  if (e.key === 'Enter' || e.key === ' ') {
                    e.preventDefault();
                    fileInputRef.current?.click();
                  }
                }}
                className={`rounded-lg border border-dashed px-5 py-6 text-center transition-colors cursor-pointer ${
                  isDragging
                    ? 'border-forest bg-forest-soft'
                    : errors.documents
                      ? 'border-err bg-err-bg/40'
                      : 'border-line hover:border-sage hover:bg-canvas'
                }`}
              >
                <Upload className="h-5 w-5 text-ink-muted mx-auto mb-2" />
                <p className="text-sm font-medium text-ink">
                  Click to upload or drop files here
                </p>
                <p className="text-xs text-ink-muted mt-1">
                  Accepted formats: PDF, DOCX, JPG, PNG · Multiple files allowed
                </p>
              </div>
              {errors.documents && (
                <p className="text-xs text-err mt-1.5">{errors.documents}</p>
              )}

              {documents.length > 0 && (
                <ul className="mt-3 divide-y divide-line-soft border-y border-line-soft">
                  {documents.map((doc) => (
                    <li
                      key={doc.id}
                      className="py-2.5 flex items-center justify-between gap-3 text-sm"
                    >
                      <div className="flex items-center gap-2.5 min-w-0">
                        <FileText className="h-4 w-4 text-ink-muted shrink-0" />
                        <span className="text-ink truncate">{doc.name}</span>
                        <span className="text-xs text-ink-muted font-mono tabular-nums shrink-0">
                          {formatFileSize(doc.sizeBytes)}
                        </span>
                      </div>
                      <button
                        type="button"
                        onClick={() => removeDocument(doc.id)}
                        aria-label={`Remove ${doc.name}`}
                        className="h-8 w-8 flex items-center justify-center rounded-md text-ink-muted hover:text-err hover:bg-err-bg transition-colors shrink-0"
                      >
                        <Trash2 className="h-4 w-4" />
                      </button>
                    </li>
                  ))}
                </ul>
              )}
            </div>
          </section>

          {/* Footer actions */}
          <div className="px-6 py-4 bg-canvas/50 rounded-b-xl flex flex-wrap items-center justify-between gap-3">
            <div className="flex items-center gap-3 min-w-0">
              {draftStatus ? (
                <p className="text-xs text-sage truncate">{draftStatus}</p>
              ) : (
                <p className="text-xs text-ink-muted">Autosave enabled</p>
              )}
              {(savedDraft || isDirty) && (
                <button
                  type="button"
                  onClick={handleDiscardDraft}
                  className="text-xs font-medium text-ink-muted hover:text-err transition-colors whitespace-nowrap shrink-0"
                >
                  Discard draft
                </button>
              )}
            </div>

            <div className="flex flex-wrap items-center gap-2.5 shrink-0">
              <button
                type="button"
                onClick={handleBack}
                className="h-10 px-4 rounded-lg border border-line bg-surface text-sm font-medium text-ink-secondary hover:bg-subtle transition-colors whitespace-nowrap"
              >
                Back
              </button>
              <button
                type="button"
                onClick={handleSaveProgress}
                className="h-10 px-4 rounded-lg border border-line bg-surface text-sm font-medium text-ink-secondary hover:bg-subtle transition-colors whitespace-nowrap"
              >
                Save progress
              </button>
              <button
                type="submit"
                disabled={Boolean(approvedAward || alreadySubmittedForTitle)}
                className="h-10 px-5 rounded-lg bg-forest text-white text-sm font-medium hover:bg-forest-hover disabled:opacity-45 disabled:cursor-not-allowed transition-colors whitespace-nowrap"
              >
                Submit application
              </button>
            </div>
          </div>
        </form>

        {/* Right sticky summary */}
        <aside className="xl:col-span-4 xl:sticky xl:top-20 bg-surface border border-line rounded-xl p-6 space-y-5">
          <div>
            <h2 className="font-display text-base font-semibold text-ink">
              Application summary
            </h2>
            <p className="text-sm font-medium text-forest mt-2 leading-snug">
              {scholarshipTitle}
            </p>
            <p className="text-xs text-ink-muted mt-0.5">
              {category === 'Need' ? 'Need Based' : 'Merit Based'}
              {matchedScholarship ? ` · ${matchedScholarship.program}` : ''}
            </p>
          </div>

          {matchedScholarship && (
            <dl className="py-4 border-y border-line-soft space-y-2.5 text-sm">
              <div className="flex items-baseline justify-between gap-3">
                <dt className="text-xs text-ink-muted">Deadline</dt>
                <dd className="font-mono text-xs tabular-nums text-ink font-medium">
                  {formatDate(matchedScholarship.deadline)}
                </dd>
              </div>
              <div className="flex items-baseline justify-between gap-3">
                <dt className="text-xs text-ink-muted">Coverage</dt>
                <dd className="text-xs text-ink text-right">
                  {matchedScholarship.coverage}
                </dd>
              </div>
            </dl>
          )}

          <div>
            <div className="flex items-baseline justify-between gap-2 mb-3">
              <h3 className="font-display text-xs font-semibold text-ink">
                Required items
              </h3>
              <span className="text-xs font-mono tabular-nums text-ink-muted">
                {completedCount}/{checklist.length}
              </span>
            </div>
            <ul className="space-y-2 text-sm">
              {checklist.map((item) => (
                <li
                  key={item.label}
                  className={`flex items-center gap-2.5 text-xs ${
                    item.done ? 'text-ink' : 'text-ink-muted'
                  }`}
                >
                  {item.done ? (
                    <Check className="h-3.5 w-3.5 text-ok shrink-0" />
                  ) : (
                    <span
                      className="h-3.5 w-3.5 inline-flex items-center justify-center text-ink-faint shrink-0"
                      aria-hidden="true"
                    >
                      –
                    </span>
                  )}
                  <span>{item.label}</span>
                </li>
              ))}
            </ul>
          </div>

          <p className="bg-subtle rounded-lg px-3.5 py-2.5 text-xs text-ink-secondary leading-relaxed">
            {SINGLE_AWARD_NOTE}
          </p>
        </aside>
      </div>
    </div>
  );
}
