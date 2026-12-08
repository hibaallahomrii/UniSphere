package com.unisphere.dao;

import com.unisphere.model.career.JobApplication;

import java.util.List;
import java.util.Optional;

public interface ApplicationDAO {

    JobApplication create(int studentId, int offerId, String status, String motivationNote);

    Optional<JobApplication> findById(int id);

    List<JobApplication> findByStudentId(int studentId);

    boolean existsByStudentAndOffer(int studentId, int offerId);

    boolean delete(int id);
}
