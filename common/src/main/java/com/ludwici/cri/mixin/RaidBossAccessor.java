package com.ludwici.cri.mixin;

import com.necro.raid.dens.common.data.raid.RaidBoss;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = RaidBoss.class, remap = false)
public interface RaidBossAccessor {
    @Accessor("isAdventure")
    boolean cri$isAdventure();
}
