package com.complaint.system.repository;

import com.complaint.system.model.Complaint;
import com.complaint.system.model.Complaint.Status;
import com.complaint.system.model.Complaint.Category;
import com.complaint.system.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    List<Complaint> findByUser(User user);

    List<Complaint> findByUserOrderByCreatedAtDesc(User user);

    List<Complaint> findByStatus(Status status);

    List<Complaint> findByCategory(Category category);

    List<Complaint> findAllByOrderByCreatedAtDesc();

    @Query("SELECT COUNT(c) FROM Complaint c WHERE c.status = :status")
    long countByStatus(@Param("status") Status status);

    @Query("SELECT COUNT(c) FROM Complaint c WHERE c.user = :user AND c.status = :status")
    long countByUserAndStatus(@Param("user") User user, @Param("status") Status status);

    @Query("SELECT c FROM Complaint c WHERE c.user = :user AND c.status = :status")
    List<Complaint> findByUserAndStatus(@Param("user") User user, @Param("status") Status status);

    @Query("SELECT c FROM Complaint c WHERE " +
           "LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Complaint> searchComplaints(@Param("keyword") String keyword);

    @Query("SELECT c FROM Complaint c WHERE c.user = :user AND " +
           "(LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Complaint> searchUserComplaints(@Param("user") User user, @Param("keyword") String keyword);
}
