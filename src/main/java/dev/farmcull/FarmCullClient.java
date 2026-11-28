package dev.farmcull;

import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class FarmCullClient implements ClientModInitializer {
    private static boolean openGui = false;

    @Override
    public void onInitializeClient() {
        FarmZone.load();
        FarmCullKeys.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openGui) {
                openGui = false;
                client.setScreen(new FarmCullScreen());
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("farmcull")
                .then(literal("gui").executes(c -> { openGui = true; return 1; }))
                .then(literal("pos1").executes(c -> setPos(c, true)))
                .then(literal("pos2").executes(c -> setPos(c, false)))
                .then(literal("on").executes(c -> toggle(c, true)))
                .then(literal("off").executes(c -> toggle(c, false)))
                .then(literal("output")
                    .then(literal("add").executes(this::addOutput))
                    .then(literal("clear").executes(c -> {
                        FarmZone.outputs.clear();
                        FarmZone.save();
                        return msg(c, "Alle Output-Ausnahmen gelöscht.");
                    })))
                .then(literal("clear").executes(c -> {
                    FarmZone.pos1 = null;
                    FarmZone.pos2 = null;
                    FarmZone.outputs.clear();
                    FarmZone.rebuild();
                    FarmZone.save();
                    return msg(c, "Zone gelöscht.");
                }))
                .then(literal("status").executes(c -> msg(c,
                    "Aktiv: " + FarmZone.enabled
                    + " | Zone: " + (FarmZone.hasZone() ? FarmZone.pos1.toShortString() + " -> " + FarmZone.pos2.toShortString() : "nicht gesetzt")
                    + " | Outputs: " + FarmZone.outputs.size())))));
    }

    private int setPos(CommandContext<FabricClientCommandSource> c, boolean first) {
        BlockPos p = c.getSource().getPlayer().getBlockPos();
        if (first) FarmZone.pos1 = p; else FarmZone.pos2 = p;
        FarmZone.rebuild();
        FarmZone.save();
        return msg(c, (first ? "Pos1" : "Pos2") + " = " + p.toShortString());
    }

    private int toggle(CommandContext<FabricClientCommandSource> c, boolean on) {
        FarmZone.enabled = on;
        FarmZone.save();
        return msg(c, "FarmCull " + (on ? "an" : "aus"));
    }

    private int addOutput(CommandContext<FabricClientCommandSource> c) {
        HitResult hit = MinecraftClient.getInstance().crosshairTarget;
        if (hit instanceof BlockHitResult bhr && hit.getType() == HitResult.Type.BLOCK) {
            FarmZone.outputs.add(bhr.getBlockPos());
            FarmZone.save();
            return msg(c, "Output hinzugefügt: " + bhr.getBlockPos().toShortString());
        }
        return msg(c, "Schau auf einen Block (z. B. die Output-Kiste).");
    }

    private int msg(CommandContext<FabricClientCommandSource> c, String s) {
        c.getSource().sendFeedback(Text.literal("[FarmCull] " + s));
        return 1;
    }
}
