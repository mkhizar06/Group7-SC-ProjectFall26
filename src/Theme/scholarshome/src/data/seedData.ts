import {
  Scholarship,
  ScholarshipApplication,
  StudentNotification,
  UserAccount,
} from '../types';

export const SEED_ACCOUNTS: UserAccount[] = [
  {
    id: 'usr-student-1',
    fullName: 'Ayesha Siddiqui',
    email: 'ayesha.siddiqui@student.qau.edu.pk',
    registrationNumber: '04072313018',
    department: 'Computer Science (BS)',
    role: 'Student',
    passcode: 'Scholar2026!',
  },
  {
    id: 'usr-student-2',
    fullName: 'Bilal Mahmood',
    email: 'bilal.mahmood@student.qau.edu.pk',
    registrationNumber: '04072213044',
    department: 'Economics (MS/MPhil)',
    role: 'Student',
    passcode: 'Scholar2026!',
  },
  {
    id: 'usr-admin-1',
    fullName: 'Dr. Kamran Qureshi',
    email: 'scholarships@qau.edu.pk',
    registrationNumber: 'FAC-SFA-014',
    department: 'Office of Student Financial Assistance',
    role: 'Admin',
    passcode: 'Admin2026!',
  },
];

export const SEED_SCHOLARSHIPS: Scholarship[] = [
  {
    id: 'sch-01',
    title: 'Need Based Financial Aid',
    category: 'Need',
    program: 'BS',
    openingDate: '2026-11-20',
    deadline: '2027-01-12',
    coverage: '100% semester tuition waiver',
    seats: 60,
    departmentScope: 'All undergraduate faculties',
    description:
      'Supports full-time undergraduate students facing documented household financial constraints so they can complete their degree without interruption. Renewed each semester subject to satisfactory academic standing and attendance.',
    eligibility:
      'Enrolled in a regular BS program with a minimum CGPA of 2.50, monthly family income up to PKR 60,000, and verified utility bills and income certificate attached.',
  },
  {
    id: 'sch-02',
    title: 'Zakat Fund Scholarship',
    category: 'Need',
    program: 'BS',
    openingDate: '2026-11-25',
    deadline: '2027-01-24',
    coverage: 'Tuition + PKR 6,000 monthly stipend',
    seats: 35,
    departmentScope: 'All undergraduate faculties',
    description:
      'Administered through the University Zakat Committee to assist deserving students covering semester tuition, hostel dues, and essential academic expenses during the academic year.',
    eligibility:
      'Monthly family income up to PKR 60,000, valid Zakat eligibility declaration (CZ-50 or local committee verification), and not currently receiving another university award.',
  },
  {
    id: 'sch-03',
    title: 'Rector Merit Scholarship (BS)',
    category: 'Merit',
    program: 'BS',
    openingDate: '2026-12-01',
    deadline: '2027-01-18',
    coverage: '75% tuition fee remission',
    seats: 40,
    departmentScope: 'All BS departments (top 5% per semester)',
    description:
      'Recognizes sustained academic distinction across undergraduate departments. Recipients are selected strictly on verified semester results and faculty recommendation.',
    eligibility:
      'Regular BS student having completed at least two semesters with a cumulative CGPA of at least 3.50, zero failed courses, and no disciplinary record.',
  },
  {
    id: 'sch-04',
    title: 'MS Research Excellence (MS)',
    category: 'Merit',
    program: 'MS/MPhil',
    openingDate: '2026-12-05',
    deadline: '2027-02-05',
    coverage: 'Full tuition + PKR 25,000 research grant',
    seats: 20,
    departmentScope: 'Natural, Biological & Social Sciences',
    description:
      'Funds high-achieving MS and MPhil scholars pursuing approved thesis proposals in priority university research groups. Includes a one-time allowance for laboratory consumables, datasets, or fieldwork.',
    eligibility:
      'Enrolled in MS/MPhil with a CGPA of at least 3.50, approved research synopsis signed by the supervisor, and full-time research enrollment.',
  },
  {
    id: 'sch-05',
    title: 'Postgraduate Hardship Stipend',
    category: 'Need',
    program: 'MS/MPhil',
    openingDate: '2026-12-08',
    deadline: '2027-01-30',
    coverage: '50% tuition waiver + book allowance',
    seats: 18,
    departmentScope: 'All MS/MPhil programs',
    description:
      'Provides targeted semester relief to graduate students experiencing verified household income loss or medical hardship while maintaining active coursework progress.',
    eligibility:
      'Full-time MS/MPhil student with monthly family income up to PKR 60,000, minimum CGPA of 2.80, and supporting household income documentation.',
  },
  {
    id: 'sch-06',
    title: 'Doctoral Research Fellowship',
    category: 'Merit',
    program: 'PhD',
    openingDate: '2027-01-10',
    deadline: '2027-02-28',
    coverage: 'Full tuition + PKR 45,000 monthly stipend',
    seats: 12,
    departmentScope: 'All doctoral departments',
    description:
      'Competitive annual fellowship supporting full-time PhD candidates who have passed their comprehensive examination and are advancing peer-reviewed doctoral dissertations.',
    eligibility:
      'Confirmed PhD candidate with CGPA of at least 3.50 in coursework, no external salaried employment, and two faculty reference letters.',
  },
  {
    id: 'sch-07',
    title: 'Autumn Semester Entry Merit Award',
    category: 'Merit',
    program: 'BS',
    openingDate: '2026-09-15',
    deadline: '2026-11-15',
    coverage: '50% first-semester tuition waiver',
    seats: 25,
    departmentScope: 'Incoming Fall 2026 cohort',
    description:
      'Awarded to top-ranked incoming undergraduate students admitted on open merit during the Fall 2026 admissions cycle. Applications for this cycle are now closed.',
    eligibility:
      'Newly admitted Fall 2026 BS students placed within the top three positions of their departmental admission merit list.',
  },
];

export const SEED_APPLICATIONS: ScholarshipApplication[] = [
  {
    id: 'app-101',
    trackingId: 'SH-2026-3104',
    submittedAt: '2026-12-09T10:24:00Z',
    applicantName: 'Ayesha Siddiqui',
    registrationNumber: '04072313018',
    email: 'ayesha.siddiqui@student.qau.edu.pk',
    phoneNumber: '0301-5548291',
    cgpa: '3.78',
    category: 'Merit',
    scholarshipTitle: 'Rector Merit Scholarship (BS)',
    incomeRange: '',
    statementOfPurpose:
      'Over the past four semesters in the BS Computer Science program, I have maintained a 3.78 CGPA while serving as a peer lab tutor for Data Structures. Receiving the Rector Merit Scholarship will allow me to dedicate my upcoming semesters to my final-year systems project and reduce financial pressure on my family.',
    documents: [
      { id: 'doc-1', name: 'Transcript_Sem4_Ayesha.pdf', sizeBytes: 412800, extension: 'pdf' },
      { id: 'doc-2', name: 'Faculty_Recommendation_Letter.pdf', sizeBytes: 198400, extension: 'pdf' },
    ],
    status: 'Under Review',
    feedback:
      'Academic transcript verified with the Controller of Examinations. Your file has been forwarded to the Departmental Merit Committee for final ranking.',
    reviewedAt: '2026-12-12T14:15:00Z',
  },
  {
    id: 'app-102',
    trackingId: 'SH-2026-2489',
    submittedAt: '2026-10-18T08:50:00Z',
    applicantName: 'Ayesha Siddiqui',
    registrationNumber: '04072313018',
    email: 'ayesha.siddiqui@student.qau.edu.pk',
    phoneNumber: '0301-5548291',
    cgpa: '3.72',
    category: 'Merit',
    scholarshipTitle: 'Autumn Semester Entry Merit Award',
    incomeRange: '',
    statementOfPurpose:
      'I am applying to support my continuing undergraduate studies in Computer Science and expand my participation in university programming competitions and open-source coursework.',
    documents: [
      { id: 'doc-3', name: 'Unofficial_Transcript_2026.pdf', sizeBytes: 304120, extension: 'pdf' },
    ],
    status: 'Rejected',
    feedback:
      'This award is reserved strictly for newly admitted Fall 2026 first-semester students. We encourage you to apply for the Rector Merit Scholarship (BS) instead.',
    reviewedAt: '2026-11-22T11:05:00Z',
  },
  {
    id: 'app-103',
    trackingId: 'SH-2026-3188',
    submittedAt: '2026-12-13T13:10:00Z',
    applicantName: 'Bilal Mahmood',
    registrationNumber: '04072213044',
    email: 'bilal.mahmood@student.qau.edu.pk',
    phoneNumber: '+92 333 9182740',
    cgpa: '3.64',
    category: 'Merit',
    scholarshipTitle: 'MS Research Excellence (MS)',
    incomeRange: '',
    statementOfPurpose:
      'My MPhil thesis examines rural household energy transition and micro-financing resilience across northern Punjab. The research grant will cover primary survey enumeration and econometric dataset licensing.',
    documents: [
      { id: 'doc-4', name: 'Approved_Synopsis_Bilal.pdf', sizeBytes: 892100, extension: 'pdf' },
      { id: 'doc-5', name: 'MS_Transcript_2026.pdf', sizeBytes: 276500, extension: 'pdf' },
    ],
    status: 'Submitted',
    feedback: '',
  },
  {
    id: 'app-104',
    trackingId: 'SH-2026-3052',
    submittedAt: '2026-12-03T09:18:00Z',
    applicantName: 'Hamza Tariq',
    registrationNumber: '04072413091',
    email: 'hamza.tariq@student.qau.edu.pk',
    phoneNumber: '03457721094',
    cgpa: '3.12',
    category: 'Need',
    scholarshipTitle: 'Need Based Financial Aid',
    incomeRange: 'PKR 30,001 - 60,000',
    statementOfPurpose:
      'As the eldest of four siblings attending school, my father supports the entire household on a modest fixed pension. Tuition assistance will enable me to remain enrolled full-time without taking on overnight shifts that disrupt lab attendance.',
    documents: [
      { id: 'doc-6', name: 'Income_Certificate_Verified.pdf', sizeBytes: 518200, extension: 'pdf' },
      { id: 'doc-7', name: 'Electricity_Bill_Nov2026.jpg', sizeBytes: 642000, extension: 'jpg' },
      { id: 'doc-8', name: 'Fee_Challan_Copy.png', sizeBytes: 389000, extension: 'png' },
    ],
    status: 'Shortlisted',
    feedback:
      'Household documents verified. Shortlisted for the final interview panel scheduled on 19 January 2027 at the Student Financial Assistance Office.',
    reviewedAt: '2026-12-11T16:40:00Z',
  },
  {
    id: 'app-105',
    trackingId: 'SH-2026-2990',
    submittedAt: '2026-11-29T11:45:00Z',
    applicantName: 'Sanaullah Khan',
    registrationNumber: '04072313077',
    email: 'sanaullah.khan@student.qau.edu.pk',
    phoneNumber: '0312-8840123',
    cgpa: '3.05',
    category: 'Need',
    scholarshipTitle: 'Zakat Fund Scholarship',
    incomeRange: 'PKR 0 - 30,000',
    statementOfPurpose:
      'Relocating from Swat for my undergraduate studies in Physics has placed significant strain on my family budget. This scholarship will cover my semester tuition and hostel dues so I can continue focusing on my coursework.',
    documents: [
      { id: 'doc-9', name: 'CZ50_Declaration.pdf', sizeBytes: 245000, extension: 'pdf' },
      { id: 'doc-10', name: 'Hostel_Allotment_Slip.pdf', sizeBytes: 184300, extension: 'pdf' },
    ],
    status: 'Approved',
    feedback:
      'Approved by the University Zakat Committee for the Spring 2027 semester. Tuition adjustment will reflect on your next fee voucher automatically.',
    reviewedAt: '2026-12-14T09:30:00Z',
  },
];

export const SEED_NOTIFICATIONS: StudentNotification[] = [
  {
    id: 'not-01',
    recipientRegistration: '04072313018',
    date: '2026-12-12',
    type: 'Status Update',
    message:
      'Your Rector Merit Scholarship (BS) application (SH-2026-3104) moved to Under Review. Committee notes are available in Application Feedback.',
    read: false,
    linkedTrackingId: 'SH-2026-3104',
  },
  {
    id: 'not-02',
    recipientRegistration: 'ALL',
    date: '2026-12-10',
    type: 'Deadline',
    message:
      'Need Based Financial Aid closes on 12 January 2027. Submit verified income certificates and utility bills before midnight.',
    read: false,
    linkedScholarshipId: 'sch-01',
  },
  {
    id: 'not-03',
    recipientRegistration: 'ALL',
    date: '2026-12-06',
    type: 'Announcement',
    message:
      'Doctoral Research Fellowship for PhD candidates has been posted. Applications open on 10 January 2027.',
    read: false,
    linkedScholarshipId: 'sch-06',
  },
  {
    id: 'not-04',
    recipientRegistration: '04072313018',
    date: '2026-12-09',
    type: 'Application',
    message:
      'Application received for Rector Merit Scholarship (BS). Keep Tracking ID SH-2026-3104 for future correspondence.',
    read: true,
    linkedTrackingId: 'SH-2026-3104',
  },
  {
    id: 'not-05',
    recipientRegistration: '04072313018',
    date: '2026-11-22',
    type: 'Status Update',
    message:
      'A decision has been posted for Autumn Semester Entry Merit Award (SH-2026-2489). View details in Application Feedback.',
    read: true,
    linkedTrackingId: 'SH-2026-2489',
  },
];
