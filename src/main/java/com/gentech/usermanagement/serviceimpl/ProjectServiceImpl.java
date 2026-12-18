package com.gentech.usermanagement.serviceimpl;

import com.gentech.usermanagement.entity.Customer;
import com.gentech.usermanagement.entity.MyUser;
import com.gentech.usermanagement.entity.Project;
import com.gentech.usermanagement.exception.DuplicateResourceException;
import com.gentech.usermanagement.exception.ResourceNotFoundException;
import com.gentech.usermanagement.exception.ResourceNotNullException;
import com.gentech.usermanagement.repository.CustomerRepository;
import com.gentech.usermanagement.repository.MyUserRepository;
import com.gentech.usermanagement.repository.ProjectRepository;
import com.gentech.usermanagement.security.SecurityUtil;
import com.gentech.usermanagement.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

@Service
public class ProjectServiceImpl implements ProjectService {

    @Autowired
    private ProjectRepository projectRepo;

    @Autowired
    private CustomerRepository customerRepo;

    @Autowired
    private MyUserRepository userRepository;

    @Override
    public Project createProject(Project project) {
        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        //  Validate mandatory fields
        if (project.getProjectTitle() == null ||
                project.getProjectDomain() == null ||
                project.getProjectDescription() == null ||
                project.getProjectTitle().isBlank() ||
                project.getProjectDomain().isBlank() ||
                project.getProjectDescription().isBlank()) {

            throw new ResourceNotNullException(
                    "ProjectTitle, ProjectDomain and ProjectDescription must not be null or blank"
            );
        }

        //  Validate customer object
        if (project.getCustomer() == null ||
                project.getCustomer().getCustomerId() == null) {

            throw new ResourceNotNullException("Customer must be provided");
        }

        //  Fetch Customer from DB
        Long customerId = project.getCustomer().getCustomerId();
        Customer customer = customerRepo.findById(customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Invalid Customer ID: " + customerId)
                );

        //  Authorization
        if (!"ADMIN".equals(user.getRole())) {
            if (!customer.getCreatedBy().getId().equals(user.getId())) {
                throw new AccessDeniedException(
                        "You are not authorized to create project for this Customer"
                );
            }
        }

        //  Duplicate check (optional improvement: make it user-wise later)
        if (projectRepo.existsByProjectTitle(project.getProjectTitle())) {
            throw new DuplicateResourceException(
                    "Project with Project Title already exists: " + project.getProjectTitle()
            );
        }

        //  User-wise project sequence
        int nextProjectNumber =
                projectRepo.findMaxProjectNumberByUser(user) + 1;

        //  Assign secure fields
        project.setProjectNumber(nextProjectNumber);
        project.setCreatedBy(user);
        project.setCustomer(customer);

        return projectRepo.save(project);
    }

    @Override
    public List<Project> getAllProject() {
        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username).orElseThrow();

        if (user.getRole().equals("ADMIN")) {
            return projectRepo.findAll();
        }

        return projectRepo.findByCreatedBy(user);
    }

    @Override
    public Project getProjectById(Long id) {
        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User has not found"));

        Project existingProject=projectRepo.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("The Project id "+id+" is not available in the Database!!"));

        // ADMIN can access any customer
        if (user.getRole().equals("ADMIN")) {
            return existingProject;
        }

        // USER can access only their own customer
        if (existingProject.getCreatedBy().getId().equals(user.getId())) {
            return existingProject;
        }
        // Unauthorized access
        if (!user.getRole().equals("ADMIN") &&
                !existingProject.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to access resources created by another user");
        }
        throw new AccessDeniedException("You do not have permission to access resources created by another user");
    }

    @Override
    public Project updateProject(Long id, Project project) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username).orElseThrow();

        Project existingProject=projectRepo.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("The Project id "+id+" is not available in the Database!!"));

        if (!user.getRole().equals("ADMIN") &&
                !existingProject.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to update/Edit resources created by another user");
        }

        existingProject.setProjectTitle(project.getProjectTitle());
        existingProject.setProjectDomain(project.getProjectDomain());
        existingProject.setProjectDescription(project.getProjectDescription());
        existingProject.setCustomer(project.getCustomer());
        return projectRepo.save(existingProject);
    }

    @Override
    public void deleteProject(Long id) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username).orElseThrow();

        Project existingProject=projectRepo.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("The Project id "+id+" is not available in the Database!!"));

        if (!user.getRole().equals("ADMIN") &&
                !existingProject.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to delete resources created by another user");
        }

        projectRepo.delete(existingProject);
    }

    @Override
    public List<Project> getProjectsByProjectTitle(String projectTitle, String columnName, String sortingOrder) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User has not found"));

        Sort sort=null;
        if(sortingOrder.startsWith("asc") || sortingOrder.startsWith("ascending"))
        {
            sort=Sort.by(Sort.Direction.ASC, columnName);
        }
        if(sortingOrder.startsWith("desc") || sortingOrder.startsWith("descending"))
        {
            sort=Sort.by(Sort.Direction.DESC, columnName);
        }

        // ADMIN → all customers
        if (user.getRole().equals("ADMIN")) {
            return projectRepo.findByProjectTitle(projectTitle, sort);
        }

        // USER → only own customers
        return projectRepo.findByProjectTitleAndCreatedBy(projectTitle, user, sort);
    }

    @Override
    public List<Project> getProjectsByProjectDomain(String projectDomain, String columnName, String sortingOrder) {
        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User has not found"));

        Sort sort=null;
        if(sortingOrder.startsWith("asc") || sortingOrder.startsWith("ascending"))
        {
            sort=Sort.by(Sort.Direction.ASC, columnName);
        }
        if(sortingOrder.startsWith("desc") || sortingOrder.startsWith("descending"))
        {
            sort=Sort.by(Sort.Direction.DESC, columnName);
        }

        // ADMIN → all customers
        if (user.getRole().equals("ADMIN")) {
            return projectRepo.findByProjectDomain(projectDomain, sort);
        }

        // USER → only own customers
        return projectRepo.findByProjectDomainAndCreatedBy(projectDomain, user, sort);
    }

    @Override
    public Project updateProjectByFields(Long id, Map<String, Object> fields) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username).orElseThrow();

        Project existingProject=projectRepo.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("The Project id "+id+" is not available in the Database!!"));

        if (!user.getRole().equals("ADMIN") &&
                !existingProject.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to update/Edit resources created by another user");
        }

        fields.forEach((key,value) ->{
            Field field= ReflectionUtils.findField(Project.class,key);
            field.setAccessible(true);
            ReflectionUtils.setField(field, existingProject,value);
        });
        return projectRepo.save(existingProject);
    }
}
