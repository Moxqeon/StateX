package org.moxqeon.bukkit.state.core;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.moxqeon.api.serialize.StringSerializable;
import org.moxqeon.bukkit.module.persistent.SimplePersistentDataType;
import org.moxqeon.bukkit.state.StateX;
import org.moxqeon.bukkit.state.api.StateMergeMode;
import org.moxqeon.bukkit.state.event.StateAddEvent;
import org.moxqeon.bukkit.state.event.StateMergeEvent;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class StateContainer implements StringSerializable {
    public static final SimplePersistentDataType<StateContainer> PERSISTENT =
            new SimplePersistentDataType<StateContainer>(StateContainer.class) {
            };

    @NotNull
    private final Entity owner;

    @NotNull
    private final Map<String, StateData> dataMap = new ConcurrentHashMap<String, StateData>();

    public StateContainer(@NotNull Entity owner) {
        this.owner = owner;
    }

    @NotNull
    public Entity getOwner() {
        return owner;
    }

    public void addData(@NotNull String stateName, @NotNull StateData data, @NotNull StateMergeMode mergeMode) {
        if (dataMap.containsKey(stateName)) {
            StateData main = dataMap.get(stateName);
            StateMergeEvent event = new StateMergeEvent(StateX.instance(), owner, stateName, main, data, mergeMode);
            if (event.callEvent())
                main.mergeWith(data, mergeMode);
        } else {
            StateAddEvent event = new StateAddEvent(StateX.instance(), owner, stateName, data);
            if (event.callEvent())
                dataMap.put(stateName, data);
        }
    }

    public void addData(@NotNull StateContainer other, @NotNull StateMergeMode mergeMode) {
        for (Map.Entry<String, StateData> entry : other.dataMap.entrySet()) {
            String stateName = entry.getKey();
            if (dataMap.containsKey(stateName)) {
                StateData mainData = dataMap.get(stateName);
                StateData otherData = entry.getValue();
                StateMergeEvent event = new StateMergeEvent(StateX.instance(), owner, stateName, mainData, otherData, mergeMode);
                if (event.callEvent())
                    mainData.mergeWith(otherData, mergeMode);
            } else {
                StateData data = other.dataMap.get(stateName);
                StateAddEvent event = new StateAddEvent(StateX.instance(), owner, stateName, data);
                if (event.callEvent())
                    dataMap.put(stateName, data);
            }
            other.dataMap.remove(stateName);
        }
    }

    public void writeData(@NotNull String key, @NotNull StateData data) {
        dataMap.put(key, data);
    }

    public void removeData(@NotNull String key) {
        dataMap.remove(key);
    }

    @Nullable
    public StateData getData(@NotNull String key) {
        return dataMap.get(key);
    }

    @NotNull
    public Set<String> getKeys() {
        return dataMap.keySet();
    }

    public boolean isEmpty() {
        return dataMap.isEmpty();
    }

    public boolean contains(@NotNull String key) {
        return dataMap.containsKey(key);
    }

    @Override
    public String toString() {
        return "StateContainer{dataMap=" + dataMap + "}";
    }

    @Override
    @NotNull
    public String serialize() {
        StringBuilder sb = new StringBuilder();
        sb.append(owner.getUniqueId());
        for (Map.Entry<String, StateData> entry : dataMap.entrySet())
            sb.append(entry.getKey()).append(":").append(entry.getValue().getDuration()).append(":")
                    .append(entry.getValue().getLayer()).append(";");
        String result = sb.toString();
        return result.substring(0, result.length() - 1);
    }

    @NotNull
    public static StateContainer deserialize(@NotNull String s) {
        String uuid = s.substring(0, 36);
        StateContainer result = new StateContainer(Bukkit.getEntity(UUID.fromString(uuid)));
        String[] tmp = s.substring(36).split(";");
        for (String compound : tmp) {
            String[] obj = compound.split(":");
            result.dataMap.put(obj[0], new StateData(Integer.parseInt(obj[1]), Integer.parseInt(obj[2])));
        }
        return result;
    }
}