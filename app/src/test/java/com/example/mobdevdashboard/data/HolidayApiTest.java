package com.example.mobdevdashboard.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

/** The deadline filter behind the holidays card (the HTTP call itself was checked with curl). */
public class HolidayApiTest {

    @Test
    public void deadlineBoundHandlesEveryDueDateFormat() {
        assertEquals("2026-11-27", HolidayApi.deadlineBound("Nov 27, 2026"));
        assertEquals("an expected month runs to its last day", "2027-02-28",
                HolidayApi.deadlineBound("Feb 2027"));
        assertEquals("2027-09-30", HolidayApi.deadlineBound("Sep 2027"));
        assertNull(HolidayApi.deadlineBound("Rolling"));
        assertNull(HolidayApi.deadlineBound("Varies"));
    }

    @Test
    public void beforeDeadlineKeepsHolidaysUpToTheBound() {
        List<HolidayApi.Holiday> all = Arrays.asList(
                new HolidayApi.Holiday("2026-12-30", "Rizal Day", "Araw ni Rizal"),
                new HolidayApi.Holiday("2027-02-28", "Last day", ""),
                new HolidayApi.Holiday("2027-03-25", "Maundy Thursday", "Huwebes Santo"));
        assertEquals(2, HolidayApi.beforeDeadline(all, "Feb 2027").size());
        assertEquals(3, HolidayApi.beforeDeadline(all, "Varies").size());
    }
}
