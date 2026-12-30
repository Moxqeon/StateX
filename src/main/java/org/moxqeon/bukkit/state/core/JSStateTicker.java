package org.moxqeon.bukkit.state.core;

import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.bukkit.state.api.IStateData;
import org.moxqeon.bukkit.state.api.IStateTicker;
import org.moxqeon.module.script.JavaScriptFunction;

public final class JSStateTicker implements IStateTicker {
    @NotNull
    private final JavaScriptFunction function;

    public JSStateTicker(@NotNull JavaScriptFunction function) {
        this.function = function;
    }

    @Override
    public void tick(@NotNull Entity entity, @NotNull IStateData stateData) {
        function.invoke(entity, stateData);
    }
}