package com.kanak.TaskManager.controllers;

import com.kanak.TaskManager.models.AuthUserDetails;
import com.kanak.TaskManager.models.TaskStatus;
import com.kanak.TaskManager.models.Todo;
import com.kanak.TaskManager.models.AppUser;
import com.kanak.TaskManager.repositories.UserRepository;
import com.kanak.TaskManager.services.TodoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@RestController
// telling Spring that this is a Controller for a REST API
public class TodoController {

    private final TodoService todoService;
    private final UserRepository userRepository;

    public TodoController(TodoService todoService, UserRepository userRepository) {
        this.todoService = todoService;
        this.userRepository = userRepository;
    }

    // Helper method to check if current user is ADMIN
    private boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getAuthorities() != null) {
            Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
            return authorities.stream()
                    .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        }
        return false;
    }

    // Helper method to get current user ID
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AuthUserDetails) {
            AuthUserDetails userDetails = (AuthUserDetails) authentication.getPrincipal();
            return userDetails.getId();
        }
        return null;
    }

    @RequestMapping(method = {RequestMethod.GET}, value = "/todos/{id}")
    public ResponseEntity<?> getTodo(@PathVariable Long id) {
        Todo todo = todoService.getTodo(id);
        if (todo == null) {
            return ResponseEntity.notFound().build();
        }

        // Check authorization: User can only access their own todos, Admin can access any
        Long currentUserId = getCurrentUserId();
        if (!isAdmin() && currentUserId != null && todo.getAuthor().getId() != currentUserId) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You can only access your own tasks");
        }

        return ResponseEntity.ok(todo);
    }

    // GET /todos - Admin only: Get ALL tasks from ALL users
    @RequestMapping(method = {RequestMethod.GET}, value = "/todos")
    public ResponseEntity<?> getTodos() {
        // Only ADMIN can access all tasks
        if (!isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Only administrators can view all tasks. Use /todos/user/{user_id} to view your own tasks.");
        }
        return ResponseEntity.ok(todoService.getTodos());
    }

    @RequestMapping(method = {RequestMethod.POST}, value = "/todos")
    public ResponseEntity<?> addTodo(@RequestBody Todo todo) {
        // Set the author to current user if not provided
        Long currentUserId = getCurrentUserId();
        if (currentUserId != null && todo.getAuthor() == null) {
            AppUser currentUser = userRepository.findById(currentUserId).orElse(null);
            if (currentUser != null) {
                todo.setAuthor(currentUser);
            }
        }
        todoService.addTodo(todo);
        return ResponseEntity.status(HttpStatus.CREATED).body(todo);
    }

    @RequestMapping(method = {RequestMethod.PUT}, value = "/todos/{id}")
    public ResponseEntity<?> updateTodo(@PathVariable Long id, @RequestBody Todo todo) {
        Todo existingTodo = todoService.getTodo(id);
        if (existingTodo == null) {
            return ResponseEntity.notFound().build();
        }

        // Check authorization: User can only update their own todos, Admin can update any
        Long currentUserId = getCurrentUserId();
        if (!isAdmin() && currentUserId != null && existingTodo.getAuthor().getId() != currentUserId) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You can only update your own tasks");
        }

        todo.setId(id);
        todoService.updateTodo(id, todo);
        return ResponseEntity.ok(todo);
    }

    @RequestMapping(method = {RequestMethod.DELETE}, value = "/todos/{id}")
    public ResponseEntity<?> deleteTodo(@PathVariable Long id) {
        Todo existingTodo = todoService.getTodo(id);
        if (existingTodo == null) {
            return ResponseEntity.notFound().build();
        }

        // Check authorization: User can only delete their own todos, Admin can delete any
        Long currentUserId = getCurrentUserId();
        if (!isAdmin() && currentUserId != null && existingTodo.getAuthor().getId() != currentUserId) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You can only delete your own tasks");
        }

        todoService.deleteTodo(id);
        return ResponseEntity.ok().build();
    }

    // GET /todos/user/{user_id} - Get all tasks for a specific user
    @RequestMapping(method = {RequestMethod.GET}, value = "/todos/user/{user_id}")
    public ResponseEntity<?> getTodosByUser(@PathVariable Long user_id) {
        Long currentUserId = getCurrentUserId();

        // Authorization: User can only fetch their own tasks, Admin can fetch any user's tasks
        if (!isAdmin() && !user_id.equals(currentUserId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You can only view your own tasks. Your user ID is: " + currentUserId);
        }

        return ResponseEntity.ok(todoService.getTodosByUser(user_id));
    }

    // GET /todos/user/{user_id}/{status} - Get tasks for a user filtered by status
    @RequestMapping(method = {RequestMethod.GET}, value = "/todos/user/{user_id}/{status}")
    public ResponseEntity<?> getTodosByUserAndStatus(
            @PathVariable Long user_id,
            @PathVariable String status) {
        
        Long currentUserId = getCurrentUserId();

        // Authorization: User can only fetch their own tasks, Admin can fetch any user's tasks
        if (!isAdmin() && !user_id.equals(currentUserId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You can only view your own tasks. Your user ID is: " + currentUserId);
        }

        // Validate status
        TaskStatus taskStatus;
        try {
            taskStatus = TaskStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body("Invalid status. Valid values are: PENDING, IN_PROGRESS, DONE");
        }

        // PENDING is computed (means overdue), so we need special handling
        if (taskStatus == TaskStatus.PENDING) {
            // Get all tasks for user and filter for overdue ones
            List<Todo> allTodos = todoService.getTodosByUser(user_id);
            List<Todo> overdueTodos = allTodos.stream()
                    .filter(todo -> todo.getDueDate() != null && 
                                   java.time.LocalDateTime.now().isAfter(todo.getDueDate()) &&
                                   todo.getStatus() != TaskStatus.DONE)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(overdueTodos);
        }

        // For IN_PROGRESS and DONE, use database query
        return ResponseEntity.ok(todoService.getTodosByUserAndStatus(user_id, taskStatus));
    }

}
