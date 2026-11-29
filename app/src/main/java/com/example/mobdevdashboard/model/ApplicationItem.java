package com.example.mobdevdashboard.model;

/** One card on the My Applications screen. */
public class ApplicationItem {

    public static final int TAB_SAVED = 0;
    public static final int TAB_IN_PROGRESS = 1;
    public static final int TAB_SUBMITTED = 2;
    public static final int TAB_AWARDED = 3;

    public final int tab;
    public final String opportunityId;
    public final String initials;
    public final int logoColor;
    public final String title;
    public final String provider;
    /** Not final: it changes as the user ticks documents on an In Progress application. */
    public int docsReady;
    public final int docsTotal;
    public final String dateLine;
    public final String statusLabel;
    public final int statusVariant;

    public ApplicationItem(int tab, String opportunityId, String initials, int logoColor,
                           String title, String provider, int docsReady, int docsTotal,
                           String dateLine, String statusLabel, int statusVariant) {
        this.tab = tab;
        this.opportunityId = opportunityId;
        this.initials = initials;
        this.logoColor = logoColor;
        this.title = title;
        this.provider = provider;
        this.docsReady = docsReady;
        this.docsTotal = docsTotal;
        this.dateLine = dateLine;
        this.statusLabel = statusLabel;
        this.statusVariant = statusVariant;
    }

    public int percent() {
        return docsTotal == 0 ? 0 : Math.round(docsReady * 100f / docsTotal);
    }
}
