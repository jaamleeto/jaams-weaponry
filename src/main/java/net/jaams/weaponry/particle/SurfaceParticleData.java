package net.jaams.weaponry.particle;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.registries.ForgeRegistries;

public class SurfaceParticleData implements ParticleOptions {
    @SuppressWarnings("deprecation")
    private static final Deserializer<SurfaceParticleData> DESERIALIZER = new Deserializer<>() {
        @Override
        public SurfaceParticleData fromCommand(ParticleType<SurfaceParticleData> type, StringReader reader)
                throws CommandSyntaxException {
            reader.expect(' ');
            return new SurfaceParticleData(type, reader.readFloat(), Direction.UP, 0xFFFFFF, 6);
        }

        @Override
        public SurfaceParticleData fromNetwork(ParticleType<SurfaceParticleData> type, FriendlyByteBuf buffer) {
            return new SurfaceParticleData(type, buffer.readFloat(), buffer.readEnum(Direction.class), buffer.readInt(),
                    buffer.readVarInt());
        }
    };

    public static class Type extends ParticleType<SurfaceParticleData> {
        private final Codec<SurfaceParticleData> codec = RecordCodecBuilder.create((instance) -> instance.group(
                Codec.FLOAT.fieldOf("size").forGetter((data) -> data.size),
                Direction.CODEC.optionalFieldOf("face", Direction.UP).forGetter((data) -> data.face),
                Codec.INT.optionalFieldOf("color", 0xFFFFFF).forGetter((data) -> data.color),
                Codec.INT.optionalFieldOf("sparks", 0).forGetter((data) -> data.sparks))
                .apply(instance, (size, face, color, sparks) -> new SurfaceParticleData(this, size, face, color,
                        sparks)));

        public Type() {
            super(false, DESERIALIZER);
        }

        @Override
        public Codec<SurfaceParticleData> codec() {
            return this.codec;
        }
    }

    private final ParticleType<SurfaceParticleData> type;
    private final float size;
    private final Direction face;
    private final int color;
    private final int sparks;

    public SurfaceParticleData(ParticleType<SurfaceParticleData> type, float size, Direction face, int color,
            int sparks) {
        this.type = type;
        this.size = Math.max(size, 0.0F);
        this.face = face;
        this.color = color;
        this.sparks = Math.max(0, Math.min(64, sparks));
    }

    @Override
    public ParticleType<?> getType() {
        return this.type;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.size);
        buffer.writeEnum(this.face);
        buffer.writeInt(this.color);
        buffer.writeVarInt(this.sparks);
    }

    @Override
    public String writeToString() {
        return ForgeRegistries.PARTICLE_TYPES.getKey(this.type) + " " + this.size;
    }

    public float getSize() {
        return this.size;
    }

    public Direction getFace() {
        return this.face;
    }

    public int getColor() {
        return this.color;
    }

    public int getSparks() {
        return this.sparks;
    }
}
