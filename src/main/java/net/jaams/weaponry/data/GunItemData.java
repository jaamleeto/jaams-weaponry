package net.jaams.weaponry.data;

import net.jaams.weaponry.condition.ConditionSource;
import net.minecraft.world.item.ItemStack;

import net.jaams.weaponry.loader.GunModifierLoader;

import java.util.Optional;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

import com.google.gson.JsonElement;

public class GunItemData {
    public List<String> target = new ArrayList<>();
    public Boolean enabled = true;
    public int priority = 0;
    public transient String id;
    public String condition_mode = "and";
    public List<Condition> conditions = new ArrayList<>();
    public GunEntry gun = new GunEntry();
    public ShootEntry shoot = new ShootEntry();
    public SoundEntry sound = new SoundEntry();
    public ParticleEntry particle = new ParticleEntry();
    public AttachmentEntry attachment = new AttachmentEntry();
    public AnimationEntry animation = null;

    public static class Condition implements ConditionSource {
        public String type;
        public String mod_id;
        public String enchantment;
        public int level = 0;
        public String key;
        public String item;
        public String tag;
        public String rarity;
        public String nbt_type;
        public String nbt_key;
        public int nbt_int_value;
        public boolean nbt_boolean_value;
        public short nbt_short_value;
        public long nbt_long_value;
        public String nbt_string_value;
        public String component;
        public JsonElement component_value;

        @Override
        public String type() { return type; }

        @Override
        public String modId() { return mod_id; }

        @Override
        public String enchantment() { return enchantment; }

        @Override
        public int level() { return level; }

        @Override
        public String key() { return key; }

        @Override
        public String nbtType() { return nbt_type != null ? nbt_type : nbt_key; }

        @Override
        public String item() { return item; }

        @Override
        public String tag() { return tag; }

        @Override
        public String rarity() { return rarity; }

        @Override
        public int nbtIntValue() { return nbt_int_value; }

        @Override
        public boolean nbtBooleanValue() { return nbt_boolean_value; }

        @Override
        public short nbtShortValue() { return nbt_short_value; }

        @Override
        public long nbtLongValue() { return nbt_long_value; }

        @Override
        public String nbtStringValue() { return nbt_string_value; }

        @Override
        public String component() { return component; }

        @Override
        public JsonElement componentValue() { return component_value; }
    }

    public static class GunEntry {
        public boolean gun_enabled = true;
        public String gun_type = "GUN";
        public Boolean open_inventory = null;
        public Boolean ammo_from_gun = null;
        public Boolean ammo_from_hand = null;
        public Boolean ammo_from_player_inventory = null;
        public String gun_pose = null;
        public Map<Integer, List<String>> slot_rules = new HashMap<>();
        public Map<Integer, Integer> slot_limits = new HashMap<>();
    }

    public static class ShootEntry {
        public double damage_modifier = -1.0;
        public double knockback_modifier = -1.0;
        public int piercing_modifier = -1;
        public int projectile_count = -1;
        public String fire_pattern = "";
        public double spread_angle = -1.0;
        public double projectile_speed = -1.0;
        public double inaccuracy = -1.0;
        public double cooldown = -1.0;
        public double offhand_cooldown = -1.0;
        public double recoil_distance = -1.0;
        public double crouch_recoil_reduction = -1.0;
        public double vertical_recoil_multiplier = -1.0;
        public double xrot_recoil_intensity = -1.0;
        public double shake_intensity = -1.0;
        public int shake_reset_delay = -1;
        public int ammo_consumption = -1;
        public int attachment_consumption = -1;
    }

    public static class SoundEntry {
        public String shoot_sound = "";
        public String after_shoot_sound = "";
        public String bullet_drop_sound = "";
        public float sound_volume = -1.0f;
        public float sound_pitch = -1.0f;
        public double bullet_drop_chance = -1.0;
        public int after_shot_delay = -1;
        public int empty_cooldown = -1;
    }

    public static class ParticleEntry {
        public String shot_particle = "";
        public double shot_size = -1.0;
        public double shot_distance = -1.0;
        public int particle_count = -1;
    }

    public static class AnimationEntry {
        public String preset = null;
        public String pose = null;
        public String empty_pose = null;
        public String sprint_pose = null;
        public List<Float> main_arm = null;
        public List<Float> off_arm = null;
        public Boolean two_handed = null;
        public List<Float> one_hand_arm = null;
        public Float one_hand_recoil = null;
        public String one_hand_action = null;
        public Float body_yaw = null;
        public Float gun_pitch = null;
        public Float gun_roll = null;
        public List<Float> view_position = null;
        public Float model_angle = null;
        public Float recoil = null;
        public Float recoil_yaw = null;
        public Float recoil_ticks = null;
        public Float lower = null;
        public String action = null;
        public Float duration = null;
        public Float view_kick = null;
        public Float view_rise = null;
        public Float view_pitch = null;
        public Float camera_kick = null;
        public Float camera_roll = null;
        public Float fov_kick = null;
        public List<KeyframeEntry> keyframes = null;
    }

    public static class KeyframeEntry {
        public float time = 0.0f;
        public List<Float> main_arm = null;
        public List<Float> off_arm = null;
        public float body_yaw = 0.0f;
        public float spin = 0.0f;
        public float roll = 0.0f;
        public float toss = 0.0f;
        public List<Float> view_offset = null;
        public List<Float> view_rotation = null;
    }

    public static class AttachmentEntry {
        public String slot = "";
        public List<String> compatible_guns = new ArrayList<>();
        public List<AttachmentModifier> modifiers = new ArrayList<>();
        public String fire_pattern = "";
        public SoundEntry sound = new SoundEntry();
        public ParticleEntry particle = new ParticleEntry();
    }

    public static class AttachmentModifier {
        public String key = "";
        public double value = 0.0;
        public String operation = "multiply";
    }

    public static Optional<GunItemData> getData(ItemStack stack) {
        if (stack == null || stack.isEmpty())
            return Optional.empty();
        List<GunItemData> entries = GunModifierLoader.INSTANCE.getForItem(stack.getItem());
        if (entries.isEmpty())
            return Optional.empty();
        for (GunItemData entry : entries) {
            if (GunModifierLoader.INSTANCE.evaluateConditions(entry, stack)) {
                return Optional.of(entry);
            }
        }
        return Optional.empty();
    }

    public static AnimationEntry getAnimationData(ItemStack stack) {
        if (stack == null || stack.isEmpty())
            return null;
        for (GunItemData entry : GunModifierLoader.INSTANCE.getForItem(stack.getItem())) {
            if (entry.animation != null && GunModifierLoader.INSTANCE.evaluateConditions(entry, stack))
                return entry.animation;
        }
        return null;
    }

    public static GunEntry getGunData(ItemStack stack) {
        GunItemData data = getData(stack).orElse(null);
        return data != null && data.gun != null ? data.gun : new GunEntry();
    }

    public static ShootEntry getShootData(ItemStack stack) {
        GunItemData data = getData(stack).orElse(null);
        return data != null && data.shoot != null ? data.shoot : new ShootEntry();
    }

    public static ParticleEntry getParticleData(ItemStack stack) {
        GunItemData data = getData(stack).orElse(null);
        return data != null && data.particle != null ? data.particle : new ParticleEntry();
    }

    public static Optional<AttachmentEntry> getAttachmentData(ItemStack stack) {
        if (stack == null || stack.isEmpty())
            return Optional.empty();
        GunItemData data = getData(stack).orElse(null);
        if (data == null || data.attachment == null || data.attachment.slot == null || data.attachment.slot.isEmpty())
            return Optional.empty();
        return Optional.of(data.attachment);
    }
}
