package net.jaams.weaponry.compat.punchy;

import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import java.util.Locale;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.jaams.weaponry.util.ModTraits;
import net.jaams.weaponry.client.animation.AssaultAnimations;
import java.util.concurrent.ConcurrentHashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.function.Predicate;

import com.mojang.blaze3d.vertex.PoseStack;
import net.jaams.weaponry.JaamsWeaponryMod;
import net.jaams.weaponry.client.animation.ViewMotion;
import net.jaams.weaponry.configuration.client.AssortedClientConfig;
import net.jaams.weaponry.util.ModEnums;
import net.jaams.weaponry.util.ModGuns;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = JaamsWeaponryMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class PunchyAnimationCompat {
    private static final String MOD_ID = "punchy";
    private static final String API = "punchy.api.PunchyApi";
    private static final float ARM_LENGTH = 0.625F;
    private static final long DRAWN_NANOS = 100_000_000L;

    private static final long SETTLED_NANOS = 150_000_000L;

    private static final long REST_NANOS = 1_000_000_000L;
    private static final Map<String, Method> QUERIES = new ConcurrentHashMap<>();

    private static boolean posesArms;
    private static Method handOwner;
    private static Method armMatrix;
    private static Method equipPhase;
    private static Method state;
    private static Method attack;
    private static final Map<ItemStack, Boolean> WHIRLS = new IdentityHashMap<>();
    private static final int[] ASKED_FRAME = {-9, -9};
    private static InteractionHand swing;
    private static int swingFrame;
    private static boolean wasSwinging;
    private static int lastSwingTime;
    private static boolean hasEquipRules;
    private static final int MAX_FAILURES = 20;
    private static int failures;
    private static boolean inPass;
    private static long passTime;
    private static boolean callbackFailed;
    private static boolean drawing;
    private static PoseStack placing;
    private static ItemStack placingStack = ItemStack.EMPTY;
    private static final Matrix4f PLACING = new Matrix4f();
    private static final long[] LAST_POSED = new long[2];
    private static int frame;
    private static boolean away;
    private static final boolean[] RETURNED = new boolean[2];
    private static final int RETURN_FRAMES = 10;
    private static final int MISSED_FRAMES = 3;
    private static int returnFrame = -99;
    private static int passFrame;
    private static final Item[] HELD = new Item[2];
    private static final long[] HELD_SINCE = new long[2];
    private static final Matrix4f[] REST = {new Matrix4f(), new Matrix4f()};
    private static final long[] REST_TIME = new long[2];
    private static final Matrix4f[] ARM = new Matrix4f[2];
    private static final long[] ARM_TIME = new long[2];

    private PunchyAnimationCompat() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded(MOD_ID)) {
            MinecraftForge.EVENT_BUS.addListener(PunchyAnimationCompat::onFrame);
            event.enqueueWork(() -> register());
        }
    }

    private static void onFrame(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START)
            return;
        frame++;
        inPass = false;
        placing = null;
        WHIRLS.clear();
        PunchyItems.onFrame();
        updateHeld();
        updateSwing();
        if (!isInView()) {
            away = true;
        } else if (away) {
            away = false;
            comeBack();
        }
    }

    private static void comeBack() {
        returnFrame = frame;
        for (int i = 0; i < 2; i++) {
            RETURNED[i] = true;
            LAST_POSED[i] = 0L;
            ARM_TIME[i] = 0L;
            REST_TIME[i] = 0L;
        }
    }

    static boolean isReturning() {
        return frame - returnFrame < RETURN_FRAMES;
    }

    private static void startPass() {
        if (frame - passFrame > MISSED_FRAMES)
            comeBack();
        passFrame = frame;
    }

    private static void updateHeld() {
        Player player = Minecraft.getInstance().player;
        if (player == null)
            return;
        Item[] before = HELD.clone();
        for (InteractionHand hand : InteractionHand.values()) {
            int index = hand.ordinal();
            ItemStack stack = player.getItemInHand(hand);
            if (before[index] != null && stack.is(before[index]))
                continue;
            HELD[index] = stack.getItem();
            HELD_SINCE[index] = System.nanoTime();
            if (before[index] != null)
                PunchyItems.onChange(player, hand, before[index] == Items.AIR);
        }
    }

    private static boolean whirls(ItemStack stack) {
        return WHIRLS.computeIfAbsent(stack, item -> ModTraits.isWhirlingStrikeItem(item) && !ModGuns.isGun(item)
                && !item.is(ItemTags.SWORDS) && !item.is(ItemTags.AXES) && !item.is(ItemTags.PICKAXES)
                && !item.is(ItemTags.SHOVELS) && !item.is(ItemTags.HOES));
    }

    private static void updateSwing() {
        Player player = Minecraft.getInstance().player;
        if (attack == null || player == null || !keepsArms() || !isInView()) {
            swing = null;
            return;
        }
        boolean started = player.swinging && (!wasSwinging || player.swingTime < lastSwingTime);
        wasSwinging = player.swinging;
        lastSwingTime = player.swingTime;
        if (started) {
            InteractionHand hand = player.swingingArm == InteractionHand.OFF_HAND ? InteractionHand.OFF_HAND
                    : InteractionHand.MAIN_HAND;
            swing = !player.isUsingItem() && ModTraits.isWhirlingStrikeItem(player.getItemInHand(hand)) ? hand : null;
            swingFrame = frame;
        }
        if (swing == null || frame - swingFrame < 2)
            return;
        InteractionHand hand = swing;
        swing = null;
        if (ASKED_FRAME[hand.ordinal()] >= swingFrame - 1)
            return;
        try {
            attack.invoke(null, hand == InteractionHand.MAIN_HAND, false);
        } catch (IllegalAccessException | InvocationTargetException | IllegalArgumentException e) {
            attack = null;
        }
    }

    static int frame() {
        return frame;
    }

    private static boolean isInView() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null && minecraft.getCameraEntity() == minecraft.player
                && minecraft.options.getCameraType().isFirstPerson();
    }

    private static void register() {
        try {
            Class<?> api = Class.forName(API);
            if (JaamsWeaponryMod.LOGGER.isDebugEnabled()) {
                for (Method method : api.getMethods()) {
                    if (method.getDeclaringClass() == api)
                        JaamsWeaponryMod.LOGGER.debug("Punchy! API: {}", method.toGenericString());
                }
            }
            posesArms = register(api, "externalArmPose", (proxy, method, args) -> poseArm((Player) args[0],
                    (Boolean) args[1], ((Number) args[2]).floatValue(), args[3]));
            if (posesArms) {
                register(api, "claimArm", (proxy, method, args) -> keepsArms()
                        && isTaken((Player) args[0], handOf((Player) args[0], (Boolean) args[1])));
                handOwner = find(api, "handOwner", 1);
                if (register(api, "filterClips", (proxy, method, args) -> allowsClip(args[0])))
                    attack = find(api, "attack", 2);
                findEquipPhase(api);
                register(api, "itemKind", (proxy, method, args) -> args[0] instanceof ItemStack stack && whirls(stack)
                        ? "SWORD"
                        : null);
                hasEquipRules = register(api, "equipRules", (proxy, method, args) -> method.getName().equals("changed")
                        ? isSameItem(args[0], args[1])
                        : null);
                register(api, "keepItemUseVisuals", (proxy, method, args) -> isOurs(args[0]));
                armMatrix = find(api, "armMatrix", 2);
                register(api, "drawItem", (proxy, method, args) -> drawItem(args[0]));
                register(api, "offArmVisibility", (proxy, method, args) -> showsFreeArm((Player) args[0]));
                Method onFrame = find(api, "onFrame", 3);
                if (onFrame != null && onFrame.getParameterTypes()[2].isInterface()) {
                    for (String moment : new String[] {"start", "end"})
                        onFrame.invoke(null, JaamsWeaponryMod.MODID + "/" + moment, moment, callback(
                                onFrame.getParameterTypes()[2], moment, (proxy, method, args) -> {
                                    if (moment.equals("end"))
                                        drawMissing();
                                    else
                                        startPass();
                                    inPass = moment.equals("start");
                                    passTime = System.nanoTime();
                                    return null;
                                }));
                }
            }
            Predicate<Object> items = PunchyAnimationCompat::leaveToMinecraft;
            api.getMethod("leaveItemsToMinecraft", String.class, Predicate.class).invoke(null, JaamsWeaponryMod.MODID,
                    items);
            JaamsWeaponryMod.LOGGER.info("Registered with Punchy!, {}",
                    posesArms ? "animating its arms" : "which is too old to animate its arms (3.2 or later can)");
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            JaamsWeaponryMod.LOGGER.warn("This version of Punchy! has no API, so it animates the guns by itself. "
                    + "Update it to 3.2 or later, or add the guns to its item blacklist (F8)");
        } catch (IllegalAccessException | InvocationTargetException | LinkageError e) {
            JaamsWeaponryMod.LOGGER.warn("Could not register with Punchy!", e);
        }
    }

    private static boolean register(Class<?> api, String name, InvocationHandler callback)
            throws IllegalAccessException, InvocationTargetException {
        Method method = find(api, name, 2);
        if (method == null || !method.getParameterTypes()[1].isInterface())
            return false;
        Class<?> type = method.getParameterTypes()[1];
        method.invoke(null, JaamsWeaponryMod.MODID + "/" + name, callback(type, name, callback));
        return true;
    }

    private static Object callback(Class<?> type, String name, InvocationHandler callback) {
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, (proxy, called, args) -> {
            if (called.getDeclaringClass() == Object.class) {
                return switch (called.getName()) {
                    case "equals" -> proxy == args[0];
                    case "hashCode" -> System.identityHashCode(proxy);
                    default -> JaamsWeaponryMod.MODID + "/" + name;
                };
            }
            if (called.isDefault() && !called.getName().equals("changed"))
                return InvocationHandler.invokeDefault(proxy, called, args);
            Object result;
            try {
                result = callback.invoke(proxy, called, args);
            } catch (RuntimeException e) {
                if (!callbackFailed)
                    JaamsWeaponryMod.LOGGER.warn("Could not answer {} of Punchy!", name, e);
                callbackFailed = true;
                Class<?> answer = called.getReturnType();
                return answer == boolean.class ? (Object) name.equals("filterClips")
                        : answer == float.class ? (Object) 0.0F : answer == double.class ? (Object) 0.0D : null;
            }
            return result instanceof Float value && called.getReturnType() == double.class
                    ? (Object) value.doubleValue()
                    : result;
        });
    }

    private static Method find(Class<?> api, String name, int parameters) {
        for (Method method : api.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == parameters)
                return method;
        }
        return null;
    }

    private static float poseArm(Player player, boolean leftArm, float partialTick, Object out) {
        if (!keepsArms() || !isInView() || !(out instanceof Matrix4f arm))
            return 0.0F;
        InteractionHand hand = handOf(player, leftArm);
        float weight = poseArm(player, hand, leftArm, partialTick, arm);
        float sink = PunchyItems.sink(player, hand, HELD_SINCE[hand.ordinal()]);
        if (sink <= 0.0F)
            return weight;
        arm.translateLocal(0.0F, -1.2F * sink, 0.0F);
        return 1.0F;
    }

    private static float poseArm(Player player, InteractionHand hand, boolean leftArm, float partialTick, Matrix4f arm) {
        int index = hand.ordinal();
        long now = System.nanoTime();
        LAST_POSED[index] = now;
        boolean returned = RETURNED[index] && isReturning();
        RETURNED[index] = false;
        ItemStack stack = player.getItemInHand(hand);
        AssaultAnimations.Moment cut = stack.isEmpty() || ModGuns.isGun(stack)
                || !AssortedClientConfig.ASSAULT_FIRST_PERSON.get() ? null
                        : AssaultAnimations.moment(player, hand, partialTick);
        float changed = PunchyItems.lift(player, hand, leftArm, arm) ? 1.0F : 0.0F;
        AssaultAnimations.Moment thrust = cut != null && AssaultAnimations.isThrust(player, hand) ? cut : null;
        if (PunchyItems.hold(player, hand, leftArm, partialTick, thrust,
                thrust == null && ViewMotion.isBusy(player, hand), isChanging(hand), returned,
                arm))
            return 1.0F;
        if (stack.isEmpty())
            return changed;
        if (cut == null) {
            if (!player.swinging) {
                REST[index].set(arm);
                REST_TIME[index] = now;
            }
        } else if (now - REST_TIME[index] < REST_NANOS) {
            PunchyItems.blend(arm, REST[index], Math.min(1.0F, cut.weight()));
        }
        PoseStack motion = new PoseStack();
        if (!ViewMotion.applyToArm(motion, player, hand, leftArm ? -1.0F : 1.0F, partialTick))
            return changed;
        Vector3f grip = arm.transformPosition(new Vector3f(0.0F, -ARM_LENGTH, 0.0F));
        arm.set(new Matrix4f().translation(grip).mul(motion.last().pose()).translate(grip.negate(new Vector3f()))
                .mul(arm));
        return 1.0F;
    }

    private static void drawMissing() {
        Minecraft minecraft = Minecraft.getInstance();
        if (!inPass || drawing || minecraft.player == null || !keepsArms() || !isInView()
                || failures >= MAX_FAILURES)
            return;
        drawing = true;
        try {
            PunchyItems.drawMissing(minecraft.player, minecraft.getEntityRenderDispatcher()
                    .getPackedLightCoords(minecraft.player, minecraft.getFrameTime()));
        } finally {
            drawing = false;
        }
    }

    static boolean isLeftArm(Player player, InteractionHand hand) {
        return (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.LEFT);
    }

    public static boolean placesItems() {
        return posesArms && keepsArms();
    }

    public static void beforePlacing(ItemStack stack, PoseStack pose) {
        if (!inPass || drawing || stack.isEmpty())
            return;
        placing = pose;
        placingStack = stack;
        PLACING.set(pose.last().pose());
    }

    private static boolean isTaken(Player player, InteractionHand hand) {
        return player != null && !isChanging(hand) && !PunchyItems.isDrawing(player, hand) && (ViewMotion.isBusy(player, hand)
                || PunchyItems.isGuarding(player, hand) || PunchyItems.isThrowing(player, hand));
    }

    static boolean isChanging(InteractionHand hand) {
        Object phase = phaseOf(hand);
        return "out".equals(phase) || "in".equals(phase);
    }

    static boolean isLeaving(InteractionHand hand) {
        return "out".equals(phaseOf(hand));
    }

    private static void findEquipPhase(Class<?> api) throws IllegalAccessException, InvocationTargetException {
        equipPhase = find(api, "equipPhase", 1);
        if (equipPhase != null)
            return;
        Method states = find(api, "state", 0);
        Method phase = states == null ? null : find(states.getReturnType(), "equipPhase", 1);
        if (phase == null)
            return;
        phase.setAccessible(true);
        state = states;
        equipPhase = phase;
    }

    private static Object phaseOf(InteractionHand hand) {
        if (equipPhase == null)
            return null;
        try {
            Object target = state == null ? null : state.invoke(null);
            if (state != null && target == null)
                return null;
            return equipPhase.invoke(target, hand == InteractionHand.MAIN_HAND);
        } catch (IllegalAccessException | InvocationTargetException | IllegalArgumentException e) {
            equipPhase = null;
            return null;
        }
    }

    private static Object allowsClip(Object query) {
        Player player = Minecraft.getInstance().player;
        if (player == null || !keepsArms() || "third_person".equals(ask(query, "layer")))
            return true;
        InteractionHand hand = Boolean.FALSE.equals(ask(query, "mainHand")) ? InteractionHand.OFF_HAND
                : InteractionHand.MAIN_HAND;
        ItemStack stack = player.getItemInHand(hand);
        String reason = String.valueOf(ask(query, "reason"));
        if (reason.equals("attack") || reason.equals("mining") || reason.equals("variation"))
            ASKED_FRAME[hand.ordinal()] = frame;
        if (reason.equals("equip") && (hasEquipRules || stack.isEmpty() || isChanging(hand)))
            return true;
        if (!reason.equals("equip") && (PunchyItems.isGuarding(player, hand) || PunchyItems.isThrowing(player, hand)
                && !PunchyItems.isDrawing(player, hand)))
            return false;
        if (stack.isEmpty())
            return !PunchyItems.isSupporting(player, hand);
        if (ModGuns.isGun(stack) && !reason.equals("equip")) {
            String clip = String.valueOf(ask(query, "clip"));
            if (clip.startsWith("interact") || clip.startsWith("use_") || clip.startsWith("throw"))
                return false;
        }
        switch (reason) {
            case "equip":
                return !isOurs(stack) || HELD[hand.ordinal()] != stack.getItem()
                        || System.nanoTime() - HELD_SINCE[hand.ordinal()] < SETTLED_NANOS;
            case "use":
            case "two_handed_use":
                return !ModGuns.isGun(stack) && !ModTraits.isWhirlingStrikeItem(stack) && !ViewMotion.isBusy(player, hand);
            case "attack":
            case "mining":
            case "variation":
                return !ViewMotion.isBusy(player, hand);
            default:
                return true;
        }
    }

    private static Object ask(Object query, String name) {
        String key = query.getClass().getName() + '.' + name;
        Method method = QUERIES.get(key);
        try {
            if (method == null) {
                method = query.getClass().getMethod(name);
                method.setAccessible(true);
                QUERIES.put(key, method);
            }
            return method.invoke(query);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static Object drawItem(Object held) {
        if (!(ask(held, "stack") instanceof ItemStack stack) || !(ask(held, "sink") instanceof MultiBufferSource buffers))
            return false;
        if (hidesArrow(stack))
            return true;
        boolean leftArm = String.valueOf(ask(held, "displayContext")).toLowerCase(Locale.ROOT).contains("left");
        Matrix4f root;
        try {
            root = rootOf(held);
        } catch (IllegalAccessException | InvocationTargetException e) {
            return false;
        }
        return root != null && draw(stack, leftArm, root, null, buffers,
                ask(held, "light") instanceof Number light ? light.intValue() : 15728880,
                ask(held, "overlay") instanceof Number overlay ? overlay.intValue() : OverlayTexture.NO_OVERLAY);
    }

    public static boolean drawInstead(ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay) {
        if (!inPass || drawing || stack.isEmpty() || context == ItemDisplayContext.GUI || !isInView())
            return false;
        if (hidesArrow(stack))
            return true;
        if (context == ItemDisplayContext.GROUND || context == ItemDisplayContext.FIXED)
            return false;
        if (System.nanoTime() - passTime > DRAWN_NANOS) {
            inPass = false;
            return false;
        }
        boolean leftArm = leftHand || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                || context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        Matrix4f placed = new Matrix4f(pose.last().pose());
        Matrix4f root = placing == pose && placingStack == stack ? new Matrix4f(PLACING) : placed;
        placing = null;
        return draw(stack, leftArm, root, placed, buffers, light, overlay);
    }

    private static boolean draw(ItemStack drawn, boolean leftArm, Matrix4f root, Matrix4f placed,
            MultiBufferSource buffers, int light, int overlay) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || failures >= MAX_FAILURES || !keepsArms())
            return false;
        InteractionHand hand = handOf(player, leftArm);
        ItemStack stack = player.getItemInHand(hand);
        if (!ItemStack.isSameItem(stack, drawn))
            stack = drawn;
        if (PunchyItems.hides(player, hand, drawn))
            return true;
        if (!isOurs(stack) && !ModTraits.isGuardStanceItem(stack) && !ModTraits.isParryGuardItem(stack)
                && !PunchyItems.isMoving(hand))
            return false;
        drawing = true;
        try {
            boolean rendered = PunchyItems.draw(player, hand, leftArm, stack, root, placed, armOf(leftArm), buffers, light, overlay,
                    minecraft.getFrameTime());
            failures = 0;
            return rendered;
        } catch (IllegalAccessException | InvocationTargetException | RuntimeException e) {
            if (++failures == MAX_FAILURES)
                JaamsWeaponryMod.LOGGER.warn("Could not draw in Punchy!'s hand, so it will do it by itself", e);
            return false;
        } finally {
            drawing = false;
        }
    }

    private static boolean hidesArrow(ItemStack stack) {
        return stack.getItem() instanceof ArrowItem && PunchyItems.hidesArrow();
    }

    public static boolean hidesFlyingArrow() {
        return inPass && isInView() && PunchyItems.hidesArrow();
    }

    private static Matrix4f armOf(boolean leftArm) throws IllegalAccessException, InvocationTargetException {
        Matrix4f arm = new Matrix4f();
        if (armMatrix != null && Boolean.TRUE.equals(armMatrix.invoke(null, leftArm, arm))) {
            ARM[leftArm ? 1 : 0] = arm;
            ARM_TIME[leftArm ? 1 : 0] = System.nanoTime();
            return arm;
        }
        return System.nanoTime() - ARM_TIME[leftArm ? 1 : 0] < DRAWN_NANOS ? ARM[leftArm ? 1 : 0] : null;
    }

    private static Matrix4f rootOf(Object held) throws IllegalAccessException, InvocationTargetException {
        String key = held.getClass().getName() + ".matrix()";
        Method method = QUERIES.get(key);
        if (method == null) {
            method = find(held.getClass(), "matrix", 1);
            if (method == null)
                return ask(held, "poseStack") instanceof PoseStack pose ? new Matrix4f(pose.last().pose()) : null;
            method.setAccessible(true);
            QUERIES.put(key, method);
        }
        Matrix4f root = new Matrix4f();
        Object result = method.invoke(held, root);
        return Boolean.FALSE.equals(result) ? null : result instanceof Matrix4f other ? other : root;
    }

    private static Boolean showsFreeArm(Player player) {
        if (player == null || !keepsArms())
            return null;
        return PunchyItems.isCarrying(player, InteractionHand.OFF_HAND)
                || PunchyItems.isThrowing(player, InteractionHand.OFF_HAND) || player.getOffhandItem().isEmpty()
                && (PunchyItems.isSupporting(player, InteractionHand.OFF_HAND)
                        || PunchyItems.isHolding(InteractionHand.OFF_HAND)) ? Boolean.TRUE : null;
    }

    private static Boolean isSameItem(Object before, Object after) {
        return before instanceof ItemStack old && after instanceof ItemStack stack && isOurs(stack)
                && ItemStack.isSameItem(old, stack) ? Boolean.FALSE : null;
    }

    private static boolean isOurs(Object item) {
        return item instanceof ItemStack stack && !stack.isEmpty() && (ModGuns.isGun(stack)
                || JaamsWeaponryMod.MODID.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()).getNamespace()));
    }

    public static boolean isPosing(Player player, InteractionHand hand) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!posesArms || player != minecraft.player || !minecraft.options.getCameraType().isFirstPerson())
            return false;
        if (System.nanoTime() - LAST_POSED[hand.ordinal()] > DRAWN_NANOS)
            return false;
        if (handOwner != null) {
            try {
                return MOD_ID.equals(handOwner.invoke(null, hand == InteractionHand.MAIN_HAND));
            } catch (IllegalAccessException | InvocationTargetException e) {
                handOwner = null;
            }
        }
        return true;
    }

    private static boolean keepsArms() {
        return AssortedClientConfig.PUNCHY_ANIMATIONS.get() == ModEnums.PunchyAnimations.PUNCHY_ARMS;
    }

    private static InteractionHand handOf(Player player, boolean leftArm) {
        return leftArm == (player.getMainArm() == HumanoidArm.LEFT) ? InteractionHand.MAIN_HAND
                : InteractionHand.OFF_HAND;
    }

    private static boolean leaveToMinecraft(Object item) {
        Player player = Minecraft.getInstance().player;
        ModEnums.PunchyAnimations mode = AssortedClientConfig.PUNCHY_ANIMATIONS.get();
        if (player == null || mode == ModEnums.PunchyAnimations.OFF || posesArms && keepsArms()
                || !(item instanceof ItemStack stack) || stack.isEmpty())
            return false;
        if (ModGuns.isGun(stack))
            return true;
        for (InteractionHand hand : InteractionHand.values()) {
            if (ItemStack.isSameItem(player.getItemInHand(hand), stack) && ViewMotion.isBusy(player, hand))
                return true;
        }
        return false;
    }
}
