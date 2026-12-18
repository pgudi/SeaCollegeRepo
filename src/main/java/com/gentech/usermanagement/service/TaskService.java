package com.gentech.usermanagement.service;

import com.gentech.usermanagement.entity.Project;
import com.gentech.usermanagement.entity.Task;

import java.util.List;
import java.util.Map;

public interface TaskService {

    Task createTask(Task task);

    List<Task> getAllTasks();

    Task getTask(Long id);

    Task updateTaskById(Long id, Task task);

    void deleteTaskById(Long id);

    Task updateTaskByFields(Long id, Map<String, Object> fields);

    List<Task> getTasksByTaskTitle(String taskTitle, String columnName, String sortingOrder);

}
