package org.moxqeon.bukkit.state.api;

import org.jetbrains.annotations.NotNull;

public interface IStateData {
    int getDuration();

    void setDuration(int duration);

    int getLayer();

    void setLayer(int layer);

    default void mergeWith(@NotNull IStateData stateData, @NotNull StateMergeMode stateMergeMode) {
        switch (stateMergeMode) {
            case DURATION:
                setDuration(getDuration() + stateData.getDuration());
                break;
            case LAYER:
                setLayer(getLayer() + stateData.getLayer());
                break;
            case BOTH:
                setDuration(getDuration() + stateData.getDuration());
                setLayer(getLayer() + stateData.getLayer());
                break;
        }
    }
}