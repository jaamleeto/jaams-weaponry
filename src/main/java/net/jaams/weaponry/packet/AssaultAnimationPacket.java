package net.jaams.weaponry.packet;

import java.util.function.Supplier;

import net.jaams.weaponry.JaamsWeaponryMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

public class AssaultAnimationPacket {
	private final int entityId;
	private final InteractionHand hand;
	private final boolean slash;

	public AssaultAnimationPacket(int entityId, InteractionHand hand, boolean slash) {
		this.entityId = entityId;
		this.hand = hand;
		this.slash = slash;
	}

	public static void send(LivingEntity attacker, InteractionHand hand, boolean slash) {
		if (attacker.level().isClientSide())
			return;
		JaamsWeaponryMod.PACKET_HANDLER.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> attacker),
				new AssaultAnimationPacket(attacker.getId(), hand, slash));
	}

	public static void encode(AssaultAnimationPacket packet, FriendlyByteBuf buf) {
		buf.writeVarInt(packet.entityId);
		buf.writeEnum(packet.hand);
		buf.writeBoolean(packet.slash);
	}

	public static AssaultAnimationPacket decode(FriendlyByteBuf buf) {
		return new AssaultAnimationPacket(buf.readVarInt(), buf.readEnum(InteractionHand.class), buf.readBoolean());
	}

	public static void handle(AssaultAnimationPacket packet, Supplier<NetworkEvent.Context> ctx) {
		if (ctx.get().getDirection().getReceptionSide().isClient()) {
			ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandler
					.handleAssaultAnimationPacket(packet.entityId, packet.hand, packet.slash)));
		}
		ctx.get().setPacketHandled(true);
	}
}
