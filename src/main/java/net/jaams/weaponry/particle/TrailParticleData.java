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

public class TrailParticleData implements ParticleOptions {
    @SuppressWarnings("deprecation")
    private static final Deserializer<TrailParticleData> DESERIALIZER = new Deserializer<>() {
        @Override
        public TrailParticleData fromCommand(ParticleType<TrailParticleData> type, StringReader reader)
                throws CommandSyntaxException {
            reader.expect(' ');
            return new TrailParticleData(type, reader.readFloat(), 0xFFD700, 0xB3401A);
        }

        @Override
        public TrailParticleData fromNetwork(ParticleType<TrailParticleData> type, FriendlyByteBuf buffer) {
            return new TrailParticleData(type, buffer.readFloat(), buffer.readInt(), buffer.readInt());
        }
    };

    public static class Type extends ParticleType<TrailParticleData> {
        private final Codec<TrailParticleData> codec = RecordCodecBuilder.create((instance) -> instance.group(
                Codec.FLOAT.fieldOf("size").forGetter((data) -> data.size),
                Codec.INT.optionalFieldOf("color", 0xFFFFFF).forGetter((data) -> data.color),
                Codec.INT.optionalFieldOf("end_color", 0xFFFFFF).forGetter((data) -> data.endColor))
                .apply(instance, (size, color, endColor) -> new TrailParticleData(this, size, color, endColor)));

        public Type() {
            super(false, DESERIALIZER);
        }

        @Override
        public Codec<TrailParticleData> codec() {
            return this.codec;
        }
    }

    private final ParticleType<TrailParticleData> type;
    private final float size;
    private final int color;
    private final int endColor;

    public TrailParticleData(ParticleType<TrailParticleData> type, float size, int color, int endColor) {
        this.type = type;
        this.size = Math.max(size, 0.0F);
        this.color = color;
        this.endColor = endColor;
    }

    public static int mix(int from, int to, float part) {
        int mixed = 0;
        for (int shift = 0; shift < 24; shift += 8) {
            mixed |= Math.round(Mth.lerp(part, from >> shift & 255, to >> shift & 255)) << shift;
        }
        return mixed;
    }

    @Override
    public ParticleType<?> getType() {
        return this.type;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.size);
        buffer.writeInt(this.color);
        buffer.writeInt(this.endColor);
    }

    @Override
    public String writeToString() {
        return ForgeRegistries.PARTICLE_TYPES.getKey(this.type) + " " + this.size;
    }

    public float getSize() {
        return this.size;
    }

    public int getColor() {
        return this.color;
    }

    public int getEndColor() {
        return this.endColor;
    }
}
