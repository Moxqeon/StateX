package org.moxqeon.bukkit.state.core;

import com.google.common.base.Preconditions;
import com.google.common.collect.Sets;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.event.world.WorldUnloadEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.moxqeon.bukkit.api.Constructor;
import org.moxqeon.bukkit.module.script.JavaScriptEventExecutor;
import org.moxqeon.bukkit.module.script.ProxyEngineBukkit;
import org.moxqeon.bukkit.module.thread.SimpleTaskManager;
import org.moxqeon.bukkit.state.StateX;
import org.moxqeon.bukkit.state.api.IState;
import org.moxqeon.bukkit.state.api.IStateTicker;
import org.moxqeon.bukkit.state.api.StateMergeMode;
import org.moxqeon.bukkit.state.api.StateType;
import org.moxqeon.bukkit.state.event.StateExpireEvent;
import org.moxqeon.bukkit.util.PluginUtil;
import org.moxqeon.module.script.JavaScriptFunction;
import org.moxqeon.util.FileUtil;

import javax.script.ScriptContext;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class StateManager extends SimpleTaskManager implements Listener {
    private final Map<NamespacedKey, IState> stateMap = new HashMap<>();
    private final Map<String, Set<UUID>> worldStateMap = new HashMap<>();
    private final List<String> disabledWorlds;

    public StateManager(@NotNull StateX stateX) {
        super(stateX.getConfig().getConfigurationSection("ThreadPool"));
        disabledWorlds = stateX.getConfig().getStringList("DisabledWorlds");
        File importFile = FileUtil.subFile(stateX.getDataFolder(), "script.yml");
        File scriptDir = FileUtil.subFile(stateX.getDataFolder(), "script");
        ProxyEngineBukkit engine = new ProxyEngineBukkit();
        try {
            if (!importFile.exists()) PluginUtil.write(stateX, "script.yml", importFile, StandardCharsets.UTF_8);
            YamlConfiguration config = YamlConfiguration.loadConfiguration(importFile);
            engine.importClass(config);
            engine.importClass(EventPriority.class);
            File exampleScript = FileUtil.subFile(scriptDir, "example.js");
            if (!exampleScript.exists()) PluginUtil.write(stateX, "example.js", exampleScript, StandardCharsets.UTF_8);
            for (File file : FileUtil.existingFiles(scriptDir)) {
                if (!file.getName().endsWith(".js")) continue;
                String fileName = file.getName().replaceLast(".js", "");
                ScriptContext context = engine.getOrCreateContext(Constructor.namespacedKey(StateX.NAMESPACE, fileName, true));
                engine.runScript(context, file);
                NamespacedKey key = Constructor.namespacedKey(StateX.NAMESPACE, context.get("key"));
                String name = Preconditions.checkNotNull(context.get("name"));
                StateType type = context.get("type");
                if (type == null) type = StateType.NEUTRAL;
                JavaScriptFunction tick = context.getFunction("tick");
                IStateTicker ticker = tick != null ? new JSStateTicker(tick) : null;
                JavaScriptFunction asyncTick = context.getFunction("asyncTick");
                IStateTicker asyncTicker = asyncTick != null ? new JSStateTicker(asyncTick) : null;
                int naturalDecrease = context.getOrDefault("naturalDecrease",
                        stateX.getConfig().getInt("State.Defaults.NaturalDecrease"));
                boolean expireAfterDeath = context.getOrDefault("expireAfterDeath",
                        stateX.getConfig().getBoolean("State.Defaults.ExpiresAfterDeath"));
                stateMap.put(key, new State(this, key, name, naturalDecrease, expireAfterDeath, type, ticker, asyncTicker));
                Map<String, EventPriority> eventMap = context.get("events");
                if (eventMap == null) continue;
                for (Map.Entry<String, EventPriority> entry : eventMap.entrySet()) {
                    Class<? extends Event> eventClass = Class.forName(entry.getKey()).asSubclass(Event.class);
                    String functionName = "on" + eventClass.getSimpleName();
                    JavaScriptFunction function = context.getFunction(functionName);
                    EventPriority priority = entry.getValue();
                    JavaScriptEventExecutor eventExecutor = new JavaScriptEventExecutor(eventClass, function, priority, false);
                    eventExecutor.register(stateX);
                }
            }
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }

        Runnable task = () -> {
            waitForDone();
            for (String worldName : worldStateMap.keySet()) {
                World world = Bukkit.getWorld(worldName);
                for (UUID uuid : worldStateMap.get(worldName)) {
                    Entity entity = world.getEntity(uuid);
                    if (entity == null) worldStateMap.get(worldName).remove(uuid);
                    else if (entity.isValid() && !entity.isDead())
                        writeData(entity, tickData(entity, readData(entity)));
                }
            }
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!player.isDead() && !disabledWorlds.contains(player.getWorld().getName()))
                    writeData(player, tickData(player, readData(player)));
            }
        };
        Bukkit.getScheduler().runTaskTimer(stateX, task, 0, 1);
        for (World world : Bukkit.getWorlds()) {
            String worldName = world.getName();
            if (!disabledWorlds.contains(worldName))
                worldStateMap.put(world.getName(), Sets.<UUID>newConcurrentHashSet());
        }
    }

    public void register(@NotNull IState state) {
        stateMap.put(state.getKey(), state);
    }

    @Nullable
    public IState get(@NotNull NamespacedKey key) {
        return stateMap.get(key);
    }

    @Nullable
    public IState get(@NotNull String key) {
        return stateMap.get(Constructor.namespacedKey(StateX.NAMESPACE, key));
    }

    public boolean hasState(@NotNull Entity entity, @NotNull NamespacedKey key) {
        Preconditions.checkArgument(key.namespace().equals(StateX.NAMESPACE));
        return hasState(entity, key.value());
    }

    public boolean hasState(@NotNull Entity entity, @NotNull String key) {
        StateContainer data = readData(entity);
        return data != null && data.contains(key);
    }

    @Nullable
    public StateContainer readData(@NotNull Entity entity) {
        PersistentDataContainer container = entity.getPersistentDataContainer();
        if (container.has(IState.ENTRY_KEY, StateContainer.PERSISTENT))
            return container.get(IState.ENTRY_KEY, StateContainer.PERSISTENT);
        return null;
    }

    public void addData(@NotNull Entity entity, @NotNull String stateName, @NotNull StateData data,
                        @NotNull StateMergeMode mergeMode) {
        StateContainer container = readData(entity);
        if (container == null) container = new StateContainer(entity);
        container.addData(stateName, data, mergeMode);
        writeData(entity, container);
    }

    public void removeData(@NotNull Entity entity, @NotNull String stateName) {
        StateContainer container = readData(entity);
        if (container != null) container.removeData(stateName);
        writeData(entity, container);
    }

    public void writeData(@NotNull Entity entity, @NotNull String stateName, @NotNull StateData data) {
        StateContainer container = readData(entity);
        if (container == null) container = new StateContainer(entity);
        container.writeData(stateName, data);
        writeData(entity, container);
    }

    public void writeData(@NotNull Entity entity, @Nullable StateContainer container) {
        PersistentDataContainer persistentDataContainer = entity.getPersistentDataContainer();
        if (container == null) {
            persistentDataContainer.remove(IState.ENTRY_KEY);
            if (!(entity instanceof Player))
                worldStateMap.get(entity.getWorld().getName()).remove(entity.getUniqueId());
        } else {
            persistentDataContainer.set(IState.ENTRY_KEY, StateContainer.PERSISTENT, container);
            if (!(entity instanceof Player)) worldStateMap.get(entity.getWorld().getName()).add(entity.getUniqueId());
        }
    }

    @Nullable
    private StateContainer tickData(@NotNull Entity entity, @Nullable StateContainer container) {
        if (container == null) return container;
        Set<String> expires = new HashSet<>();
        for (String key : container.getKeys()) {
            IState state = get(key);
            StateData stateData = container.getData(key);
            state.tick(entity, stateData);
            if (stateData.getDuration() <= 0) {
                Bukkit.getPluginManager().callEvent(new StateExpireEvent(entity, state, StateExpireEvent.ExpireReason.DURATION));
                expires.add(key);
            }
            if (stateData.getLayer() <= 0) {
                Bukkit.getPluginManager().callEvent(new StateExpireEvent(entity, state, StateExpireEvent.ExpireReason.LAYERS));
                expires.add(key);
            }
        }
        for (String expire : expires) container.removeData(expire);
        return container.isEmpty() ? null : container;
    }

    @NotNull
    public List<String> getDisabledWorlds() {
        return disabledWorlds;
    }

    @EventHandler
    private void onWorldLoad(@NotNull WorldLoadEvent event) {
        String worldName = event.getWorld().getName();
        if (!disabledWorlds.contains(worldName))
            worldStateMap.put(event.getWorld().getName(), Sets.<UUID>newConcurrentHashSet());
    }

    @EventHandler
    private void onWorldUnload(@NotNull WorldUnloadEvent event) {
        worldStateMap.remove(event.getWorld().getName());
    }
}