package com.unisphere.dao;

import com.unisphere.model.study.StudyTask;

import java.util.List;
import java.util.Optional;

public interface StudyTaskDAO {

    StudyTask create(StudyTask task);

    Optional<StudyTask> findById(int id);

    List<StudyTask> findByStudentId(int studentId, String statusFilter, String priorityFilter, Integer courseIdFilter);

    boolean update(StudyTask task);

    boolean updateStatus(int id, int studentId, String status);

    boolean delete(int id);
}
