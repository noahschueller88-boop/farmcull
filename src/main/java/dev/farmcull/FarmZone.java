package dev.farmcull;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Hält die Farm-Zone und entscheidet, was ausgeblendet wird. */
public final class FarmZone {
    public static boolean enabled = true;
    public static boolean hideEntities = true;
    public static boolean hideBlockEntities = true;
    public static int outputRadius = 3;

    public static BlockPos pos1, pos2;
    public static final List<BlockPos> outputs = new ArrayList<>();
    private static Box box;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("farmcull.json");

    private FarmZone() {}

    private static class Data {
        boolean enabled = true;
        boolean hideEntities = true;
        boolean hideBlockEntities = true;
        int outputRadius = 3;
        int[] pos1, pos2;
        List<int[]> outputs = new ArrayList<>();
    }

    public static void rebuild() {
        if (pos1 == null || pos2 == null) { box = null; return; }
        box = new Box(
            Math.min(pos1.getX(), pos2.getX()), Math.min(pos1.getY(), pos2.getY()), Math.min(pos1.getZ(), pos2.getZ()),
            Math.max(pos1.getX(), pos2.getX()) + 1, Math.max(pos1.getY(), pos2.getY()) + 1, Math.max(pos1.getZ(), pos2.getZ()) + 1);
    }

    /** true = nicht rendern. */
    public static boolean shouldHide(double x, double y, double z, boolean blockEntity) {
        if (!enabled || box == null) return false;
        if (blockEntity ? !hideBlockEntities : !hideEntities) return false;
        if (!box.contains(x, y, z)) return false;
        for (BlockPos o : outputs) {
            if (Math.abs(x - (o.getX() + 0.5)) <= outputRadius
                && Math.abs(y - (o.getY() + 0.5)) <= outputRadius
                && Math.abs(z - (o.getZ() + 0.5)) <= outputRadius) return false;
        }
        return true;
    }

    public static boolean hasZone() { return box != null; }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            Data d = new Data();
            d.enabled = enabled;
            d.hideEntities = hideEntities;
            d.hideBlockEntities = hideBlockEntities;
            d.outputRadius = outputRadius;
            if (pos1 != null) d.pos1 = new int[]{pos1.getX(), pos1.getY(), pos1.getZ()};
            if (pos2 != null) d.pos2 = new int[]{pos2.getX(), pos2.getY(), pos2.getZ()};
            for (BlockPos o : outputs) d.outputs.add(new int[]{o.getX(), o.getY(), o.getZ()});
            GSON.toJson(d, w);
        } catch (Exception e) {
            System.err.println("[FarmCull] Speichern fehlgeschlagen: " + e);
        }
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) {
            Data d = GSON.fromJson(r, Data.class);
            if (d == null) return;
            enabled = d.enabled;
            hideEntities = d.hideEntities;
            hideBlockEntities = d.hideBlockEntities;
            outputRadius = Math.max(0, d.outputRadius);
            pos1 = d.pos1 == null ? null : new BlockPos(d.pos1[0], d.pos1[1], d.pos1[2]);
            pos2 = d.pos2 == null ? null : new BlockPos(d.pos2[0], d.pos2[1], d.pos2[2]);
            outputs.clear();
            if (d.outputs != null) for (int[] a : d.outputs) outputs.add(new BlockPos(a[0], a[1], a[2]));
            rebuild();
        } catch (Exception e) {
            System.err.println("[FarmCull] Laden fehlgeschlagen: " + e);
        }
    }
}
