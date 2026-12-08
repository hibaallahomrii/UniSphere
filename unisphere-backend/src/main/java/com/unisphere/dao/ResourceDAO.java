package com.unisphere.dao;

import com.unisphere.model.resources.PedagogicalResource;

import java.util.List;
import java.util.Optional;

public interface ResourceDAO {

    PedagogicalResource create(PedagogicalResource resource);

    Optional<PedagogicalResource> findById(int id);

    List<PedagogicalResource> findAll(String typeFilter, String subjectFilter, Integer semesterFilter, String queryFilter);

    boolean update(PedagogicalResource resource);

    boolean delete(int id);
}
