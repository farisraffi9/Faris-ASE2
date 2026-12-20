package com.lhm.lhmcostestimation.data;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;


public class InMemoryTreatmentCourseAccess implements ITreatmentCourseAccess {
    private final Map<String, TreatmentCourse> courses = new LinkedHashMap<>();

    public void addCourse(TreatmentCourse course) {
        Objects.requireNonNull(course, "Course is required");
        if (courses.putIfAbsent(course.getCourseId(), course) != null) {
            throw new IllegalArgumentException("Duplicate course ID: " + course.getCourseId());
        }
    }

    @Override
    public TreatmentCourse getTreatmentCourse(String courseId) {
        TreatmentCourse course = courses.get(courseId);
        if (course == null) {
            throw new IllegalArgumentException("Treatment course not found: " + courseId);
        }
        return course;
    }
}
