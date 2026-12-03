# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

Filipino undergraduate students looking for scholarships, grants, internships and competitions they qualify for, then tracking deadlines and the documents each application needs. They use the app on their own Android phone.

The sample student is Alex Reyes (STU-2026-001), 19, in the 3rd year of BS Computer Science. This is sample data, not a real user.

A second audience exists for now: StudyFund is a class lab, and the class panel judges the demo and the submitted APK.

## Product Purpose

StudyFund shows students which funding opportunities they are eligible for and helps them get an application in before the deadline. Success means a student can open the app, see what they qualify for, save or start an application, and see which documents are still missing.

For the lab, success also means an installable APK that a presenter can demo end to end. It is graded on Visual Design (50 points) and Usability (50 points).

## Positioning

Matching leads. StudyFund matches opportunities to the student's profile (program, year level, financial need and merit) and shows a match score and an eligibility verdict ("You are eligible to apply · You meet all 4 requirements"). A plain scholarship list can't do that.

Tracking supports the match. Saved, In Progress, Submitted and Awarded applications, document checklists and profile document verification exist to turn a match into a submitted application.

## Operating Context

- Used on an Android phone, portrait only.
- At the class demo, a presenter logs in and walks a brand-new account through the app: browse, filter, open details, save, start an application, check documents and settings.
- The world is the Philippine scholarship landscape. Providers include CHED, DOST, Fulbright Philippines, British Council, state universities and private foundations, and amounts are in pesos (₱).
- Typical documents are the Certificate of Registration, a certified true copy of grades, an Income Tax Return or Certificate of Indigency, a 2x2 ID photo, a valid government ID, a birth certificate, an Affidavit of Guardianship and proof of enrollment.

## Capabilities and Constraints

- Backend is Firebase (project `studyfund-e53ae`): Authentication with email/password accounts, and Cloud Firestore storing each account's progress in `users/{uid}` (`data/UserStore.java`). Security rules let a user read and write only their own document.
- The scholarship catalog is hardcoded in `data/Programs.java`. Per-account state (applications, checklist ticks, survey answers, uploaded-document status, name) lives in `data/SampleData.java` while the app runs and is saved to Firestore on every change.
- Holidays come from the public Nager.Date API (`data/HolidayApi.java`).
- A new account starts empty, with nothing saved or applied for and no documents submitted. Log Out keeps the account's data in the cloud; Delete Account removes the Firestore document and the account.
- The class requires XML layouts (Android Views) with Material Components, not Jetpack Compose. The code is in Java.
- Screens:
  - Sign In
  - Dashboard: search, eligibility banner, "Closing soon" carousel, category chips and the filtered list
  - All Opportunities
  - Opportunity Details
  - My Applications: Saved, In Progress, Submitted and Awarded tabs
  - Notifications panel
  - Profile, with document requirements
  - Document Details / upload
  - Settings and its sub-screens: Personal Information, Change Password, Appearance, Language, Privacy Policy, Terms of Service, Help and Support
  - Delete Account dialog
- Every visible button, tab and row must do something sensible, such as navigating, toggling or confirming. The usability marks depend on it.
- Terminology:
  - "Opportunity" covers scholarships, grants, internships, competitions and programs.
  - "Match" is the eligibility score.
  - Application stages are Saved, In Progress, Submitted and Awarded.
  - Document statuses are Not Submitted, Pending Review, Verified and Needs Revision.
- The deliverable is `app-debug.apk`, renamed `GROUP <NUMBER> UI.apk`.
- Open decisions:
  - The group number is not recorded yet.
  - It is undecided whether a demo user can submit an application (moving it to Submitted or Awarded) and whether an uploaded profile document changes status. Neither happens today.

## Brand Commitments

- The product name is StudyFund.
- The group's Figma design is a starting point, not a strict rule. Changes that improve usability or polish are welcome even when they drift from the Figma frames.
- Voice: plain, direct and in the second person ("You are eligible to apply", "Bookmark scholarships… to track them here").

## Evidence on Hand

- All content is sample data. The CHED Undergraduate Scholarship details come from the group's own brief. The other seven opportunities have generated sample text.
- The Privacy Policy and Terms of Service are placeholders that are labeled as sample text. The support contact is `support@studyfund.example`.
- There are no real users, testimonials, provider partnerships, verified scholarship listings or submission integrations. Future work must not present any of these as real.
- The Figma file exists but is not in this repository.

## Product Principles

1. Eligibility first. Lead with what the student qualifies for and why. The match and the requirements are the reason to open the app.
2. Tracking serves the match. Saving, starting and document readiness exist to turn a match into an application that is submitted on time.
3. No dead ends. Every visible control responds, and every empty state points to the next step, because the demo starts from an empty account.
4. Honest sample data. Label placeholder content as sample, and never imply real accounts, provider endorsement or real submissions.

## Accessibility & Inclusion

- Every icon-only button has a content description.
- Touch targets are at least 44dp.
- Text must not clip at 360dp or 412dp screen widths.
