// com/api/state/DoneState.java
package com.api.state;

import com.api.enums.Status;

public class DoneState implements StatusState {

    @Override
    public Status getStatus() {
        return Status.DONE;
    }

    @Override
    public StatusState transition() {
        return this;
    }

    @Override
    public boolean canTransitionTo(Status target) {
        return false;
    }
}