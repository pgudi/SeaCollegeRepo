package com.gentech.usermanagement.controller;

import com.gentech.usermanagement.entity.Task;
import com.gentech.usermanagement.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "http://localhost:3000")
public class TaskController {
    @Autowired
    private TaskService service;

    @PostMapping("/tasks")
    public ResponseEntity<Task> createTask(@RequestBody Task task)
    {
        return new ResponseEntity<>(service.createTask(task), HttpStatus.CREATED);
    }

    @GetMapping("/tasks")
    public ResponseEntity<List<Task>> getAllTasks()
    {
        return new ResponseEntity<>(service.getAllTasks(), HttpStatus.OK);
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable("id") Long id)
    {
        return new ResponseEntity<>(service.getTask(id), HttpStatus.OK);
    }

    @PutMapping("/tasks/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable("id") Long id,
                                           @RequestBody Task task)
    {
        return new ResponseEntity<>(service.updateTaskById(id,task), HttpStatus.OK);
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<String> deleteTaskById(@PathVariable("id") Long id)
    {
        service.deleteTaskById(id);
        return new ResponseEntity<>("The Task with task Id "+id+" has deleted successfully", HttpStatus.OK);
    }

    @PatchMapping("/tasks/{id}")
    public ResponseEntity<Task> updateTaskByFields(@PathVariable("id") Long id,
                                                   @RequestBody Map<String, Object> fields)
    {
        return new ResponseEntity<>(service.updateTaskByFields(id,fields), HttpStatus.OK);
    }

    @GetMapping("/tasks/filterbytasktitleandsorting")
    public ResponseEntity<List<Task>> getTasksByTaskTitleAndSorting(@RequestParam(name = "taskTitle") String taskTitle,
                                                                    @RequestParam(name = "columnName") String columnName,
                                                                    @RequestParam(name = "sortingOrder") String sortingOrder)
    {
        return new ResponseEntity<>(service.getTasksByTaskTitle(taskTitle,columnName,sortingOrder), HttpStatus.OK);
    }
}
