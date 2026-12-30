package org.moxqeon.bukkit.state.api;

import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.bukkit.api.Constructor;
import org.moxqeon.bukkit.state.StateX;
import org.moxqeon.bukkit.state.core.StateData;

public interface IState extends Keyed {
    NamespacedKey ENTRY_KEY = Constructor.namespacedKey(StateX.NAMESPACE, "state_list");

    @NotNull
    String getName();

    int getNaturalDecrease();

    boolean doExpireAfterDeath();

    @NotNull
    StateType getStateType();

    void tick(@NotNull Entity owner, @NotNull StateData data);
}