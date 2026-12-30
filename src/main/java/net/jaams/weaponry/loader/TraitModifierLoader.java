package net.jaams.weaponry.loader;

import net.jaams.weaponry.sync.NetworkSyncable;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.TagsUpdatedEvent;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.tags.TagKey;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;

import net.jaams.weaponry.JaamsWeaponryMod;
import net.jaams.weaponry.condition.ConditionEvaluator;
import net.jaams.weaponry.data.TraitModifierData;

import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.GsonBuilder;
import com.google.gson.Gson;

@Mod.EventBusSubscriber(modid = JaamsWeaponryMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class TraitModifierLoader extends SimpleJsonResourceReloadListener implements NetworkSyncable {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    public static final TraitModifierLoader INSTANCE = new TraitModifierLoader();
    private static final Logger LOGGER = LogManager.getLogger(TraitModifierLoader.class);
    private volatile Map<ResourceLocation, TraitModifierData> modifiers = new ConcurrentHashMap<>();
    private volatile Map<ResourceLocation, List<TraitModifierData>> itemCache = new ConcurrentHashMap<>();
    private volatile Map<String, String> sources = new ConcurrentHashMap<>();

    private TraitModifierLoader() {
        super(GSON, "jaams/trait_modifier");
    }

    public static Gson getGson() {
        return GSON;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> resources, ResourceManager resourceManager,
            ProfilerFiller profiler) {
        if (resources == null) {
            LOGGER.warn("TraitModifierLoader apply called with null resources");
            return;
        }
        Map<String, String> srcs = new ConcurrentHashMap<>();
        for (Map.Entry<ResourceLocation, JsonElement> entry : resources.entrySet()) {
            if (entry == null || entry.getKey() == null || entry.getValue() == null)
                continue;
            try {
                srcs.put(entry.getKey().toString(), GSON.toJson(entry.getValue()));
            } catch (Exception ignored) {
            }
        }
        rebuild(srcs);
    }

    private void rebuild(Map<String, String> srcs) {
        Map<ResourceLocation, TraitModifierData> tempModifiers = new ConcurrentHashMap<>();
        int count = 0;
        int errors = 0;
        for (Map.Entry<String, String> entry : srcs.entrySet()) {
            String fileId = entry.getKey();
            if (!JaamsWeaponryMod.isOwnNamespace(fileId)) {
                LOGGER.info("Ignoring {}: only files in the '{}' namespace are loaded", fileId,
                        JaamsWeaponryMod.MODID);
                continue;
            }
            try {
                TraitModifierData data = GSON.fromJson(com.google.gson.JsonParser.parseString(entry.getValue()),
                        TraitModifierData.class);
                if (data == null) {
                    LOGGER.warn("Trait modifier file {} returned null data", fileId);
                    errors++;
                    continue;
                }
                if (data.target == null || data.target.isEmpty()) {
                    LOGGER.warn("Trait modifier file {} ignores loading: 'target' is missing or empty", fileId);
                    errors++;
                    continue;
                }
                if (data.enabled != null && !data.enabled) {
                    continue;
                }
                for (String warning : ConditionEvaluator.validateConditions(data.conditions)) {
                    LOGGER.warn("Trait modifier file {}: {}", fileId, warning);
                    errors++;
                }
                data.id = fileId;
                tempModifiers.put(ResourceLocation.parse(fileId), data);
                count++;
            } catch (Exception e) {
                errors++;
                LOGGER.error("Failed to load trait modifier file: {}", fileId, e);
            }
        }
        this.modifiers = tempModifiers;
        this.itemCache = new ConcurrentHashMap<>();
        this.sources = new ConcurrentHashMap<>(srcs);
        LOGGER.info("Loaded {} custom trait modifiers ({} errors)", count, errors);
    }

    @Override
    public String getSyncId() {
        return "trait_modifier";
    }

    @Override
    public Map<String, String> getSourcesSnapshot() {
        return new HashMap<>(sources);
    }

    @Override
    public void applyNetworkSync(Map<String, String> srcs) {
        if (srcs == null)
            return;
        rebuild(srcs);
    }

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        INSTANCE.itemCache.clear();
    }

    public void mergeFrom(TraitModifierData base, TraitModifierData other) {
        if (base == null || other == null)
            return;
        mergeTraitList(base, other, true);
        mergeTraitList(base, other, false);
        mergeEntryObjects(base.traits, other.traits, base, "traits");
        mergeEntryObjects(base.projectile_traits, other.projectile_traits, base, "projectile_traits");
    }

    private static void mergeTraitList(TraitModifierData base, TraitModifierData other, boolean active) {
        List<String> source = active ? other.active_traits : other.disabled_traits;
        if (source == null)
            return;
        List<String> baseList = active ? base.active_traits : base.disabled_traits;
        if (baseList == null) {
            baseList = new ArrayList<>();
            if (active)
                base.active_traits = baseList;
            else
                base.disabled_traits = baseList;
        }
        List<String> opposite = active ? base.disabled_traits : base.active_traits;
        if (opposite != null) {
            for (String trait : source) {
                if (trait == null)
                    continue;
                opposite.removeIf((t) -> t != null && t.equalsIgnoreCase(trait));
            }
        }
        for (String trait : source) {
            if (trait == null)
                continue;
            if (!baseList.stream().anyMatch((t) -> t != null && t.equalsIgnoreCase(trait)))
                baseList.add(trait);
        }
    }

    private void mergeEntryObjects(Object baseParent, Object otherParent, TraitModifierData baseRoot, String fieldName) {
        if (otherParent == null)
            return;
        try {
            JsonObject baseJson = GSON.toJsonTree(baseParent).getAsJsonObject();
            JsonObject otherJson = GSON.toJsonTree(otherParent).getAsJsonObject();
            mergeJson(baseJson, otherJson);
            if ("traits".equals(fieldName)) {
                baseRoot.traits = GSON.fromJson(baseJson, TraitModifierData.TraitsEntry.class);
            } else if ("projectile_traits".equals(fieldName)) {
                baseRoot.projectile_traits = GSON.fromJson(baseJson, TraitModifierData.ProjectileTraitsEntry.class);
            }
        } catch (Exception e) {
            LOGGER.error("Error haciendo merge profundo de rasgos", e);
        }
    }

    private static void mergeJson(JsonObject base, JsonObject other) {
        for (java.util.Map.Entry<String, JsonElement> entry : other.entrySet()) {
            String key = entry.getKey();
            JsonElement otherValue = entry.getValue();
            if (otherValue == null || otherValue.isJsonNull()) {
                continue;
            }
            if (!base.has(key) || !base.get(key).isJsonObject() || !otherValue.isJsonObject()) {
                base.add(key, otherValue);
            } else {
                mergeJson(base.getAsJsonObject(key), otherValue.getAsJsonObject());
            }
        }
    }

    public List<TraitModifierData> getForItem(Item item) {
        if (item == null || item == Items.AIR)
            return List.of();
        try {
            ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
            if (itemId == null || itemId.getPath().isEmpty())
                return List.of();
            return itemCache.computeIfAbsent(itemId, this::computeModifiersForItem);
        } catch (Exception e) {
            return List.of();
        }
    }

    private List<TraitModifierData> computeModifiersForItem(ResourceLocation itemId) {
        List<TraitModifierData> result = new ArrayList<>();
        for (TraitModifierData data : modifiers.values()) {
            if (data == null) continue;
            if (matchesTarget(data.target, itemId)) {
                result.add(data);
            }
        }
        result.sort((a, b) -> {
            int byPriority = Integer.compare(a.priority, b.priority);
            if (byPriority != 0)
                return byPriority;
            return String.valueOf(a.id).compareTo(String.valueOf(b.id));
        });
        return result;
    }

    public boolean evaluateConditions(TraitModifierData data, ItemStack stack) {
        if (data == null || stack == null)
            return false;
        return ConditionEvaluator.evaluateAll(data.conditions, data.condition_mode, stack);
    }

    private boolean matchesTarget(List<String> targets, ResourceLocation itemId) {
        if (targets == null || targets.isEmpty())
            return false;
        String itemStr = itemId.toString();
        boolean anyPositiveMatch = false;
        for (String t : targets) {
            boolean negate = t.startsWith("!");
            String pattern = negate ? t.substring(1) : t;
            boolean matches = evaluatePattern(pattern, itemStr, itemId);
            if (negate && matches)
                return false;
            if (!negate && matches)
                anyPositiveMatch = true;
        }
        return anyPositiveMatch;
    }

    private boolean evaluatePattern(String pattern, String itemStr, ResourceLocation itemId) {
        if (pattern.startsWith("regex:"))
            return itemStr.matches(pattern.substring(6));
        if (pattern.contains("*"))
            return itemStr.matches("^" + pattern.replace("*", ".*") + "$");
        if (pattern.startsWith("#")) {
            ResourceLocation tagId = ResourceLocation.tryParse(pattern.substring(1));
            return tagId != null && isItemInTag(itemId, tagId);
        }
        ResourceLocation loc = ResourceLocation.tryParse(pattern);
        return loc != null && loc.equals(itemId);
    }

    private boolean isItemInTag(ResourceLocation itemId, ResourceLocation tagId) {
        Item item = ForgeRegistries.ITEMS.getValue(itemId);
        if (item == null)
            return false;
        return new ItemStack(item).is(TagKey.create(Registries.ITEM, tagId));
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener(INSTANCE);
    }
}
