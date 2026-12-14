package com.workintech.spring17challenge.controller;

import com.workintech.spring17challenge.entity.*;
import com.workintech.spring17challenge.exceptions.ApiException;
import com.workintech.spring17challenge.validation.CourseValidation;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@CrossOrigin("*")
@RestController
@RequestMapping("/courses")
public class CourseController {

    private List<Course> courses;
    private final CourseGpa lowCourseGpa;
    private final CourseGpa mediumCourseGpa;
    private final CourseGpa highCourseGpa;

    public CourseController(
            @Qualifier("lowCourseGpa") CourseGpa lowCourseGpa,
            @Qualifier("mediumCourseGpa") CourseGpa mediumCourseGpa,
            @Qualifier("highCourseGpa") CourseGpa highCourseGpa) {
        this.lowCourseGpa = lowCourseGpa;
        this.mediumCourseGpa = mediumCourseGpa;
        this.highCourseGpa = highCourseGpa;
    }

    @PostConstruct
    public void init() {
        this.courses = new ArrayList<>();
    }

    @GetMapping
    public List<Course> getAllCourses() {
        return courses;
    }

    @GetMapping("/{name}")
    public Course getCourseByName(@PathVariable String name) {
        return courses.stream()
                .filter(c -> c.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new ApiException("Course not found with name: " + name, HttpStatus.NOT_FOUND));
    }

    @PostMapping
    public ResponseEntity<ApiResponse> addCourse(@RequestBody Course course) {
        CourseValidation.checkCourseIsValid(course);

        Optional<Course> existing = courses.stream()
                .filter(c -> c.getName().equalsIgnoreCase(course.getName()))
                .findFirst();

        if (existing.isPresent()) {
            Course target = existing.get();
            target.setId(course.getId());
            target.setCredit(course.getCredit());
            target.setGrade(course.getGrade());
            int totalGpa = calculateTotalGpa(target);
            return new ResponseEntity<>(new ApiResponse(target, totalGpa), HttpStatus.CREATED);
        }

        courses.add(course);
        int totalGpa = calculateTotalGpa(course);
        return new ResponseEntity<>(new ApiResponse(course, totalGpa), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateCourse(@PathVariable Integer id, @RequestBody Course updatedCourse) {
        CourseValidation.checkIdIsValid(id);
        CourseValidation.checkCourseIsValid(updatedCourse);

        Course existingCourse = courses.stream()
                .filter(c -> c.getId() != null && c.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ApiException("Course not found with id: " + id, HttpStatus.NOT_FOUND));

        existingCourse.setName(updatedCourse.getName());
        existingCourse.setCredit(updatedCourse.getCredit());
        existingCourse.setGrade(updatedCourse.getGrade());

        int totalGpa = calculateTotalGpa(existingCourse);
        return ResponseEntity.ok(new ApiResponse(existingCourse, totalGpa));
    }

    @DeleteMapping("/{id}")
    public Course deleteCourse(@PathVariable Integer id) {
        CourseValidation.checkIdIsValid(id);

        Course existingCourse = courses.stream()
                .filter(c -> c.getId() != null && c.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ApiException("Course not found with id: " + id, HttpStatus.NOT_FOUND));

        courses.remove(existingCourse);
        return existingCourse;
    }

    private int calculateTotalGpa(Course course) {
        int credit = course.getCredit();
        int coefficient = course.getGrade().getCoefficient();

        if (credit <= 2) {
            return coefficient * credit * lowCourseGpa.getGpa();
        } else if (credit == 3) {
            return coefficient * credit * mediumCourseGpa.getGpa();
        } else {
            return coefficient * credit * highCourseGpa.getGpa();
        }
    }
}
