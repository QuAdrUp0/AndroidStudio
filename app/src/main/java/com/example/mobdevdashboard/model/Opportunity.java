package com.example.mobdevdashboard.model;

import java.util.Arrays;
import java.util.List;

/** A scholarship, grant or internship shown on the dashboard and details screen. */
public class Opportunity {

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
    public final int match;
    public final String deadlineLabel;
    public final int deadlineVariant;
    /** Full due date, e.g. "Dec 15, 2026". */
    public final String dueDate;
    public final List<String> categories;

    public String about;
    public String[] requirements;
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

    /** "2026" from "Dec 15, 2026". */
    public String dueYear() {
        int comma = dueDate.indexOf(',');
        return comma > 0 ? dueDate.substring(comma + 1).trim() : "";
    }

    public int documentsReadyCount() {
        int count = 0;
        for (boolean ready : documentReady) {
            if (ready) count++;
        }
        return count;
    }
}
