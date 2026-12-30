package net.jaams.weaponry.compat.vanillabackport;

import com.electronwill.nightconfig.core.io.ParsingException;
import com.electronwill.nightconfig.toml.TomlParser;
import net.jaams.weaponry.JaamsWeaponryMod;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class VanillaBackportCompat {
    public static final String MOD_ID = "vanillabackport";

    private VanillaBackportCompat() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    public static boolean hasCopperToolSet() {
        if (!isLoaded()) return false;

        Path config = FMLPaths.CONFIGDIR.get().resolve(MOD_ID + "-common.toml");
        if (Files.notExists(config)) return true;
        try (var reader = Files.newBufferedReader(config)) {
            return !Boolean.FALSE.equals(new TomlParser().parse(reader).get("Copper Age.has_copper_toolset"));
        } catch (IOException | ParsingException e) {
            JaamsWeaponryMod.LOGGER.warn("Cannot read {}; skipping Vanilla Backport copper weapons", config, e);
            return false;
        }
    }
}
