package com.unisphere.dao;

import com.unisphere.model.campus.CampusAnnouncement;
import com.unisphere.model.campus.CampusEvent;
import com.unisphere.model.campus.CampusServiceItem;

import java.util.List;
import java.util.Optional;

public interface CampusDAO {

    List<CampusAnnouncement> findAllAnnouncements();

    List<CampusServiceItem> findAllServices();

    List<CampusEvent> findAllEvents(int studentId);

    Optional<CampusEvent> findEventById(int eventId, int studentId);

    boolean registerForEvent(int eventId, int studentId);

    boolean unregisterFromEvent(int eventId, int studentId);
}
