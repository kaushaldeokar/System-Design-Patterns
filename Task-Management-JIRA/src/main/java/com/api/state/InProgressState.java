// com/api/state/InProgressState.java
package com.api.state;

import com.api.enums.Status;

public class InProgressState implements StatusState {

    @Override
    public Status getStatus() {
        return Status.IN_PROGRESS;
    }

    @Override
    public StatusState transition() {
        return new DoneState();
    }

    @Override
    public boolean canTransitionTo(Status target) {
        return target == Status.DONE;
    }
}