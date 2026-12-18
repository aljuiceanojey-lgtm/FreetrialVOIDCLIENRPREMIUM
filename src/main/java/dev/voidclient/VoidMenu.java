package dev.voidclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.Random;
import java.util.function.BooleanSupplier;

public class VoidMenu extends Screen {

    private static final int PANEL_WIDTH = 310;
    private static final int PANEL_HEIGHT = 226;

    private final long startTime =
        System.currentTimeMillis();

    private final float[] starX = new float[120];
    private final float[] starY = new float[120];
    private final float[] starSpeed = new float[120];

    public VoidMenu() {
        super(Text.literal("VOID Client"));

        Random random = new Random(1337);

        for (int i = 0; i < starX.length; i++) {
            starX[i] = random.nextFloat();
            starY[i] = random.nextFloat();
            starSpeed[i] = random.nextFloat() * 2f + 0.5f;
        }
    }

    @Override
    protected void init() {

        int x = (width - PANEL_WIDTH) / 2;
        int y = (height - PANEL_HEIGHT) / 2;

        addToggle(
            "Auto Crystal",
            x + 18,
            y + 48,
            () -> VoidClient.autoCrystal,
            () -> VoidClient.autoCrystal =
                !VoidClient.autoCrystal
        );

        addToggle(
            "Anchor Macro",
            x + 18,
            y + 72,
            () -> VoidClient.anchorMacro,
            () -> VoidClient.anchorMacro =
                !VoidClient.anchorMacro
        );

        addToggle(
            "Auto Totem",
            x + 18,
            y + 96,
            () -> VoidClient.autoTotem,
            () -> VoidClient.autoTotem =
                !VoidClient.autoTotem
        );

        addToggle(
            "Auto Sword",
            x + 18,
            y + 120,
            () -> VoidClient.autoSword,
            () -> VoidClient.autoSword =
                !VoidClient.autoSword
        );

        addToggle(
            "Player History",
            x + 18,
            y + 154,
            () -> VoidClient.playerHistory,
            () -> VoidClient.playerHistory =
                !VoidClient.playerHistory
        );

        addToggle(
            "Black Hole Animation",
            x + 18,
            y + 178,
            () -> VoidClient.blackHole,
            () -> VoidClient.blackHole =
                !VoidClient.blackHole
        );
    }

    private void addToggle(
        String name,
        int x,
        int y,
        BooleanSupplier enabled,
        Runnable toggle
    ) {

        ButtonWidget button = ButtonWidget.builder(
            label(name, enabled.getAsBoolean()),
            widget -> {
                toggle.run();

                widget.setMessage(
                    label(name, enabled.getAsBoolean())
                );
            }
        ).dimensions(
            x,
            y,
            PANEL_WIDTH - 36,
            20
        ).build();

        addDrawableChild(button);
    }

    private Text label(String name, boolean enabled) {

        return Text.literal(
            "§f" + name +
            (enabled
                ? "  §d● ON"
                : "  §8○ OFF")
        );
    }

    @Override
    public void render(
        DrawContext context,
        int mouseX,
        int mouseY,
        float delta
    ) {

        double time =
            (System.currentTimeMillis() - startTime)
            / 1000.0;

        context.fillGradient(
            0,
            0,
            width,
            height,
            0xFF030308,
            0xFF10051D
        );

        if (VoidClient.blackHole) {

            drawStars(context, time);

            drawBlackHole(
                context,
                width / 2,
                height / 2,
                time
            );
        }

        int x = (width - PANEL_WIDTH) / 2;
        int y = (height - PANEL_HEIGHT) / 2;

        // Outer purple glow
        for (int i = 8; i > 0; i--) {

            context.fill(
                x - i,
                y - i,
                x + PANEL_WIDTH + i,
                y + PANEL_HEIGHT + i,
                0x059C47FF
            );
        }

        // Purple border
        context.fill(
            x - 1,
            y - 1,
            x + PANEL_WIDTH + 1,
            y + PANEL_HEIGHT + 1,
            0xCC8B45E8
        );

        // Dark panel
        context.fill(
            x,
            y,
            x + PANEL_WIDTH,
            y + PANEL_HEIGHT,
            0xED090711
        );

        // Top accent
        context.fillGradient(
            x,
            y,
            x + PANEL_WIDTH,
            y + 3,
            0xFFBD75FF,
            0xFF6326CA
        );

        context.drawCenteredTextWithShadow(
            textRenderer,
            Text.literal("§d§lV O I D"),
            width / 2,
            y + 10,
            0xFFFFFFFF
        );

        context.drawCenteredTextWithShadow(
            textRenderer,
            Text.literal("§8P R E M I U M   C L I E N T"),
            width / 2,
            y + 23,
            0xFFFFFFFF
        );

        context.drawTextWithShadow(
            textRenderer,
            Text.literal("§dCOMBAT"),
            x + 19,
            y + 37,
            0xFFFFFFFF
        );

        context.drawTextWithShadow(
            textRenderer,
            Text.literal("§dVISUALS"),
            x + 19,
            y + 143,
            0xFFFFFFFF
        );

        context.fill(
            x + 18,
            y + 202,
            x + PANEL_WIDTH - 18,
            y + 203,
            0x665A357D
        );

        context.drawTextWithShadow(
            textRenderer,
            Text.literal("§8FABRIC 1.21.11"),
            x + 18,
            y + 209,
            0xFFFFFFFF
        );

        context.drawTextWithShadow(
            textRenderer,
            Text.literal("§dVOID §8v1.0"),
            x + PANEL_WIDTH - 75,
            y + 209,
            0xFFFFFFFF
        );

        super.render(
            context,
            mouseX,
            mouseY,
            delta
        );
    }

    private void drawStars(
        DrawContext context,
        double time
    ) {

        for (int i = 0; i < starX.length; i++) {

            int x = (int) (starX[i] * width);

            int y = (int) (
                (starY[i] * height
                + time * starSpeed[i])
                % height
            );

            int brightness = (int) (
                145 + 100 *
                Math.sin(time * starSpeed[i] + i)
            );

            int color =
                (brightness << 24) | 0xE3CCFF;

            context.fill(
                x,
                y,
                x + 1,
                y + 1,
                color
            );
        }
    }

    private void drawBlackHole(
        DrawContext context,
        int cx,
        int cy,
        double time
    ) {

        int radius = Math.max(
            55,
            Math.min(width, height) / 4
        );

        //
        // Outer gravitational glow
        for (int r = radius + 65; r > radius; r -= 3) {

            int opacity = Math.max(
                2,
                40 - (r - radius) / 2
            );

            drawCircle(
                context,
                cx,
                cy,
                r,
                (opacity << 24) | 0x6E22D4
            );
        }

        // Rotating accretion disk
        for (int i = 0; i < 650; i++) {

            double angle =
                i * 0.137 + time * 0.45;

            double distance =
                radius + 12
                + 22 * Math.sin(i * 4.72);

            double px =
                Math.cos(angle) * distance * 1.65;

            double py =
                Math.sin(angle) * distance * 0.39;

            double tilt = -0.25;

            int x = cx + (int) (
                px * Math.cos(tilt)
                - py * Math.sin(tilt)
            );

            int y = cy + (int) (
                px * Math.sin(tilt)
                + py * Math.cos(tilt)
            );

            int color;

            if (i % 5 == 0) {
                color = 0xFFE8BCFF;
            } else if (i % 3 == 0) {
                color = 0xFFAB5CFF;
            } else {
                color = 0xCC6825E7;
            }

            context.fill(
                x,
                y,
                x + 2,
                y + 2,
                color
            );
        }

        // Photon ring
        drawCircle(
            context,
            cx,
            cy,
            radius + 4,
            0xFF7834E8
        );

        drawCircle(
            context,
            cx,
            cy,
            radius + 2,
            0xFFDFADFF
        );

        // Event horizon
        drawCircle(
            context,
            cx,
            cy,
            radius,
            0xFF010103
        );

        // Front half of accretion disk
        for (int i = 0; i < 350; i++) {

            double angle =
                (i / 350.0) * Math.PI;

            double distance =
                radius + 15
                + 5 * Math.sin(i + time * 3);

            double px =
                Math.cos(angle) * distance * 1.65;

            double py =
                Math.sin(angle) * distance * 0.39;

            int x = cx + (int) (
                px * 0.969 + py * 0.247
            );

            int y = cy + (int) (
                -px * 0.247 + py * 0.969
            );

            context.fill(
                x,
                y,
                x + 2,
                y + 1,
                0xCCCD8AFF
            );
        }
    }

    private void drawCircle(
        DrawContext context,
        int cx,
        int cy,
        int radius,
        int color
    ) {

        for (int y = -radius; y <= radius; y++) {

            int dx = (int) Math.sqrt(
                radius * radius - y * y
            );

            context.fill(
                cx - dx,
                cy + y,
                cx + dx + 1,
                cy + y + 1,
                color
            );
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
