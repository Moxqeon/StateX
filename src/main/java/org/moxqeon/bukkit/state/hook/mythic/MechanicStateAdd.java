package org.moxqeon.bukkit.state.hook.mythic;

import io.lumine.mythic.api.adapters.AbstractEntity;
import io.lumine.mythic.api.config.MythicLineConfig;
import io.lumine.mythic.api.skills.ITargetedEntitySkill;
import io.lumine.mythic.api.skills.SkillMetadata;
import io.lumine.mythic.api.skills.SkillResult;
import io.lumine.mythic.api.skills.placeholders.PlaceholderInt;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.bukkit.state.StateX;
import org.moxqeon.bukkit.state.api.StateMergeMode;
import org.moxqeon.bukkit.state.core.StateData;

public final class MechanicStateAdd implements ITargetedEntitySkill {
    private final StateX stateX;
    private final String stateName;
    private final PlaceholderInt duration;
    private final PlaceholderInt layers;
    private final StateMergeMode mergeMode;

    public MechanicStateAdd(@NotNull StateX stateX, @NotNull MythicLineConfig lineConfig) {
        this.stateX = stateX;
        stateName = lineConfig.getString(new String[]{"s", "state"}, null);
        duration = lineConfig.getPlaceholderInteger(new String[]{"d", "dur", "duration"}, 20);
        layers = lineConfig.getPlaceholderInteger(new String[]{"l", "layers"}, 1);
        mergeMode = StateMergeMode.valueOf(lineConfig.getString(new String[]{"m", "merge"}, "BOTH"));
    }

    @Override
    public SkillResult castAtEntity(SkillMetadata skillMetadata, AbstractEntity abstractEntity) {
        if (stateName == null)
            return SkillResult.INVALID_CONFIG;
        int duration = this.duration.get(skillMetadata);
        int layers = this.layers.get(skillMetadata);
        StateData data = new StateData(duration, layers);
        stateX.getStateManager().addData(abstractEntity.getBukkitEntity(), stateName, data, mergeMode);
        return SkillResult.SUCCESS;
    }
}
