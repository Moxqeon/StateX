package org.moxqeon.bukkit.state.event;

import manifold.ext.props.rt.api.val;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.bukkit.state.api.IState;

public abstract class StateEvent extends Event implements Cancellable {
    @NotNull
    @val Entity entity;

    @NotNull
    @val IState state;

    protected boolean isCancelled = false;

    protected StateEvent(@NotNull Entity entity, @NotNull IState state) {
        super(!Bukkit.isPrimaryThread());
        this.entity = entity;
        this.state = state;
    }

    @NotNull
    public Entity getEntity() {
        return entity;
    }

    @NotNull
    public IState getState() {
        return state;
    }
}