package org.moxqeon.bukkit.state.hook.mythic;

import io.lumine.mythic.bukkit.events.MythicMechanicLoadEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.bukkit.state.StateX;

public final class HookMythic implements Listener {
    @NotNull
    private final StateX stateX;

    public HookMythic(@NotNull StateX stateX) {
        this.stateX = stateX;
    }

    @EventHandler
    private void onMythicMechanicLoad(MythicMechanicLoadEvent event) {
        switch (event.getMechanicName().toUpperCase()) {
            case "STATEADD":
                event.register(new MechanicStateAdd(stateX, event.getConfig()));
                break;
            case "STATEREMOVE":
                event.register(new MechanicStateRemove(stateX, event.getConfig()));
                break;
            case "STATEWRITE":
                event.register(new MechanicStateWrite(stateX, event.getConfig()));
                break;
        }
    }
}
