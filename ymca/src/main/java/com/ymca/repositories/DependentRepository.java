package com.ymca.repositories;

import com.ymca.models.Dependent;
import com.ymca.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DependentRepository extends JpaRepository<Dependent, Integer> {

    // Fetch all dependents for a specific user
    List<Dependent> findByUser(User user);

}
