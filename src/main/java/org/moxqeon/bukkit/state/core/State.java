package org.moxqeon.bukkit.state.core;

import manifold.ext.props.rt.api.override;
import manifold.ext.props.rt.api.val;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.moxqeon.bukkit.state.api.IState;
import org.moxqeon.bukkit.state.api.IStateTicker;
import org.moxqeon.bukkit.state.api.StateType;

public class State implements IState {
    @NotNull
    @val StateManager manager;

    @NotNull
    @override @val NamespacedKey key;

    @NotNull
    @override @val String name;

    @override @val int naturalDecrease;

    @val boolean doExpireAfterDeath;

    @NotNull
    @override @val StateType stateType;

    @Nullable
    @val IStateTicker ticker;

    @Nullable
    @val IStateTicker asyncTicker;

    public State(@NotNull StateManager manager, @NotNull NamespacedKey key, @NotNull String name,
                 int naturalDecrease, boolean doExpireAfterDeath, @NotNull StateType stateType,
                 @Nullable IStateTicker ticker, @Nullable IStateTicker asyncTicker) {
        this.manager = manager;
        this.key = key;
        this.name = name;
        this.naturalDecrease = naturalDecrease;
        this.doExpireAfterDeath = doExpireAfterDeath;
        this.stateType = stateType;
        this.ticker = ticker;
        this.asyncTicker = asyncTicker;
    }

    @Override
    public boolean doExpireAfterDeath() {
        return doExpireAfterDeath;
    }

    @Override
    @NotNull
    public StateType getStateType() {
        return stateType;
    }

    @Override
    public void tick(@NotNull Entity owner, @NotNull StateData data) {
        data.setDuration(data.getDuration() - this.naturalDecrease);
        if (ticker != null) ticker.tick(owner, data);
        if (asyncTicker != null) manager.execute(() -> asyncTicker.tick(owner, data));
    }
}