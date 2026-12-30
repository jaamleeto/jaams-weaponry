package net.jaams.weaponry.command;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.RegisterCommandsEvent;

import net.jaams.weaponry.client.animation.GunAnimation;
import net.jaams.weaponry.util.ModGuns;

import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.ChatFormatting;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Mod.EventBusSubscriber
public class WeaponryCommand {
    private static String getModVersion() {
        try {
            return ModList.get().getModContainerById("jaams_weaponry")
                    .map(container -> container.getModInfo().getVersion().toString()).orElse("Unknown");
        } catch (Exception e) {
            return "Unknown";
        }
    }

    @SubscribeEvent
    public static void registerCommand(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("jaams").then(Commands.literal("weaponry")
                .then(Commands.literal("version").executes(ctx -> {
                    ctx.getSource().sendSuccess(() -> Component.translatable("commands.jaams.weaponry.version",
                            Component.literal(getModVersion()).withStyle(ChatFormatting.YELLOW)), false);
                    return 1;
                }))
                .then(gunCommand())));
    }

    private static final List<String> FLASHES = List.of("FLASH_STAR", "FLASH_SPARK", "FLASH_CROSS", "FLASH_BURST",
            "FLASH_SPRAY", "FLASH_RING");

    private static LiteralArgumentBuilder<CommandSourceStack> gunCommand() {
        List<String> shots = Arrays.stream(GunAnimation.Action.values()).map(Enum::name).toList();
        List<String> poses = new ArrayList<>(GunAnimation.POSES);
        poses.add("NONE");
        return Commands.literal("gun").requires(source -> source.hasPermission(2))
                .then(gunOption("pose", "GunPose", poses))
                .then(gunOption("shot", "GunShot", shots))
                .then(gunOption("flash", "GunShotParticle", FLASHES))
                .then(Commands.literal("reset").executes(ctx -> {
                    ItemStack gun = heldGun(ctx.getSource());
                    if (gun.isEmpty())
                        return 0;
                    gun.removeTagKey("GunPose");
                    gun.removeTagKey("GunShot");
                    gun.removeTagKey("GunAnimation");
                    gun.removeTagKey("GunShotParticle");
                    ctx.getSource().sendSuccess(() -> Component.translatable("commands.jaams.weaponry.gun.reset"),
                            false);
                    return 1;
                }));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> gunOption(String literal, String key,
            List<String> values) {
        List<String> names = values.stream().map(value -> value.toLowerCase(Locale.ROOT)).toList();
        return Commands.literal(literal).then(Commands.argument("name", StringArgumentType.word())
                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(names, builder)).executes(ctx -> {
                    String name = StringArgumentType.getString(ctx, "name").toLowerCase(Locale.ROOT);
                    if (!names.contains(name)) {
                        ctx.getSource().sendFailure(
                                Component.translatable("commands.jaams.weaponry.gun.unknown", name));
                        return 0;
                    }
                    ItemStack gun = heldGun(ctx.getSource());
                    if (gun.isEmpty())
                        return 0;
                    gun.getOrCreateTag().putString(key, name.toUpperCase(Locale.ROOT));
                    ctx.getSource().sendSuccess(() -> Component.translatable("commands.jaams.weaponry.gun.set",
                            literal, Component.literal(name).withStyle(ChatFormatting.YELLOW)), false);
                    return 1;
                }));
    }

    private static ItemStack heldGun(CommandSourceStack source) throws CommandSyntaxException {
        ItemStack stack = source.getPlayerOrException().getMainHandItem();
        if (ModGuns.isGun(stack))
            return stack;
        source.sendFailure(Component.translatable("commands.jaams.weaponry.gun.not_gun"));
        return ItemStack.EMPTY;
    }
}
