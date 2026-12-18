package dev.voidclient;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.Locale;

public class HistoryHud {

    public static void initialize() {

        HudRenderCallback.EVENT.register(
            (context, tickCounter) -> {

                MinecraftClient client =
                    MinecraftClient.getInstance();

                if (!VoidClient.playerHistory) {
                    return;
                }

                if (client.player == null ||
                    client.world == null) {
                    return;
                }

                if (client.options.hudHidden) {
                    return;
                }

                PlayerEntity nearest = null;
                double nearestDistance = 32.0;

                for (PlayerEntity player :
                        client.world.getPlayers()) {

                    if (player == client.player) {
                        continue;
                    }

                    if (!player.isAlive()) {
                        continue;
                    }

                    if (!client.player.canSee(player)) {
                        continue;
                    }

                    if (player.isInvisibleTo(
                            client.player
                    )) {
                        continue;
                    }

                    double distance =
                        client.player.distanceTo(player);

                    if (distance < nearestDistance) {

                        nearestDistance = distance;
                        nearest = player;
                    }
                }

                if (nearest == null) {
                    return;
                }

                Vec3d oldPosition =
                    CombatModules.getDelayedPosition(
                        nearest.getUuid()
                    );

                if (oldPosition == null) {
                    return;
                }

                Vec3d currentPosition =
                    new Vec3d(
                        nearest.getX(),
                        nearest.getY(),
                        nearest.getZ()
                    );

                double movement =
                    currentPosition.distanceTo(
                        oldPosition
                    );

                int x = 10;
                int y = 10;

                // Background
                context.fill(
                    x,
                    y,
                    x + 155,
                    y + 53,
                    0xDD090711
                );

                // Purple accent
                context.fill(
                    x,
                    y,
                    x + 2,
                    y + 53,
                    0xFFB262FF
                );

                context.fill(
                    x,
                    y,
                    x + 155,
                    y + 1,
                    0xFFB262FF
                );

                context.drawTextWithShadow(
                    client.textRenderer,
                    Text.literal("§d§lVOID §8| §fHistory"),
                    x + 7,
                    y + 5,
                    0xFFFFFFFF
                );

                context.drawTextWithShadow(
                    client.textRenderer,
                    Text.literal(
                        "§7Player: §f" +
                        nearest.getName().getString()
                    ),
                    x + 7,
                    y + 17,
                    0xFFFFFFFF
                );

                context.drawTextWithShadow(
                    client.textRenderer,
                    Text.literal(
                        String.format(
                            Locale.ROOT,
                            "§7Distance: §d%.1f blocks",
                            nearestDistance
                        )
                    ),
                    x + 7,
                    y + 29,
                    0xFFFFFFFF
                );

                context.drawTextWithShadow(
                    client.textRenderer,
                    Text.literal(
                        String.format(
                            Locale.ROOT,
                            "§7Movement: §d%.2f",
                            movement
                        )
                    ),
                    x + 7,
                    y + 41,
                    0xFFFFFFFF
                );
            }
        );
    }
}
