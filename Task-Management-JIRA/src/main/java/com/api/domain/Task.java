package com.api.domain;
// Task.java
import com.api.enums.Status;

import java.util.List;

public class Task extends Observable {
    private String name;
    private int id;
    private long start;
    private long end;
    private Status status;
    private User assignedTo;

    public Task(String name, int id, long start, long end, Status status, User assignedTo) {
        super();
        this.name = name;
        this.id = id;
        this.start = start;
        this.end = end;
        this.status = status;
        this.assignedTo = assignedTo;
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


}
