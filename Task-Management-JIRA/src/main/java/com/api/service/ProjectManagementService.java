package com.api.service;

// ProjectManagementService.java
import com.api.domain.Project;

import java.util.HashMap;
import java.util.Map;

public class ProjectManagementService {
    private Map<Integer, Project> projects;

    public ProjectManagementService() {
        this.projects = new HashMap<>();
    }

    public void addProject(Project project) {
        projects.put(project.getId(), project);
    }

    public void removeProject(int projectId) {
        projects.remove(projectId);
    }

    public void updateProject(int projectId, Project updatedProject) {
        Project existingProject = projects.get(projectId);
        if (existingProject == null) {
            return;
        }

        boolean metaDataChanged =
                !existingProject.getName().equals(updatedProject.getName()) ||
                        existingProject.getStart() != updatedProject.getStart() ||
                        existingProject.getEnd() != updatedProject.getEnd() ||
                        existingProject.getStatus() != updatedProject.getStatus();

        boolean userChanged = !existingProject.getAssignedTo().equals(updatedProject.getAssignedTo());

        projects.put(projectId, updatedProject);

        if (metaDataChanged) {
            updatedProject.notifyAll("Project " + updatedProject.getName() + " metadata updated.");
        }

        if (userChanged) {
            updatedProject.notifyAll("Project " + updatedProject.getName() + " assigned to " + updatedProject.getAssignedTo().getName());
        }

        // Always mail to the assigned one
        System.out.println("Mail sent to " + updatedProject.getAssignedTo().getName()
                + " regarding project " + updatedProject.getName());
    }
}
