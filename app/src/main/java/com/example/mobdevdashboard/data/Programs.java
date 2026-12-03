package com.example.mobdevdashboard.data;

import static com.example.mobdevdashboard.data.SampleData.CAT_ABROAD;
import static com.example.mobdevdashboard.data.SampleData.CAT_FINANCIAL;
import static com.example.mobdevdashboard.data.SampleData.CAT_FULBRIGHT;
import static com.example.mobdevdashboard.data.SampleData.CAT_MERIT;
import static com.example.mobdevdashboard.data.SampleData.CAT_STEM;
import static com.example.mobdevdashboard.model.Opportunity.CHECK;
import static com.example.mobdevdashboard.model.Opportunity.ELIGIBLE;
import static com.example.mobdevdashboard.model.Opportunity.NOT_ELIGIBLE;
import static com.example.mobdevdashboard.util.BadgeStyler.NEUTRAL;
import static com.example.mobdevdashboard.util.LogoStyler.AMBER;
import static com.example.mobdevdashboard.util.LogoStyler.NAVY;
import static com.example.mobdevdashboard.util.LogoStyler.RED;
import static com.example.mobdevdashboard.util.LogoStyler.TEAL;

import com.example.mobdevdashboard.model.Opportunity;

import java.util.Comparator;
import java.util.List;

/**
 * Real Philippine programs from the group's scholarship directory (compiled Nov 25, 2026), in
 * next-deadline order. Most last cycles have closed, so dates show the next expected window.
 * Verdicts are hand-assigned for the sample student: 3rd-year BS Computer Science, age 19.
 */
final class Programs {

    /** Base verdicts that SampleData.applyBackground restores when the survey doesn't decide them. */
    static final String OWWA_NOTE = "Check: your parent must be an active OWWA-member OFW."
            + " EDSP Category 2 covers 2nd to 5th year students.";
    static final int OWWA_MATCH = 72;
    static final String TES_NOTE = "Check: household income of ₱400,000 or less, an eligible"
            + " school and no other national government aid.";
    static final int TES_MATCH = 78;

    private static final String CHECKED =
            " Last checked Nov 25, 2026. Confirm dates on the official page before applying.";
    private static final String LEAD = "Unverified lead: not yet checked in detail. ";

    private static final String COR = "Certificate of Registration";
    private static final String GRADES = "Certified true copy of grades";
    private static final String INCOME = "Income Tax Return or Certificate of Indigency";
    private static final String PHOTO = "2x2 ID photo";
    private static final String GOV_ID = "Valid government ID";
    private static final String BIRTH = "PSA birth certificate";
    private static final String TRANSCRIPT = "Transcript of records";
    private static final String DIPLOMA = "Diploma";
    private static final String G12_CARD = "Grade 12 report card";

    private Programs() {
    }

    static void addAll(List<Opportunity> list) {
        add(list, new Opportunity("ism", "IS", TEAL,
                        "ISM Scholarship", "International School Manila", "Scholarship",
                        "School scholarship", "Covers", "Gr 7–12", 15,
                        "Expected Nov 2027", NEUTRAL, "Nov 2027"),
                NOT_ELIGIBLE, "For Filipino students aged 12 or 13 by Sep 1, 2027.",
                LEAD + "A scholarship at International School Manila covering Grade 7 or 8"
                        + " through Grade 12. The last cycle closed at 4:00 PM on Nov 27, 2026; the next is"
                        + " expected around Nov 2027.",
                arr("Filipino citizen.",
                        "Aged 12 or 13 by September 1, 2027.",
                        "Entering Grade 7 or 8."),
                arr("Covers schooling from Grade 7 or 8 through Grade 12."),
                arr(BIRTH, "School report card", PHOTO),
                "Read the scholarship page for the full requirements.",
                "Watch for the next call, expected around Nov 2027.",
                "Apply at www.ismanila.org/admissions/scholarships");

        add(list, full(new Opportunity("owwa", "OW", NAVY,
                        "OWWA Scholarship Programs", "OWWA", "Scholarship",
                        "Up to ₱60,000 / year", "Up to / year", "₱60,000", OWWA_MATCH,
                        "Expected Jul 2027", NEUTRAL, "Jul 2027",
                        CAT_FINANCIAL, CAT_MERIT),
                        "Overseas Workers Welfare Administration (OWWA)"),
                CHECK, OWWA_NOTE,
                "Three programs for dependents of active OWWA-member OFWs. EDSP pays up to"
                        + " ₱60,000 a year at any CHED-accredited college, and its Category 2"
                        + " covers 2nd to 5th year students. ODSP pays ₱20,000 a year to dependents"
                        + " of OFWs earning US$600 a month or less who study at a state college or"
                        + " university, first come, first served. CMWSP is merit-based. The"
                        + " SY 2026-2027 freshman round ran Nov 10 to 28, 2025, and a similar round"
                        + " may be open now. The continuing-student round is usually around Jul 2027.",
                arr("Child, sibling or dependent of an active OWWA-member OFW.",
                        "EDSP incoming freshmen pass a DOST-administered qualifying exam.",
                        "ODSP: parent earns US$600 a month or less, and you study at an SUC."),
                arr("EDSP: up to ₱60,000 a year.",
                        "ODSP: ₱20,000 a year.",
                        "CMWSP: merit-based support."),
                arr("Proof of parent's active OWWA membership", COR, GRADES, BIRTH, PHOTO),
                "Check that your parent's OWWA membership is active.",
                "Choose the program that fits your year level and school.",
                "Apply at scholarship.owwa.gov.ph");

        add(list, full(new Opportunity("gks", "GK", RED,
                        "Global Korea Scholarship", "Government of Korea (NIIED)", "Scholarship",
                        "Full funding", "Coverage", "Full funding", 64,
                        "Expected Mar 2027", NEUTRAL, "Mar 2027",
                        CAT_ABROAD, CAT_MERIT),
                        "Government of Korea (NIIED), through the Korean Embassy in Manila"),
                CHECK, "Check: the undergraduate track starts a new degree in Korea and asks for"
                        + " the top 20% of your class.",
                "Fully funded study in Korea covering tuition, living costs and airfare, with an"
                        + " Embassy Track and a University Track. The 2027 undergraduate Embassy"
                        + " Track closed Sep 30, 2026. University Track deadlines vary by university"
                        + " around November 2026, and graduate applications are expected around"
                        + " February to March 2027.",
                arr("Filipino citizen.",
                        "Undergraduate: top 20% of your class (aggregator figure).",
                        "Graduate: a GPA of at least 80/100.",
                        "Meets the age limits in the official guidelines."),
                arr("Tuition.", "Living costs.", "Airfare."),
                arr(TRANSCRIPT, "Certificate of graduation", "Passport",
                        "Personal statement and study plan", "Recommendation letters"),
                "Pick the Embassy Track or a university's University Track.",
                "Check that university's deadline and guidelines.",
                "More info: www.mofa.go.kr/ph-en/brd/m_3272/view.do?seq=761065");

        add(list, full(new Opportunity("tes", "TD", TEAL,
                        "Tertiary Education Subsidy and Tulong Dunong", "CHED (UniFAST)", "Subsidy",
                        "₱7,500 / semester", "Per semester", "₱7,500", TES_MATCH,
                        "Via your school", NEUTRAL, "Rolling",
                        CAT_FINANCIAL),
                        "CHED, through UniFAST"),
                CHECK, TES_NOTE,
                "Need-based subsidies for any undergraduate year, first degree only. Tulong"
                        + " Dunong (TDP) pays ₱7,500 per semester to students from households"
                        + " earning ₱400,000 or less a year. TES gives priority to students from"
                        + " listed poor households such as Listahanan and 4Ps. Revised 2026"
                        + " guidelines apply from the first semester of AY 2026-2027.",
                arr("Filipino citizen on a first undergraduate degree.",
                        "Enrolled at an SUC, a CHED-recognized LUC or a private school in the"
                                + " CHED Registry.",
                        "TDP: household gross income of ₱400,000 or less a year.",
                        "No CHED, DOST or other national government student aid (one-time grants"
                                + " are an exception)."),
                arr("TDP: ₱7,500 per semester (₱15,000 a year).",
                        "TES: amount depends on school type and the year's funding."),
                arr(COR, GRADES, INCOME, GOV_ID),
                "Ask your school's scholarship office or UniFAST focal person about slots.",
                "Watch for TDP slots announced by your district congressional office.",
                "More info: www.unifast.gov.ph");

        add(list, full(new Opportunity("sm", "SM", NAVY,
                        "SM College Scholarship", "SM Foundation", "Scholarship",
                        "Full scholarship", "Coverage", "Full tuition", 32,
                        "Expected Feb 2027", NEUTRAL, "Feb 2027",
                        CAT_STEM, CAT_FINANCIAL),
                        "SM Foundation, Inc."),
                NOT_ELIGIBLE, "For Grade 12 graduates entering college.",
                "Full scholarship with job pathways in the SM Group, mostly for science,"
                        + " technology, engineering, accountancy and some education courses."
                        + " Architecture and Nursing are offered only at National University"
                        + " campuses. The last cycle ran Feb 1 to 28, 2026.",
                arr("Grade 12 graduate entering college.",
                        "Financial need and good academic standing.",
                        "Lives in an area served by an SM partner school.",
                        "A sketch of the route from home to the nearest SM mall."),
                arr("Full tuition.", "Monthly allowance.",
                        "Part-time jobs during semestral and Christmas breaks.",
                        "Job offers with the SM Group after graduation."),
                arr(G12_CARD, INCOME, "Sketch of the route to the nearest SM mall", PHOTO, BIRTH),
                "Check that an SM partner school serves your area.",
                "Apply online during the February window.",
                "Apply at www.sm-foundation.org/what_we_do/college-scholarship-program/");

        add(list, full(new Opportunity("megaworld", "MW", AMBER,
                        "Megaworld Foundation Scholarship", "Megaworld Foundation", "Scholarship",
                        "Full tuition", "Coverage", "Full tuition", 28,
                        "Expected Feb 2027", NEUTRAL, "Feb 2027",
                        CAT_FINANCIAL),
                        "Megaworld Foundation, Inc."),
                NOT_ELIGIBLE, "For business, accountancy, architecture and related courses,"
                        + " not computer science.",
                "For financially challenged students living near Megaworld townships, with"
                        + " internships and career help in Megaworld companies. Freshmen,"
                        + " sophomores and juniors apply under separate criteria. An aggregator"
                        + " listed Feb 11 to 28, 2026 and a second-semester round for"
                        + " SY 2026-2027; confirm with the Foundation.",
                arr("Lives near a Megaworld township or project.",
                        "Parents' combined gross annual income of ₱400,000 or less.",
                        "Eligible course at a partner school.",
                        "One partner school asks freshmen for an 85% average and upper 10% rank."),
                arr("Full tuition.", "Allowance.", "Internship and career opportunities."),
                arr(GRADES, INCOME, "Proof of address", COR, PHOTO),
                "Confirm your course is covered and your school is a partner.",
                "Apply through the Foundation.",
                "More info: www.megaworldfoundation.com");

        add(list, full(new Opportunity("fulbright", "FB", NAVY,
                        "Fulbright Foreign Student Program", "Fulbright Philippines", "Scholarship",
                        "Full funding", "Coverage", "Full funding", 22,
                        "Expected Apr 2027", NEUTRAL, "Apr 2027",
                        CAT_FULBRIGHT, CAT_ABROAD),
                        "Philippine-American Educational Foundation (PAEF)"),
                NOT_ELIGIBLE, "For master's, doctoral and research applicants who already hold"
                        + " a degree.",
                "Fully funded graduate study in the United States, including tuition, travel and a"
                        + " monthly stipend, plus a Fulbright-PhilSA track for space science and"
                        + " technology. The 2027-2028 cycle closed Apr 30, 2026, and the PhilSA"
                        + " track closed Jun 19, 2026.",
                arr("Filipino citizen.",
                        "Applying for a master's, a doctorate or non-degree doctoral research.",
                        "Dual citizens and US permanent residents are not eligible."),
                arr("Tuition.", "Travel.", "Monthly stipend."),
                arr(TRANSCRIPT, DIPLOMA, "Recommendation letters", "Study objectives essay", GOV_ID),
                "Prepare your study objectives and recommendations.",
                "Apply online when the early-2027 call opens.",
                "Apply at paef.cloud/programs/2/app/index.cfm?CP_ID=23");

        add(list, new Opportunity("aaus", "AA", TEAL,
                        "Australia Awards Scholarships", "Australian Government (DFAT)", "Scholarship",
                        "Full funding", "Coverage", "Full funding", 20,
                        "Due Apr 30, 2027", NEUTRAL, "Apr 30, 2027",
                        CAT_ABROAD),
                NOT_ELIGIBLE, "For master's degree applicants.",
                "Fully funded master's degrees in Australia in development priority areas such as"
                        + " agriculture, climate change, cybersecurity, education, governance,"
                        + " health and energy. Every applicant writes a Re-Entry Action Plan for a"
                        + " project back home. Applications run Feb 1 to Apr 30 every year.",
                arr("Filipino citizen meeting the Australia Awards policy handbook rules.",
                        "Applying for a master's degree in a priority area.",
                        "Open category, or a targeted category for partner agency nominees."),
                arr("Fully funded master's degree.", "Tuition, living costs and travel."),
                arr(TRANSCRIPT, DIPLOMA, "Re-Entry Action Plan (REAP)",
                        "Certificate of employment", GOV_ID),
                "Choose a course in a development priority area.",
                "Draft your Re-Entry Action Plan.",
                "Apply at australiaawardsphilippines.org/scholarships/applicants");

        add(list, full(new Opportunity("mext", "JP", RED,
                        "Japanese Government (MEXT) Scholarship", "Embassy of Japan", "Scholarship",
                        "Full funding", "Coverage", "Full funding", 62,
                        "Expected May 2027", NEUTRAL, "May 2027",
                        CAT_ABROAD),
                        "Government of Japan, through the Embassy of Japan in the Philippines"),
                CHECK, "Check: the Undergraduate category starts a new degree in Japan and has"
                        + " its own age and education rules.",
                "Fully funded study in Japan in four categories: Research, Undergraduate,"
                        + " Specialized Training and College of Technology. Applying is free, and"
                        + " most categories need no Japanese. The 2027 cycle ran Apr 22 to"
                        + " May 29, 2026, and only paper documents delivered or mailed to the"
                        + " Embassy were accepted.",
                arr("Filipino citizen in good academic standing.",
                        "Meets the age and education rules of the chosen category.",
                        "Shortlisted applicants take exams and an interview in person."),
                arr("Fully funded study in Japan.", "No application fee."),
                arr("Application form", TRANSCRIPT, "Certificate of graduation",
                        "Recommendation letter", PHOTO),
                "Pick a category and read its guidelines.",
                "Hand-deliver or mail your documents to the Embassy.",
                "More info: www.ph.emb-japan.go.jp/itpr_en/00_000193.html");

        add(list, new Opportunity("gbf", "GB", AMBER,
                        "GBF STEM College Scholarship", "Gokongwei Brothers Foundation", "Scholarship",
                        "Up to ₱120,000 / year", "Up to / year", "₱120,000", 92,
                        "Expected May 2027", NEUTRAL, "May 2027",
                        CAT_STEM, CAT_MERIT),
                ELIGIBLE, "You are a current college student in a STEM course. Confirm computer"
                        + " science is on this year's course list.",
                "For college students in selected STEM degrees, with internship and job links to"
                        + " Gokongwei Group companies. Aggregators report up to ₱120,000 a year."
                        + " GBF also runs TeachSTEM for future STEM teachers. The 2026 deadline"
                        + " was May 30, 2026.",
                arr("Enrolled college student.",
                        "Taking a selected STEM course.",
                        "Certified grades and registration form from the current school year.",
                        "Good moral certificate."),
                arr("Up to ₱120,000 a year (aggregator figure).",
                        "Internships with Gokongwei Group companies.",
                        "Job links after graduation."),
                arr(GRADES, COR, "Good moral certificate", PHOTO, GOV_ID),
                "Check this year's list of selected STEM courses.",
                "Fill out the new online form issued each cycle.",
                "More info: gokongweibrothersfoundation.org");

        add(list, full(new Opportunity("bpmsp", "BP", NAVY,
                        "CHED Bagong Pilipinas Merit Scholarship", "CHED", "Scholarship",
                        "Tuition + stipend", "Coverage", "Tuition", 30,
                        "Expected Jun 2027", NEUTRAL, "Jun 2027",
                        CAT_STEM, CAT_MERIT, CAT_FINANCIAL),
                        "Commission on Higher Education (CHED), with DepEd and TESDA"),
                NOT_ELIGIBLE, "For incoming first-year students.",
                "A national merit scholarship for top senior high school graduates from low- to"
                        + " middle-income families taking priority courses, with a CHED college"
                        + " track and a TESDA tech-voc track. Scholars render return service in"
                        + " the Philippines after graduating. The last cycle ran from May to"
                        + " Jun 30, 2026.",
                arr("Filipino citizen.",
                        "Incoming first-year student.",
                        "Top-performing SHS graduate from a low- to middle-income family.",
                        "Priority program such as ICT, healthcare or semiconductor programs."),
                arr("Tuition support.", "Stipends.", "Academic incentives."),
                arr(G12_CARD, INCOME, BIRTH, PHOTO),
                "Check this year's priority programs.",
                "Apply online during the May to June window.",
                "Apply at bpms.ched.gov.ph");

        add(list, full(new Opportunity("cmsp", "CM", TEAL,
                        "CHED Merit Scholarship Program", "CHED", "Scholarship",
                        "Up to ₱80,000 / year", "Per year", "₱80,000", 34,
                        "Expected Jun 2027", NEUTRAL, "Jun 2027",
                        CAT_STEM, CAT_MERIT),
                        "Commission on Higher Education (CHED)"),
                NOT_ELIGIBLE, "For incoming or current first-year students.",
                "A competitive CHED scholarship for academically talented students in priority"
                        + " programs, as a Full Merit or Half Merit grant. CHED also weighs equity"
                        + " groups such as first-generation students, persons with disabilities"
                        + " and Indigenous Peoples. The AY 2025-2026 call ran May 5 to"
                        + " Jun 20, 2025.",
                arr("Incoming or current first-year college student.",
                        "Excellent academic record.",
                        "CHED priority program at an eligible school."),
                arr("Full Merit: ₱80,000 a year at state and local universities.",
                        "Half Merit: ₱40,000 a year.",
                        "Amounts at private schools differ."),
                arr(G12_CARD, INCOME, BIRTH, PHOTO, COR),
                "Download the forms from the CHED page.",
                "Submit online to your CHED Regional Office.",
                "More info: legacy.ched.gov.ph/merit-scholarship/");

        add(list, full(new Opportunity("ugo", "UG", RED,
                        "Ayala Foundation U-GO Scholar Grant", "Ayala Foundation", "Grant",
                        "Financial support", "Support", "Grant", 66,
                        "Expected Jun 2027", NEUTRAL, "Jun 2027",
                        CAT_STEM, CAT_FINANCIAL),
                        "U-GO, implemented by Ayala Foundation, with GCash"),
                CHECK, "Check: for women at a state university or college with family income of"
                        + " ₱300,000 or less.",
                "Financial support for high-achieving young women from low-income families to"
                        + " finish their degrees. The 2026 GCash partnership supports 100 women in"
                        + " technology-related programs. 2026 applications closed Jun 6, 2026.",
                arr("Woman enrolled at, or admitted to, an SUC in her province.",
                        "Total annual family income of ₱300,000 or less (some exemptions).",
                        "Willing to join personal and professional development activities."),
                arr("Financial support to finish the degree.",
                        "Personal and professional development activities."),
                arr(COR, GRADES, INCOME, PHOTO),
                "Fill out the eligibility form issued for the new cycle.",
                "More info: ayalafoundation.org/?p=2235");

        add(list, new Opportunity("aboitiz", "AF", NAVY,
                        "Aboitiz Future Leaders Scholarship", "Aboitiz Foundation", "Scholarship",
                        "Full tuition", "Coverage", "Full tuition", 38,
                        "Expected Jun 2027", NEUTRAL, "Jun 2027",
                        CAT_MERIT),
                NOT_ELIGIBLE, "You apply as a sophomore, after your first year.",
                "A leadership-focused scholarship covering the rest of college, with internships"
                        + " and career support from Aboitiz companies. Batch 2026 scholars were"
                        + " notified around Jul 30, 2026, so applications run before mid-year.",
                arr("Sophomore at an Aboitiz partner university.",
                        "Degree identified by the Foundation.",
                        "First-year GWA of at least 88% or equivalent."),
                arr("Full tuition.", "Monthly allowance.", "Academic excellence incentive.",
                        "Gadget support.", "Board exam assistance."),
                arr("College grades", "Certificate of enrollment",
                        "Leadership or award certificates", PHOTO),
                "Check that your university and degree are covered.",
                "Apply before mid-year.",
                "More info: aboitiz.com/aboitiz-foundation/aboitiz-future-leaders-scholarship");

        add(list, full(new Opportunity("metrobank", "MB", AMBER,
                        "Metrobank Scholarship Program", "Metrobank Foundation", "Scholarship",
                        "Scholarship + mentoring", "Slots (2026)", "150", 26,
                        "Expected Feb 2027", NEUTRAL, "Feb 2027",
                        CAT_FINANCIAL, CAT_MERIT),
                        "Metrobank Foundation, Inc. (MBFI)"),
                NOT_ELIGIBLE, "For incoming students at partner schools.",
                "Support for underprivileged but academically deserving students, with mentoring"
                        + " and training. Partner schools shortlist candidates for interviews; the"
                        + " 2026 cycle had 150 slots across 15 schools. Applications for"
                        + " AY 2026-2030 closed Aug 15, 2026. An aggregator expects an earlier"
                        + " window around Feb 2027, which is unconfirmed.",
                arr("Incoming student at a partner school.",
                        "Meets the school's admission requirements.",
                        "Not receiving a full scholarship elsewhere."),
                arr("Financial support.", "Mentoring and training."),
                arr(G12_CARD, INCOME, "Admission letter", PHOTO),
                "Apply through a partner school's scholarship office.",
                "Attend the interview if shortlisted.",
                "More info: su.edu.ph/metrobank-foundation-scholarship-program-now-open-for-"
                        + "silliman-university-applicants/");

        add(list, full(new Opportunity("secbank", "SB", TEAL,
                        "Scholars for Better Communities", "Security Bank Foundation", "Scholarship",
                        "Up to ₱100,000", "Up to", "₱100,000", 70,
                        "Expected Aug 2027", NEUTRAL, "Aug 2027",
                        CAT_FINANCIAL, CAT_MERIT),
                        "Security Bank Foundation, Inc."),
                CHECK, "Check: enrolled at one of 8 partner schools, with financial need and a GPA"
                        + " of at least 86%.",
                "Supports underprivileged but deserving students at 8 partner schools, which"
                        + " handle screening. Separate programs exist for employees' children and"
                        + " agency personnel. Rolling deadlines ran Jun 15 to Aug 31, 2026.",
                arr("Enrolled at a partner school.",
                        "Financial need.",
                        "One partner school asks for at least 86% GPA with no grade below 80%."),
                arr("Up to ₱100,000 for tuition and fees at one partner school.", "Allowance."),
                arr(COR, GRADES, INCOME, PHOTO),
                "Check whether your school is a partner.",
                "Apply through its scholarship office.",
                "More info: www.securitybank.com/?p=4281416");

        add(list, full(new Opportunity("dost", "DS", RED,
                        "DOST-SEI S&T Undergraduate Scholarship", "DOST-SEI", "Scholarship",
                        "Tuition + stipend", "Coverage", "Full degree", 36,
                        "Expected Sep 2027", NEUTRAL, "Sep 2027",
                        CAT_STEM, CAT_MERIT, CAT_FINANCIAL),
                        "Department of Science and Technology, Science Education Institute"),
                NOT_ELIGIBLE, "For graduating Grade 12 students with no college units.",
                "The best-known national STEM scholarship: a nationwide qualifying exam, then a"
                        + " priority science and technology course, with a merit track and an"
                        + " RA 7687 track for lower-income families. For 2026, 97,617 students took"
                        + " the exam for 8,500 slots. Applications for the 2027 cycle closed"
                        + " Sep 17, 2026.",
                arr("Natural-born Filipino citizen.",
                        "Graduating Grade 12 student with no college or vocational units.",
                        "Has never availed of a DOST-SEI undergraduate scholarship.",
                        "Priority course in basic sciences, engineering, applied sciences or"
                                + " science and math teaching."),
                arr("Tuition support for the full degree.", "Stipend for the full degree."),
                arr("Grade 11 report card", BIRTH, INCOME, PHOTO),
                "Apply online when the 2027 window opens.",
                "Take the nationwide qualifying exam.",
                "Apply at ugs.science-scholarships.ph");

        add(list, full(new Opportunity("chevening", "CV", NAVY,
                        "Chevening Scholarships", "UK Government (FCDO)", "Scholarship",
                        "Full funding", "Coverage", "Full funding", 18,
                        "Expected Nov 2027", NEUTRAL, "Nov 2027",
                        CAT_ABROAD, CAT_MERIT),
                        "UK Government (FCDO), through the British Embassy Manila"),
                NOT_ELIGIBLE, "For master's applicants with at least two years of work experience.",
                "A fully funded one-year master's in any subject at a UK university, aimed at"
                        + " future leaders. Essays must be in your own words; AI-generated answers"
                        + " are prohibited. The 2027-2028 cycle opened Aug 4, 2026 and is now"
                        + " closed.",
                arr("At least two years of work experience.",
                        "Leadership potential and a strong academic record.",
                        "An unconditional offer from a UK university.",
                        "Meets Chevening's English language requirement."),
                arr("Fully funded one-year master's degree."),
                arr(TRANSCRIPT, DIPLOMA, "Two reference letters", "University offer letter",
                        "Passport"),
                "Apply when the window opens around August.",
                "Write your essays in your own words.",
                "Apply at www.chevening.org/apply/");

        add(list, new Opportunity("bdb", "BD", AMBER,
                        "BDB Law Foundation Scholarship", "BDB Law Foundation", "Scholarship",
                        "Scholarship", "Slots", "10", 60,
                        "Expected Nov 2027", NEUTRAL, "Nov 2027",
                        CAT_FINANCIAL),
                CHECK, "Check: for students at a state college or university outside Metro Manila"
                        + " in a development field.",
                LEAD + "For students at state colleges and universities outside Metro Manila in"
                        + " fields important to national development, with 10 slots. The"
                        + " SY 2027-2028 deadline was Nov 15, 2026.",
                arr("Enrolled at an SUC outside Metro Manila.",
                        "Studying a field important to national development."),
                arr("Scholarship support (10 slots)."),
                arr(COR, GRADES, INCOME, PHOTO),
                "Confirm the details on the announcement.",
                "More info: www2.fundsforngos.org/?p=500842");

        add(list, full(new Opportunity("landbank", "LB", TEAL,
                        "Iskolar ng LANDBANK", "LANDBANK Foundation", "Scholarship",
                        "About ₱100,000 / year", "Per year", "₱100,000", 24,
                        "Date varies", NEUTRAL, "Varies",
                        CAT_FINANCIAL),
                        "Land Bank of the Philippines, through the LANDBANK Countryside"
                                + " Development Foundation"),
                NOT_ELIGIBLE, "For incoming or first-year students from farmer, fisher or agrarian"
                        + " reform families.",
                "For dependents of agrarian reform beneficiaries, small farmers and fisherfolk,"
                        + " mainly from the poorest provinces, at partner state universities."
                        + " Partner farmer and fisher organizations nominate scholars. Beware:"
                        + " the older Gawad Patnubay program ended in 2022, and links offering it"
                        + " are fake.",
                arr("Child or grandchild of an agrarian reform beneficiary, small farmer or fisher.",
                        "Total family income under ₱300,000.",
                        "Endorsement letter from your senior high school principal.",
                        "Passes a partner SUC's admission requirements.",
                        "No other scholarship or financial assistance."),
                arr("About ₱100,000 a year for allowance, books, clothing and course needs.",
                        "Cash incentives for honor graduates.",
                        "On-the-job training offers at Landbank."),
                arr("Endorsement letter from the SHS principal", INCOME, BIRTH, G12_CARD),
                "Watch partner SUC announcements.",
                "Apply through a partner SUC's scholarship office.",
                "More info: www.landbank.com/news/iskolar-ng-landbank-to-accept-students-from-"
                        + "poorest-provinces");

        add(list, new Opportunity("inquirer", "IQ", RED,
                        "Inquirer/Aboitiz Scholarship Grant", "Inquirer Foundation and Aboitiz",
                        "Grant", "Scholarship grant", "Batch", "2026–2028", 20,
                        "Date varies", NEUTRAL, "Varies",
                        CAT_FINANCIAL, CAT_MERIT),
                NOT_ELIGIBLE, "For students pursuing a career in media.",
                "For high-achieving but financially challenged students who want a career in"
                        + " media, granted to a 2026 to 2028 batch. See the announcement for the"
                        + " course and year-level rules.",
                arr("Strong academic record.", "Financial need.", "Commitment to a media career."),
                arr("Scholarship support for the 2026 to 2028 batch."),
                arr(GRADES, INCOME, COR, PHOTO),
                "Read the announcement for the course and year-level rules.",
                "More info: plus.inquirer.net/?p=418251");

        add(list, new Opportunity("lingap", "UP", NAVY,
                        "UP Lingap Iskolar Program", "University of the Philippines", "Scholarship",
                        "Financial support", "Support", "Grant", 60,
                        "Date varies", NEUTRAL, "Varies",
                        CAT_FINANCIAL),
                CHECK, "Check: for UPCAT passers from low-income households.",
                LEAD + "Support for UPCAT passers from poor households, partly funded by Landbank.",
                arr("UPCAT passer.", "From a low-income household."),
                arr("Financial support while studying at UP."),
                arr("UPCAT result", INCOME, COR),
                "Ask your UP campus scholarship office.",
                "More info: newsinfo.inquirer.net/?p=2090898");

        add(list, new Opportunity("asthrdp", "AS", AMBER,
                        "DOST-ASTHRDP Graduate Scholarship", "DOST-SEI", "Scholarship",
                        "Graduate scholarship", "Level", "Graduate", 16,
                        "Date varies", NEUTRAL, "Varies",
                        CAT_STEM),
                NOT_ELIGIBLE, "For graduate study in science.",
                LEAD + "For graduate study in science at member universities. The 2nd semester"
                        + " AY 2026-2027 deadline was Oct 23, 2026.",
                arr("Admitted to a graduate science program at a member university."),
                arr("Support for graduate study in science."),
                arr(TRANSCRIPT, DIPLOMA, "Admission letter", "Recommendation letters"),
                "Apply through a member university each semester.",
                "More info: science.upd.edu.ph/?p=11617");

        applyStackingRules(list);
        applyCsv(list);
        // Soonest expected deadline first; "Varies" (null) last. Stable, so ties keep this order.
        list.sort(Comparator.comparing((Opportunity o) -> HolidayApi.deadlineBound(o.dueDate),
                Comparator.nullsLast(Comparator.naturalOrder())));
    }

    /**
     * {id, register (Apply), details (official website), estimated application period}
     * from philippine-scholarships.csv (period text minus its "about N months away" notes).
     * ism, lingap and asthrdp were looked up on official sites; bdb has no official page, so no links.
     * Those 4 are not in the CSV, so they have no period.
     */
    private static final String[][] CSV = {
            {"dost", "https://ugs.science-scholarships.ph/", "https://sei.dost.gov.ph",
                    "Around Aug to Sep 2027. The 2027 cycle closed Sep 17, 2026; results expected around Mar 2027."},
            {"bpmsp", "https://bpms.ched.gov.ph", "https://region1.ched.gov.ph/call-for-applications/",
                    "Around May to Jun 2027. Last cycle ran May to Jun 30, 2026."},
            {"cmsp", "https://legacy.ched.gov.ph/merit-scholarship/", "https://legacy.ched.gov.ph/merit-scholarship/",
                    "Around May to Jun 2027. Apply through your CHED Regional Office."},
            {"tes", "https://www.unifast.gov.ph", "https://www.unifast.gov.ph",
                    "Varies by school. Applications go through each school's scholarship or UniFAST office, usually around enrollment for a semester."},
            {"owwa", "https://scholarship.owwa.gov.ph", "https://owwa.gov.ph",
                    "Incoming freshman round may be open now or opening soon (last year: Nov 10 to 28, 2025). Continuing student round usually around Jul 2027."},
            {"landbank", "https://www.landbank.com/news/iskolar-ng-landbank-to-accept-students-from-poorest-provinces",
                    "https://www.landbank.com/news/landbank-launches-scholarship-program-for-dependents-of-arbs-farmers-fishers",
                    "Around Mar to May 2027 through partner state universities."},
            {"ugo", "https://form.jotform.com/261262431304445", "https://ayalafoundation.org/?p=2235",
                    "Around May to Jun 2027. 2026 cycle closed Jun 6, 2026. A new form link is issued each cycle."},
            {"inquirer", "https://plus.inquirer.net/?p=418251", "https://plus.inquirer.net/?p=418251",
                    "Unknown. No confirmed next cycle date; check the Inquirer Foundation announcement."},
            {"sm", "https://www.sm-foundation.org/what_we_do/college-scholarship-program/",
                    "https://www.sm-foundation.org/what_we_do/college-scholarship-program/",
                    "Around Feb 2027. Last cycle ran Feb 1 to 28, 2026."},
            {"gbf", "https://form.jotform.com/260333562155452", "https://gokongweibrothersfoundation.org",
                    "Around Feb to May 2027. 2026 deadline was May 30, 2026. A new form link is issued each cycle."},
            {"metrobank", "https://su.edu.ph/metrobank-foundation-scholarship-program-now-open-for-silliman-university-applicants/",
                    "https://su.edu.ph/metrobank-foundation-scholarship-program-now-open-for-silliman-university-applicants/",
                    "Unconfirmed. One aggregator expects Nov 2026 to Feb 2027; last cycle closed Aug 15, 2026. Apply through a partner school."},
            {"aboitiz", "https://aboitiz.com/aboitiz-foundation/aboitiz-future-leaders-scholarship",
                    "https://aboitiz.com/aboitiz-foundation/aboitiz-future-leaders-scholarship",
                    "First half of 2027. 2026 scholars were notified around Jul 30, 2026."},
            {"megaworld", "https://www.megaworldfoundation.com/", "https://www.megaworldfoundation.com/",
                    "Around Feb 2027. Last reported window Feb 11 to 28, 2026; confirm with the Foundation."},
            {"secbank", "https://www.securitybank.com/?p=4281416", "https://www.securitybank.com/?p=4281416",
                    "Around Jun to Aug 2027. Deadlines vary by partner school."},
            {"mext", "https://www.ph.emb-japan.go.jp/itpr_en/00_000193.html", "https://www.ph.emb-japan.go.jp/itpr_en/00_000193.html",
                    "Around Apr to May 2027. Last cycle ran Apr 22 to May 29, 2026."},
            {"gks", "https://www.mofa.go.kr/ph-en/brd/m_3272/view.do?seq=761065",
                    "https://www.mofa.go.kr/ph-en/brd/m_3272/view.do?seq=761065",
                    "Graduate round around Feb to Mar 2027. Undergraduate embassy track around Sep 2027."},
            {"aaus", "https://australiaawardsphilippines.org/scholarships/applicants",
                    "https://australiaawardsphilippines.org/scholarships/applicants",
                    "Feb 1 to Apr 30, 2027. Same window every year."},
            {"fulbright", "https://paef.cloud/programs/2/app/index.cfm?CP_ID=23",
                    "https://fulbright.org.ph/index.php/fulbright-foreign-student-program",
                    "Around Jan to Apr 2027. Last cycle opened Jan 2026 and closed Apr 30, 2026."},
            {"chevening", "https://www.chevening.org/apply/", "https://www.chevening.org/apply/",
                    "Around Aug to Oct 2027. The 2027-28 cycle opened Aug 4, 2026 and is closed."},
            {"ism", "https://www.ismanila.org/admissions/scholarships", "https://www.ismanila.org/admissions/scholarships",
                    null},
            {"lingap", "https://up.edu.ph/up-announces-program-for-brilliant-minds-from-far-flung-communities/",
                    "https://up.edu.ph/up-announces-program-for-brilliant-minds-from-far-flung-communities/",
                    null},
            {"asthrdp", "https://sei.dost.gov.ph", "https://sei.dost.gov.ph",
                    null},
    };

    private static void applyCsv(List<Opportunity> list) {
        for (String[] link : CSV) {
            for (Opportunity o : list) {
                if (o.id.equals(link[0])) {
                    o.registerUrl = link[1];
                    o.detailsUrl = link[2];
                    o.applicationPeriod = link[3];
                }
            }
        }
    }

    /**
     * Stacking rules. Philippine government programs can't be held together (EXCL_GOV);
     * Landbank allows no other aid, and Metrobank no other full scholarship (directory section I).
     */
    private static void applyStackingRules(List<Opportunity> list) {
        for (Opportunity o : list) {
            switch (o.id) {
                case "dost":
                case "asthrdp":
                case "bpmsp":
                case "cmsp":
                case "tes":
                case "owwa":
                    o.government = true;
                    o.exclusivity = Opportunity.EXCL_GOV;
                    break;
                case "landbank":
                    o.government = true;
                    o.exclusivity = Opportunity.EXCL_ANY;
                    break;
                case "metrobank":
                    o.exclusivity = Opportunity.EXCL_FULL;
                    break;
                default:
                    break;
            }
            switch (o.id) {
                case "sm":
                case "megaworld":
                case "aboitiz":
                case "dost":
                case "fulbright":
                case "aaus":
                case "mext":
                case "gks":
                case "chevening":
                case "ism":
                    o.fullScholarship = true;
                    break;
                default:
                    break;
            }
        }
    }

    private static Opportunity full(Opportunity o, String providerFull) {
        o.providerFull = providerFull;
        return o;
    }

    private static void add(List<Opportunity> list, Opportunity o, int eligibility, String note,
                            String about, String[] requirements, String[] benefits,
                            String[] documents, String... steps) {
        o.eligibility = eligibility;
        o.eligibilityNote = note;
        o.about = about + CHECKED;
        o.requirements = requirements;
        o.benefits = benefits;
        o.documentNames = documents;
        o.documentReady = new boolean[documents.length]; // a new account has nothing ready
        o.steps = steps;
        list.add(o);
    }

    private static String[] arr(String... values) {
        return values;
    }
}
