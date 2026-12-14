package com.workintech.spring17challenge.validation;

import com.workintech.spring17challenge.entity.Course;
import com.workintech.spring17challenge.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class CourseValidation {

    public static void checkCourseIsValid(Course course) {
        if (course == null || course.getName() == null || course.getName().isBlank()
                || course.getCredit() == null || course.getGrade() == null) {
            throw new ApiException("Course fields cannot be null or empty!", HttpStatus.BAD_REQUEST);
        }
        if (course.getCredit() < 0 || course.getCredit() > 4) {
            throw new ApiException("Credit must be between 0 and 4!", HttpStatus.BAD_REQUEST);
        }
    }

    public static void checkIdIsValid(Integer id) {
        if (id == null || id <= 0) {
            throw new ApiException("ID must be greater than 0!", HttpStatus.BAD_REQUEST);
        }
    }
}
