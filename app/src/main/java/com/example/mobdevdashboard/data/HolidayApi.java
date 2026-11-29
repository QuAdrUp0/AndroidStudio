package com.example.mobdevdashboard.data;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/*
 * =====================================================================================
 *  LAB ACTIVITY 6: API INTEGRATION — Philippine public holidays (Nager.Date API)
 * =====================================================================================
 *
 *  FEATURE
 *  The Opportunity Details screen shows "Holidays before the deadline": the Philippine
 *  public holidays that fall before a scholarship's deadline. Government offices (CHED,
 *  DOST, OWWA, embassies) are closed on those days, and several programs need paper
 *  documents delivered in person, so students can plan their submission days around them.
 *
 *  API USED
 *  Nager.Date public holiday API: https://date.nager.at
 *  Free, no account, no payment and no credit card.
 *
 *  API KEY
 *  None. Nager.Date is a keyless API, so no key is sent in the URL, header or body.
 *  (API_KEY below is intentionally empty to show that in code as well.)
 *
 *  ENDPOINT AND REQUEST
 *    Method:  GET
 *    URL:     https://date.nager.at/api/v3/NextPublicHolidays/PH
 *             "PH" is the ISO country code for the Philippines. This endpoint returns
 *             every public holiday in the next 365 days, so one call covers all deadlines.
 *    Headers: Accept: application/json
 *
 *  RESPONSE (HTTP 200, a JSON array, one object per holiday)
 *    [
 *      { "date": "2026-12-30", "localName": "Araw ni Rizal", "name": "Rizal Day",
 *        "countryCode": "PH", "global": true, "types": ["Public"], ... },
 *      ...
 *    ]
 *
 *  INTEGRATION PROCESS, STEP BY STEP
 *    1. AndroidManifest.xml declares android.permission.INTERNET, without which Android
 *       blocks every network call.
 *    2. OpportunityDetailsActivity calls HolidayApi.fetch(callback) when the screen opens
 *       (and again when the student taps Retry).
 *    3. fetch() runs the request on a background thread (an ExecutorService). Android
 *       throws NetworkOnMainThreadException if networking runs on the UI thread, and a
 *       slow network would freeze the screen.
 *    4. download() opens an HttpsURLConnection with 10-second connect and read timeouts,
 *       sends the GET, and checks that the status code is 200.
 *    5. The response body is read as UTF-8 text.
 *    6. parse() turns the text into a JSONArray (org.json, built into Android) and copies
 *       each object's "date", "name" and "localName" into a Holiday.
 *    7. The result is posted back to the main thread with a Handler, because only the
 *       main thread may touch views.
 *    8. OpportunityDetailsActivity keeps the holidays on or before the program's deadline
 *       (deadlineBound() turns "Feb 2027" into "2027-02-28") and lists them in the card.
 *
 *  ERROR HANDLING (the app never crashes on a bad network)
 *    - No connection / timeout -> IOException      -> onError -> message + Retry + Toast
 *    - HTTP status other than 200                  -> onError -> message + Retry + Toast
 *    - Body that is not valid JSON                 -> onError -> message + Retry + Toast
 *    - Valid but empty list                        -> "No public holidays before this deadline."
 *
 *  CACHING
 *    A successful result is kept in memory for the rest of the app session, so opening
 *    several scholarships costs only one network call.
 * =====================================================================================
 */
public final class HolidayApi {

    /** The endpoint: next 365 days of public holidays for the Philippines. */
    static final String ENDPOINT = "https://date.nager.at/api/v3/NextPublicHolidays/PH";

    /** API key: none. Nager.Date is free and keyless, so nothing is sent with the request. */
    static final String API_KEY = "";

    private static final int TIMEOUT_MS = 10_000;

    /** One background thread for network work; results come back on the main thread. */
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    // shortcut: session cache only; refetch on next launch (holidays change once a year).
    private static List<Holiday> cache;

    private HolidayApi() {
    }

    /** One public holiday from the API. */
    public static final class Holiday {
        /** ISO date, e.g. "2026-12-30". Kept as text so it compares and sorts as a string. */
        public final String date;
        /** English name, e.g. "Rizal Day". */
        public final String name;
        /** Filipino name, e.g. "Araw ni Rizal". */
        public final String localName;

        Holiday(String date, String name, String localName) {
            this.date = date;
            this.name = name;
            this.localName = localName;
        }
    }

    /** Results are delivered on the main thread, so the callback may update views directly. */
    public interface Callback {
        void onSuccess(List<Holiday> holidays);

        void onError(String reason);
    }

    /** Step 2-3, 7: fetch the holidays off the main thread, then hand the result back. */
    public static void fetch(Callback callback) {
        if (cache != null) {
            callback.onSuccess(cache);
            return;
        }
        Handler main = new Handler(Looper.getMainLooper()); // views may only change on this thread
        EXECUTOR.execute(() -> {
            try {
                List<Holiday> holidays = parse(download());
                main.post(() -> {
                    cache = holidays;
                    callback.onSuccess(holidays);
                });
            } catch (IOException | JSONException e) {
                main.post(() -> callback.onError(e.getClass().getSimpleName() + ": " + e.getMessage()));
            }
        });
    }

    /** Steps 4-5: HTTPS GET with timeouts; returns the body, or throws on any failure. */
    private static String download() throws IOException {
        // No API key is appended: Nager.Date needs none (API_KEY is empty).
        HttpURLConnection connection = (HttpURLConnection) new URL(ENDPOINT).openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("Accept", "application/json");
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        try {
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP " + status);
            }
            try (InputStream in = connection.getInputStream();
                 BufferedReader reader = new BufferedReader(
                         new InputStreamReader(in, StandardCharsets.UTF_8))) {
                StringBuilder body = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) body.append(line);
                return body.toString();
            }
        } finally {
            connection.disconnect();
        }
    }

    /** Step 6: JSON array text -> list of holidays, sorted by date. */
    static List<Holiday> parse(String json) throws JSONException {
        JSONArray array = new JSONArray(json);
        List<Holiday> holidays = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject item = array.getJSONObject(i);
            holidays.add(new Holiday(item.getString("date"), item.getString("name"),
                    item.optString("localName", "")));
        }
        Collections.sort(holidays, (a, b) -> a.date.compareTo(b.date));
        return holidays;
    }

    /** Step 8: the holidays on or before a deadline; all of them when the deadline is open. */
    public static List<Holiday> beforeDeadline(List<Holiday> holidays, String dueDate) {
        String bound = deadlineBound(dueDate);
        if (bound == null) return holidays;
        List<Holiday> result = new ArrayList<>();
        for (Holiday h : holidays) {
            if (h.date.compareTo(bound) <= 0) result.add(h);
        }
        return result;
    }

    /**
     * The last day a deadline covers, as "yyyy-MM-dd": "Nov 27, 2026" -> "2026-11-27",
     * "Feb 2027" -> "2027-02-28" (an expected month runs to its last day).
     * Null for open deadlines such as "Rolling" or "Varies".
     */
    public static String deadlineBound(String dueDate) {
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        try {
            return iso.format(new SimpleDateFormat("MMM d, yyyy", Locale.US).parse(dueDate));
        } catch (ParseException notAFullDate) {
            try {
                Calendar month = Calendar.getInstance();
                month.setTime(new SimpleDateFormat("MMM yyyy", Locale.US).parse(dueDate));
                month.set(Calendar.DAY_OF_MONTH, month.getActualMaximum(Calendar.DAY_OF_MONTH));
                return iso.format(month.getTime());
            } catch (ParseException notAMonth) {
                return null;
            }
        }
    }
}
