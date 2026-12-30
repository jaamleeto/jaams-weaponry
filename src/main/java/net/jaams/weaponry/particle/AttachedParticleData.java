package net.jaams.weaponry.particle;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraftforge.registries.ForgeRegistries;

public class AttachedParticleData implements ParticleOptions {
    public static final int NO_ENTITY = -1;
    private static final int WHITE = 0xFFFFFF;

    @SuppressWarnings("deprecation")
    private static final Deserializer<AttachedParticleData> DESERIALIZER = new Deserializer<>() {
        @Override
        public AttachedParticleData fromCommand(ParticleType<AttachedParticleData> type, StringReader reader)
                throws CommandSyntaxException {
            reader.expect(' ');
            return new AttachedParticleData(type, reader.readFloat());
        }

        @Override
        public AttachedParticleData fromNetwork(ParticleType<AttachedParticleData> type, FriendlyByteBuf buffer) {
            return new AttachedParticleData(type, buffer.readFloat(), buffer.readFloat(), buffer.readVarInt(),
                    buffer.readBoolean(), buffer.readInt());
        }
    };

    public static class Type extends ParticleType<AttachedParticleData> {
        private final Codec<AttachedParticleData> codec = RecordCodecBuilder.create((instance) -> instance.group(
                Codec.FLOAT.fieldOf("size").forGetter((data) -> data.size),
                Codec.FLOAT.optionalFieldOf("distance", 0.0F).forGetter((data) -> data.distance),
                Codec.INT.optionalFieldOf("entity", NO_ENTITY).forGetter((data) -> data.entity),
                Codec.BOOL.optionalFieldOf("main_hand", true).forGetter((data) -> data.mainHand),
                Codec.INT.optionalFieldOf("color", WHITE).forGetter((data) -> data.color))
                .apply(instance, (size, distance, entity, mainHand, color) -> new AttachedParticleData(this, size,
                        distance, entity, mainHand, color)));

        private final int frames;
        private final boolean flash;

        public Type(int frames, boolean flash) {
            super(false, DESERIALIZER);
            this.frames = frames;
            this.flash = flash;
        }

        public int getFrames() {
            return this.frames;
        }

        public boolean isFlash() {
            return this.flash;
        }

        @Override
        public Codec<AttachedParticleData> codec() {
            return this.codec;
        }
    }

    private final ParticleType<AttachedParticleData> type;
    private final float size;
    private final float distance;
    private final int entity;
    private final boolean mainHand;
    private final int color;

    public AttachedParticleData(ParticleType<AttachedParticleData> type, float size) {
        this(type, size, 1.0F, 1.0F, 1.0F);
    }

    public AttachedParticleData(ParticleType<AttachedParticleData> type, float size, float r, float g, float b) {
        this(type, size, 0.0F, NO_ENTITY, true, channel(r) << 16 | channel(g) << 8 | channel(b));
    }

    public AttachedParticleData(ParticleType<AttachedParticleData> type, float size, float distance, int entity,
            boolean mainHand) {
        this(type, size, distance, entity, mainHand, WHITE);
    }

    private static int channel(float value) {
        return (int) (Mth.clamp(value, 0.0F, 1.0F) * 255.0F);
    }

    private AttachedParticleData(ParticleType<AttachedParticleData> type, float size, float distance, int entity,
            boolean mainHand, int color) {
        this.type = type;
        this.size = Math.max(size, 0.0F);
        this.distance = Math.max(distance, 0.0F);
        this.entity = entity;
        this.mainHand = mainHand;
        this.color = color;
    }

    @Override
    public ParticleType<?> getType() {
        return this.type;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.size);
        buffer.writeFloat(this.distance);
        buffer.writeVarInt(this.entity);
        buffer.writeBoolean(this.mainHand);
        buffer.writeInt(this.color);
    }

    @Override
    public String writeToString() {
        return ForgeRegistries.PARTICLE_TYPES.getKey(this.type) + " " + this.size;
    }

    public float getSize() {
        return this.size;
    }

    public float getDistance() {
        return this.distance;
    }

    public int getEntity() {
        return this.entity;
    }

    public int getColor() {
        return this.color;
    }

    public boolean isMainHand() {
        return this.mainHand;
    }
}
