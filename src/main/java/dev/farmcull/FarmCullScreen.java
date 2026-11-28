package dev.farmcull;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

public class FarmCullScreen extends Screen {
    private ButtonWidget btnEnabled, btnEntities, btnBlockEntities;
    private String info = "";

    public FarmCullScreen() {
        super(Text.literal("FarmCull"));
    }

    private static Text onOff(String label, boolean v) {
        return Text.literal(label + ": " + (v ? "AN" : "AUS"));
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int y = height / 2 - 95;
        int full = 200, half = 98, h = 20, step = 24;

        btnEnabled = addDrawableChild(ButtonWidget.builder(onOff("FarmCull", FarmZone.enabled), b -> {
            FarmZone.enabled = !FarmZone.enabled;
            FarmZone.save();
            refresh();
        }).dimensions(cx - full / 2, y, full, h).build());
        y += step;

        btnEntities = addDrawableChild(ButtonWidget.builder(onOff("Entities/Items ausblenden", FarmZone.hideEntities), b -> {
            FarmZone.hideEntities = !FarmZone.hideEntities;
            FarmZone.save();
            refresh();
        }).dimensions(cx - full / 2, y, full, h).build());
        y += step;

        btnBlockEntities = addDrawableChild(ButtonWidget.builder(onOff("Block Entities ausblenden", FarmZone.hideBlockEntities), b -> {
            FarmZone.hideBlockEntities = !FarmZone.hideBlockEntities;
            FarmZone.save();
            refresh();
        }).dimensions(cx - full / 2, y, full, h).build());
        y += step + 6;

        addDrawableChild(ButtonWidget.builder(Text.literal("Pos1 hier setzen"), b -> {
            if (client != null && client.player != null) {
                FarmZone.pos1 = client.player.getBlockPos();
                FarmZone.rebuild();
                FarmZone.save();
                refresh();
            }
        }).dimensions(cx - full / 2, y, half, h).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Pos2 hier setzen"), b -> {
            if (client != null && client.player != null) {
                FarmZone.pos2 = client.player.getBlockPos();
                FarmZone.rebuild();
                FarmZone.save();
                refresh();
            }
        }).dimensions(cx + 2, y, half, h).build());
        y += step;

        addDrawableChild(ButtonWidget.builder(Text.literal("Output (anvisierter Block)"), b -> {
            if (client != null && client.crosshairTarget instanceof BlockHitResult bhr
                && client.crosshairTarget.getType() == HitResult.Type.BLOCK) {
                FarmZone.outputs.add(bhr.getBlockPos());
                FarmZone.save();
            }
            refresh();
        }).dimensions(cx - full / 2, y, half, h).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Outputs löschen"), b -> {
            FarmZone.outputs.clear();
            FarmZone.save();
            refresh();
        }).dimensions(cx + 2, y, half, h).build());
        y += step;

        addDrawableChild(ButtonWidget.builder(Text.literal("Output-Radius -"), b -> {
            FarmZone.outputRadius = Math.max(0, FarmZone.outputRadius - 1);
            FarmZone.save();
            refresh();
        }).dimensions(cx - full / 2, y, half, h).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Output-Radius +"), b -> {
            FarmZone.outputRadius = Math.min(32, FarmZone.outputRadius + 1);
            FarmZone.save();
            refresh();
        }).dimensions(cx + 2, y, half, h).build());
        y += step;

        addDrawableChild(ButtonWidget.builder(Text.literal("Zone löschen"), b -> {
            FarmZone.pos1 = null;
            FarmZone.pos2 = null;
            FarmZone.outputs.clear();
            FarmZone.rebuild();
            FarmZone.save();
            refresh();
        }).dimensions(cx - full / 2, y, full, h).build());
        y += step + 6;

        addDrawableChild(ButtonWidget.builder(Text.literal("Fertig"), b -> close())
            .dimensions(cx - full / 2, y, full, h).build());

        refresh();
    }

    private void refresh() {
        btnEnabled.setMessage(onOff("FarmCull", FarmZone.enabled));
        btnEntities.setMessage(onOff("Entities/Items ausblenden", FarmZone.hideEntities));
        btnBlockEntities.setMessage(onOff("Block Entities ausblenden", FarmZone.hideBlockEntities));
        info = "Zone: " + (FarmZone.hasZone() ? FarmZone.pos1.toShortString() + " -> " + FarmZone.pos2.toShortString() : "nicht gesetzt")
            + "  |  Outputs: " + FarmZone.outputs.size()
            + "  |  Radius: " + FarmZone.outputRadius;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 115, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(info), width / 2, height / 2 + 110, 0xFFAAAAAA);
    }
}
