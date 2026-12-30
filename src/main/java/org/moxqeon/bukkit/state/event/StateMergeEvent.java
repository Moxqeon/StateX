package org.moxqeon.bukkit.state.event;

import manifold.ext.props.rt.api.val;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.bukkit.state.StateX;
import org.moxqeon.bukkit.state.api.IState;
import org.moxqeon.bukkit.state.api.StateMergeMode;
import org.moxqeon.bukkit.state.core.StateData;

public final class StateMergeEvent extends StateEvent {
    public static final HandlerList HANDLERS = new HandlerList();

    @NotNull @val StateData main;

    @NotNull @val StateData other;

    @NotNull @val StateMergeMode mergeMode;

    public StateMergeEvent(@NotNull Entity entity, @NotNull IState state, @NotNull StateData main, @NotNull StateData other, @NotNull StateMergeMode mergeMode) {
        super(entity, state);
        this.main = main;
        this.other = other;
        this.mergeMode = mergeMode;
    }

    public StateMergeEvent(@NotNull StateX stateX, @NotNull Entity entity, @NotNull String stateName, @NotNull StateData main, @NotNull StateData other, @NotNull StateMergeMode mergeMode) {
        super(entity, stateX.getStateManager().get(stateName));
        this.main = main;
        this.other = other;
        this.mergeMode = mergeMode;
    }

    @Override @NotNull public HandlerList getHandlers() {
        return HANDLERS;
    }

    @Override public boolean isCancelled() {
        return isCancelled;
    }

    @Override public void setCancelled(boolean cancelled) {
        this.isCancelled = cancelled;
    }

    @NotNull public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}