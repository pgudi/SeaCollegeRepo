package com.gentech.usermanagement.controller;

import com.gentech.usermanagement.entity.Project;
import com.gentech.usermanagement.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "http://localhost:3000")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @PostMapping("/projects")
    public ResponseEntity<Project> createProject(@RequestBody Project project)
    {
        return new ResponseEntity<Project>(projectService.createProject(project), HttpStatus.CREATED);
    }

    @GetMapping("/projects")
    public ResponseEntity<List<Project>> getAllProjects()
    {
        return new ResponseEntity<List<Project>>(projectService.getAllProject(), HttpStatus.OK);
    }

    @GetMapping("/projects/{id}")
    public ResponseEntity<Project> getProjectById(@PathVariable("id") Long id)
    {
        return new ResponseEntity<>(projectService.getProjectById(id), HttpStatus.OK);
    }

    @PutMapping("/projects/{id}")
    public ResponseEntity<Project> updateProjectById(@PathVariable("id") Long id,
                                                     @RequestBody Project project)
    {
        return new ResponseEntity<>(projectService.updateProject(id, project), HttpStatus.OK);
    }

    @PatchMapping("/projects/{id}")
    public ResponseEntity<Project> updateProjectByFields(@PathVariable("id") Long id,
                                                         @RequestBody Map<String, Object> fields)
    {
        return new ResponseEntity<>(projectService.updateProjectByFields(id, fields), HttpStatus.OK);
    }

    @DeleteMapping("/projects/{id}")
    public ResponseEntity<String> deleteProjectById(@PathVariable("id") Long id)
    {
        projectService.deleteProject(id);
        return new ResponseEntity<>("The Project with project Id "+id+" has deleted successfully", HttpStatus.OK);
    }

    @GetMapping("/projects/filterbyprojecttitleandsorting")
    public ResponseEntity<List<Project>> getProjectsByProjectTileAndSorting(@RequestParam(name = "projectTitle") String projectTitle,
                                                                            @RequestParam(name = "columnName") String columnName,
                                                                            @RequestParam(name = "sortingOrder") String sortingOrder)
    {
        return  new ResponseEntity<>(projectService.getProjectsByProjectTitle(projectTitle,columnName,sortingOrder), HttpStatus.OK);
    }

    @GetMapping("/projects/filterbyprojectdomainandsorting")
    public ResponseEntity<List<Project>> getProjectsByProjectDomainAndSorting(@RequestParam(name = "projectDomain") String projectDomain,
                                                                              @RequestParam(name = "columnName") String columnName,
                                                                              @RequestParam(name = "sortingOrder") String sortingOrder)
    {
        return new ResponseEntity<>(projectService.getProjectsByProjectDomain(projectDomain,columnName,sortingOrder), HttpStatus.OK);
    }
}
