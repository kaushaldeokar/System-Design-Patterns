package com.api.domain;

// Project.java
import com.api.enums.Status;

import java.util.HashMap;
import java.util.Map;

public class Project extends Observable {
    private String name;
    private int id;
    private long start;
    private long end;
    private Status status;
    private User assignedTo;
    private Map<Integer, Task> tasks;

    public Project(String name, int id, long start, long end, Status status, User assignedTo) {
        super();
        this.name = name;
        this.id = id;
        this.start = start;
        this.end = end;
        this.status = status;
        this.assignedTo = assignedTo;
        this.tasks = new HashMap<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public long getStart() {
        return start;
    }

    public void setStart(long start) {
        this.start = start;
    }

    public long getEnd() {
        return end;
    }

    public void setEnd(long end) {
        this.end = end;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public User getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(User assignedTo) {
        this.assignedTo = assignedTo;
    }

    public Map<Integer, Task> getTasks() {
        return tasks;
    }

    public void setTasks(Map<Integer, Task> tasks) {
        this.tasks = tasks;
    }

    public void addTask(Task task) {
        this.tasks.put(task.getId(), task);
    }

    public void removeTask(int taskId) {
        this.tasks.remove(taskId);
    }

}
