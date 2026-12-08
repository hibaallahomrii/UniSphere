package com.unisphere.dao;

import com.unisphere.model.skills.SkillExchange;
import com.unisphere.model.skills.StudentSkill;

import java.util.List;
import java.util.Optional;

public interface SkillsDAO {

    List<StudentSkill> findSkills(
            String category,
            String direction,
            String level,
            String availability,
            String query,
            Integer studentId
    );

    Optional<StudentSkill> findSkillById(int id);

    StudentSkill createSkill(StudentSkill skill);

    boolean deleteSkill(int id);

    List<SkillExchange> findExchangesForStudent(int studentId);

    Optional<SkillExchange> findExchangeById(int id);

    SkillExchange createExchange(SkillExchange exchange);

    boolean updateExchangeStatus(int id, String status);

    boolean addExchangeReview(int id, int rating, String review);
}
