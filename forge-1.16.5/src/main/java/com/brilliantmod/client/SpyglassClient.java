package com.brilliantmod.client;

import com.brilliantmod.BrilliantMod;
import com.brilliantmod.Extras;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraft.client.gui.AbstractGui;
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
    private static MobEntity target;

    private static boolean using() {
        PlayerEntity p = Minecraft.getInstance().player;
        return p != null && p.isUsingItem() && p.getUseItem().getItem() == Extras.SPYGLASS.get();
    }

    // The plain spyglass only zooms, 10x like in newer versions.
    private static boolean usingPlain() {
        PlayerEntity p = Minecraft.getInstance().player;
        return p != null && p.isUsingItem() && p.getUseItem().getItem() == Extras.PLAIN_SPYGLASS.get();
    }

    @SubscribeEvent
    public static void scroll(InputEvent.MouseScrollEvent event) {
        if (using() && event.getScrollDelta() != 0) {
            zoom = Math.max(2.0, Math.min(12.0, zoom + Math.signum(event.getScrollDelta()) * 0.5));
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void fov(EntityViewRenderEvent.FOVModifier event) {
        if (using()) {
            event.setFOV(event.getFOV() / zoom);
        } else if (usingPlain()) {
            event.setFOV(event.getFOV() / 10.0);
        }
    }

    @SubscribeEvent
    public static void hand(RenderHandEvent event) {
        if (using() || usingPlain()) {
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
        PlayerEntity player = mc.player;
        Vector3d eye = player.getEyePosition(1.0F);
        Vector3d look = player.getViewVector(1.0F);
        Vector3d end = eye.add(look.scale(RANGE));
        double cone = Math.cos(Math.toRadians(mc.options.fov / zoom));

        List<Entity> visible = new ArrayList<>();
        MobEntity aimed = null;
        double best = RANGE * RANGE;
        for (MobEntity mob : mc.level.getEntitiesOfClass(MobEntity.class, player.getBoundingBox().inflate(RANGE))) {
            Vector3d center = mob.getBoundingBox().getCenter();
            if (mob.isInvisible() || eye.distanceToSqr(center) > RANGE * RANGE) {
                continue;
            }
            Vector3d hit = mob.getBoundingBox().clip(eye, end).orElse(null);
            if (hit != null && eye.distanceToSqr(hit) < best && clear(mc.level, eye, hit)) {
                best = eye.distanceToSqr(hit);
                aimed = mob;
            }
            if (center.subtract(eye).normalize().dot(look) >= cone
                    && clear(mc.level, eye, center) && clear(mc.level, eye, mob.getEyePosition(1.0F))) {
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
            if (!glowing.contains(e) && e.isGlowing()) {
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
    private static boolean clear(World level, Vector3d from, Vector3d to) {
        Vector3d step = to.subtract(from);
        int steps = (int) (step.length() * 4) + 1;
        for (int i = 1; i < steps; i++) {
            BlockPos pos = new BlockPos(from.add(step.scale((double) i / steps)));
            if (level.getBlockState(pos).isSolidRender(level, pos)
                    || level.getBlockState(pos).getBlock() instanceof net.minecraft.block.LeavesBlock) {
                return false;
            }
        }
        return true;
    }

    private static ScorePlayerTeam team(Scoreboard board) {
        ScorePlayerTeam team = board.getPlayerTeam("bm_spyglass");
        if (team == null) {
            team = board.addPlayerTeam("bm_spyglass");
            team.setColor(TextFormatting.AQUA);
        }
        return team;
    }

    private static void unglow(Entity e) {
        glowing.remove(e);
        e.setSharedFlag(GLOW_FLAG, false);
        Scoreboard board = e.level.getScoreboard();
        ScorePlayerTeam team = board.getPlayerTeam("bm_spyglass");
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
    public static void info(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (target == null || !using() || !target.isAlive() || !mc.options.keyShift.isDown()) {
            return;
        }
        int x = event.getWindow().getGuiScaledWidth() / 2;
        int y = event.getWindow().getGuiScaledHeight() / 2 + 14;
        AbstractGui.drawCenteredString(event.getMatrixStack(), mc.font, target.getDisplayName(), x, y, 0xFFFFFF);
        AbstractGui.drawCenteredString(event.getMatrixStack(), mc.font,
                new TranslationTextComponent("brilliantmod.distance", Math.round(mc.player.distanceTo(target))), x, y + 11, 0x55FFFF);
    }
}
