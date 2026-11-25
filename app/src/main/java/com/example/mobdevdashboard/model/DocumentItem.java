package com.example.mobdevdashboard.model;

/** A profile document requirement. */
public class DocumentItem {

    public static final int ACTION_VIEW = 0;
    public static final int ACTION_RESUBMIT = 1;
    public static final int ACTION_UPLOAD = 2;

    public final String name;
    public final String statusLabel;
    public final int statusVariant;
    public final int iconRes;
    public final int iconColorRes;
    public final int action;
    public final String actionLabel;
    public final boolean verified;

    public DocumentItem(String name, String statusLabel, int statusVariant, int iconRes,
                        int iconColorRes, int action, String actionLabel, boolean verified) {
        this.name = name;
        this.statusLabel = statusLabel;
        this.statusVariant = statusVariant;
        this.iconRes = iconRes;
        this.iconColorRes = iconColorRes;
        this.action = action;
        this.actionLabel = actionLabel;
        this.verified = verified;
    }
}
