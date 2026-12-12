package io.github.waldas1981.pvpwarmup.bot;

import java.util.Random;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.Vec3;

/**
 * Drives one AI player: realistic movement (strafe, sprint, jumps, knockback
 * reaction), cooldown-respecting attacks, shielding, bow play and healing.
 * All combat goes through vanilla {@code Player.attack}, so damage, knockback,
 * critical hits, sweeping and shield mechanics match real PvP.
 */
final class BotController {
    private final ServerPlayer bot;
    private final ServerPlayer target;
    private final BotSettings settings;
    private final boolean ranged;
    private final int primarySlot;
    private final Random random = new Random();

    private int strafeDir = 1;
    private int strafeTimer = 10;
    private int stuckTicks;
    private int knockbackTicks;
    private int jumpCooldown;
    private int blockUntil;
    private int shotCooldown;
    private int healCooldown;
    private int engageAt = -1;
    private float previousHealth = 20;
    private int age;
    private int swings;
    private int hits;
    private double lastDist = -1;

    BotController(ServerPlayer bot, ServerPlayer target, BotSettings settings, int kit) {
        this.bot = bot;
        this.target = target;
        this.settings = settings;
        this.ranged = kit == 6 || (settings.ranged() && (kit == 6 || kit == 8));
        this.primarySlot = kit == 3 ? 1 : kit == 4 ? 2 : 0;
        this.previousHealth = bot.getHealth();
    }

    ServerPlayer bot() {
        return bot;
    }

    /** Diagnostics surfaced on the #bot scoreboard for the play-test. */
    int swings() { return swings; }
    int hits() { return hits; }
    int age() { return age; }
    double lastDist() { return lastDist; }

    void tick() {
        age++;
        bot.resetLastActionTime();
        boolean tookHit = bot.getHealth() < previousHealth - 0.01f;
        previousHealth = bot.getHealth();
        if (tookHit) {
            knockbackTicks = 6;
            // Dodge: change the strafe line after a landed hit, chance by difficulty.
            if (random.nextDouble() < settings.dodgeChance()) strafeDir = -strafeDir;
        }
        if (knockbackTicks > 0) knockbackTicks--;
        if (jumpCooldown > 0) jumpCooldown--;
        if (shotCooldown > 0) shotCooldown--;
        if (healCooldown > 0) healCooldown--;

        aim();
        double dist = bot.position().distanceTo(target.position());
        lastDist = dist;
        if (engageAt < 0 && dist <= settings.reach()) {
            engageAt = age + settings.reactionTicks();
        }
        heal();
        boolean bowFight = ranged && dist >= 3.4;
        move(dist, bowFight);
        if (bowFight) shoot(dist);
        else blockAndMelee(dist);
    }

    private void aim() {
        Vec3 from = bot.getEyePosition();
        Vec3 to = target.getEyePosition().subtract(from);
        double horizontal = Math.sqrt(to.x * to.x + to.z * to.z);
        float yaw = (float) Math.toDegrees(Math.atan2(to.z, to.x)) - 90.0f;
        float pitch = horizontal < 1.0E-4 ? 0.0f : (float) -Math.toDegrees(Math.atan2(to.y, horizontal));
        float error = settings.aimErrorDeg();
        yaw += (random.nextFloat() * 2.0f - 1.0f) * error;
        pitch += (random.nextFloat() * 2.0f - 1.0f) * error * 0.6f;
        bot.setYRot(Mth.wrapDegrees(yaw));
        bot.setXRot(Mth.clamp(pitch, -90.0f, 90.0f));
        bot.setYHeadRot(bot.getYRot());
        bot.setYBodyRot(bot.getYRot());
    }

    private void move(double dist, boolean bowFight) {
        Vec3 delta = target.position().subtract(bot.position());
        Vec3 toward = new Vec3(delta.x, 0, delta.z);
        double horizontal = toward.length();
        toward = horizontal > 1.0E-6 ? toward.scale(1.0 / horizontal) : Vec3.ZERO;

        if (--strafeTimer <= 0) {
            strafeTimer = Math.max(6, (int) (settings.strafeFlipTicks() * (0.6 + random.nextDouble() * 0.8)));
            if (settings.personality() == BotPersonality.UNPREDICTABLE || random.nextDouble() < 0.45) {
                strafeDir = -strafeDir;
            }
        }

        double forward;
        if (settings.retreat() && bot.getHealth() <= bot.getMaxHealth() * 0.35) {
            forward = -1.0;
        } else if (ranged) {
            forward = dist < 5.0 ? -1.0 : dist > 15.0 ? 1.0 : 0.1;
        } else if (dist > settings.preferredRange() + 0.4) {
            forward = 1.0;
        } else if (dist < settings.preferredRange() - 0.5) {
            forward = -0.55;
        } else {
            forward = 0.2;
        }

        double speed = settings.speed() * speedMultiplier();
        if (bowFight && bot.isUsingItem()) speed *= 0.35;
        if (bot.isBlocking()) speed *= 0.55;

        Vec3 perpendicular = new Vec3(-toward.z, 0, toward.x);
        double lateral = strafeDir * settings.strafeStrength() * (dist > 4.5 ? 0.25 : 1.0);
        Vec3 planar = toward.scale(forward).add(perpendicular.scale(lateral));
        if (planar.lengthSqr() > 1.0) planar = planar.normalize();

        double vx;
        double vz;
        if (knockbackTicks > 0) {
            // Preserve the vanilla knockback the attacker just applied, with a little steering.
            Vec3 current = bot.getDeltaMovement();
            vx = current.x * 0.8 + planar.x * speed * 0.2;
            vz = current.z * 0.8 + planar.z * speed * 0.2;
        } else {
            vx = planar.x * speed;
            vz = planar.z * speed;
        }

        bot.setSprinting(forward > 0.5 && settings.sprintOnHit() && dist > 2.4 && knockbackTicks == 0);

        double vy = bot.getDeltaMovement().y;
        if (bot.onGround()) {
            boolean wantJump = (stuckTicks > 4 && jumpCooldown <= 0)
                || (settings.crits() && dist <= settings.reach() + 0.4 && jumpCooldown <= 0 && random.nextInt(100) < 7)
                || (settings.jumpiness() > 0 && random.nextInt(400) < settings.jumpiness());
            vy = wantJump ? 0.42 : 0.0;
            if (wantJump) jumpCooldown = 16 + random.nextInt(14);
        } else {
            vy = Math.max(vy - 0.08, -3.0);
        }

        Vec3 before = bot.position();
        bot.setDeltaMovement(vx, vy, vz);
        bot.move(MoverType.SELF, new Vec3(vx, vy, vz));
        double moved = bot.position().distanceTo(before);
        if (bot.onGround() && moved < speed * 0.3 && forward > 0.35) {
            stuckTicks++;
        } else {
            stuckTicks = 0;
        }
    }

    private double speedMultiplier() {
        double attribute = bot.getAttributeValue(Attributes.MOVEMENT_SPEED);
        // Players have a 0.1 movement-speed base; effects (such as the rival rush) scale it.
        return Math.clamp(attribute / 0.1, 0.5, 3.0);
    }

    private void shoot(double dist) {
        if (dist < 3.4) {
            // Too close for the bow: draw the sword and fight normally.
            bot.getInventory().setSelectedSlot(1);
            blockAndMelee(dist);
            return;
        }
        bot.getInventory().setSelectedSlot(0);
        if (bot.isUsingItem()) {
            if (bot.getTicksUsingItem() >= settings.drawTicks()) {
                bot.releaseUsingItem();
                shotCooldown = settings.shotCooldown();
            }
            return;
        }
        if (shotCooldown <= 0 && dist >= 5.0 && bot.getMainHandItem().is(Items.BOW)) {
            bot.startUsingItem(InteractionHand.MAIN_HAND);
        }
    }

    private void blockAndMelee(double dist) {
        boolean shielding = bot.isUsingItem() && bot.getOffhandItem().is(Items.SHIELD);
        if (shielding) {
            boolean humanWindingUp = target.getAttackStrengthScale(0.5F) > 0.92f;
            boolean release = age > blockUntil || dist > 4.4
                || (bot.getAttackStrengthScale(0.5F) >= settings.attackThreshold() && humanWindingUp && random.nextInt(10) == 0);
            if (release) {
                bot.stopUsingItem();
                shielding = false;
            }
        } else if (!bot.isUsingItem() && bot.getOffhandItem().is(Items.SHIELD) && dist < 3.6
            && target.getAttackStrengthScale(0.5F) < 0.9f
            && random.nextDouble() < settings.blockChance() * 0.12) {
            bot.startUsingItem(InteractionHand.OFF_HAND);
            blockUntil = age + 10 + random.nextInt(12);
            shielding = true;
        }
        if (shielding || age < engageAt) return;

        float strength = bot.getAttackStrengthScale(0.5F);
        if (strength < settings.attackThreshold() || dist > settings.reach()) return;
        boolean whiff = random.nextDouble() < settings.missChance();
        swings++;
        bot.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
        if (!whiff) {
            bot.attack(target);
            hits++;
        }
    }

    private void heal() {
        if (healCooldown > 0 || bot.isUsingItem() || bot.getHealth() > settings.appleHealth()) return;
        if (!bot.getInventory().getItem(3).is(Items.GOLDEN_APPLE)) return;
        bot.getInventory().setSelectedSlot(3);
        bot.gameMode.useItem(bot, bot.level(), bot.getMainHandItem(), InteractionHand.MAIN_HAND);
        bot.getInventory().setSelectedSlot(primarySlot);
        healCooldown = 120;
    }
}
