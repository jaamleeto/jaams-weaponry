package net.jaams.weaponry.util;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;

public class ModEnums {
    public enum ThrowMode {
        CHARGE_AND_RELEASE,
        INSTANT_ON_RIGHT_CLICK,
        CHARGE_AND_FINISH_USING,
        CHARGE_RELEASE_AND_FINISH
    }

    public enum GunFirePattern {
        DEFAULT,
        HORIZONTAL,
        VERTICAL,
        CIRCLE,
        HEART;

        @Override
        public String toString() {
            return name().toLowerCase();
        }

        public static GunFirePattern fromString(String str) {
            if (str == null)
                return DEFAULT;
            try {
                return valueOf(str.toUpperCase());
            } catch (IllegalArgumentException e) {
                return DEFAULT;
            }
        }
    }

    public enum AberrationType {
        NONE,
        SHAKE,
        BLUR,
        DISTORT
    }

    public enum KeyOption {
        ALT(InputConstants.KEY_LALT, InputConstants.KEY_RALT),
        SHIFT(InputConstants.KEY_LSHIFT, InputConstants.KEY_RSHIFT),
        CONTROL(InputConstants.KEY_LCONTROL, InputConstants.KEY_RCONTROL);

        public final int leftKey;
        public final int rightKey;

        KeyOption(int leftKey, int rightKey) {
            this.leftKey = leftKey;
            this.rightKey = rightKey;
        }

        public boolean isPressed() {
            return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), leftKey)
                    || InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), rightKey);
        }
    }

    public enum QuickSwapMode {
        INSTANT_ON_RIGHT_CLICK,
        CHARGE_AND_RELEASE,
        CHARGE_AND_FINISH_USING,
        CHARGE_RELEASE_AND_FINISH
    }

    public enum PunchyAnimations {
        PUNCHY_ARMS,
        MINECRAFT_HANDS,
        OFF
    }

    public enum SlashAssaultMode {
        SPRINT_CLICK,
        INSTANT_ON_RIGHT_CLICK,
        CHARGE_AND_RELEASE,
        CHARGE_AND_FINISH_USING,
        CHARGE_RELEASE_AND_FINISH
    }

    public enum PiercingAssaultMode {
        SPRINT_CLICK,
        INSTANT_ON_RIGHT_CLICK,
        CHARGE_AND_RELEASE,
        CHARGE_AND_FINISH_USING,
        CHARGE_RELEASE_AND_FINISH
    }

    public enum ShockImpactMode {
        INSTANT_ON_RIGHT_CLICK,
        CHARGE_AND_RELEASE,
        CHARGE_AND_FINISH_USING,
        CHARGE_RELEASE_AND_FINISH
    }

    public enum OverlayPosition {
        TOP,
        BOTTOM
    }

    public enum ModifierOperation {
        MULTIPLY,
        ADD,
        SUBTRACT;

        @Override
        public String toString() {
            return name().toLowerCase();
        }

        public static ModifierOperation fromString(String str) {
            if (str == null)
                return MULTIPLY;
            try {
                return valueOf(str.toUpperCase());
            } catch (IllegalArgumentException e) {
                return MULTIPLY;
            }
        }

        public static ModifierOperation defaultFor(String nbtKey) {
            ModifierOperation result;
            switch (nbtKey) {
                case "GunProjectilePiercingModifier":
                case "GunProjectileCount":
                case "GunAmmoConsumption":
                case "GunAttachmentConsumption":
                case "GunShakeResetDelay":
                case "GunOffhandCooldown":
                    result = ADD;
                    break;
                default:
                    result = MULTIPLY;
                    break;
            }
            return result;
        }
    }
}
