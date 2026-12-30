package org.moxqeon.bukkit.state.event;

import manifold.ext.props.rt.api.val;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.bukkit.state.api.IState;

public final class StateExpireEvent extends StateEvent {
    public enum ExpireReason {
        DURATION, LAYERS, DEATH
    }

    public static final HandlerList HANDLERS = new HandlerList();

    @NotNull
    @val ExpireReason reason;

    public StateExpireEvent(@NotNull Entity entity, @NotNull IState state, @NotNull ExpireReason reason) {
        super(entity, state);
        this.reason = reason;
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