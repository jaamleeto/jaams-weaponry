package net.jaams.weaponry.compat.punchy;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.jaams.weaponry.util.ModCompats;
import net.jaams.weaponry.util.ModTags;
import net.jaams.weaponry.util.ModTraits;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.tags.ITag;
import net.minecraftforge.registries.tags.ITagManager;

import org.slf4j.Logger;

import punchy.api.PunchyApi;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class PunchyCompat {
    public static final String MOD_ID = "punchy";
    public static final String API_ID = "jaams_weaponry";

    private static final Logger LOGGER = LogUtils.getLogger();

    private static String lastCompatJson;
    private static boolean loggedClips;

    private PunchyCompat() {
    }

    public static boolean isPunchyLoaded() {
        return ModList.get() != null && ModList.get().isLoaded(MOD_ID);
    }

    public static void register() {
        if (!isPunchyLoaded()) {
            LOGGER.info("[Jaam's Weaponry] Punchy not loaded, compat inactive");
            return;
        }
        try {
            PunchyImpl.register();
        } catch (Throwable t) {
            LOGGER.error("[Jaam's Weaponry] Punchy compat registration failed", t);
        }
    }

    public static boolean isHandRenderedByPunchy(boolean mainHand) {
        if (!isPunchyLoaded()) {
            return false;
        }
        try {
            return PunchyImpl.isHandRenderedByPunchy(mainHand);
        } catch (Throwable t) {
            return false;
        }
    }

    private static final class PunchyImpl {
        private static final int POSE_OFF_Y = 2;
        private static final int POSE_OFF_Z = 3;
        private static final int POSE_ROT_X = 4;
        private static final int POSE_ROT_Z = 6;

        private static final String CONDITION_GUARD = "jaams_weaponry:guard_trait";
        private static final String CONDITION_THROWABLE = "jaams_weaponry:throwable_active";

        static void register() {
            int version = PunchyApi.version();
            if (version < 3) {
                LOGGER.info("[Jaam's Weaponry] Punchy API version {} < 3, hooks not registered", version);
                return;
            }
            PunchyApi.itemPose(API_ID, PunchyImpl::modifyItemPose);
            PunchyApi.onReload(API_ID, phase -> refreshCompatData());
            PunchyApi.itemCondition(API_ID, CONDITION_GUARD, stack -> {
                if (!(stack instanceof ItemStack item) || item.isEmpty()) {
                    return false;
                }
                return ModTraits.isGuardStanceItem(item) || ModTraits.isParryGuardItem(item);
            });
            PunchyApi.itemCondition(API_ID, CONDITION_THROWABLE, stack -> {
                if (!(stack instanceof ItemStack item) || item.isEmpty()) {
                    return false;
                }
                return ModCompats.isThrowableActive(item) || item.is(ModTags.SMOKE_BOMBS);
            });
            refreshCompatData();
            LOGGER.info("[Jaam's Weaponry] Punchy hooks registered (API version {})", version);
        }

        static void refreshCompatData() {
            try {
                if (!loggedClips) {
                    loggedClips = true;
                    logClips();
                }
                String json = buildCompatData();
                if (json == null || json.equals(lastCompatJson)) {
                    return;
                }
                PunchyApi.compatData(API_ID, json);
                lastCompatJson = json;
            } catch (Throwable t) {
                LOGGER.error("[Jaam's Weaponry] Failed to build Punchy compat data", t);
            }
        }

        static void logClips() {
            try {
                List<String> names = PunchyApi.clipNames();
                List<String> relevant = new ArrayList<>();
                for (String name : names) {
                    String lower = name.toLowerCase();
                    if (lower.contains("shield") || lower.contains("trident") || lower.contains("throw")) {
                        relevant.add(name);
                    }
                }
                LOGGER.info("[Jaam's Weaponry] Punchy clips (shield/trident/throw): {}", relevant);
                LOGGER.info("[Jaam's Weaponry] clipExists use__BACKUP_shield_left_BACKUP={}, use_shield_left={}, use_trident_throw={}",
                        PunchyApi.clipExists("use__BACKUP_shield_left_BACKUP"),
                        PunchyApi.clipExists("use_shield_left"),
                        PunchyApi.clipExists("use_trident_throw"));
            } catch (Throwable t) {
                LOGGER.error("[Jaam's Weaponry] Failed to query Punchy clips", t);
            }
        }

        static String buildCompatData() {
            Set<String> throwables = itemIdsIn(List.of(
                    ModTags.AXES, ModTags.CLEAVERS, ModTags.ROYAL_AXES, ModTags.ROYAL_SPEARS,
                    ModTags.GIANT_SHURIKENS, ModTags.SHURIKENS, ModTags.KUNAIS, ModTags.PRONGED_KUNAIS,
                    ModTags.SHARP_STONES, ModTags.SPEARS, ModTags.HUNTERS_BOOMERANGS,
                    ModTags.RINGS, ModTags.BROOMS, ModTags.DYNAMITES, ModTags.SMOKE_BOMBS));
            Set<String> guard = itemIdsIn(List.of(ModTags.GUARD_STANCE, ModTags.PARRY_GUARD));
            Set<String> whirling = hasItemKinds() ? Set.of() : itemIdsIn(List.of(ModTags.WHIRLING_STRIKE));
            if (throwables.isEmpty() && guard.isEmpty() && whirling.isEmpty()) {
                return null;
            }
            JsonObject root = new JsonObject();
            JsonArray groups = new JsonArray();
            root.add("customGroups", groups);
            groups.add(group("JAAMS_THROWABLES", throwables));
            groups.add(group("JAAMS_GUARD", guard));
            JsonObject item = new JsonObject();
            root.add("item", item);
            item.add("JAAMS_THROWABLES", animationEntry("use_trident_throw", CONDITION_THROWABLE));
            item.add("JAAMS_GUARD", animationEntry("use__BACKUP_shield_left_BACKUP", CONDITION_GUARD));
            if (!whirling.isEmpty()) {
                groups.add(group("JAAMS_WHIRLING", whirling));
                item.add("JAAMS_WHIRLING", swingEntry());
            }
            return root.toString();
        }

        static boolean hasItemKinds() {
            for (Method method : PunchyApi.class.getMethods()) {
                if (method.getName().equals("itemKind")) {
                    return true;
                }
            }
            return false;
        }

        static JsonObject swingEntry() {
            JsonObject entry = new JsonObject();
            entry.addProperty("type", "attack");
            entry.addProperty("var_1", "attack");
            JsonArray list = new JsonArray();
            list.add(entry);
            JsonObject holder = new JsonObject();
            holder.add("customAnimation", list);
            return holder;
        }

        static JsonObject group(String name, Set<String> items) {
            JsonObject group = new JsonObject();
            group.addProperty("name", name);
            JsonArray array = new JsonArray();
            items.forEach(array::add);
            group.add("items", array);
            return group;
        }

        static JsonObject animationEntry(String clip, String when) {
            JsonObject entry = new JsonObject();
            entry.addProperty("type", "useItem");
            entry.addProperty("name", clip);
            entry.addProperty("when", when);
            JsonArray list = new JsonArray();
            list.add(entry);
            JsonObject holder = new JsonObject();
            holder.add("customAnimation", list);
            return holder;
        }

        static Set<String> itemIdsIn(List<TagKey<Item>> tags) {
            Set<String> ids = new LinkedHashSet<>();
            ITagManager<Item> manager = ForgeRegistries.ITEMS.tags();
            if (manager == null) {
                return ids;
            }
            for (TagKey<Item> key : tags) {
                ITag<Item> tag = manager.getTag(key);
                if (tag == null) {
                    continue;
                }
                for (Item item : tag) {
                    var id = ForgeRegistries.ITEMS.getKey(item);
                    if (id != null) {
                        ids.add(id.toString());
                    }
                }
            }
            return ids;
        }

        static void modifyItemPose(Object stack, boolean leftArm, float[] pose) {
            if (!(stack instanceof ItemStack item) || item.isEmpty() || pose == null || pose.length < 7) {
                return;
            }
            if (PunchyAnimationCompat.placesItems()) {
                return;
            }
            if (item.is(ModTags.KATARS)) {
                pose[POSE_OFF_Z] += 0.03F;
                pose[POSE_ROT_X] = -80.0F;
            } else if (item.is(ModTags.REVERSE_DAGGERS)) {
                pose[POSE_OFF_Z] += 0.05F;
                pose[POSE_ROT_X] = -80.0F;
                pose[POSE_ROT_Z] = 180.0F;
            } else if (item.is(ModTags.KNUCKLES)) {
                pose[POSE_OFF_Y] += -0.02F;
                pose[POSE_OFF_Z] += 0.05F;
                pose[POSE_ROT_X] = -80.0F;
            } else if (item.is(ModTags.CLAWS) || item.is(ModTags.RINGS)) {
                pose[POSE_OFF_Z] += 0.05F;
                pose[POSE_ROT_X] = -80.0F;
            }
        }

        static boolean isHandRenderedByPunchy(boolean mainHand) {
            if (PunchyApi.version() < 2) {
                return false;
            }
            return "punchy".equals(PunchyApi.handOwner(mainHand));
        }
    }
}
