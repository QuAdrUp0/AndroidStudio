package com.example.mobdevdashboard.data;

import com.example.mobdevdashboard.R;
import com.example.mobdevdashboard.model.ApplicationItem;
import com.example.mobdevdashboard.model.DocumentItem;
import com.example.mobdevdashboard.model.Opportunity;
import com.example.mobdevdashboard.util.BadgeStyler;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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

    /** Every program, sorted by next deadline (soonest first). */
    private static final List<Opportunity> OPPORTUNITIES = new ArrayList<>();
    /** Starts empty: the demo account has not saved or applied to anything yet. */
    private static final List<ApplicationItem> APPLICATIONS = new ArrayList<>();
    private static final List<DocumentItem> DOCUMENTS = new ArrayList<>();

    /** True once the user taps "Mark all as read" in the notifications panel. */
    public static boolean notificationsRead = false;

    /** Background survey groups, in survey order (indexes into {@link #background}). */
    public static final int BG_INDIGENOUS = 0;
    public static final int BG_PWD = 1;
    public static final int BG_SOLO_PARENT = 2;
    public static final int BG_4PS = 3;
    public static final int BG_FARMER_FISHER = 4;
    public static final int BG_OFW = 5;
    public static final int BG_COUNT = 6;

    /** The student's survey answers. Read-only outside this class; change them with setBackground. */
    public static final boolean[] background = new boolean[BG_COUNT];
    /** False until the survey is answered; skipping leaves it false. */
    public static boolean surveyAnswered = false;

    /** Course groups, in course-survey order (values of {@link #course}). */
    public static final int COURSE_UNKNOWN = -1;
    public static final int COURSE_COMPUTING = 0;
    public static final int COURSE_ENGINEERING = 1;
    public static final int COURSE_SCIENCE = 2;
    public static final int COURSE_HEALTH = 3;
    public static final int COURSE_AGRICULTURE = 4;
    public static final int COURSE_BUSINESS = 5;
    public static final int COURSE_ARCHITECTURE = 6;
    public static final int COURSE_EDUCATION = 7;
    public static final int COURSE_COMMUNICATION = 8;
    public static final int COURSE_HUMANITIES = 9;
    public static final int COURSE_OTHER = 10;
    public static final int COURSE_COUNT = 11;

    /** The student's course group; COURSE_UNKNOWN until the course survey is answered. */
    public static int course = COURSE_UNKNOWN;

    static {
        Programs.addAll(OPPORTUNITIES);
        buildDocuments();
        applyCourse();
    }

    private SampleData() {
    }

    /** Display name of the signed-in account; null falls back to the sample name. */
    public static String userName;

    /** Called after every change the student makes; UserStore saves to Firestore from it. */
    public static Runnable onChange;
    /** True while fromMap rebuilds state, so a restore doesn't write itself back. */
    private static boolean restoring;

    private static void changed() {
        if (onChange != null && !restoring) onChange.run();
    }

    /** Back to a brand-new account: undoes everything the user can change at runtime. */
    public static void reset() {
        userName = null;
        APPLICATIONS.clear();
        notificationsRead = false;
        for (Opportunity o : OPPORTUNITIES) Arrays.fill(o.documentReady, false);
        DOCUMENTS.clear();
        buildDocuments();
        Arrays.fill(background, false);
        surveyAnswered = false;
        applyBackground();
        course = COURSE_UNKNOWN;
        applyCourse();
    }

    // ---------------------------------------------------------------- background survey

    public static void setBackground(boolean[] answers) {
        System.arraycopy(answers, 0, background, 0, BG_COUNT);
        surveyAnswered = true;
        applyBackground();
        changed();
    }

    // ---------------------------------------------------------------- course survey

    public static boolean courseKnown() {
        return course >= 0 && course < COURSE_COUNT;
    }

    public static void setCourse(int group) {
        course = group >= 0 && group < COURSE_COUNT ? group : COURSE_UNKNOWN;
        applyCourse();
        changed();
    }

    public static void markNotificationsRead() {
        notificationsRead = true;
        changed();
    }

    // ---------------------------------------------------------------- Firestore document

    /**
     * Everything the student can change, as a Firestore-ready map (users/{uid}).
     * Only state is stored; titles, verdicts and progress are rebuilt from it on load.
     */
    public static Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("name", userName);
        map.put("surveyAnswered", surveyAnswered);
        List<Boolean> bg = new ArrayList<>();
        for (boolean b : background) bg.add(b);
        map.put("background", bg);
        map.put("course", (long) course);
        map.put("notificationsRead", notificationsRead);

        List<Map<String, Object>> apps = new ArrayList<>();
        for (ApplicationItem item : APPLICATIONS) {
            Map<String, Object> app = new HashMap<>();
            app.put("id", item.opportunityId);
            app.put("tab", (long) item.tab);
            app.put("dateLine", item.dateLine);
            apps.add(app);
        }
        map.put("applications", apps);

        Map<String, Object> ready = new HashMap<>();
        for (Opportunity o : OPPORTUNITIES) {
            if (o.documentsReadyCount() == 0) continue;
            List<Boolean> ticks = new ArrayList<>();
            for (boolean b : o.documentReady) ticks.add(b);
            ready.put(o.id, ticks);
        }
        map.put("documentReady", ready);

        List<Long> submittedDocs = new ArrayList<>();
        for (int i = 0; i < DOCUMENTS.size(); i++) {
            if (DOCUMENTS.get(i).action == DocumentItem.ACTION_VIEW) submittedDocs.add((long) i);
        }
        map.put("submittedDocs", submittedDocs);
        return map;
    }

    /** Rebuilds the state saved by toMap (a missing or partial map means a fresh account). */
    @SuppressWarnings("unchecked")
    public static void fromMap(Map<String, Object> map) {
        reset();
        if (map == null) return;
        restoring = true;
        try {
            userName = (String) map.get("name");
            notificationsRead = Boolean.TRUE.equals(map.get("notificationsRead"));

            // Ticks first, so restored cards count their ready documents.
            Object ready = map.get("documentReady");
            if (ready instanceof Map) {
                for (Map.Entry<String, Object> e : ((Map<String, Object>) ready).entrySet()) {
                    Opportunity o = find(e.getKey());
                    if (o == null || !(e.getValue() instanceof List)) continue;
                    List<Object> ticks = (List<Object>) e.getValue();
                    for (int i = 0; i < ticks.size() && i < o.documentReady.length; i++) {
                        o.documentReady[i] = Boolean.TRUE.equals(ticks.get(i));
                    }
                }
            }

            Object apps = map.get("applications");
            if (apps instanceof List) {
                for (Object a : (List<Object>) apps) {
                    if (!(a instanceof Map)) continue;
                    Map<String, Object> app = (Map<String, Object>) a;
                    Opportunity o = find((String) app.get("id"));
                    if (o == null || !(app.get("tab") instanceof Number)) continue;
                    int tab = ((Number) app.get("tab")).intValue();
                    if (tab == ApplicationItem.TAB_SAVED) {
                        toggleSaved(o.id);
                    } else if (tab == ApplicationItem.TAB_IN_PROGRESS) {
                        startApplication(o.id);
                    } else if (tab == ApplicationItem.TAB_SUBMITTED) {
                        addApplication(tab, o, (String) app.get("dateLine"), "Submitted",
                                BadgeStyler.TYPE);
                    }
                }
            }

            Object docs = map.get("submittedDocs");
            if (docs instanceof List) {
                for (Object index : (List<Object>) docs) {
                    int i = index instanceof Number ? ((Number) index).intValue() : -1;
                    if (i >= 0 && i < DOCUMENTS.size()) markDocumentSubmitted(i);
                }
            }

            if (Boolean.TRUE.equals(map.get("surveyAnswered")) && map.get("background") instanceof List) {
                List<Object> bg = (List<Object>) map.get("background");
                boolean[] answers = new boolean[BG_COUNT];
                for (int i = 0; i < bg.size() && i < BG_COUNT; i++) {
                    answers[i] = Boolean.TRUE.equals(bg.get(i));
                }
                setBackground(answers);
            }

            if (map.get("course") instanceof Number) setCourse(((Number) map.get("course")).intValue());
        } finally {
            restoring = false;
        }
    }

    /**
     * Re-scores the programs the survey can decide. Indigenous, PWD, solo parent and
     * farmer/fisher answers change nothing yet: every matching program in the directory is
     * for freshmen (already ruled out by year level), and none targets solo parents.
     */
    private static void applyBackground() {
        Opportunity owwa = find("owwa");
        if (background[BG_OFW]) {
            setVerdict(owwa, Opportunity.ELIGIBLE, 90, "Your OFW family background fits. Check"
                    + " that your parent's OWWA membership is active; EDSP Category 2 covers 2nd"
                    + " to 5th year.");
        } else if (surveyAnswered) {
            setVerdict(owwa, Opportunity.NOT_ELIGIBLE, 20,
                    "For dependents of active OWWA-member OFWs.");
        } else {
            setVerdict(owwa, Opportunity.CHECK, Programs.OWWA_MATCH, Programs.OWWA_NOTE);
        }

        Opportunity tes = find("tes");
        if (background[BG_4PS]) {
            setVerdict(tes, Opportunity.ELIGIBLE, 88,
                    "4Ps households get TES priority. Confirm your school is eligible.");
        } else {
            setVerdict(tes, Opportunity.CHECK, Programs.TES_MATCH, Programs.TES_NOTE);
        }
    }

    /**
     * Re-scores the programs that depend on the course. Every other program is decided by
     * year level or graduate status, so the course doesn't change it.
     */
    private static void applyCourse() {
        boolean stem = course == COURSE_COMPUTING || course == COURSE_ENGINEERING
                || course == COURSE_SCIENCE;
        boolean unknown = !courseKnown();

        Opportunity gbf = find("gbf");
        if (stem) {
            setVerdict(gbf, Opportunity.ELIGIBLE, 92, "You are a current college student in a STEM"
                    + " course. Confirm yours is on this year's course list.");
        } else if (unknown) {
            setVerdict(gbf, Opportunity.CHECK, 70, "Check: for selected STEM courses. Tell us your"
                    + " course to confirm.");
        } else if (course == COURSE_HEALTH || course == COURSE_AGRICULTURE) {
            setVerdict(gbf, Opportunity.CHECK, 60, "Check: GBF funds selected STEM degrees. Confirm"
                    + " your course is on this year's list.");
        } else if (course == COURSE_EDUCATION) {
            setVerdict(gbf, Opportunity.CHECK, 55, "Check: GBF's TeachSTEM track supports future"
                    + " STEM teachers.");
        } else {
            setVerdict(gbf, Opportunity.NOT_ELIGIBLE, 15, "For selected STEM courses.");
        }

        Opportunity megaworld = find("megaworld");
        if (course == COURSE_BUSINESS || course == COURSE_ARCHITECTURE) {
            setVerdict(megaworld, Opportunity.CHECK, 60, "Check: you must live near a Megaworld"
                    + " township, with family income of ₱400,000 or less, at a partner school.");
        } else if (unknown) {
            setVerdict(megaworld, Opportunity.CHECK, 40, "Check: for business, accountancy,"
                    + " architecture and related courses.");
        } else {
            setVerdict(megaworld, Opportunity.NOT_ELIGIBLE, 28, "For business, accountancy,"
                    + " architecture and related courses.");
        }

        Opportunity inquirer = find("inquirer");
        if (course == COURSE_COMMUNICATION) {
            setVerdict(inquirer, Opportunity.CHECK, 55, "Check: for high-achieving students with"
                    + " financial need who are committed to a media career.");
        } else if (unknown) {
            setVerdict(inquirer, Opportunity.CHECK, 30, "Check: for students pursuing a career in"
                    + " media.");
        } else {
            setVerdict(inquirer, Opportunity.NOT_ELIGIBLE, 20, "For students pursuing a career in"
                    + " media.");
        }
    }

    private static void setVerdict(Opportunity o, int eligibility, int match, String note) {
        o.eligibility = eligibility;
        o.match = match;
        o.eligibilityNote = note;
    }

    // ---------------------------------------------------------------- opportunities

    public static List<Opportunity> getOpportunities() {
        return new ArrayList<>(OPPORTUNITIES);
    }

    /** The "Closing soon" carousel: the 3 soonest programs the student may qualify for. */
    public static List<Opportunity> getFeatured() {
        List<Opportunity> result = new ArrayList<>();
        for (Opportunity o : OPPORTUNITIES) {
            if (o.eligibility != Opportunity.NOT_ELIGIBLE && result.size() < 3) result.add(o);
        }
        return result;
    }

    /** Started applications (In Progress or Submitted) that can't be held together with this one. */
    public static List<Opportunity> conflictsFor(String id) {
        Opportunity target = find(id);
        List<Opportunity> result = new ArrayList<>();
        if (target == null) return result;
        for (Opportunity o : OPPORTUNITIES) {
            if (o != target && stageOf(o.id) != -1 && target.conflictsWith(o)) result.add(o);
        }
        return result;
    }

    /** Programs the student is eligible for or may qualify for. */
    public static int qualifyingCount() {
        int count = 0;
        for (Opportunity o : OPPORTUNITIES) {
            if (o.eligibility != Opportunity.NOT_ELIGIBLE) count++;
        }
        return count;
    }

    public static Opportunity find(String id) {
        if (id == null) return null;
        for (Opportunity o : OPPORTUNITIES) {
            if (o.id.equals(id)) return o;
        }
        return null;
    }

    /**
     * Filters by category chip and by a case-insensitive title/provider search.
     * Best verdict first; ties keep deadline order (List.sort is stable).
     */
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
        result.sort(Comparator.comparingInt(o -> o.eligibility));
        return result;
    }

    // ---------------------------------------------------------------- applications

    public static List<ApplicationItem> getApplications(int tab) {
        List<ApplicationItem> result = new ArrayList<>();
        for (ApplicationItem item : APPLICATIONS) {
            if (item.tab == tab) result.add(item);
        }
        return result;
    }

    /** The most recently started application still In Progress, or null. */
    public static ApplicationItem latestInProgress() {
        List<ApplicationItem> items = getApplications(ApplicationItem.TAB_IN_PROGRESS);
        return items.isEmpty() ? null : items.get(items.size() - 1);
    }

    /** Opportunities with no application started yet (saved ones count). */
    public static int unstartedCount() {
        int count = 0;
        for (Opportunity o : OPPORTUNITIES) {
            if (stageOf(o.id) == -1) count++;
        }
        return count;
    }

    /** Tab of the opportunity's started application (In Progress or Submitted), or -1 if none. */
    public static int stageOf(String opportunityId) {
        for (ApplicationItem item : APPLICATIONS) {
            if (item.tab != ApplicationItem.TAB_SAVED && item.opportunityId.equals(opportunityId)) {
                return item.tab;
            }
        }
        return -1;
    }

    /** True when the opportunity is anywhere in My Applications, so its bookmark shows filled. */
    public static boolean isSaved(String opportunityId) {
        return stageOf(opportunityId) != -1
                || findApplication(opportunityId, ApplicationItem.TAB_SAVED) != null;
    }

    /**
     * Adds or removes the opportunity from the Saved tab and returns whether it is tracked.
     * The bookmark never removes a started application.
     */
    public static boolean toggleSaved(String opportunityId) {
        if (stageOf(opportunityId) != -1) return true;
        ApplicationItem existing = findApplication(opportunityId, ApplicationItem.TAB_SAVED);
        if (existing != null) {
            APPLICATIONS.remove(existing);
            changed();
            return false;
        }
        Opportunity o = find(opportunityId);
        if (o == null) return false;
        addTracked(ApplicationItem.TAB_SAVED, o, "Saved", BadgeStyler.NEUTRAL);
        changed();
        return true;
    }

    /** Moves the opportunity into In Progress. Does nothing once it has started. */
    public static void startApplication(String opportunityId) {
        Opportunity o = find(opportunityId);
        if (o == null || stageOf(opportunityId) != -1) return;
        APPLICATIONS.remove(findApplication(opportunityId, ApplicationItem.TAB_SAVED));
        addTracked(ApplicationItem.TAB_IN_PROGRESS, o, "In Progress", BadgeStyler.TYPE);
        changed();
    }

    /** Saved and In Progress cards show the deadline countdown instead when it is urgent or soon. */
    private static void addTracked(int tab, Opportunity o, String status, int statusVariant) {
        boolean countdown = o.deadlineVariant == BadgeStyler.DEADLINE_URGENT
                || o.deadlineVariant == BadgeStyler.DEADLINE_SOON;
        addApplication(tab, o, "Due " + o.dueDate, countdown ? o.deadlineLabel : status,
                countdown ? o.deadlineVariant : statusVariant);
    }

    /** Ticks a checklist document of an In Progress application and updates its card's progress. */
    public static void setDocumentReady(String opportunityId, int index, boolean ready) {
        Opportunity o = find(opportunityId);
        ApplicationItem item = findApplication(opportunityId, ApplicationItem.TAB_IN_PROGRESS);
        if (o == null || item == null) return;
        o.documentReady[index] = ready;
        item.docsReady = o.documentsReadyCount();
        changed();
    }

    /**
     * Moves an In Progress application into Submitted. Returns false, changing nothing,
     * while any of its documents is still needed.
     */
    public static boolean submitApplication(String opportunityId) {
        Opportunity o = find(opportunityId);
        ApplicationItem item = findApplication(opportunityId, ApplicationItem.TAB_IN_PROGRESS);
        if (o == null || item == null || o.documentsReadyCount() < o.documentNames.length) {
            return false;
        }
        APPLICATIONS.remove(item);
        String today = new SimpleDateFormat("MMM d, yyyy", Locale.US).format(new Date());
        addApplication(ApplicationItem.TAB_SUBMITTED, o, "Submitted " + today, "Submitted",
                BadgeStyler.TYPE);
        changed();
        return true;
    }

    private static void addApplication(int tab, Opportunity o, String dateLine, String status,
                                       int statusVariant) {
        APPLICATIONS.add(firstIndexAfterTab(tab), new ApplicationItem(tab, o.id, o.initials,
                o.logoColor, o.title, o.provider, o.documentsReadyCount(), o.documentNames.length,
                dateLine, status, statusVariant));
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

    /** New account: no document has been uploaded or reviewed yet. */
    private static void buildDocuments() {
        for (String name : new String[]{"Birth Certificate", "Affidavit of Guardianship",
                "Certificate of Indigency", "Proof of Enrollment", "Valid Student ID"}) {
            DOCUMENTS.add(new DocumentItem(name, "Not Submitted", BadgeStyler.NEUTRAL,
                    R.drawable.ic_circle_minus, R.color.text_muted,
                    DocumentItem.ACTION_UPLOAD, "Upload", false));
        }
    }

    /** The user uploaded this profile document: it now waits for review. */
    public static void markDocumentSubmitted(int index) {
        DocumentItem d = DOCUMENTS.get(index);
        DOCUMENTS.set(index, new DocumentItem(d.name, "Pending Review", BadgeStyler.DEADLINE_SOON,
                R.drawable.ic_clock, R.color.warning_text, DocumentItem.ACTION_VIEW, "View", false));
        changed();
    }

    public static List<DocumentItem> getDocuments() {
        return new ArrayList<>(DOCUMENTS);
    }
}
