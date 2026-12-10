package com.api.state;


import com.api.enums.Status;

public interface StatusState {
    Status getStatus();
    StatusState transition();
    boolean canTransitionTo(Status target);
}
