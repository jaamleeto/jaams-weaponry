package net.jaams.weaponry.handler.gun;

import com.mojang.blaze3d.systems.RenderSystem;
import net.jaams.weaponry.JaamsWeaponryMod;
import net.jaams.weaponry.capability.gun.GunInventoryCapability;
import net.jaams.weaponry.client.gui.GunOverlayLayout;
import net.jaams.weaponry.configuration.client.GunSystemClientConfig;
import net.jaams.weaponry.configuration.common.GunSystemCommonConfig;
import net.jaams.weaponry.util.ModEnums;
import net.jaams.weaponry.util.ModGuns;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.IItemHandler;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class GunGuiHandler {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(JaamsWeaponryMod.MODID,
            "textures/screens/gun_overlay.png");
    private static final int TEXTURE_SIZE = 64;
    private static final int PANEL_SIZE = 16;
    private static final int PANEL_CORNER = 5;
    private static final int SLOT_U = 16;
    private static final int NEXT_SLOT_U = 34;
    private static final int TOP_Y = 14;

    @SubscribeEvent
    public static void renderGameOverlayEvent(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || !GunSystemCommonConfig.GUN_INVENTORY.get()
                || !GunSystemClientConfig.SHOW_OVERLAY.get()) {
            return;
        }
        boolean rightHanded = player.getMainArm() == HumanoidArm.RIGHT;
        renderGunOverlay(mc, event.getGuiGraphics(), player.getMainHandItem(), rightHanded, false,
                GunSystemClientConfig.MAIN_HAND_X.get(), GunSystemClientConfig.MAIN_HAND_Y.get());
        renderGunOverlay(mc, event.getGuiGraphics(), player.getOffhandItem(), !rightHanded, true,
                GunSystemClientConfig.OFF_HAND_X.get(), GunSystemClientConfig.OFF_HAND_Y.get());
    }

    private static void renderGunOverlay(Minecraft mc, GuiGraphics graphics, ItemStack gun, boolean rightSide,
            boolean offhand, int offsetX, int offsetY) {
        if (!ModGuns.isGun(gun)) {
            return;
        }
        gun.getCapability(ForgeCapabilities.ITEM_HANDLER, null).ifPresent((handler) -> {
            ModGuns.GunType type = ModGuns.getGunType(gun);
            boolean chambered = type == ModGuns.GunType.REVOLVER || type == ModGuns.GunType.PEPPERBOX;
            GunOverlayLayout layout = GunOverlayLayout.create(handler.getSlots(),
                    (slot) -> isSlotShown(handler, type, chambered, slot));
            if (layout.cells.isEmpty()) {
                return;
            }
            int screenWidth = graphics.guiWidth();
            int screenHeight = graphics.guiHeight();
            int x = layout.left(screenWidth, rightSide, offhand);
            int y = GunSystemClientConfig.OVERLAY_POSITION.get() == ModEnums.OverlayPosition.TOP ? TOP_Y
                    : layout.bottomAnchoredTop(screenWidth, screenHeight, offhand);
            x = clampToScreen(x, offsetX, screenWidth - layout.width);
            y = clampToScreen(y, offsetY, screenHeight - layout.height);
            int nextChamber = type == ModGuns.GunType.REVOLVER ? ModGuns.getNextLoadedChamberSlot(gun, 1) : -1;
            renderPanel(mc, graphics, layout, handler, nextChamber, x, y);
        });
    }

    private static boolean isSlotShown(IItemHandler handler, ModGuns.GunType type, boolean chambered, int slot) {
        boolean ammoSlot = isAmmoSlot(chambered, slot);
        if (!ammoSlot) {
            boolean enabled = slot == 0 ? GunSystemClientConfig.RENDER_SLOT_0.get()
                    : GunSystemClientConfig.RENDER_SLOT_2.get();
            return enabled && !getSlotStack(handler, slot).isEmpty();
        }
        if (!GunSystemCommonConfig.GUN_AMMO_FROM_GUN.get() || !GunSystemClientConfig.RENDER_SLOT_1.get()) {
            return false;
        }
        if (type == ModGuns.GunType.PEPPERBOX && !GunSystemClientConfig.GUN_PEPPERBOX_OVERLAY_EXTENDED.get()) {
            return slot == getFirstLoadedAmmoSlot(handler, true);
        }
        return !getSlotStack(handler, slot).isEmpty();
    }

    private static boolean isAmmoSlot(boolean chambered, int slot) {
        return chambered ? slot > 0 : slot == 1;
    }

    private static int clampToScreen(int position, int offset, int max) {
        return (int) Math.max(0L, Math.min((long) position + offset, max));
    }

    private static void renderPanel(Minecraft mc, GuiGraphics graphics, GunOverlayLayout layout, IItemHandler handler,
            int nextChamber, int x, int y) {
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, -300.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        renderFrame(graphics, x, y, layout.width, layout.height);
        for (GunOverlayLayout.Cell cell : layout.cells) {
            blit(graphics, x + cell.x(), y + cell.y(), cell.slot() == nextChamber ? NEXT_SLOT_U : SLOT_U, 0,
                    GunOverlayLayout.SLOT, GunOverlayLayout.SLOT);
        }
        RenderSystem.disableBlend();

        for (GunOverlayLayout.Cell cell : layout.cells) {
            ItemStack stack = getSlotStack(handler, cell.slot());
            if (!stack.isEmpty()) {
                graphics.renderItem(stack, x + cell.x() + 1, y + cell.y() + 1);
                graphics.renderItemDecorations(mc.font, stack, x + cell.x() + 1, y + cell.y() + 1);
            }
        }
        graphics.pose().popPose();
    }

    private static void renderFrame(GuiGraphics graphics, int x, int y, int width, int height) {
        int[] fromX = {0, PANEL_CORNER, PANEL_SIZE - PANEL_CORNER};
        int[] toX = {x, x + PANEL_CORNER, x + width - PANEL_CORNER};
        int[] toY = {y, y + PANEL_CORNER, y + height - PANEL_CORNER};
        int[] fromSize = {PANEL_CORNER, PANEL_SIZE - PANEL_CORNER * 2, PANEL_CORNER};
        int[] toWidth = {PANEL_CORNER, width - PANEL_CORNER * 2, PANEL_CORNER};
        int[] toHeight = {PANEL_CORNER, height - PANEL_CORNER * 2, PANEL_CORNER};
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                graphics.blit(TEXTURE, toX[column], toY[row], toWidth[column], toHeight[row], fromX[column],
                        fromX[row], fromSize[column], fromSize[row], TEXTURE_SIZE, TEXTURE_SIZE);
            }
        }
    }

    private static void blit(GuiGraphics graphics, int x, int y, int u, int v, int width, int height) {
        graphics.blit(TEXTURE, x, y, width, height, u, v, width, height, TEXTURE_SIZE, TEXTURE_SIZE);
    }

    private static ItemStack getSlotStack(IItemHandler handler, int slot) {
        if (handler instanceof GunInventoryCapability gunCap) {
            return gunCap.getItemHandler().getStackInSlot(slot);
        }
        return handler.getStackInSlot(slot);
    }

    private static int getFirstLoadedAmmoSlot(IItemHandler handler, boolean chambered) {
        for (int slot = 1; slot < handler.getSlots(); slot++) {
            if (isAmmoSlot(chambered, slot) && !getSlotStack(handler, slot).isEmpty()) {
                return slot;
            }
        }
        return -1;
    }
}
