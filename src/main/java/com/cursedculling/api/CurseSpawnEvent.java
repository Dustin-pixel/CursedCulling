package com.cursedculling.api;

import com.cursedculling.entity.CurseGrade;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

/**
 * Posted on the NeoForge game bus before a curse spawns near a village.
 * Cancel it to stop the spawn (Create: Cursed's Curse Ward does this).
 */
public class CurseSpawnEvent extends Event implements ICancellableEvent {
    private final ServerLevel level;
    private final BlockPos pos;
    private final CurseGrade grade;

    public CurseSpawnEvent(ServerLevel level, BlockPos pos, CurseGrade grade) {
        this.level = level;
        this.pos = pos;
        this.grade = grade;
    }

    public ServerLevel getLevel() { return level; }
    public BlockPos getPos() { return pos; }
    public CurseGrade getGrade() { return grade; }
}
