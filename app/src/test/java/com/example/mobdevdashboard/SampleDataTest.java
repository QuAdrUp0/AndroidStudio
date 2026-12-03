package com.example.mobdevdashboard;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.mobdevdashboard.data.HolidayApi;
import com.example.mobdevdashboard.data.SampleData;
import com.example.mobdevdashboard.model.ApplicationItem;
import com.example.mobdevdashboard.model.Opportunity;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SampleDataTest {

    /** Every directory entry is complete enough for the details screen and the checklist. */
    @Test
    public void programsAreCompleteAndUnique() {
        SampleData.reset();
        SampleData.setCourse(SampleData.COURSE_COMPUTING); // the demo's sample student
        List<Opportunity> all = SampleData.getOpportunities();
        assertEquals(23, all.size());
        Set<String> ids = new HashSet<>();
        for (Opportunity o : all) {
            assertTrue("duplicate id " + o.id, ids.add(o.id));
            assertTrue(o.id, o.documentNames.length > 0);
            assertEquals(o.id, o.documentNames.length, o.documentReady.length);
            assertNotNull(o.id, o.eligibilityNote);
            assertTrue(o.id, o.requirements.length > 0 && o.benefits.length > 0 && o.steps.length > 0);
            if (!o.id.equals("bdb")) { // bdb has no official page
                assertTrue(o.id, o.registerUrl.startsWith("https://") && o.detailsUrl.startsWith("https://"));
            }
            // The 4 programs outside the CSV have no estimated period.
            boolean inCsv = !Arrays.asList("ism", "bdb", "lingap", "asthrdp").contains(o.id);
            assertEquals(o.id, inCsv, o.applicationPeriod != null);
        }
        // Soonest expected deadline first; "Varies" (null bound) last.
        for (int i = 1; i < all.size(); i++) {
            String prev = HolidayApi.deadlineBound(all.get(i - 1).dueDate);
            String cur = HolidayApi.deadlineBound(all.get(i).dueDate);
            assertTrue(all.get(i).id, cur == null || (prev != null && prev.compareTo(cur) <= 0));
        }
        assertEquals(9, SampleData.qualifyingCount());
        assertEquals("eligible programs lead the dashboard list", "gbf",
                SampleData.filter(SampleData.CAT_ALL, "").get(0).id);
        assertEquals("soonest qualifying program leads Closing soon", "gks", SampleData.getFeatured().get(0).id);
    }

    /** What UserStore writes to Firestore restores exactly, and restoring doesn't save itself. */
    @Test
    public void firestoreMapRoundTrips() {
        SampleData.reset();
        SampleData.userName = "Maria Santos";
        SampleData.toggleSaved("sm");
        SampleData.startApplication("tes");
        SampleData.setDocumentReady("tes", 0, true);
        SampleData.setDocumentReady("tes", 2, true);
        SampleData.startApplication("gbf");
        Opportunity gbf = SampleData.find("gbf");
        for (int i = 0; i < gbf.documentNames.length; i++) SampleData.setDocumentReady("gbf", i, true);
        SampleData.submitApplication("gbf");
        boolean[] answers = new boolean[SampleData.BG_COUNT];
        answers[SampleData.BG_OFW] = true;
        SampleData.setBackground(answers);
        SampleData.markDocumentSubmitted(1);
        SampleData.markNotificationsRead();
        SampleData.setCourse(SampleData.COURSE_BUSINESS);
        String submittedLine = SampleData.getApplications(ApplicationItem.TAB_SUBMITTED).get(0).dateLine;

        java.util.Map<String, Object> saved = SampleData.toMap();
        SampleData.reset();
        int[] writes = {0};
        SampleData.onChange = () -> writes[0]++;
        SampleData.fromMap(saved);
        SampleData.onChange = null;

        assertEquals("restoring must not write back to Firestore", 0, writes[0]);
        assertEquals("Maria Santos", SampleData.userName);
        assertTrue(SampleData.isSaved("sm"));
        assertEquals(ApplicationItem.TAB_IN_PROGRESS, SampleData.stageOf("tes"));
        assertEquals(2, SampleData.getApplications(ApplicationItem.TAB_IN_PROGRESS).get(0).docsReady);
        assertEquals(ApplicationItem.TAB_SUBMITTED, SampleData.stageOf("gbf"));
        assertEquals(submittedLine, SampleData.getApplications(ApplicationItem.TAB_SUBMITTED).get(0).dateLine);
        assertTrue(SampleData.surveyAnswered);
        assertEquals(Opportunity.ELIGIBLE, SampleData.find("owwa").eligibility);
        assertEquals("Pending Review", SampleData.getDocuments().get(1).statusLabel);
        assertTrue(SampleData.notificationsRead);
        assertEquals(SampleData.COURSE_BUSINESS, SampleData.course);
        assertEquals(Opportunity.CHECK, SampleData.find("megaworld").eligibility);

        SampleData.fromMap(null);
        assertFalse(SampleData.courseKnown());
        assertNull(SampleData.userName);
        assertEquals(0, SampleData.getApplications(ApplicationItem.TAB_SAVED).size());
    }

    /** Government programs exclude each other; Landbank excludes all; Metrobank excludes full ones. */
    @Test
    public void conflictsAreDetected() {
        SampleData.reset();
        SampleData.toggleSaved("cmsp");
        assertTrue("saving alone creates no conflict", SampleData.conflictsFor("dost").isEmpty());

        SampleData.startApplication("cmsp");
        assertEquals(1, SampleData.conflictsFor("dost").size());
        assertEquals("cmsp", SampleData.conflictsFor("dost").get(0).id);
        assertTrue("GBF stacks with CHED", SampleData.conflictsFor("gbf").isEmpty());

        SampleData.startApplication("metrobank");
        assertEquals("metrobank", SampleData.conflictsFor("sm").get(0).id);
        assertTrue("Security Bank isn't a full scholarship", SampleData.conflictsFor("secbank").isEmpty());
        assertEquals("Landbank conflicts with everything started", 2,
                SampleData.conflictsFor("landbank").size());

        SampleData.reset();
        assertTrue(SampleData.conflictsFor("dost").isEmpty());
    }

    /** The course decides GBF, Megaworld and Inquirer; skipping it leaves all three as "May qualify". */
    @Test
    public void courseSurveyAdjustsVerdicts() {
        SampleData.reset();
        Opportunity gbf = SampleData.find("gbf");
        Opportunity megaworld = SampleData.find("megaworld");
        Opportunity inquirer = SampleData.find("inquirer");
        assertFalse(SampleData.courseKnown());
        assertEquals(Opportunity.CHECK, gbf.eligibility);
        assertEquals(Opportunity.CHECK, megaworld.eligibility);
        assertEquals(Opportunity.CHECK, inquirer.eligibility);
        assertEquals("unknown course: GBF, Megaworld and Inquirer all may qualify", 11,
                SampleData.qualifyingCount());

        SampleData.setCourse(SampleData.COURSE_COMPUTING);
        assertEquals(Opportunity.ELIGIBLE, gbf.eligibility);
        assertEquals(Opportunity.NOT_ELIGIBLE, megaworld.eligibility);
        assertEquals(Opportunity.NOT_ELIGIBLE, inquirer.eligibility);
        assertEquals(9, SampleData.qualifyingCount());

        SampleData.setCourse(SampleData.COURSE_BUSINESS);
        assertEquals(Opportunity.NOT_ELIGIBLE, gbf.eligibility);
        assertEquals(Opportunity.CHECK, megaworld.eligibility);
        assertEquals(9, SampleData.qualifyingCount());

        SampleData.setCourse(SampleData.COURSE_COMMUNICATION);
        assertEquals(Opportunity.CHECK, inquirer.eligibility);
        assertEquals(Opportunity.NOT_ELIGIBLE, megaworld.eligibility);

        SampleData.setCourse(SampleData.COURSE_EDUCATION);
        assertEquals("TeachSTEM keeps GBF open to education students", Opportunity.CHECK, gbf.eligibility);

        SampleData.reset();
        assertEquals(Opportunity.CHECK, gbf.eligibility);
    }

    /** OFW Family decides OWWA, 4Ps lifts TES, and Log Out restores the base verdicts. */
    @Test
    public void backgroundSurveyAdjustsOwwaAndTes() {
        SampleData.reset();
        SampleData.setCourse(SampleData.COURSE_COMPUTING); // counts below are for the CS sample
        Opportunity owwa = SampleData.find("owwa");
        Opportunity tes = SampleData.find("tes");
        assertFalse(SampleData.surveyAnswered);
        assertEquals(Opportunity.CHECK, owwa.eligibility);

        boolean[] answers = new boolean[SampleData.BG_COUNT];
        answers[SampleData.BG_OFW] = true;
        SampleData.setBackground(answers);
        assertEquals(Opportunity.ELIGIBLE, owwa.eligibility);
        assertEquals(9, SampleData.qualifyingCount());

        SampleData.setBackground(new boolean[SampleData.BG_COUNT]); // "None of these"
        assertEquals(Opportunity.NOT_ELIGIBLE, owwa.eligibility);
        assertEquals(8, SampleData.qualifyingCount());

        answers = new boolean[SampleData.BG_COUNT];
        answers[SampleData.BG_4PS] = true;
        SampleData.setBackground(answers);
        assertEquals(Opportunity.ELIGIBLE, tes.eligibility);

        SampleData.reset();
        assertFalse(SampleData.surveyAnswered);
        assertEquals(Opportunity.CHECK, owwa.eligibility);
        assertEquals(Opportunity.CHECK, tes.eligibility);
        assertEquals("reset also forgets the course", 11, SampleData.qualifyingCount());
    }

    /** The demo journey through the shared in-memory state: save, start, tick, submit, upload, reset. */
    @Test
    public void demoJourneyThenResetReturnsToBlankAccount() {
        SampleData.reset();
        Opportunity gbf = SampleData.find("gbf");

        SampleData.toggleSaved("gbf");
        assertEquals(1, SampleData.getApplications(ApplicationItem.TAB_SAVED).size());

        SampleData.startApplication("gbf");
        assertEquals(0, SampleData.getApplications(ApplicationItem.TAB_SAVED).size());
        assertEquals(ApplicationItem.TAB_IN_PROGRESS, SampleData.stageOf("gbf"));
        assertEquals("gbf", SampleData.latestInProgress().opportunityId);
        assertTrue("the bookmark keeps a started application", SampleData.toggleSaved("gbf"));
        assertEquals("no duplicate Saved card", 0,
                SampleData.getApplications(ApplicationItem.TAB_SAVED).size());

        assertFalse("cannot submit with documents still needed", SampleData.submitApplication("gbf"));
        for (int i = 0; i < gbf.documentNames.length; i++) {
            SampleData.setDocumentReady("gbf", i, true);
        }
        ApplicationItem inProgress = SampleData.getApplications(ApplicationItem.TAB_IN_PROGRESS).get(0);
        assertEquals(gbf.documentNames.length, inProgress.docsReady);

        assertTrue(SampleData.submitApplication("gbf"));
        assertEquals(0, SampleData.getApplications(ApplicationItem.TAB_IN_PROGRESS).size());
        ApplicationItem submitted = SampleData.getApplications(ApplicationItem.TAB_SUBMITTED).get(0);
        assertEquals(100, submitted.percent());
        assertTrue(submitted.dateLine.startsWith("Submitted "));
        assertNull(SampleData.latestInProgress());
        assertEquals(SampleData.getOpportunities().size() - 1, SampleData.unstartedCount());

        SampleData.toggleSaved("ism");
        assertEquals("a saved card without a near deadline shows Saved", "Saved",
                SampleData.getApplications(ApplicationItem.TAB_SAVED).get(0).statusLabel);

        SampleData.markDocumentSubmitted(0);
        assertEquals("Pending Review", SampleData.getDocuments().get(0).statusLabel);

        SampleData.startApplication("tes");
        SampleData.startApplication("owwa");
        assertEquals("the banner resumes the newest start", "owwa",
                SampleData.latestInProgress().opportunityId);

        SampleData.reset();
        for (int tab = ApplicationItem.TAB_SAVED; tab <= ApplicationItem.TAB_AWARDED; tab++) {
            assertEquals(0, SampleData.getApplications(tab).size());
        }
        assertEquals(0, gbf.documentsReadyCount());
        assertEquals("Not Submitted", SampleData.getDocuments().get(0).statusLabel);
        assertFalse(SampleData.notificationsRead);
    }
}
