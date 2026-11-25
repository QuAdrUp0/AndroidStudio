package com.example.mobdevdashboard.data;

import com.example.mobdevdashboard.R;
import com.example.mobdevdashboard.model.ApplicationItem;
import com.example.mobdevdashboard.model.DocumentItem;
import com.example.mobdevdashboard.model.Opportunity;
import com.example.mobdevdashboard.util.BadgeStyler;
import com.example.mobdevdashboard.util.LogoStyler;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Single in-memory source of truth for the hardcoded sample data.
 * Bookmark and application state lives here so every screen stays in sync during one app session.
 * There is no database and no network.
 */
public final class SampleData {

    public static final String CAT_ALL = "All";
    public static final String CAT_FULBRIGHT = "Fulbright";
    public static final String CAT_STEM = "STEM";
    public static final String CAT_FINANCIAL = "Financial Need";
    public static final String CAT_MERIT = "Merit-Based";
    public static final String CAT_ABROAD = "Study Abroad";

    /** Same order as the dashboard chips. */
    public static final String[] CATEGORIES = {
            CAT_ALL, CAT_FULBRIGHT, CAT_STEM, CAT_FINANCIAL, CAT_MERIT, CAT_ABROAD
    };

    public static final int START_OK = 0;
    public static final int START_ALREADY = 1;

    /** The 8 open opportunities, already sorted by deadline (soonest first). */
    private static final List<Opportunity> OPPORTUNITIES = new ArrayList<>();
    /** Opportunities that only appear in My Applications (already awarded / under review). */
    private static final List<Opportunity> ARCHIVED = new ArrayList<>();
    private static final List<ApplicationItem> APPLICATIONS = new ArrayList<>();
    private static final List<DocumentItem> DOCUMENTS = new ArrayList<>();

    /** True once the user taps "Mark all as read" in the notifications panel. */
    public static boolean notificationsRead = false;

    private static final String[] GENERIC_DOCUMENTS = {
            "Certificate of Registration",
            "Certified true copy of grades",
            "Recommendation letter",
            "2x2 ID photo",
            "Valid government ID",
            "Personal essay"
    };

    static {
        buildOpportunities();
        buildApplications();
        buildDocuments();
    }

    private SampleData() {
    }

    // ---------------------------------------------------------------- opportunities

    private static void buildOpportunities() {
        add(OPPORTUNITIES, new Opportunity("c6", "TF", LogoStyler.TEAL,
                "Global STEM Excellence Grant", "Tech Future Foundation", "Grant",
                "₱250,000", "Total grant", "₱250,000", 96,
                "2 days left", BadgeStyler.DEADLINE_URGENT, "Oct 16, 2026",
                CAT_STEM, CAT_MERIT), 5, 3);
        add(OPPORTUNITIES, new Opportunity("c7", "FP", LogoStyler.NAVY,
                "Fulbright Graduate Study Award", "Fulbright Philippines", "Scholarship",
                "Full funding", "Coverage", "Full funding", 82,
                "6 days left", BadgeStyler.DEADLINE_URGENT, "Oct 20, 2026",
                CAT_FULBRIGHT, CAT_MERIT, CAT_ABROAD), 5, 2);
        add(OPPORTUNITIES, new Opportunity("c8", "BE", LogoStyler.AMBER,
                "Bright Futures Tuition Aid", "Bayanihan Education Fund", "Grant",
                "₱80,000 / year", "Per year", "₱80,000", 90,
                "22 days left", BadgeStyler.DEADLINE_SOON, "Nov 5, 2026",
                CAT_FINANCIAL), 6, 4);
        add(OPPORTUNITIES, new Opportunity("c3", "NR", LogoStyler.RED,
                "Student Research Internship", "National Research Council", "Internship",
                "₱15,000 / month", "Per month", "₱15,000", 91,
                "Due Nov 30, 2026", BadgeStyler.NEUTRAL, "Nov 30, 2026",
                CAT_STEM), 3, 0);
        Opportunity ched = new Opportunity("c1", "CH", LogoStyler.NAVY,
                "CHED Undergraduate Scholarship", "CHED", "Scholarship",
                "₱60,000 / year", "Per year", "₱60,000", 94,
                "Due Dec 15, 2026", BadgeStyler.NEUTRAL, "Dec 15, 2026",
                CAT_FINANCIAL, CAT_MERIT);
        fillChed(ched);
        OPPORTUNITIES.add(ched);
        add(OPPORTUNITIES, new Opportunity("c2", "SU", LogoStyler.TEAL,
                "Academic Excellence Grant", "State University", "Grant",
                "₱40,000 / year", "Per year", "₱40,000", 88,
                "Due Jan 10, 2027", BadgeStyler.NEUTRAL, "Jan 10, 2027",
                CAT_MERIT), 5, 5);
        add(OPPORTUNITIES, new Opportunity("c4", "DO", LogoStyler.AMBER,
                "Youth Innovation Competition", "DOST", "Competition",
                "₱100,000 prize", "Prize", "₱100,000", 85,
                "Due Feb 20, 2027", BadgeStyler.NEUTRAL, "Feb 20, 2027",
                CAT_STEM), 4, 0);
        add(OPPORTUNITIES, new Opportunity("c5", "BC", LogoStyler.RED,
                "STEM Study Abroad Program", "British Council", "Program",
                "₱350,000", "Total grant", "₱350,000", 79,
                "Due Mar 5, 2027", BadgeStyler.NEUTRAL, "Mar 5, 2027",
                CAT_STEM, CAT_ABROAD), 6, 6);

        add(ARCHIVED, new Opportunity("a1", "RM", LogoStyler.NAVY,
                "Community Leaders Grant", "Rotary Club of Manila", "Grant",
                "₱50,000", "Total grant", "₱50,000", 92,
                "Awarded", BadgeStyler.POSITIVE, "Sep 15, 2026"), 4, 4);
        add(ARCHIVED, new Opportunity("a2", "PT", LogoStyler.TEAL,
                "Women in Tech Scholarship", "Pioneer Tech Foundation", "Scholarship",
                "₱120,000 / year", "Per year", "₱120,000", 87,
                "Under review", BadgeStyler.DEADLINE_SOON, "Nov 20, 2026"), 5, 5);
    }

    private static void add(List<Opportunity> list, Opportunity o, int docsTotal, int docsReady) {
        fillGeneric(o, docsTotal, docsReady);
        list.add(o);
    }

    /** Short, clearly-sample detail text for opportunities without bespoke copy. */
    private static void fillGeneric(Opportunity o, int docsTotal, int docsReady) {
        String focus = o.categories.isEmpty() ? "all programs" : join(o.categories);
        o.about = "Sample description: the " + o.title + " is offered by " + o.provider
                + " to support qualified students. Details shown here are placeholder content"
                + " for this design.";
        o.requirements = new String[]{
                "Currently enrolled in a recognized college or university.",
                "Good academic standing in the most recent semester.",
                "Profile aligned with this opportunity's focus: " + focus + ".",
                "Complete application submitted before " + o.dueDate + "."
        };
        o.essayPrompt = "In 500 words, explain why you are a strong fit for the " + o.title
                + " and how it supports your goals.";
        o.benefits = new String[]{
                "Award value: " + o.amount.toLowerCase(Locale.ROOT) + ".",
                "Mentorship and networking through " + o.provider + ".",
                "Certificate of recognition upon completion."
        };
        o.documentNames = new String[docsTotal];
        o.documentReady = new boolean[docsTotal];
        for (int i = 0; i < docsTotal; i++) {
            o.documentNames[i] = GENERIC_DOCUMENTS[i % GENERIC_DOCUMENTS.length];
            o.documentReady[i] = i < docsReady;
        }
        o.steps = new String[]{
                "Create an account on the " + o.provider + " application portal.",
                "Fill out the online application form.",
                "Upload all required documents as PDF.",
                "Submit before the deadline and watch your email."
        };
    }

    private static void fillChed(Opportunity o) {
        o.providerFull = "CHED (Commission on Higher Education)";
        o.about = "Financial assistance for deserving undergraduate students who show strong"
                + " academic performance and financial need, supporting continued access to"
                + " higher education nationwide.";
        o.requirements = new String[]{
                "Filipino citizen enrolled in an undergraduate program.",
                "Minimum general weighted average of 85% in the last semester.",
                "Eligible majors: all undergraduate programs, STEM priority.",
                "Combined gross family income below the set threshold."
        };
        o.essayPrompt = "In 500 words, describe how this scholarship would help you contribute"
                + " to your community after graduation.";
        o.benefits = new String[]{
                "Tuition and school fee subsidy up to the full amount.",
                "Monthly stipend for living and transportation.",
                "One-time book and learning materials allowance."
        };
        o.documentNames = new String[]{
                "Certificate of Registration",
                "Certified true copy of grades",
                "Income Tax Return or Certificate of Indigency",
                "2x2 ID photo",
                "Valid government ID"
        };
        o.documentReady = new boolean[]{true, true, true, false, false};
        o.steps = new String[]{
                "Create an account on the CHED scholarship portal.",
                "Fill out the online application form.",
                "Upload all required documents as PDF.",
                "Submit before the deadline and watch your email."
        };
    }

    private static String join(List<String> values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(values.get(i));
        }
        return sb.toString();
    }

    public static List<Opportunity> getOpportunities() {
        return new ArrayList<>(OPPORTUNITIES);
    }

    /** The "Closing soon" carousel: c6, c7, c8. */
    public static List<Opportunity> getFeatured() {
        return new ArrayList<>(OPPORTUNITIES.subList(0, 3));
    }

    public static Opportunity find(String id) {
        if (id == null) return null;
        for (Opportunity o : OPPORTUNITIES) {
            if (o.id.equals(id)) return o;
        }
        for (Opportunity o : ARCHIVED) {
            if (o.id.equals(id)) return o;
        }
        return null;
    }

    /** Filters by category chip and by a case-insensitive title/provider search. */
    public static List<Opportunity> filter(String category, String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Opportunity> result = new ArrayList<>();
        for (Opportunity o : OPPORTUNITIES) {
            boolean inCategory = CAT_ALL.equals(category) || o.categories.contains(category);
            boolean matches = q.isEmpty()
                    || o.title.toLowerCase(Locale.ROOT).contains(q)
                    || o.provider.toLowerCase(Locale.ROOT).contains(q);
            if (inCategory && matches) result.add(o);
        }
        return result;
    }

    // ---------------------------------------------------------------- applications

    private static void buildApplications() {
        APPLICATIONS.add(new ApplicationItem(ApplicationItem.TAB_SAVED, "c1", "CH", LogoStyler.NAVY,
                "CHED Undergraduate Scholarship", "CHED", 1, 5,
                "Due Dec 15, 2026", "Saved", BadgeStyler.NEUTRAL));
        APPLICATIONS.add(new ApplicationItem(ApplicationItem.TAB_SAVED, "c3", "NR", LogoStyler.RED,
                "Student Research Internship", "National Research Council", 0, 3,
                "Due Nov 30, 2026", "47 days left", BadgeStyler.DEADLINE_SOON));
        APPLICATIONS.add(new ApplicationItem(ApplicationItem.TAB_SAVED, "c4", "DO", LogoStyler.AMBER,
                "Youth Innovation Competition", "DOST", 0, 4,
                "Due Feb 20, 2027", "Saved", BadgeStyler.NEUTRAL));
        APPLICATIONS.add(new ApplicationItem(ApplicationItem.TAB_IN_PROGRESS, "c6", "TF", LogoStyler.TEAL,
                "Global STEM Excellence Grant", "Tech Future Foundation", 3, 5,
                "Due Oct 16, 2026", "2 days left", BadgeStyler.DEADLINE_URGENT));
        APPLICATIONS.add(new ApplicationItem(ApplicationItem.TAB_IN_PROGRESS, "c8", "BE", LogoStyler.AMBER,
                "Bright Futures Tuition Aid", "Bayanihan Education Fund", 4, 6,
                "Due Nov 5, 2026", "22 days left", BadgeStyler.DEADLINE_SOON));
        APPLICATIONS.add(new ApplicationItem(ApplicationItem.TAB_SUBMITTED, "c2", "SU", LogoStyler.TEAL,
                "Academic Excellence Grant", "State University", 5, 5,
                "Submitted Sep 28, 2026", "Submitted", BadgeStyler.TYPE));
        APPLICATIONS.add(new ApplicationItem(ApplicationItem.TAB_SUBMITTED, "c5", "BC", LogoStyler.RED,
                "STEM Study Abroad Program", "British Council", 6, 6,
                "Submitted Oct 2, 2026", "Submitted", BadgeStyler.TYPE));
        APPLICATIONS.add(new ApplicationItem(ApplicationItem.TAB_AWARDED, "a1", "RM", LogoStyler.NAVY,
                "Community Leaders Grant", "Rotary Club of Manila", 4, 4,
                "Awarded Sep 15, 2026", "Awarded", BadgeStyler.POSITIVE));
        APPLICATIONS.add(new ApplicationItem(ApplicationItem.TAB_AWARDED, "a2", "PT", LogoStyler.TEAL,
                "Women in Tech Scholarship", "Pioneer Tech Foundation", 5, 5,
                "Decision by Nov 20, 2026", "Under review", BadgeStyler.DEADLINE_SOON));
    }

    public static List<ApplicationItem> getApplications(int tab) {
        List<ApplicationItem> result = new ArrayList<>();
        for (ApplicationItem item : APPLICATIONS) {
            if (item.tab == tab) result.add(item);
        }
        return result;
    }

    /** An opportunity is saved when it appears in the Saved tab. */
    public static boolean isSaved(String opportunityId) {
        return findApplication(opportunityId, ApplicationItem.TAB_SAVED) != null;
    }

    /** Adds or removes the opportunity from the Saved tab. Returns the new saved state. */
    public static boolean toggleSaved(String opportunityId) {
        ApplicationItem existing = findApplication(opportunityId, ApplicationItem.TAB_SAVED);
        if (existing != null) {
            APPLICATIONS.remove(existing);
            return false;
        }
        Opportunity o = find(opportunityId);
        if (o == null) return false;
        APPLICATIONS.add(firstIndexAfterTab(ApplicationItem.TAB_SAVED),
                new ApplicationItem(ApplicationItem.TAB_SAVED, o.id, o.initials, o.logoColor,
                        o.title, o.provider, 0, o.documentNames.length,
                        "Due " + o.dueDate, "Saved", BadgeStyler.NEUTRAL));
        return true;
    }

    /** Moves the opportunity into the In Progress tab. */
    public static int startApplication(String opportunityId) {
        for (ApplicationItem item : APPLICATIONS) {
            if (item.tab != ApplicationItem.TAB_SAVED && opportunityId.equals(item.opportunityId)) {
                return START_ALREADY;
            }
        }
        Opportunity o = find(opportunityId);
        if (o == null) return START_ALREADY;
        for (Iterator<ApplicationItem> it = APPLICATIONS.iterator(); it.hasNext(); ) {
            ApplicationItem item = it.next();
            if (item.tab == ApplicationItem.TAB_SAVED && opportunityId.equals(item.opportunityId)) {
                it.remove();
            }
        }
        boolean hasCountdown = o.deadlineVariant == BadgeStyler.DEADLINE_URGENT
                || o.deadlineVariant == BadgeStyler.DEADLINE_SOON;
        APPLICATIONS.add(firstIndexAfterTab(ApplicationItem.TAB_IN_PROGRESS),
                new ApplicationItem(ApplicationItem.TAB_IN_PROGRESS, o.id, o.initials, o.logoColor,
                        o.title, o.provider, o.documentsReadyCount(), o.documentNames.length,
                        "Due " + o.dueDate,
                        hasCountdown ? o.deadlineLabel : "In progress",
                        hasCountdown ? o.deadlineVariant : BadgeStyler.TYPE));
        return START_OK;
    }

    private static ApplicationItem findApplication(String opportunityId, int tab) {
        if (opportunityId == null) return null;
        for (ApplicationItem item : APPLICATIONS) {
            if (item.tab == tab && opportunityId.equals(item.opportunityId)) return item;
        }
        return null;
    }

    /** Keeps the list grouped by tab so new items land at the end of their own tab. */
    private static int firstIndexAfterTab(int tab) {
        int index = 0;
        for (int i = 0; i < APPLICATIONS.size(); i++) {
            if (APPLICATIONS.get(i).tab <= tab) index = i + 1;
        }
        return index;
    }

    // ---------------------------------------------------------------- profile documents

    private static void buildDocuments() {
        DOCUMENTS.add(new DocumentItem("Birth Certificate", "Verified", BadgeStyler.POSITIVE,
                R.drawable.ic_circle_check, R.color.accent_strong,
                DocumentItem.ACTION_VIEW, "View", true));
        DOCUMENTS.add(new DocumentItem("Affidavit of Guardianship", "Needs Revision", BadgeStyler.DANGER,
                R.drawable.ic_circle_alert, R.color.danger_text,
                DocumentItem.ACTION_RESUBMIT, "Resubmit", false));
        DOCUMENTS.add(new DocumentItem("Certificate of Indigency", "Not Submitted", BadgeStyler.NEUTRAL,
                R.drawable.ic_circle_minus, R.color.text_muted,
                DocumentItem.ACTION_UPLOAD, "Upload", false));
        DOCUMENTS.add(new DocumentItem("Proof of Enrollment", "Verified", BadgeStyler.POSITIVE,
                R.drawable.ic_circle_check, R.color.accent_strong,
                DocumentItem.ACTION_VIEW, "View", true));
        DOCUMENTS.add(new DocumentItem("Valid Student ID", "Pending Review", BadgeStyler.DEADLINE_SOON,
                R.drawable.ic_clock, R.color.warning_text,
                DocumentItem.ACTION_VIEW, "View", false));
    }

    public static List<DocumentItem> getDocuments() {
        return new ArrayList<>(DOCUMENTS);
    }
}
