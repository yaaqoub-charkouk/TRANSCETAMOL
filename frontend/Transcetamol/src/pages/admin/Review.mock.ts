import type {
  ApplicationDetail,
  DoctorStatus,
  FamilyRequest,
  FamilyAction,
} from "./ReviewTypes";
import type {
  Activity,
  FamilySummary,
  VerificationSummary,
} from "./AdminDashboardTypes";

const families: FamilyRequest[] = [
  {
    id: "demo-FAM-001",
    parentId: "parent-01",
    parentFirstName: "Nadia",
    parentLastName: "Amrani",
    type: "ADD_CHILD",
    status: "PENDING",
    submittedAt: "2026-12-23T10:00:00Z",
    firstName: "Lina",
    lastName: "Amrani",
    dateOfBirth: "2018-04-12",
    relationship: "MOTHER",
    proofFileId: "proof-01",
    proofFileName: "Lina-Amrani-birth-certificate.pdf",
  },
  {
    id: "demo-FAM-002",
    firstName: "Mariam",
    lastName: "Karim",
    parentId: "parent-02",
    parentFirstName: "Youssef",
    parentLastName: "Karim",
    type: "REMOVE_LINK",
    status: "PENDING",
    submittedAt: "2026-12-22T14:00:00Z",
    childId: "child-02",
    reason: "The child has moved to another household.",
  },
  {
    id: "demo-FAM-003",
    parentId: "parent-03",
    parentFirstName: "Sara",
    parentLastName: "Benali",
    type: "ADD_CHILD",
    status: "PENDING",
    submittedAt: "2026-12-21T09:00:00Z",
    firstName: "Adam",
    lastName: "Benali",
    dateOfBirth: "2020-08-19",
    relationship: "MOTHER",
    proofFileId: "proof-03",
    proofFileName: "Adam-Benali-birth-certificate.pdf",
  },
];

const applications: ApplicationDetail[] = [
  "Yasmine Haddad",
  "Omar Idrissi",
  "Leila Berrada",
  "Salma Bennani",
].map((name, index) => {
  const [doctorFirstName, doctorLastName] = name.split(" ");
  const specialist = index === 1;
  const types = ["IDENTITY_DOCUMENT", "MEDICAL_DEGREE", "MEDICAL_LICENSE"];
  if (specialist) types.push("SPECIALTY_CERTIFICATE");
  return {
    summary: {
      applicationId: `demo-APP-00${index + 1}`,
      doctorUserId: `doctor-0${index + 1}`,
      doctorFirstName,
      doctorLastName,
      professionalCategory: specialist ? "SPECIALIST" : "GENERAL_PRACTITIONER",
      specialtyName: specialist ? "Pediatrics" : undefined,
      revision: 1,
      submittedAt: `2026-12-2${index}T10:00:00Z`,
      status: index === 3 ? "APPROVED" : "SUBMITTED",
    },
    professionalSnapshot: {
      licenceNumber: `DEMO-10${index}`,
      licenseIssuingCountry: "MA",
    },
    declarationVersion: "1",
    documents: types.map((documentType) => ({
      documentId: documentType,
      documentType,
      fileName: `${documentType.toLowerCase()}.pdf`,
      reviewStatus: index === 3 ? "ACCEPTED" : "PENDING",
    })),
    allowedActions: index === 3 ? [] : ["START_REVIEW"],
    finalReview:
      index === 3
        ? {
            decision: "APPROVE",
            reviewedAt: "2026-12-24T10:00:00Z",
            reviewedByUserId: "demo-admin",
          }
        : undefined,
  };
});

const doctors = new Map<string, DoctorStatus>();
const activity: Activity[] = [
  {
    id: "demo-approval",
    at: "2026-12-24T10:00:00Z",
    action: "APPROVE",
    applicationId: "demo-APP-004",
    subject: "Salma Bennani",
    reviewer: "Demo User",
  },
];

export function demoActivity(section: "family" | "verification") {
  return activity.filter((item) =>
    section === "family" ? !!item.status : !item.status,
  );
}

export function demoFamilySummary(): FamilySummary {
  return {
    pendingRequestsCount: families.filter((item) => item.status === "PENDING")
      .length,
    recentRequests: families.map(
      ({
        id,
        status,
        submittedAt,
        type,
        firstName,
        lastName,
        parentFirstName,
        parentLastName,
      }) => ({
        parentName: parentFirstName + " " + parentLastName,
        childName: firstName + " " + lastName,
        requestId: id,
        status,
        submittedAt,
        type,
      }),
    ),
  };
}

export function demoVerificationSummary(): VerificationSummary {
  const count = (status: string) =>
    applications.filter((item) => item.summary.status === status).length;
  return {
    submittedCount: count("SUBMITTED"),
    underReviewCount: count("UNDER_REVIEW"),
    approvedCount: count("APPROVED"),
    rejectedCount: count("REJECTED"),
    changesRequestedCount: count("CHANGES_REQUESTED"),
    accessSyncFailedCount: 0,
    accessSynchronizationFailures: [],
    pendingApplications: applications
      .filter((item) => item.summary.status === "SUBMITTED")
      .map(({ summary }) => ({
        doctorName: summary.doctorFirstName + " " + summary.doctorLastName,
        applicationId: summary.applicationId,
        professionalCategory: summary.professionalCategory,
        submittedAt: summary.submittedAt,
        status: "SUBMITTED",
      })),
    recentDecisions: applications
      .flatMap(({ summary, finalReview }) =>
        finalReview
          ? [
              {
                applicationId: summary.applicationId,
                doctorName:
                  summary.doctorFirstName + " " + summary.doctorLastName,
                reviewedAt: finalReview.reviewedAt,
                decision: finalReview.decision,
              },
            ]
          : [],
      )
      .sort((a, b) => b.reviewedAt.localeCompare(a.reviewedAt)),
  };
}

function doctorStatus(id: string): DoctorStatus {
  const saved = doctors.get(id);
  if (saved) return saved;
  const approved = applications.find(
    (item) =>
      item.summary.doctorUserId === id && item.summary.status === "APPROVED",
  );
  return {
    status: approved ? "VERIFIED" : "NOT_SUBMITTED",
    doctorName:
      approved &&
      approved.summary.doctorFirstName + " " + approved.summary.doctorLastName,
    approvedApplicationId: approved?.summary.applicationId,
    currentStatusSince:
      approved?.finalReview?.reviewedAt || "2026-12-20T10:00:00Z",
    accessSyncStatus: approved ? "SYNCED" : "NOT_REQUIRED",
    doctorAccessDesired: !!approved,
    canUseDoctorFeatures: !!approved,
    history: [],
  };
}

export function demoRead(path: string) {
  const [base, search] = path.split("?");
  const params = new URLSearchParams(search);
  const parts = base.split("/");
  const id = parts[4] === "requests" ? parts[5] : parts[4];
  if (base.includes("/family/")) {
    if (!id)
      return families.filter((item) => item.status === params.get("status"));
    const request = families.find((item) => item.id === id);
    if (!request) throw new Error("Unknown request");
    if (base.endsWith("/candidates"))
      return id === "demo-FAM-001"
        ? [
            {
              firstName: "Lina",
              lastName: "Amrani",
              dateOfBirth: "2018-04-12",
              childId: "child-01",
            },
          ]
        : [];
    const active =
      request.type === "REMOVE_LINK" && request.status !== "APPROVED";
    return {
      request,
      currentLink:
        request.type === "REMOVE_LINK"
          ? { approved: active, anotherResponsibleRemains: false }
          : null,
      lastResponsibleReviewRequired: active,
    };
  }
  if (base.includes("/doctors/")) return doctorStatus(id);
  if (id) {
    const item = applications.find((item) => item.summary.applicationId === id);
    if (!item) throw new Error("Unknown application");
    return item;
  }
  const content = applications
    .map((item) => item.summary)
    .filter(
      (item) =>
        (!params.get("status") || item.status === params.get("status")) &&
        (!params.get("category") ||
          item.professionalCategory === params.get("category")),
    );
  if (params.get("dir") === "desc") content.reverse();
  return { content, totalPages: 1, totalElements: content.length };
}

export function demoWrite(path: string, data: Record<string, unknown>) {
  const parts = path.split("/");
  const action = parts.at(-1);
  const now = new Date().toISOString();
  const reason = String(data.reason || data.comment || "");
  if (path.includes("/family/")) {
    const request = families.find((item) => item.id === parts[5]);
    if (!request) throw new Error("Unknown request");
    request.status = action === "reject" ? "REJECTED" : "APPROVED";
    request.decision = data.action as FamilyAction;
    request.rejectionReason = reason || undefined;
    request.decidedAt = now;
    activity.unshift({
      id: request.id,
      at: now,
      reviewer: "Demo User",
      subject: `${request.parentFirstName} ${request.parentLastName} · ${request.firstName} ${request.lastName}`,
      status: request.status,
      action: request.decision || "REJECT",
      reason,
    });
    request.adminId = "demo-admin";
    request.reviewerName = "Demo User";
    if (action === "approve")
      request.childId =
        request.childId || String(data.childId || `new-${request.id}`);
    return;
  }
  const id = parts[4];
  if (path.includes("/doctors/")) {
    const previous = doctorStatus(id);
    const status =
      action === "revoke"
        ? "REVOKED"
        : action === "suspend"
          ? "SUSPENDED"
          : "VERIFIED";
    activity.unshift({
      id: crypto.randomUUID(),
      at: now,
      doctorUserId: id,
      action: status === "VERIFIED" ? "REINSTATED" : status,
      subject: previous.doctorName,
      reviewer: "Demo User",
      reason,
    });
    doctors.set(id, {
      ...previous,
      status,
      reason,
      currentStatusSince: now,
      canUseDoctorFeatures: status === "VERIFIED",
      doctorAccessDesired: status === "VERIFIED",
      history: [
        {
          previousStatus: previous.status,
          newStatus: status,
          reason,
          createdAt: now,
        },
        ...previous.history,
      ],
    });
    return;
  }
  const item = applications.find((item) => item.summary.applicationId === id);
  if (!item) throw new Error("Unknown application");
  const event: Activity = {
    id: crypto.randomUUID(),
    at: now,
    reviewer: "Demo User",
    subject: `${item.summary.doctorFirstName} ${item.summary.doctorLastName}`,
    applicationId: id,
    action: action?.toUpperCase().replaceAll("-", "_") || "",
    reason,
  };
  if (action === "review") {
    const doc = item.documents.find((doc) => doc.documentId === parts[6]);
    if (!doc) throw new Error("Unknown document");
    event.action = "DOCUMENT_" + data.status;
    event.fileName = doc.fileName;
    doc.reviewStatus = String(data.status);
    doc.reviewComment = reason;
    doc.reviewedAt = now;
    doc.reviewerName = "Demo User";
  } else if (action === "start-review") {
    event.action = "REVIEW_STARTED";
    item.summary.status = "UNDER_REVIEW";
    item.summary.assignedReviewerUserId = "demo-admin";
    item.reviewerName = "Demo User";
    item.allowedActions = [
      "REVIEW_DOCUMENTS",
      "RELEASE_REVIEW",
      "REQUEST_CHANGES",
      "APPROVE",
      "REJECT",
    ];
  } else if (action === "release-review" || action === "force-release-review") {
    event.action =
      action === "release-review" ? "REVIEW_RELEASED" : "REVIEW_FORCE_RELEASED";
    item.summary.status = "SUBMITTED";
    item.summary.assignedReviewerUserId = undefined;
    item.allowedActions = ["START_REVIEW"];
  } else {
    item.summary.status =
      action === "approve"
        ? "APPROVED"
        : action === "reject"
          ? "REJECTED"
          : "CHANGES_REQUESTED";
    item.allowedActions = [];
    item.finalReview = {
      reviewerName: "Demo User",
      decision:
        action === "approve"
          ? "APPROVE"
          : action === "reject"
            ? "REJECT"
            : "REQUEST_CHANGES",
      reason,
      reviewedAt: now,
      reviewedByUserId: "demo-admin",
    };
  }
  activity.unshift(event);
}
