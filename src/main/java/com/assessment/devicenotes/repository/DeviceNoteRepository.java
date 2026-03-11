package com.assessment.devicenotes.repository;

import com.assessment.devicenotes.entity.DeviceNote;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeviceNoteRepository extends JpaRepository<DeviceNote, Long> {

    
    List<DeviceNote> findByDeviceIdOrderByCreatedAtDesc(Long deviceId, Pageable pageable);
}
