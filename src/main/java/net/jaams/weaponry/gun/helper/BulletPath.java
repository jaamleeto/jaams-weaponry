package net.jaams.weaponry.gun.helper;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BulletPath {
    public static final TagKey<Block> PASSES = tag("bullet_passes");
    public static final TagKey<Block> FRAGILE = tag("bullet_fragile");

    public record Trace(@Nullable BlockHitResult block, List<BlockPos> soft) {
    }

    private BulletPath() {
    }

    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.parse("jaams_weaponry:" + name));
    }

    public static Trace trace(Level level, Vec3 from, Vec3 to, Entity bullet, boolean leaves, Set<BlockPos> open) {
        return trace(level, from, to, bullet, leaves, open, (state) -> false);
    }

    public static boolean isClear(Level level, Vec3 from, Vec3 to, Entity bullet, boolean leaves,
            Predicate<BlockState> fragile) {
        return trace(level, from, to, bullet, leaves, Set.of(), fragile).block() == null;
    }

    private static Trace trace(Level level, Vec3 from, Vec3 to, Entity bullet, boolean leaves, Set<BlockPos> open,
            Predicate<BlockState> ignored) {
        List<BlockPos> soft = new ArrayList<>(0);
        CollisionContext context = CollisionContext.of(bullet);
        BlockHitResult hit = BlockGetter.<BlockHitResult, Level>traverseBlocks(from, to, level, (blocks, pos) -> {
            BlockState state = blocks.getBlockState(pos);
            if (state.isAir() || open.contains(pos)) {
                return null;
            }
            if (state.is(Blocks.COBWEB) || leaves && state.is(PASSES)) {
                soft.add(pos.immutable());
                return null;
            }
            VoxelShape shape = state.getCollisionShape(blocks, pos, context);
            if (shape.isEmpty() || ignored.test(state)) {
                return null;
            }
            return blocks.clipWithInteractionOverride(from, to, pos, shape, state);
        }, (blocks) -> null);
        return new Trace(hit, soft);
    }
}
