package io.github.waldas1981.pvpwarmup;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Blocks;

/** Builds the permanent arena once, in the disposable export world. Never shipped in the mod. */
final class AcademyArena {
    private static final String[] COLORS = {"lime", "light_blue", "orange", "purple", "pink", "yellow"};
    private static final String TILE = "deepslate_tiles";
    private static final String FRAME = "polished_blackstone_bricks";
    private static final String LIGHT = "sea_lantern";
    private final MinecraftServer server;

    AcademyArena(MinecraftServer server) {
        this.server = server;
    }

    void build() {
        var level = server.overworld();
        for (int x = -2; x < 2; x++) {
            for (int z = -2; z < 2; z++) {
                level.getChunk(x, z);
            }
        }
        // Floating, open-air stadium. North is always the direction of practice.
        fill(-26, 62, -23, 26, 63, 26, FRAME);
        fill(-25, 64, -22, 25, 64, 25, TILE);
        fill(-26, 64, -23, 26, 72, -22, FRAME);
        fill(-26, 64, 25, 26, 67, 26, FRAME);
        for (int x : new int[] {-25, 25}) {
            fill(x, 65, -22, x, 66, 25, FRAME);
            fill(x, 67, -22, x, 67, 25, "smooth_quartz");
            for (int z = -22; z <= 25; z += 5) {
                fill(x, 65, z, x, 71, z, "polished_deepslate");
                fill(x, 69, z, x, 70, z, LIGHT);
            }
        }
        for (int i = 0; i < 5; i++) {
            lane(10 * i - 20, COLORS[i]);
        }
        hub();
        // These two concealed blocks identify the save to the data pack and client.
        block(0, 63, 16, "lodestone");
        block(1, 63, 16, "chiseled_tuff_bricks");
        if (!level.getBlockState(new BlockPos(0, 63, 16)).is(Blocks.LODESTONE)
                || !level.getBlockState(new BlockPos(10, 69, -7)).is(Blocks.PURPLE_CONCRETE)) {
            throw new AssertionError("Arena failed to generate");
        }
        command("setworldspawn 0 65 21 180 6");
        command("time set 1000");
        for (String rule : new String[] {"fall_damage", "show_advancement_messages", "mob_drops", "spawn_phantoms",
                "spawn_wandering_traders", "send_command_feedback", "mob_griefing", "pvp"}) {
            command("gamerule " + rule + " false");
        }
        command("gamerule keep_inventory true");
        command("gamerule immediate_respawn true");
    }

    private void lane(int x, String color) {
        String accent = color + "_concrete";
        fill(x - 4, 64, -21, x + 4, 64, 1, "polished_tuff");
        fill(x - 4, 67, -22, x + 4, 67, -22, accent);
        fill(x - 4, 68, -22, x + 4, 68, -22, LIGHT);
        for (int side : new int[] {-1, 1}) {
            int edge = x + side * 4;
            int wall = edge + side;
            fill(edge, 64, -21, edge, 64, 1, accent);
            fill(wall, 64, -22, wall, 66, 2, FRAME);
            fill(wall, 67, -22, wall, 70, 2, "tinted_glass");
            fill(wall, 71, -22, wall, 71, 2, FRAME);
            for (int z = -21; z <= 0; z += 4) {
                block(edge, 64, z, LIGHT);
                block(edge - side, 64, z, "smooth_quartz");
                fill(wall, 65, z, wall, 71, z, "chiseled_deepslate");
                fill(wall, 67, z, wall, 69, z, "pearlescent_froglight");
            }
        }
        // Cross-lane target tracks, a range band, runway, drop deck and wind launch mark.
        int target = x == 0 ? -15 : -11;
        fill(x - 3, 64, target, x + 3, 64, target, "black_concrete");
        block(x, 64, target, LIGHT);
        switch (x) {
            case -20 -> fill(x - 3, 64, -8, x + 3, 64, -8, accent);
            case -10 -> fill(x - 3, 64, -8, x + 3, 64, -7, accent);
            case 0 -> {
                for (int z = -3; z >= -11; z -= 2) {
                    block(x, 64, z, accent);
                    block(x - 1, 64, z + 1, "smooth_quartz");
                    block(x + 1, 64, z + 1, "smooth_quartz");
                }
            }
            case 10 -> {
                fill(x - 3, 65, -8, x + 3, 69, 0, FRAME);
                fill(x - 3, 69, -8, x + 3, 69, -7, accent);
                fill(x - 3, 68, -8, x + 3, 68, -8, LIGHT);
            }
            case 20 -> {
                fill(x - 1, 64, -9, x + 1, 64, -7, accent);
                block(x, 64, -8, "pearlescent_froglight");
            }
        }
    }

    private void hub() {
        fill(-24, 65, 2, 24, 72, 2, FRAME);
        fill(-24, 70, 2, 24, 70, 2, LIGHT);
        fill(-21, 71, 2, 21, 71, 2, "waxed_oxidized_cut_copper");
        for (int i = 0; i < 6; i++) {
            int x = 6 * i - 15;
            String accent = COLORS[i] + "_concrete";
            fill(x - 2, 65, 2, x + 2, 69, 2, "gray_concrete");
            fill(x - 1, 65, 2, x + 1, 68, 2, "black_concrete");
            fill(x - 2, 69, 3, x + 2, 69, 3, accent);
            fill(x - 1, 64, 4, x + 1, 64, 6, accent);
            for (int side : new int[] {-2, 2}) {
                fill(x + side, 64, 3, x + side, 68, 3, accent);
                fill(x + side, 66, 3, x + side, 67, 3, LIGHT);
                fill(x + side, 64, 4, x + side, 64, 7, "quartz_bricks");
                block(x + side, 64, 8, LIGHT);
            }
            for (int z = 8; z < 18; z += 2) {
                block(x, 64, z, COLORS[i] + "_glazed_terracotta");
            }
        }
        for (int side : new int[] {-1, 1}) {
            int x = side * 21;
            fill(x - 1, 64, 5, x + 1, 65, 22, "polished_tuff");
            fill(x - 1, 66, 5, x + 1, 66, 22, "flowering_azalea_leaves[persistent=true]");
            for (int z = 5; z < 23; z += 4) {
                fill(x, 66, z, x, 68, z, "waxed_oxidized_cut_copper");
                block(x, 69, z, "verdant_froglight");
            }
        }
        // Inlaid compass at the spawn; the tip points to the portals.
        for (int i = 0; i < 5; i++) {
            int dx = Math.min(i, 4 - i);
            block(dx, 64, 19 + i, "waxed_oxidized_cut_copper");
            block(-dx, 64, 19 + i, "waxed_oxidized_cut_copper");
        }
        block(0, 64, 21, LIGHT);
    }

    private void block(int x, int y, int z, String block) {
        command("setblock " + x + " " + y + " " + z + " " + block);
    }

    private void fill(int x, int y, int z, int endX, int endY, int endZ, String block) {
        command("fill " + x + " " + y + " " + z + " " + endX + " " + endY + " " + endZ + " " + block);
    }

    private void command(String text) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), text);
    }
}
