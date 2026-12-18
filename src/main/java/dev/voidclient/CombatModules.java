package dev.voidclient;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;

import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class CombatModules {

    private static int crystalCooldown = 0;
    private static int anchorCooldown = 0;
    private static int totemCooldown = 0;

    private static final int HISTORY_LENGTH = 10;

    private static final Map<
        UUID,
        ArrayDeque<Vec3d>
    > history = new HashMap<>();

    public static void initialize() {

        AttackEntityCallback.EVENT.register(
            (player, world, hand, entity, hitResult) -> {

                MinecraftClient client =
                    MinecraftClient.getInstance();

                if (player != client.player) {
                    return ActionResult.PASS;
                }

                if (!VoidClient.autoSword) {
                    return ActionResult.PASS;
                }

                if (entity instanceof PlayerEntity) {
                    selectSword(client);
                }

                return ActionResult.PASS;
            }
        );
    }

    public static void tick(MinecraftClient client) {

        if (client.player == null ||
            client.world == null ||
            client.interactionManager == null) {
            return;
        }

        if (client.player.isSpectator()) {
            return;
        }

        if (crystalCooldown > 0) {
            crystalCooldown--;
        }

        if (anchorCooldown > 0) {
            anchorCooldown--;
        }

        if (totemCooldown > 0) {
            totemCooldown--;
        }

        if (VoidClient.autoTotem) {
            autoTotem(client);
        }

        if (VoidClient.autoCrystal &&
            VoidClient.key(client, GLFW.GLFW_KEY_C)) {

            autoCrystal(client);
        }

        if (VoidClient.anchorMacro &&
            VoidClient.key(client, GLFW.GLFW_KEY_V)) {

            anchorMacro(client);
        }

        if (VoidClient.playerHistory) {
            updateHistory(client);
        } else {
            clearHistory();
        }
    }

    // ==========================================
    // AUTO CRYSTAL
    // ==========================================

    private static void autoCrystal(
        MinecraftClient client
    ) {

        if (crystalCooldown > 0) {
            return;
        }

        if (client.player.isUsingItem()) {
            return;
        }

        // Attack a targeted end crystal
        if (client.crosshairTarget
                instanceof EntityHitResult hit) {

            if (hit.getEntity()
                    instanceof EndCrystalEntity crystal) {

                client.interactionManager.attackEntity(
                    client.player,
                    crystal
                );

                client.player.swingHand(
                    Hand.MAIN_HAND
                );

                crystalCooldown = 3;
                return;
            }
        }

        // Place a crystal on a targeted base
        if (!(
            client.crosshairTarget
                instanceof BlockHitResult hit
        )) {
            return;
        }

        BlockPos pos = hit.getBlockPos();

        boolean validBase =
            client.world.getBlockState(pos)
                .isOf(Blocks.OBSIDIAN)
            ||
            client.world.getBlockState(pos)
                .isOf(Blocks.BEDROCK);

        if (!validBase) {
            return;
        }

        if (!client.world.isAir(pos.up())) {
            return;
        }

        int crystalSlot = findHotbarItem(
            client,
            Items.END_CRYSTAL
        );

        if (crystalSlot == -1) {
            return;
        }

        selectSlot(client, crystalSlot);

        ActionResult result =
            client.interactionManager.interactBlock(
                client.player,
                Hand.MAIN_HAND,
                hit
            );

        if (result.isAccepted()) {

            client.player.swingHand(
                Hand.MAIN_HAND
            );

            crystalCooldown = 3;
        }
    }

    // ==========================================
    // ANCHOR MACRO
    // ==========================================

    private static void anchorMacro(
        MinecraftClient client
    ) {

        if (anchorCooldown > 0) {
            return;
        }

        if (!(client.crosshairTarget
                instanceof BlockHitResult hit)) {
            return;
        }

        BlockPos pos = hit.getBlockPos();

        var state =
            client.world.getBlockState(pos);

        if (!state.isOf(Blocks.RESPAWN_ANCHOR)) {
            return;
        }

        int charges = state.get(
            RespawnAnchorBlock.CHARGES
        );

        // Charge the anchor
        if (charges == 0) {

            int glowstoneSlot =
                findHotbarItem(
                    client,
                    Items.GLOWSTONE
                );

            if (glowstoneSlot == -1) {
                return;
            }

            selectSlot(client, glowstoneSlot);

            ActionResult result =
                client.interactionManager.interactBlock(
                    client.player,
                    Hand.MAIN_HAND,
                    hit
                );

            if (result.isAccepted()) {

                client.player.swingHand(
                    Hand.MAIN_HAND
                );

                anchorCooldown = 4;
            }

            return;
        }

        // Activate a charged anchor
        int swordSlot = findSword(client);

        if (swordSlot == -1) {
            return;
        }

        selectSlot(client, swordSlot);

        ActionResult result =
            client.interactionManager.interactBlock(
                client.player,
                Hand.MAIN_HAND,
                hit
            );

        if (result.isAccepted()) {

            client.player.swingHand(
                Hand.MAIN_HAND
            );

            anchorCooldown = 4;
        }
    }

    // ==========================================
    // AUTO TOTEM
    // ==========================================

    private static void autoTotem(
        MinecraftClient client
    ) {

        if (totemCooldown > 0) {
            return;
        }

        if (!client.player
                .getOffHandStack()
                .isEmpty()) {
            return;
        }

        if (client.player.currentScreenHandler
                != client.player.playerScreenHandler) {
            return;
        }

        var inventory =
            client.player.getInventory();

        for (int i = 0; i < 36; i++) {

            ItemStack stack =
                inventory.getStack(i);

            if (!stack.isOf(
                    Items.TOTEM_OF_UNDYING
            )) {
                continue;
            }

            int inventorySlot =
                i < 9 ? i + 36 : i;

            client.interactionManager.clickSlot(
                client.player.playerScreenHandler.syncId,
                inventorySlot,
                40,
                SlotActionType.SWAP,
                client.player
            );

            totemCooldown = 5;

            return;
        }
    }

    // ==========================================
    // AUTO SWORD
    // ==========================================

    private static void selectSword(
        MinecraftClient client
    ) {

        if (client.player == null) {
            return;
        }

        int slot = findSword(client);

        if (slot != -1) {
            selectSlot(client, slot);
        }
    }

    private static int findSword(
        MinecraftClient client
    ) {

        Item[] swords = {
            Items.NETHERITE_SWORD,
            Items.DIAMOND_SWORD,
            Items.IRON_SWORD,
            Items.COPPER_SWORD,
            Items.STONE_SWORD,
            Items.GOLDEN_SWORD,
            Items.WOODEN_SWORD
        };

        for (Item sword : swords) {

            int slot = findHotbarItem(
                client,
                sword
            );

            if (slot != -1) {
                return slot;
            }
        }

        return -1;
    }

    // ==========================================
    // INVENTORY UTILITIES
    // ==========================================

    private static int findHotbarItem(
        MinecraftClient client,
        Item item
    ) {

        if (client.player == null) {
            return -1;
        }

        for (int i = 0; i < 9; i++) {

            ItemStack stack =
                client.player.getInventory()
                    .getStack(i);

            if (stack.isOf(item)) {
                return i;
            }
        }

        return -1;
    }

    private static void selectSlot(
        MinecraftClient client,
        int slot
    ) {

        if (client.player == null) {
            return;
        }

        if (slot < 0 || slot > 8) {
            return;
        }

        client.player.getInventory()
            .setSelectedSlot(slot);
    }

    // ==========================================
    // PLAYER POSITION HISTORY
    // ==========================================

    private static void updateHistory(
        MinecraftClient client
    ) {

        Set<UUID> activePlayers =
            new HashSet<>();

        for (PlayerEntity player :
                client.world.getPlayers()) {

            if (player == client.player) {
                continue;
            }

            if (!player.isAlive()) {
                continue;
            }

            UUID id = player.getUuid();

            activePlayers.add(id);

            ArrayDeque<Vec3d> positions =
                history.computeIfAbsent(
                    id,
                    key -> new ArrayDeque<>()
                );

            positions.addLast(
                new Vec3d(
                    player.getX(),
                    player.getY(),
                    player.getZ()
                )
            );

            while (
                positions.size() > HISTORY_LENGTH
            ) {
                positions.removeFirst();
            }
        }

        history.keySet().retainAll(activePlayers);
    }

    public static Vec3d getDelayedPosition(
        UUID playerId
    ) {

        ArrayDeque<Vec3d> positions =
            history.get(playerId);

        if (positions == null ||
            positions.isEmpty()) {
            return null;
        }

        return positions.peekFirst();
    }

    public static void clearHistory() {
        history.clear();
    }
}
