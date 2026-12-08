package com.unisphere.dao;

import com.unisphere.model.study.Course;

import java.util.List;
import java.util.Optional;

public interface CourseDAO {

    Course create(Course course);

    Optional<Course> findById(int id);

    List<Course> findByStudentId(int studentId);

    boolean update(Course course);

    boolean delete(int id);
}
