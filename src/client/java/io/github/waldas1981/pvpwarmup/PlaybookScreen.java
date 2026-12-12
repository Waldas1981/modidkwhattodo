package io.github.waldas1981.pvpwarmup;

import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Study the sequence at your own pace, then try the mapped buttons in a non-gameplay screen. */
final class PlaybookScreen extends Screen {
    private final MasteryScreen parent;
    private final DuelKit kit;
    private KitRehearsal practice;
    private int ticks;

    PlaybookScreen(MasteryScreen parent, DuelKit kit) {
        super(Component.translatable("pvpwarmup.playbook"));
        this.parent = parent;
        this.kit = kit;
    }

    @Override
    protected void init() {
        var label = Component.translatable(practice == null ? "pvpwarmup.rehearse" : "pvpwarmup.watch");
        addRenderableWidget(Button.builder(label, b -> {
            ticks = 0;
            practice = practice == null ? new KitRehearsal(kit) : null;
            rebuildWidgets();
        }).bounds(width / 2 - 139, height / 2 + 79, 137, 19).build());
        addRenderableWidget(Button.builder(Component.translatable("pvpwarmup.close"), b -> onClose())
            .bounds(width / 2 + 2, height / 2 + 79, 137, 19).build());
    }

    boolean complete() { return practice != null && practice.complete(); }

    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void tick() { ticks = (ticks + 1) % 160; }

    private boolean input(Predicate<KeyMapping> match, boolean down) {
        if (practice == null || practice.complete()) return false;
        for (var key : Lesson.Key.values()) {
            if (match.test(AcademyHud.mapping(minecraft.options, key))) {
                practice.input(key, down);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() != InputConstants.KEY_ESCAPE && input(key -> key.matches(event), true)) return true;
        return super.keyPressed(event);
    }

    @Override public boolean keyReleased(KeyEvent event) {
        return input(key -> key.matches(event), false) || super.keyReleased(event);
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
        if (event.y() < height / 2 + 76 && input(key -> key.matchesMouse(event), true)) return true;
        return super.mouseClicked(event, twice);
    }

    @Override public boolean mouseReleased(MouseButtonEvent event) {
        return input(key -> key.matchesMouse(event), false) || super.mouseReleased(event);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, width, height, 0xff071121, 0xff15334a);
    }

    private void line(GuiGraphicsExtractor g, String text, int x, int y, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(Math.min(1f, 178f / Math.max(1, font.width(text))));
        g.text(font, text, 0, 0, color);
        g.pose().popMatrix();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int x = width / 2;
        int y = height / 2;
        int step = practice == null ? ticks / 40 : practice.step();
        g.fill(x - 151, y - 112, x + 151, y + 108, 0xff0b1425);
        g.fill(x - 151, y - 112, x + 151, y - 110, kit.color);
        g.text(font, kit.name + "  /  PLAYBOOK", x - 138, y - 99, kit.color);
        g.text(font, practice == null ? "WATCH" : "PRACTISE", x + 88, y - 99, 0xffb1c4dd);
        for (int i = 0; i < 4; i++) {
            var cue = kit.demo(80 - 20 * i);
            String binds = cue.keys().stream().map(key -> AcademyHud.label(minecraft.options, key))
                .collect(Collectors.joining(cue.alternatives() ? "  /  " : " + "));
            int top = y - 82 + i * 33;
            int color = i == step ? kit.color : i < step && practice != null ? 0xff52f6bc : 0xff95aaca;
            g.fill(x - 139, top, x + 139, top + 30, i == step ? 0xff1d3750 : 0xff142339);
            g.fill(x - 139, top, x - 137, top + 30, color);
            g.text(font, "0" + (i + 1), x - 129, top + 11, color);
            line(g, cue.message(), x - 105, top + 5, 0xfff3faff);
            line(g, binds, x - 105, top + 17, color);
            int elapsed = i * 20 + (step == i ? ticks / 2 % 20 : 12);
            KitDiagram.draw(g, x + 78, top + 4, kit, elapsed);
            if (practice == null && step == i) {
                g.fill(x - 137, top + 29, x - 137 + ticks % 40 * 276 / 40, top + 30, color);
            }
        }
        String note = practice == null ? "Watch the steps, then practise the keys."
            : practice.complete() ? "4 / 4 complete   /   Corrections: " + practice.corrections()
            : practice.wrong() ? "Release, then try the highlighted step."
            : "Enter the highlighted keys. No game actions.";
        g.centeredText(font, note, x, y + 58, kit.color);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }
}
