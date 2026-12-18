package com.gentech.usermanagement.serviceimpl;

import com.gentech.usermanagement.entity.Customer;
import com.gentech.usermanagement.entity.MyUser;
import com.gentech.usermanagement.entity.Project;
import com.gentech.usermanagement.entity.Task;
import com.gentech.usermanagement.exception.DuplicateResourceException;
import com.gentech.usermanagement.exception.ResourceNotFoundException;
import com.gentech.usermanagement.exception.ResourceNotNullException;
import com.gentech.usermanagement.repository.CustomerRepository;
import com.gentech.usermanagement.repository.MyUserRepository;
import com.gentech.usermanagement.repository.ProjectRepository;
import com.gentech.usermanagement.repository.TaskRepository;
import com.gentech.usermanagement.security.SecurityUtil;
import com.gentech.usermanagement.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

@Service
public class TaskServiceImpl implements TaskService {

    @Autowired
    private TaskRepository taskRepo;

    @Autowired
    private CustomerRepository customerRepo;

    @Autowired
    private ProjectRepository projectRepo;

    @Autowired
    private MyUserRepository userRepository;

    @Override
    public Task createTask(Task task) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User has not found"));

        // Validate task fields
        if (task.getTaskTitle() == null || task.getTaskDescription() == null ||
                task.getTaskTitle().isBlank() || task.getTaskDescription().isBlank()) {

            throw new ResourceNotNullException(
                    "TaskTitle and TaskDescription must not be null or blank"
            );
        }

        // Validate Customer object
        if (task.getCustomer() == null || task.getCustomer().getCustomerId() == null) {
            throw new ResourceNotNullException("Customer must be provided");
        }

        // Validate Project object
        if (task.getProject() == null || task.getProject().getProjectId() == null) {
            throw new ResourceNotNullException("Project must be provided");
        }

        // Fetch Customer
        Customer customer = customerRepo.findById(
                task.getCustomer().getCustomerId()
        ).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Invalid Customer ID: " + task.getCustomer().getCustomerId())
        );

        // Fetch Project
        Project project = projectRepo.findById(
                task.getProject().getProjectId()
        ).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Invalid Project ID: " + task.getProject().getProjectId())
        );

        // Ensure Project belongs to Customer
        if (!project.getCustomer().getCustomerId()
                .equals(customer.getCustomerId())) {

            throw new IllegalArgumentException(
                    "Project does not belong to the specified Customer"
            );
        }

        // Authorization check
        if (!"ADMIN".equals(user.getRole())) {

            if (!customer.getCreatedBy().getId().equals(user.getId()) ||
                    !project.getCreatedBy().getId().equals(user.getId())) {

                throw new AccessDeniedException(
                        "You are not authorized to create task using this Customer or Project"
                );
            }
        }

        // User-wise task number
        int nextTaskNumber = taskRepo.findMaxTaskNumberByUser(user) + 1;

        // Assign secure fields
        task.setTaskNumber(nextTaskNumber);
        task.setCreatedBy(user);
        task.setCustomer(customer);
        task.setProject(project);

        return taskRepo.save(task);
    }

    @Override
    public List<Task> getAllTasks() {
        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username).orElseThrow();

        if (user.getRole().equals("ADMIN")) {
            return taskRepo.findAll();
        }

        return taskRepo.findByCreatedBy(user);
    }

    @Override
    public Task getTask(Long id) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User has not found"));

        Task existingTask=taskRepo.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("The Task id "+id+" is not available in the Database!!"));

        // ADMIN can access any customer
        if (user.getRole().equals("ADMIN")) {
            return existingTask;
        }

        // USER can access only their own customer
        if (existingTask.getCreatedBy().getId().equals(user.getId())) {
            return existingTask;
        }
        // Unauthorized access
        if (!user.getRole().equals("ADMIN") &&
                !existingTask.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to access resources created by another user");
        }
        throw new AccessDeniedException("You do not have permission to access resources created by another user");
    }

    @Override
    public Task updateTaskById(Long id, Task task) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username).orElseThrow();

        Task existingTask=taskRepo.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("The Task id "+id+" is not available in the Database!!"));

        if (!user.getRole().equals("ADMIN") &&
                !existingTask.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to update/Edit resources created by another user");
        }

        existingTask.setTaskTitle(task.getTaskTitle());
        existingTask.setTaskDescription(task.getTaskDescription());
        existingTask.setCustomer(task.getCustomer());
        existingTask.setProject(task.getProject());

        return taskRepo.save(existingTask);
    }

    @Override
    public void deleteTaskById(Long id) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username).orElseThrow();

        Task existingTask=taskRepo.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("The Task id "+id+" is not available in the Database!!"));

        if (!user.getRole().equals("ADMIN") &&
                !existingTask.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to delete resources created by another user");
        }

        taskRepo.delete(existingTask);
    }

    @Override
    public Task updateTaskByFields(Long id, Map<String, Object> fields) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username).orElseThrow();

        Task existingTask=taskRepo.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("The Task id "+id+" is not available in the Database!!"));

        if (!user.getRole().equals("ADMIN") &&
                !existingTask.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to update/Edit resources created by another user");
        }

        fields.forEach((key,value) ->{
            Field field= ReflectionUtils.findField(Task.class,key);
            field.setAccessible(true);
            ReflectionUtils.setField(field, existingTask,value);
        });

        return taskRepo.save(existingTask);
    }

    @Override
    public List<Task> getTasksByTaskTitle(String taskTitle, String columnName, String sortingOrder) {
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
            return taskRepo.findByTaskTitle(taskTitle, sort);
        }

        // USER → only own customers
        return taskRepo.findByTaskTitleAndCreatedBy(taskTitle, user, sort);
    }
}
