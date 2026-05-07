package com.campuscollab.repository;

import com.campuscollab.entity.Role;
import com.campuscollab.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Find user by email address
     * @param email the email to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Check if a user exists with the given email
     * @param email the email to check
     * @return true if user exists, false otherwise
     */
    boolean existsByEmail(String email);
    
    /**
     * Check if a user exists with the given enrollment number
     * @param enrollmentNumber the enrollment number to check
     * @return true if user exists, false otherwise
     */
    boolean existsByEnrollmentNumber(String enrollmentNumber);
    
    /**
     * Find all users by role
     * @param role the role
     * @return list of users
     */
    List<User> findByRole(Role role);
    
    /**
     * Find all users by department
     * @param department the department name
     * @return list of users
     */
    List<User> findByDepartment(String department);
    
    /**
     * Search users by name (first name or last name)
     * @param name the search term
     * @return list of users
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<User> searchByName(@Param("name") String name);
}

// Made with Bob
