/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.ymca.repositories;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ymca.models.Enrollment;
import com.ymca.models.EnrollmentId;

public interface EnrollmentRepository extends JpaRepository<Enrollment, EnrollmentId> {

    List<Enrollment> findById_ClassId(Integer classId);
    List<Enrollment> findById_UserId(Integer userId);

    int countByProgram_ClassId(Integer classId);

}
