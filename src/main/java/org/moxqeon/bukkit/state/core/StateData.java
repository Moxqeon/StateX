package org.moxqeon.bukkit.state.core;

import org.moxqeon.bukkit.state.api.IStateData;

public final class StateData implements IStateData {
    private int duration;
    private int layer;

    public StateData(int duration, int layer) {
        this.duration = duration;
        this.layer = layer;
    }

    @Override
    public int getDuration() {
        return duration;
    }

    @Override
    public void setDuration(int duration) {
        this.duration = duration;
    }

    @Override
    public int getLayer() {
        return layer;
    }

    @Override
    public void setLayer(int layer) {
        this.layer = layer;
    }
}