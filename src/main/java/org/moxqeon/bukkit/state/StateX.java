package org.moxqeon.bukkit.state;

import com.google.common.base.Preconditions;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.bukkit.state.core.StateManager;
import org.moxqeon.bukkit.state.hook.mythic.HookMythic;

public final class StateX extends JavaPlugin {
    public static final String NAMESPACE = "statex";

    private static StateX instance;

    public static StateX instance() {
        return Preconditions.checkNotNull(instance);
    }

    private StateManager stateManager;
    private HookMythic hookMythic;

    @Override
    public void onEnable() {
        Preconditions.checkState(instance == null, "Plugin shouldn't be enabled multiple times");
        instance = this;
        stateManager = new StateManager(this);
        Bukkit.getPluginManager().registerEvents(stateManager, this);
        hookMythic = new HookMythic(this);
        Bukkit.getPluginManager().registerEvents(hookMythic, this);
    }

    @Override
    public void onDisable() {
        Preconditions.checkState((instance != null), "Plugin is not enabled");
        instance = null;
    }

    @NotNull
    public StateManager getStateManager() {
        return stateManager;
    }
}
