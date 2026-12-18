package com.gentech.usermanagement.repository;

import com.gentech.usermanagement.entity.Customer;
import com.gentech.usermanagement.entity.MyUser;
import com.gentech.usermanagement.entity.Project;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    boolean existsByProjectTitle(String projectTitle);

    List<Project> findByCreatedBy(MyUser user);

    List<Project> findByProjectTitle(String projectTitle, Sort sort);

    List<Project> findByProjectTitleAndCreatedBy(
            String projectTitle,
            MyUser createdBy,
            Sort sort
    );

    List<Project> findByProjectDomain(String projectDomain, Sort sort);

    List<Project> findByProjectDomainAndCreatedBy(
            String projectDomain,
            MyUser createdBy,
            Sort sort
    );

    @Query("SELECT COALESCE(MAX(p.projectNumber), 0) FROM Project p WHERE p.createdBy = :user")
    int findMaxProjectNumberByUser(@Param("user") MyUser user);
}
