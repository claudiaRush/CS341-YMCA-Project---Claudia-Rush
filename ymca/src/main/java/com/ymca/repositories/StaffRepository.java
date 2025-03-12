package com.ymca.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.ymca.models.Staff;


// Automatically handle basic queries
@Repository
public interface StaffRepository extends JpaRepository<Staff, Integer> {

    //user may or may not exist
    Optional<Staff> findByUsername(String username);

    boolean existsByUsername(String username);

    Optional<Staff> findByStaffId(int staffId);

    @Query("SELECT s FROM staff")
    List<Staff> findAllStaff();

}
