package io.github.waldas1981.pvpwarmup;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;

import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

/** Available before joining the Academy, from its pause menu and via the remappable menu key. */
final class MasteryScreen extends Screen {
    private final Screen previous;
    private final DuelState stats;
    private DuelKit selected;
    private int arena;
    private int tier;
    private int diff;
    private int pers;
    private boolean installed;
    private boolean conflict;
    private boolean failed;
    private final Path archive = FabricLoader.getInstance().getModContainer("pvpwarmup").orElseThrow()
        .findPath(AcademyInstaller.ARCHIVE).orElse(null);

    MasteryScreen(Screen previous, AcademyLink state) {
        super(text("title"));
        this.previous = previous;
        stats = state == null ? null : state.duel();
        selected = stats == null ? DuelKit.DIAMOND : DuelKit.at(stats.kit());
        arena = stats == null ? 1 : stats.arena();
        tier = stats == null ? 1 : stats.tier();
        diff = stats == null ? -1 : stats.diff();
        pers = stats == null ? -1 : stats.pers();
    }

    private static Component text(String label) {
        return Component.translatable("pvpwarmup." + label);
    }

    private Button button(String label, int x, int y, int width, Runnable action) {
        return addRenderableWidget(Button.builder(text(label), b -> action.run())
            .bounds(this.width / 2 + x, this.height / 2 + y, width, 18).build());
    }

    @Override
    protected void init() {
        Path world = minecraft.getLevelSource().getBaseDir().resolve(AcademyInstaller.WORLD);
        installed = stats != null || AcademyInstaller.ready(world);
        conflict = !installed && Files.exists(world, LinkOption.NOFOLLOW_LINKS);
        button(PvpMastery.enabled() ? "on" : "off", 45, -103, 96, () -> {
            PvpMastery.toggle();
            rebuildWidgets();
        }).setTooltip(Tooltip.create(text("toggle")));
        for (DuelKit kit : DuelKit.values()) {
            int i = kit.ordinal();
            button("kit." + kit.id(), -142 + i % 4 * 72, -63 + i / 4 * 24, 68, () -> {
                selected = kit;
                rebuildWidgets();
            });
        }
        button("map." + arena, -142, 2, 68, () -> {
            arena = arena % DuelState.ARENAS.size() + 1;
            rebuildWidgets();
        });
        button("tier." + tier, -70, 2, 68, () -> {
            tier = tier % DuelState.TIERS.size() + 1;
            rebuildWidgets();
        });
        button("diff." + (diff < 0 ? "auto" : diff), 2, 2, 68, () -> {
            diff = diff >= DuelState.DIFFICULTIES - 1 ? -1 : diff + 1;
            rebuildWidgets();
        });
        button("pers." + (pers < 0 ? "auto" : pers), 74, 2, 68, () -> {
            pers = pers >= DuelState.PERSONALITIES - 1 ? -1 : pers + 1;
            rebuildWidgets();
        });
        button("duel", -142, 55, 140, () -> open(selected.id())).active = installed;
        if (installed) {
            button(stats == null ? "hub" : "lobby", 2, 55, 140, () -> open(0));
        } else {
            button("install", 2, 55, 140, this::install).active = !conflict && archive != null;
        }
        boolean titleScreen = previous instanceof TitleScreen;
        button("playbook", -142, 81, titleScreen ? 92 : 140,
            () -> minecraft.gui.setScreen(new PlaybookScreen(this, selected)));
        if (previous instanceof TitleScreen title) {
            button("skills", -46, 81, 92, () -> minecraft.gui.setScreen(
                new SkillScreen(title, () -> System.nanoTime() / 1_000_000)));
        }
        button("close", titleScreen ? 50 : 2, 81, titleScreen ? 92 : 140, this::onClose);
    }

    private void install() {
        if (conflict || archive == null || minecraft.level != null || minecraft.getConnection() != null) return;
        try {
            AcademyInstaller.install(archive, minecraft.getLevelSource().getBaseDir());
            failed = false;
        } catch (IOException e) {
            failed = true;
        }
        rebuildWidgets();
    }

    private void open(int kit) {
        PvpMastery.launch(minecraft, new DuelState.Selection(kit, arena, tier, diff, pers), this);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(previous);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, width, height, 0xff071121, 0xff15334a);
        for (int i = width / 2 % 24; i < width; i += 24) g.fill(i, 0, i + 1, height, 0x162986aa);
        for (int i = height / 2 % 24; i < height; i += 24) g.fill(0, i, width, i + 1, 0x162986aa);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int x = width / 2;
        int y = height / 2;
        int accent = selected.color;
        g.fill(x - 152, y - 112, x + 152, y + 109, 0xff0b1425);
        g.fill(x - 152, y - 112, x + 152, y - 110, accent);
        g.text(font, "P V P   /   M A S T E R Y", x - 141, y - 98, accent);
        g.text(font, "CHOOSE YOUR KIT", x - 141, y - 78, 0xffc4d7f5);
        String rank = stats == null ? "8 KITS" : stats.rank(selected.id());
        g.text(font, rank, x + 141 - font.width(rank), y - 78, accent);
        for (DuelKit kit : DuelKit.values()) {
            int kx = x - 142 + kit.ordinal() % 4 * 72;
            int ky = y - 45 + kit.ordinal() / 4 * 24;
            g.fill(kx, ky, kx + 68, ky + 2, kit == selected ? accent : 0xff263d57);
        }
        g.centeredText(font, selected.contents, x, y - 14, accent);
        if (installed) {
            String status = stats == null ? "Open the Academy or jump straight into a duel"
                : stats.wins() + " W   /   " + stats.losses() + " L     Streak " + stats.streak() + "     Best " + stats.bestStreak();
            g.centeredText(font, status, x, y + 27, 0xffc4d7f5);
            String rival = switch (selected) {
                case BOW -> "Skeleton archer";
                case AXE -> "Axe vindicator";
                case SPEAR -> "Spear husk";
                default -> "Melee husk";
            };
            g.centeredText(font, rival + "   /   90 seconds   /   Solo", x, y + 40, 0xfff4fbff);
        } else if (conflict) {
            g.centeredText(font, "Save folder already exists. Nothing replaced.", x, y + 26, 0xffffd46d);
            g.centeredText(font, "Check saves/PvP Mastery Academy", x, y + 39, 0xfff4fbff);
        } else if (failed || archive == null) {
            g.centeredText(font, failed ? "Install failed. Extract the ZIP under saves/" : "Extract the world under saves/",
                x, y + 26, 0xffffd46d);
            g.centeredText(font, "PvP Mastery Academy/level.dat", x, y + 39, 0xfff4fbff);
        } else {
            g.centeredText(font, "Install the Academy for NPC duels + lessons", x, y + 26, 0xffffd46d);
            g.centeredText(font, "Adds a new solo world to your saves", x, y + 39, 0xfff4fbff);
        }
        int marker = installed ? x - 145 : x - 1;
        g.fill(marker, y + 55, marker + 2, y + 73, accent);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }
}
