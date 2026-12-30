package net.jaams.weaponry.packet;

import java.util.function.Supplier;

import net.jaams.weaponry.JaamsWeaponryMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

public class GunShotAnimationPacket {
	private final int entityId;
	private final InteractionHand hand;
	private final int duration;

	public GunShotAnimationPacket(int entityId, InteractionHand hand, int duration) {
		this.entityId = entityId;
		this.hand = hand;
		this.duration = duration;
	}

	public static void send(LivingEntity shooter, ItemStack gunStack, int duration) {
		if (shooter.level().isClientSide())
			return;
		InteractionHand hand = shooter.getOffhandItem() == gunStack ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		JaamsWeaponryMod.PACKET_HANDLER.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> shooter),
				new GunShotAnimationPacket(shooter.getId(), hand, duration));
	}

	public static void encode(GunShotAnimationPacket packet, FriendlyByteBuf buf) {
		buf.writeVarInt(packet.entityId);
		buf.writeEnum(packet.hand);
		buf.writeVarInt(packet.duration);
	}

	public static GunShotAnimationPacket decode(FriendlyByteBuf buf) {
		return new GunShotAnimationPacket(buf.readVarInt(), buf.readEnum(InteractionHand.class), buf.readVarInt());
	}

	public static void handle(GunShotAnimationPacket packet, Supplier<NetworkEvent.Context> ctx) {
		if (ctx.get().getDirection().getReceptionSide().isClient()) {
			ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandler
					.handleGunShotAnimationPacket(packet.entityId, packet.hand, packet.duration)));
		}
		ctx.get().setPacketHandled(true);
	}
}
