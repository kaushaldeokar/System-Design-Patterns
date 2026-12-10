package com.api;

import com.api.domain.Project;
import com.api.domain.Task;
import com.api.domain.User;
import com.api.enums.Status;
import com.api.service.ProjectManagementService;
import com.api.service.UserManagementService;


public class JIRA {

    public static void main(String[] args) {

        // 1. User Management
        UserManagementService userManagementService = new UserManagementService();

        // Add users to user management
        User user1 = new User("Alice", 1);
        User user2 = new User("Bob", 2);
        User user3 = new User("Charlie", 3);

        userManagementService.addUser(user1);
        userManagementService.addUser(user2);
        userManagementService.addUser(user3);

        // 2. Project Management
        ProjectManagementService projectManagementService = new ProjectManagementService();

        // 3. Create project
        Project project1 = new Project("Project Alpha", 101, 1000L, 2000L, Status.TODO, user1);
        projectManagementService.addProject(project1);

        // 4. Add user to project
        project1.addObserver(user2);
        project1.addObserver(user3);

        // 5. Update the project
        Project updatedProject1 = new Project("Project Alpha Updated", 101, 1000L, 3000L, Status.IN_PROGRESS, user2);
        updatedProject1.addObserver(user2);
        updatedProject1.addObserver(user3);
        projectManagementService.updateProject(101, updatedProject1);

        // 6. Create task and add to project
        Task task1 = new Task("Task One", 201, 1000L, 1500L, Status.TODO, user2);
        updatedProject1.addTask(task1);

        // 7. Change assignment of task
        User previousAssignee = task1.getAssignedTo();
        task1.setAssignedTo(user3);
        System.out.println("Task " + task1.getName() + " reassigned from "
                + previousAssignee.getName() + " to " + task1.getAssignedTo().getName());

        // 8. Change assignment of user (project)
        User previousProjectAssignee = updatedProject1.getAssignedTo();
        updatedProject1.setAssignedTo(user3);
        System.out.println("Project " + updatedProject1.getName() + " reassigned from "
                + previousProjectAssignee.getName() + " to " + updatedProject1.getAssignedTo().getName());
    }
}