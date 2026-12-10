// com/api/state/TodoState.java
package com.api.state;

import com.api.enums.Status;

public class TodoState implements StatusState {

    @Override
    public Status getStatus() {
        return Status.TODO;
    }

    @Override
    public StatusState transition() {
        return new InProgressState();
    }

    @Override
    public boolean canTransitionTo(Status target) {
        return target == Status.IN_PROGRESS;
    }
}