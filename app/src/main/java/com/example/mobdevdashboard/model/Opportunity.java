package com.example.mobdevdashboard.model;

import java.util.Arrays;
import java.util.List;

/** A scholarship, grant or internship shown on the dashboard and details screen. */
public class Opportunity {

    /** Eligibility verdicts for the sample student, best first (filter() sorts by this). */
    public static final int ELIGIBLE = 0;
    public static final int CHECK = 1;
    public static final int NOT_ELIGIBLE = 2;

    /** Stacking rules: what this program can't be held together with. */
    public static final int EXCL_NONE = 0;
    /** No other Philippine national-government scholarship or aid. */
    public static final int EXCL_GOV = 1;
    /** No other scholarship or financial aid at all. */
    public static final int EXCL_ANY = 2;
    /** No other full scholarship. */
    public static final int EXCL_FULL = 3;

    public final String id;
    public final String initials;
    public final int logoColor;
    public final String title;
    public final String provider;
    /** Longer provider name used on the details screen. */
    public String providerFull;
    public final String type;
    /** Amount as shown on cards, e.g. "₱60,000 / year". */
    public final String amount;
    /** Overline label for the amount metric box, e.g. "Per year". */
    public final String metricLabel;
    /** Value for the amount metric box, e.g. "₱60,000". */
    public final String metricValue;
    /** Not final: background survey answers can change it (see SampleData.applyBackground). */
    public int match;
    public final String deadlineLabel;
    public final int deadlineVariant;
    /** Full due date ("Dec 15, 2026"), an expected month ("Feb 2027") or "Varies". */
    public final String dueDate;
    public final List<String> categories;

    /** A Philippine national-government program (CHED, DOST, OWWA, Landbank...). */
    public boolean government;
    /** Covers full tuition or full funding (matters for EXCL_FULL). */
    public boolean fullScholarship;
    public int exclusivity = EXCL_NONE;
    public int eligibility;
    /** One line explaining the verdict, shown on the details screen. */
    public String eligibilityNote;
    public String about;
    /** Provider pages; null when no official page is known. */
    public String registerUrl;
    public String detailsUrl;
    /** Estimated application window from the CSV; null when unknown. */
    public String applicationPeriod;
    public String[] requirements;
    /** Null when the program publishes no essay prompt. */
    public String essayPrompt;
    public String[] benefits;
    public String[] documentNames;
    public boolean[] documentReady;
    public String[] steps;

    public Opportunity(String id, String initials, int logoColor, String title, String provider,
                       String type, String amount, String metricLabel, String metricValue,
                       int match, String deadlineLabel, int deadlineVariant, String dueDate,
                       String... categories) {
        this.id = id;
        this.initials = initials;
        this.logoColor = logoColor;
        this.title = title;
        this.provider = provider;
        this.providerFull = provider;
        this.type = type;
        this.amount = amount;
        this.metricLabel = metricLabel;
        this.metricValue = metricValue;
        this.match = match;
        this.deadlineLabel = deadlineLabel;
        this.deadlineVariant = deadlineVariant;
        this.dueDate = dueDate;
        this.categories = Arrays.asList(categories);
    }

    /** "Dec 15" from "Dec 15, 2026". */
    public String dueDay() {
        int comma = dueDate.indexOf(',');
        return comma > 0 ? dueDate.substring(0, comma) : dueDate;
    }

    /** "2026" from "Dec 15, 2026"; empty for an expected window like "Feb 2027". */
    public String dueYear() {
        int comma = dueDate.indexOf(',');
        return comma > 0 ? dueDate.substring(comma + 1).trim() : "";
    }

    /** True when the two programs can't be held at the same time, under either one's rule. */
    public boolean conflictsWith(Opportunity other) {
        return excludes(this, other) || excludes(other, this);
    }

    private static boolean excludes(Opportunity a, Opportunity b) {
        switch (a.exclusivity) {
            case EXCL_ANY:
                return true;
            case EXCL_GOV:
                return b.government;
            case EXCL_FULL:
                return b.fullScholarship;
            default:
                return false;
        }
    }

    public int documentsReadyCount() {
        int count = 0;
        for (boolean ready : documentReady) {
            if (ready) count++;
        }
        return count;
    }
}
