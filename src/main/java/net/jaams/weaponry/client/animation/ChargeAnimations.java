package net.jaams.weaponry.client.animation;

import java.util.Locale;

import javax.annotation.Nullable;

import net.jaams.weaponry.data.ChargeAnimationEntry;
import net.jaams.weaponry.data.RangedItemData;
import net.jaams.weaponry.data.ThrowableItemData;
import net.jaams.weaponry.data.ThrowableTypeData;
import net.jaams.weaponry.item.CompoundBowItem;
import net.jaams.weaponry.item.FlatBowItem;
import net.jaams.weaponry.item.GreatCrossbowItem;
import net.jaams.weaponry.item.HuntersBowItem;
import net.jaams.weaponry.item.HuntersCrossbowItem;
import net.jaams.weaponry.item.RoyalBowItem;
import net.jaams.weaponry.item.RoyalCrossbowItem;
import net.jaams.weaponry.item.ShortBowItem;
import net.jaams.weaponry.item.StakeCrossbowItem;
import net.jaams.weaponry.util.ModCompats;
import net.jaams.weaponry.util.ModTags;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ChargeAnimations {
    private static final AnimationTagCache<ChargeAnimationEntry> PARSED = new AnimationTagCache<>(
            ChargeAnimationEntry.class, "throw_motion", "pull_over");

    private static final int DEFAULT_MIN_TICKS = 4;
    private static final int DEFAULT_MAX_TICKS = 20;

    private ChargeAnimations() {
    }

    public static boolean isCharging(Player player, InteractionHand hand) {
        if (!player.isUsingItem() || player.getUsedItemHand() != hand || AssaultAnimations.isActive(player, hand))
            return false;
        ItemStack stack = player.getItemInHand(hand);
        UseAnim use = stack.getUseAnimation();
        if (!isDrawn(stack))
            return use == UseAnim.SPEAR;
        return use == UseAnim.BOW || use == UseAnim.CROSSBOW && !CrossbowItem.isCharged(stack);
    }

    private static boolean isDrawn(ItemStack stack) {
        return stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem
                || ModCompats.isSlingshot(stack);
    }

    @Nullable
    public static ChargePose.Settings settings(ItemStack stack) {
        boolean slingshot = ModCompats.isSlingshot(stack);
        ChargeAnimationEntry data = slingshot ? RangedItemData.getData(stack).map(d -> d.animation).orElse(null)
                : ThrowableItemData.getData(stack).map(d -> d.animation).orElse(null);
        CompoundTag tag = stack.getTag();
        ChargeAnimationEntry own = tag != null && tag.contains("ChargeAnimation", Tag.TAG_COMPOUND)
                ? PARSED.get(tag.getCompound("ChargeAnimation"))
                : null;
        String pose = slingshot ? "SLINGSHOT" : isDrawn(stack) ? bowOf(stack) : poseOf(stack);
        pose = choose(data == null ? null : data.pose, pose);
        pose = choose(tag == null ? null : tag.getString("ChargePose"), pose);
        pose = choose(own == null ? null : own.pose, pose);
        if (pose == null || pose.equals("NONE"))
            return null;
        ChargePose.Settings s = ChargePose.preset(pose);
        if (stack.getItem() instanceof CrossbowItem && stack.getUseDuration() < 1000)
            s.ticks = Math.max(1.0F, stack.getUseDuration() - 3.0F);
        else if (!isDrawn(stack))
            s.ticks = Math.max(1.0F, Math.min(maxTicks(stack), stack.getUseDuration()));
        apply(s, data);
        apply(s, own);
        return s;
    }

    public static boolean isThrown(ItemStack stack, float ticks) {
        if (isDrawn(stack))
            return false;
        if (EnchantmentHelper.getRiptide(stack) > 0)
            return false;
        if (!ModCompats.isThrowableActive(stack) && ThrowableItemData.getData(stack).isEmpty())
            return ticks >= DEFAULT_MIN_TICKS;
        boolean ends = ticks >= stack.getUseDuration() - 1.5F;
        return switch (ModCompats.getThrowableThrowMode(stack)) {
            case INSTANT_ON_RIGHT_CLICK -> false;
            case CHARGE_AND_FINISH_USING -> ends;
            default -> ends || ticks >= minTicks(stack);
        };
    }

    private static int minTicks(ItemStack stack) {
        return ticks(stack, "ThrowableMinChargeTicks", ThrowableItemData.getData(stack)
                .map(data -> data.throwable == null ? null : data.throwable.min_charge_ticks).orElse(null), true,
                DEFAULT_MIN_TICKS);
    }

    private static int maxTicks(ItemStack stack) {
        return ticks(stack, "ThrowableMaxChargeTicks", ThrowableItemData.getData(stack)
                .map(data -> data.throwable == null ? null : data.throwable.max_charge_ticks).orElse(null), false,
                DEFAULT_MAX_TICKS);
    }

    private static int ticks(ItemStack stack, String key, @Nullable Integer data, boolean min, int none) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(key, Tag.TAG_ANY_NUMERIC) && tag.getInt(key) >= 0)
            return tag.getInt(key);
        if (data != null && data >= 0)
            return data;
        ThrowableTypeData type = typeOfThrow(stack, tag);
        if (type == null)
            return none;
        return min ? ThrowableTypeData.getMinChargeTicks(type.name) : ThrowableTypeData.getMaxChargeTicks(type.name);
    }

    @Nullable
    private static ThrowableTypeData typeOfThrow(ItemStack stack, @Nullable CompoundTag tag) {
        if (tag != null) {
            for (ThrowableTypeData type : ThrowableTypeData.ALL_TYPES) {
                if (tag.getBoolean(type.forceNbtKey))
                    return type;
            }
        }
        return ThrowableTypeData.getType(stack);
    }

    @Nullable
    private static String choose(@Nullable String name, @Nullable String other) {
        String pose = ChargePose.name(name);
        return pose == null ? other : pose;
    }

    @Nullable
    private static String bowOf(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof ShortBowItem)
            return "SHORT_BOW";
        if (item instanceof FlatBowItem)
            return "LONG_BOW";
        if (item instanceof CompoundBowItem)
            return "COMPOUND_BOW";
        if (item instanceof HuntersBowItem)
            return "BOW";
        if (item instanceof RoyalBowItem)
            return "ROYAL_BOW";
        if (item instanceof HuntersCrossbowItem)
            return "CROSSBOW";
        if (item instanceof GreatCrossbowItem)
            return "HEAVY_CROSSBOW";
        if (item instanceof RoyalCrossbowItem)
            return "ROYAL_CROSSBOW";
        if (item instanceof StakeCrossbowItem)
            return "STAKE_CROSSBOW";
        if (stack.is(ModTags.ROYAL_BOWS))
            return "ROYAL_BOW";
        if (stack.is(ModTags.ROYAL_CROSSBOWS))
            return "ROYAL_CROSSBOW";
        if (item instanceof CrossbowItem)
            return stack.is(ModTags.CROSSBOWS) ? "CROSSBOW" : null;
        return stack.is(ModTags.BOWS) ? "BOW" : null;
    }

    @Nullable
    private static String poseOf(ItemStack stack) {
        if (stack.is(ModTags.SMOKE_BOMBS))
            return "STONE";
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("ThrowableTrait") && !tag.getBoolean("ThrowableTrait"))
            return null;
        boolean custom = tag != null && tag.getBoolean("ThrowableTrait") || ThrowableItemData.getData(stack)
                .map(data -> data.throwable != null && Boolean.TRUE.equals(data.throwable.throw_enabled)).orElse(false);
        if (!custom && !ModCompats.isThrowableActive(stack))
            return null;
        if (stack.is(Items.TRIDENT) && !custom && (tag == null || !tag.getBoolean("ForceTridentThrowable")))
            return null;
        return poseOfType(typeOf(stack, tag));
    }

    private static String typeOf(ItemStack stack, @Nullable CompoundTag tag) {
        if (tag != null) {
            for (ThrowableTypeData type : ThrowableTypeData.ALL_TYPES) {
                if (tag.getBoolean(type.forceNbtKey))
                    return type.name;
            }
        }
        String projectile = ThrowableItemData.getData(stack)
                .map(data -> data.throwable == null ? null : data.throwable.projectile).orElse(null);
        if (projectile != null) {
            String name = projectile.substring(projectile.indexOf(':') + 1).trim().toUpperCase(Locale.ROOT)
                    .replace("_PROJECTILE", "");
            for (ThrowableTypeData type : ThrowableTypeData.ALL_TYPES) {
                if (type.name.equals(name))
                    return name;
            }
        }
        for (ThrowableTypeData type : ThrowableTypeData.ALL_TYPES) {
            if (stack.is(type.tag))
                return type.name;
        }
        return "";
    }

    private static String poseOfType(String type) {
        return switch (type) {
            case "SPEAR", "ROYAL_SPEAR", "TRIDENT", "BROOM" -> "SPEAR";
            case "KUNAI", "PRONGED_KUNAI" -> "KNIFE";
            case "SHARP_STONE" -> "SHARD";
            case "SHURIKEN" -> "STAR";
            case "GIANT_SHURIKEN" -> "GIANT_STAR";
            case "RING" -> "RING";
            case "AXE", "CLEAVER", "ROYAL_AXE" -> "AXE";
            case "HUNTERS_BOOMERANG" -> "BOOMERANG";
            default -> "STONE";
        };
    }

    private static void apply(ChargePose.Settings s, @Nullable ChargeAnimationEntry data) {
        if (data == null)
            return;
        s.hand = or(data.hand, s.hand);
        s.arm = or(data.arm, s.arm);
        s.point = or(data.point, s.point);
        if (data.point != null)
            s.fromPoint = null;
        s.flat = or(data.flat, s.flat);
        s.pull = or(data.pull, s.pull);
        s.slide = GunAnimations.or(data.slide, s.slide);
        s.shake = GunAnimations.or(data.shake, s.shake);
        s.ticks = GunAnimations.or(data.ticks, s.ticks);
        s.throwHand = Boolean.FALSE.equals(data.throw_motion) ? null : or(data.throw_hand, s.throwHand);
        s.throwArm = or(data.throw_arm, s.throwArm);
        s.throwPoint = or(data.throw_point, s.throwPoint);
        s.pullArm = or(data.pull_arm, s.pullArm);
        s.size = GunAnimations.or(data.size, s.size);
        if (data.pull_over != null)
            s.pullOver = data.pull_over;
        s.weight = GunAnimations.or(data.weight, s.weight);
        if (data.pulls != null)
            s.pulls = Math.max(1, data.pulls);
        if (s.grip != null && data.grip != null && data.grip.length == 2)
            s.grip = data.grip;
        if (s.string != null && data.string != null && data.string.length == 3)
            s.string = data.string;
        if (data.stages != null && data.stages.length == 2)
            s.stages = data.stages;
        if (s.helpHand != null)
            s.helpHand = or(data.help_hand, s.helpHand);
        if (data.pull_place != null && data.pull_place.length == 2)
            s.pullPlace = data.pull_place;
    }

    private static float[] or(@Nullable float[] value, @Nullable float[] other) {
        return value != null && value.length == 3 ? value : other;
    }
}
