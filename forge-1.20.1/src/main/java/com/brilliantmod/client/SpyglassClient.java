package com.brilliantmod.client;

import com.brilliantmod.BrilliantMod;
import com.brilliantmod.Extras;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Zoom, outline and mob info. Client only: nothing is sent to the server. */
@Mod.EventBusSubscriber(modid = BrilliantMod.ID, value = Dist.CLIENT)
public final class SpyglassClient {
    private static final double RANGE = 128.0;
    private static final int GLOW_FLAG = 6;
    private static double zoom = 4.0;
    private static final Set<Entity> glowing = new HashSet<>();
    private static Mob target;

    private static boolean using() {
        Player p = Minecraft.getInstance().player;
        return p != null && p.isUsingItem() && p.getUseItem().getItem() == Extras.SPYGLASS.get();
    }

    @SubscribeEvent
    public static void scroll(InputEvent.MouseScrollingEvent event) {
        if (using() && event.getScrollDelta() != 0) {
            zoom = Math.max(2.0, Math.min(12.0, zoom + Math.signum(event.getScrollDelta()) * 0.5));
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        if (using()) {
            event.setFOV(event.getFOV() / zoom);
        }
    }

    @SubscribeEvent
    public static void hand(RenderHandEvent event) {
        if (using()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !using()) {
            zoom = 4.0;
            target = null;
            clearGlow();
            return;
        }
        Player player = mc.player;
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        Vec3 end = eye.add(look.scale(RANGE));
        double cone = Math.cos(Math.toRadians(mc.options.fov().get() / zoom));

        List<Entity> visible = new ArrayList<>();
        Mob aimed = null;
        double best = RANGE * RANGE;
        for (Mob mob : mc.level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(RANGE))) {
            Vec3 center = mob.getBoundingBox().getCenter();
            if (mob.isInvisible() || eye.distanceToSqr(center) > RANGE * RANGE) {
                continue;
            }
            Vec3 hit = mob.getBoundingBox().clip(eye, end).orElse(null);
            if (hit != null && eye.distanceToSqr(hit) < best && clear(mc.level, eye, hit)) {
                best = eye.distanceToSqr(hit);
                aimed = mob;
            }
            if (center.subtract(eye).normalize().dot(look) >= cone
                    && clear(mc.level, eye, center) && clear(mc.level, eye, mob.getEyePosition())) {
                visible.add(mob);
            }
        }
        target = aimed;

        Scoreboard board = mc.level.getScoreboard();
        for (Entity e : new ArrayList<>(glowing)) {
            if (!visible.contains(e)) {
                unglow(e);
            }
        }
        for (Entity e : visible) {
            if (!glowing.contains(e) && e.isCurrentlyGlowing()) {
                continue; // glows for another reason, leave it alone
            }
            glowing.add(e);
            e.setSharedFlag(GLOW_FLAG, true);
            if (board.getPlayersTeam(e.getScoreboardName()) == null) {
                board.addPlayerToTeam(e.getScoreboardName(), team(board));
            }
        }
    }

    // Leaves and solid blocks hide a mob; glass does not.
    private static boolean clear(Level level, Vec3 from, Vec3 to) {
        Vec3 step = to.subtract(from);
        int steps = (int) (step.length() * 4) + 1;
        for (int i = 1; i < steps; i++) {
            BlockPos pos = BlockPos.containing(from.add(step.scale((double) i / steps)));
            if (level.getBlockState(pos).isSolidRender(level, pos)
                    || level.getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.LeavesBlock) {
                return false;
            }
        }
        return true;
    }

    private static PlayerTeam team(Scoreboard board) {
        PlayerTeam team = board.getPlayerTeam("bm_spyglass");
        if (team == null) {
            team = board.addPlayerTeam("bm_spyglass");
            team.setColor(ChatFormatting.AQUA);
        }
        return team;
    }

    private static void unglow(Entity e) {
        glowing.remove(e);
        e.setSharedFlag(GLOW_FLAG, false);
        Scoreboard board = e.level().getScoreboard();
        PlayerTeam team = board.getPlayerTeam("bm_spyglass");
        if (team != null && board.getPlayersTeam(e.getScoreboardName()) == team) {
            board.removePlayerFromTeam(e.getScoreboardName(), team);
        }
    }

    private static void clearGlow() {
        for (Entity e : new ArrayList<>(glowing)) {
            unglow(e);
        }
    }

    @SubscribeEvent
    public static void info(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (target == null || !using() || !target.isAlive() || !mc.options.keyShift.isDown()) {
            return;
        }
        int x = event.getWindow().getGuiScaledWidth() / 2;
        int y = event.getWindow().getGuiScaledHeight() / 2 + 14;
        event.getGuiGraphics().drawCenteredString(mc.font, target.getDisplayName(), x, y, 0xFFFFFF);
        event.getGuiGraphics().drawCenteredString(mc.font,
                Component.translatable("brilliantmod.distance", Math.round(mc.player.distanceTo(target))), x, y + 11, 0x55FFFF);
    }
}
