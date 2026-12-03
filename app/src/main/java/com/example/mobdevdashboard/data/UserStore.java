package com.example.mobdevdashboard.data;

import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

/*
 * Firebase: each account's progress lives in Cloud Firestore at users/{uid}.
 *
 *  - Authentication (FirebaseAuth) identifies the student; uid is the document id.
 *  - The document is SampleData.toMap(): name, survey answers, tracked applications,
 *    checklist ticks and uploaded profile documents.
 *  - load() reads it after login and rebuilds SampleData with fromMap().
 *  - Every change in SampleData calls onChange -> save(), which writes the whole document.
 *    It is a few KB, and Firestore's offline cache queues writes made without a connection
 *    and sends them when the phone is back online.
 *  - Security rules in the Firebase console let a user read and write only their own document.
 */
public final class UserStore {

    private static final String USERS = "users";

    private UserStore() {
    }

    /** Result of a Firebase call, delivered on the main thread. */
    public interface Callback {
        void onDone(@Nullable String error);
    }

    @Nullable
    public static FirebaseUser currentUser() {
        return FirebaseAuth.getInstance().getCurrentUser();
    }

    /** After login: read users/{uid}, rebuild the app state, and start saving changes. */
    public static void load(FirebaseUser user, Callback callback) {
        FirebaseFirestore.getInstance().collection(USERS).document(user.getUid()).get()
                .addOnSuccessListener(snapshot -> {
                    SampleData.fromMap(snapshot.exists() ? snapshot.getData() : null);
                    if (SampleData.userName == null) SampleData.userName = fallbackName(user);
                    SampleData.onChange = UserStore::save;
                    callback.onDone(null);
                })
                .addOnFailureListener(e -> callback.onDone(e.getMessage()));
    }

    /** After sign-up: a fresh account with its name, saved right away. */
    public static void create(FirebaseUser user, String name) {
        SampleData.reset();
        SampleData.userName = name;
        SampleData.onChange = UserStore::save;
        save();
    }

    /** Writes the whole state to users/{uid}; offline writes are queued by Firestore. */
    public static void save() {
        FirebaseUser user = currentUser();
        if (user == null) return;
        FirebaseFirestore.getInstance().collection(USERS).document(user.getUid())
                .set(SampleData.toMap());
    }

    /** Log Out: stop saving, sign out, and clear local state (the cloud copy stays). */
    public static void signOut() {
        SampleData.onChange = null;
        FirebaseAuth.getInstance().signOut();
        SampleData.reset();
    }

    /** Delete Account: remove users/{uid}, then the Firebase account itself. */
    public static void deleteAccount(Callback callback) {
        FirebaseUser user = currentUser();
        if (user == null) {
            callback.onDone(null);
            return;
        }
        SampleData.onChange = null; // nothing may re-create the document while it is deleted
        FirebaseFirestore.getInstance().collection(USERS).document(user.getUid()).delete()
                .continueWithTask(task -> user.delete())
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        // The account survived (e.g. Firebase wants a recent login):
                        // put the document back from memory so no progress is lost.
                        SampleData.onChange = UserStore::save;
                        save();
                    }
                    callback.onDone(task.isSuccessful() || task.getException() == null
                            ? null : task.getException().getMessage());
                });
    }

    /** "maria.santos@gmail.com" -> "maria.santos" when an account has no name. */
    private static String fallbackName(FirebaseUser user) {
        if (user.getDisplayName() != null && !user.getDisplayName().isEmpty()) {
            return user.getDisplayName();
        }
        String email = user.getEmail() == null ? "" : user.getEmail();
        int at = email.indexOf('@');
        return at > 0 ? email.substring(0, at) : email;
    }
}
