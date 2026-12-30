package org.moxqeon.bukkit.state.api;

import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

public interface IStateTicker {
    void tick(@NotNull Entity entity, @NotNull IStateData stateData);
}