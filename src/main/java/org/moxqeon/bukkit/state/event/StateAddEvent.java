package org.moxqeon.bukkit.state.event;

import manifold.ext.props.rt.api.val;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.bukkit.state.StateX;
import org.moxqeon.bukkit.state.api.IState;
import org.moxqeon.bukkit.state.core.StateData;

public final class StateAddEvent extends StateEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    @NotNull
    @val StateData data;

    public StateAddEvent(@NotNull Entity entity, @NotNull IState state, @NotNull StateData data) {
        super(entity, state);
        this.data = data;
    }

    public StateAddEvent(@NotNull StateX stateX, @NotNull Entity entity, @NotNull String stateName, @NotNull StateData data) {
        super(entity, stateX.getStateManager().get(stateName));
        this.data = data;
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    @Override
    public boolean isCancelled() {
        return isCancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.isCancelled = cancelled;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}