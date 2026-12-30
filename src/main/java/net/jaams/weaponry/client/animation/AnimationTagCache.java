package net.jaams.weaponry.client.animation;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.jaams.weaponry.JaamsWeaponryMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;

final class AnimationTagCache<T> {
    private static final int MAX_PARSED = 128;

    private final Class<T> type;
    private final String[] booleanFields;
    private final Map<CompoundTag, Optional<T>> parsed = new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<CompoundTag, Optional<T>> eldest) {
            return size() > MAX_PARSED;
        }
    };

    AnimationTagCache(Class<T> type, String... booleanFields) {
        this.type = type;
        this.booleanFields = booleanFields;
    }

    synchronized T get(CompoundTag tag) {
        Optional<T> entry = this.parsed.get(tag);
        if (entry == null) {
            try {
                JsonObject json = NbtOps.INSTANCE.convertTo(JsonOps.INSTANCE, tag).getAsJsonObject();
                for (String field : this.booleanFields) {
                    if (tag.contains(field, Tag.TAG_ANY_NUMERIC))
                        json.addProperty(field, tag.getBoolean(field));
                }
                entry = Optional.ofNullable(JaamsWeaponryMod.GSON.fromJson(json, this.type));
            } catch (RuntimeException e) {
                JaamsWeaponryMod.LOGGER.warn("Ignoring invalid animation tag {}: {}", tag, e.getMessage());
                entry = Optional.empty();
            }
            this.parsed.put(tag.copy(), entry);
        }
        return entry.orElse(null);
    }
}
