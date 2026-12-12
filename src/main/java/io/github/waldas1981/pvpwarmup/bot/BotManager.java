package io.github.waldas1981.pvpwarmup.bot;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.mojang.authlib.GameProfile;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;

/**
 * Spawns and drives the AI player opponent. One bot at a time: the pack asks
 * for a spawn through the {@code pwa_spawn} handshake, the bot joins the player
 * list as a real {@link ServerPlayer} (skin, tab entry, vanilla combat rules),
 * and retires when the duel ends or the fighter dies.
 */
public final class BotManager {
    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("pvpwarmup.bots");
    /** Shared tag so functions can tell the bot apart from the human. */
    public static final String BOT_TAG = "pwa_bot";
    private static final String RIVAL_TAG = "pwa_rival";
    private static final String BOT_NAME = "Rook";
    /** One stable id so repeated spawns overwrite a single playerdata file. */
    private static final UUID BOT_ID = UUID.nameUUIDFromBytes("pvp-mastery-rook".getBytes(StandardCharsets.UTF_8));

    private static BotController controller;

    private BotManager() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(BotManager::tick);
        ServerLifecycleEvents.SERVER_STARTED.register(BotManager::markInstalled);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> controller = null);
    }

    public static boolean isBot(net.minecraft.world.entity.Entity entity) {
        return entity.entityTags().contains(BOT_TAG);
    }

    private static void markInstalled(MinecraftServer server) {
        writeScore(server, "#mod", "pwa_lane", 1);
        // The rival is a real player: with the pvp gamerule off, every swing is
        // rejected by ServerPlayer.canHarmPlayer before damage rolls.
        server.overworld().getGameRules().set(net.minecraft.world.level.gamerules.GameRules.PVP, true, server);
    }

    private static void tick(MinecraftServer server) {
        // Reassert every tick so a /reload (which resets the flag) cannot fall
        // back to the standalone mob path while the mod is running.
        if (readScore(server, "#mod", "pwa_lane") != 1) writeScore(server, "#mod", "pwa_lane", 1);
        // Heartbeat: diagnostics read this to prove the end-tick callback is alive.
        writeScore(server, "#mod", "pwa_diff", readScore(server, "#mod", "pwa_diff") + 1);

        ServerPlayer human = null;
        ServerPlayer managed = null;
        List<ServerPlayer> strays = null;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (isBot(player)) {
                if (controller != null && controller.bot() == player) {
                    managed = player;
                } else {
                    if (strays == null) strays = new ArrayList<>(1);
                    strays.add(player);
                }
            } else if (human == null) {
                human = player;
            }
        }
        if (strays != null) {
            for (ServerPlayer stray : strays) server.getPlayerList().remove(stray);
        }
        if (controller != null && managed == null) controller = null; // other session

        if (human != null) {
            int lane = readScore(server, human, "pwa_lane");
            if (readScore(server, human, "pwa_spawn") == 1 && lane == 6) {
                try {
                    spawn(server, human);
                } catch (Throwable failure) {
                    LOGGER.error("pvp-mastery bot spawn failed", failure);
                    writeScore(server, human, "pwa_npc", -1000);
                    retireHalfAddedRivals(server);
                }
            }
            if (controller != null && lane != 6) remove(server);
        } else if (controller != null) {
            remove(server);
        }

        if (controller != null) {
            ServerPlayer bot = controller.bot();
            if (bot.isDeadOrDying() || bot.getHealth() <= 0.0f) {
                remove(server);
                return;
            }
            // The fake connection is never registered with the network listener,
            // so drive the packet listener (physics, cooldowns, effects) here.
            try {
                bot.connection.tick();
                controller.tick();
                if (human != null) writeScore(server, human, "pwa_npc", (int) Math.ceil(bot.getHealth()));
                writeScore(server, "#bot", "pwa_dbg1", controller.swings());
                writeScore(server, "#bot", "pwa_dbg2", controller.hits());
                writeScore(server, "#bot", "pwa_dbg3", (int) Math.round(controller.lastDist() * 10));
                writeScore(server, "#bot", "pwa_dbg4", controller.age());
            } catch (Throwable failure) {
                LOGGER.error("pvp-mastery bot tick failed", failure);
                if (human != null) writeScore(server, human, "pwa_npc", -2000);
                remove(server);
            }
        }
    }

    private static void spawn(MinecraftServer server, ServerPlayer human) {
        remove(server);
        int kit = Math.clamp(readScore(server, human, "pwa_kit"), 1, 8);
        int tier = Math.clamp(readScore(server, human, "pwa_tier"), 1, 3);
        int difficulty = optionalScore(server, human, "pwa_diff");
        int personality = optionalScore(server, human, "pwa_pers");
        BotSettings settings = BotSettings.of(tier, kit, difficulty, personality, customOverrides());

        ServerLevel level = human.level();
        GameProfile profile = new GameProfile(BOT_ID, BOT_NAME);
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(profile, false);
        ServerPlayer bot = new ServerPlayer(server, level, profile, cookie.clientInformation());
        double x = 0.5;
        double z = 7.5;
        float yaw = (float) (Math.toDegrees(Math.atan2(human.getZ() - z, human.getX() - x)) - 90.0);
        bot.snapTo(x, -34.0, z, yaw, 4.0f);
        server.getPlayerList().placeNewPlayer(new BotConnection(), bot, cookie);
        // placeNewPlayer arms a 60-tick client-load timer; ServerPlayer treats an
        // unloaded client as invulnerable (isInvulnerableTo), and the fake
        // connection can never send ServerboundPlayerLoadedPacket. Drain it so
        // the rival takes damage from the first swing.
        for (int i = 0; i < 61; i++) bot.connection.tickClientLoadTimeout();
        bot.addTag(RIVAL_TAG);
        bot.addTag(BOT_TAG);
        bot.setGameMode(GameType.SURVIVAL);
        equip(bot, kit);
        writeScore(server, human, "pwa_spawn", 2);
        controller = new BotController(bot, human, settings, kit);
    }

    private static void equip(ServerPlayer bot, int kit) {
        // Mirror the human kit: diamond armour, golden apples in slot 4, kit loadout.
        bot.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_HELMET));
        bot.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_CHESTPLATE));
        bot.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_LEGGINGS));
        bot.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_BOOTS));
        var inventory = bot.getInventory();
        inventory.setItem(3, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLDEN_APPLE, 3));
        switch (kit) {
            case 1 -> {
                inventory.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD));
                inventory.setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_AXE));
                bot.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SHIELD));
            }
            case 2 -> {
                inventory.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SPEAR));
                inventory.setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
            }
            case 3 -> {
                inventory.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WIND_CHARGE, 32));
                inventory.setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.MACE));
            }
            case 4 -> {
                inventory.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OBSIDIAN, 32));
                inventory.setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.END_CRYSTAL, 16));
                inventory.setItem(2, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD));
                bot.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, 100, 1, true, false));
            }
            case 5 -> {
                inventory.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_AXE));
                inventory.setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD));
                bot.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SHIELD));
            }
            case 6 -> {
                inventory.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BOW));
                inventory.setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
                inventory.setItem(8, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW, 64));
            }
            case 7 -> {
                inventory.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_SWORD));
                inventory.setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_AXE));
                bot.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.TOTEM_OF_UNDYING));
            }
            default -> {
                inventory.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD));
                inventory.setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SPEAR));
                inventory.setItem(2, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_AXE));
                inventory.setItem(4, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WIND_CHARGE, 32));
                inventory.setItem(5, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.MACE));
                inventory.setItem(6, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BOW));
                inventory.setItem(7, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OBSIDIAN, 32));
                inventory.setItem(8, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.END_CRYSTAL, 16));
                bot.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SHIELD));
            }
        }
        inventory.setSelectedSlot(kit == 3 ? 1 : kit == 4 ? 2 : 0);
    }

    /** Custom difficulty is individually configurable through config/pvp-mastery-bot.properties. */
    private static java.util.Properties customOverrides() {
        var overrides = new java.util.Properties();
        var file = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir()
            .resolve("pvp-mastery-bot.properties");
        if (!java.nio.file.Files.isRegularFile(file)) return overrides;
        try (var reader = java.nio.file.Files.newBufferedReader(file)) {
            overrides.load(reader);
        } catch (java.io.IOException failure) {
            LOGGER.warn("pvp-mastery-bot.properties could not be read", failure);
        }
        return overrides;
    }

    private static void retireHalfAddedRivals(MinecraftServer server) {
        for (ServerPlayer player : List.copyOf(server.getPlayerList().getPlayers())) {
            if (isBot(player)) server.getPlayerList().remove(player);
        }
    }

    private static void remove(MinecraftServer server) {
        if (controller == null) return;
        ServerPlayer bot = controller.bot();
        controller = null;
        // Leaves the tab list, saves the fixed playerdata file and removes the entity.
        server.getPlayerList().remove(bot);
    }

    private static int readScore(MinecraftServer server, String owner, String objective) {
        return readScore(server, ScoreHolder.forNameOnly(owner), objective);
    }

    private static int readScore(MinecraftServer server, ServerPlayer player, String objective) {
        return readScore(server, ScoreHolder.forNameOnly(player.getScoreboardName()), objective);
    }

    private static int readScore(MinecraftServer server, ScoreHolder owner, String objective) {
        ReadOnlyScoreInfo info = scoreInfo(server, owner, objective);
        return info == null ? -1 : info.value();
    }

    /** -1 when the score has never been written, so "absent" stays distinct from a set 0. */
    private static int optionalScore(MinecraftServer server, ServerPlayer player, String objective) {
        return readScore(server, player, objective);
    }

    private static ReadOnlyScoreInfo scoreInfo(MinecraftServer server, ScoreHolder owner, String objective) {
        Scoreboard scoreboard = server.getScoreboard();
        Objective target = scoreboard.getObjective(objective);
        if (target == null) return null;
        return scoreboard.getPlayerScoreInfo(owner, target);
    }

    private static void writeScore(MinecraftServer server, ServerPlayer player, String objective, int value) {
        writeScore(server, player.getScoreboardName(), objective, value);
    }

    private static void writeScore(MinecraftServer server, String owner, String objective, int value) {
        Scoreboard scoreboard = server.getScoreboard();
        Objective target = scoreboard.getObjective(objective);
        if (target == null) return;
        ScoreAccess access = scoreboard.getOrCreatePlayerScore(ScoreHolder.forNameOnly(owner), target);
        access.set(value);
    }
}
