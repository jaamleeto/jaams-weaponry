package net.jaams.weaponry.handler.gun;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class BulletFireHandler {
    private record Fire(ResourceKey<Level> dimension, BlockPos pos, long end) {
    }

    private static final List<Fire> FIRES = new ArrayList<>();

    public static void track(ServerLevel level, BlockPos pos, int ticks) {
        if (ticks > 0) {
            FIRES.add(new Fire(level.dimension(), pos.immutable(), level.getGameTime() + ticks));
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || FIRES.isEmpty() || !(event.level instanceof ServerLevel level)) {
            return;
        }
        for (Iterator<Fire> it = FIRES.iterator(); it.hasNext();) {
            Fire fire = it.next();
            if (fire.dimension() != level.dimension() || level.getGameTime() < fire.end()) {
                continue;
            }
            it.remove();
            if (level.isLoaded(fire.pos()) && level.getBlockState(fire.pos()).getBlock() instanceof BaseFireBlock) {
                level.removeBlock(fire.pos(), false);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        FIRES.clear();
    }
}
