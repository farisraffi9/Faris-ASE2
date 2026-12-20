package com.lhm.lhmcostestimation;

import com.lhm.lhmcostestimation.data.InMemoryTreatmentCourseAccess;
import com.lhm.lhmcostestimation.data.TreatmentCourse;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InMemoryTreatmentCourseAccessTest {
    @Test
    void duplicateCourseIdentifierIsRejectedWithoutReplacingOriginal() {
        InMemoryTreatmentCourseAccess access = DemoData.createCourses();
        TreatmentCourse original = access.getTreatmentCourse("TC-001");
        TreatmentCourse duplicate = new TreatmentCourse("TC-001", original.getClient(),
                original.getPractitioner(), true, original.listTreatmentItems());

        assertThrows(IllegalArgumentException.class, () -> access.addCourse(duplicate));
        assertSame(original, access.getTreatmentCourse("TC-001"));
        assertFalse(access.getTreatmentCourse("TC-001").isInsuranceAdjusted());
    }

    @Test
    void providerLooksUpKnownCourseAndRejectsUnknownCourse() {
        InMemoryTreatmentCourseAccess access = DemoData.createCourses();
        assertEquals("TC-002", access.getTreatmentCourse("TC-002").getCourseId());
        assertThrows(IllegalArgumentException.class, () -> access.getTreatmentCourse("UNKNOWN"));
    }

    @Test
    void providerRejectsNullCourse() {
        InMemoryTreatmentCourseAccess access = new InMemoryTreatmentCourseAccess();
        assertThrows(NullPointerException.class, () -> access.addCourse(null));
    }
}
