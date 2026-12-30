package org.moxqeon.bukkit.state.hook.mythic;


import io.lumine.mythic.api.adapters.AbstractEntity;
import io.lumine.mythic.api.config.MythicLineConfig;
import io.lumine.mythic.api.skills.ITargetedEntitySkill;
import io.lumine.mythic.api.skills.SkillMetadata;
import io.lumine.mythic.api.skills.SkillResult;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.bukkit.state.StateX;

public final class MechanicStateRemove implements ITargetedEntitySkill {
    private final StateX stateX;
    private final String stateName;

    public MechanicStateRemove(@NotNull StateX stateX, @NotNull MythicLineConfig lineConfig) {
        this.stateX = stateX;
        stateName = lineConfig.getString(new String[]{"s", "state"}, null);
    }

    @Override
    public SkillResult castAtEntity(SkillMetadata skillMetadata, AbstractEntity abstractEntity) {
        if (stateName == null)
            return SkillResult.INVALID_CONFIG;
        stateX.getStateManager().removeData(abstractEntity.getBukkitEntity(), stateName);
        return SkillResult.SUCCESS;
    }
}
