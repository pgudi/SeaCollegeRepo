package com.gentech.usermanagement.repository;

import com.gentech.usermanagement.entity.MyUser;
import com.gentech.usermanagement.entity.Project;
import com.gentech.usermanagement.entity.Task;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByCreatedBy(MyUser user);

    List<Task> findByTaskTitle(String taskTitle, Sort sort);

    List<Task> findByTaskTitleAndCreatedBy(
            String taskTitle,
            MyUser createdBy,
            Sort sort
    );

    @Query("SELECT COALESCE(MAX(t.taskNumber), 0) FROM Task t WHERE t.createdBy = :user")
    int findMaxTaskNumberByUser(@Param("user") MyUser user);
}
