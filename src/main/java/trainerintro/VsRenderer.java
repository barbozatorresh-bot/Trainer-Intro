package trainerintro;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Dibuja la pantalla VS. */
final class VsRenderer {
    private final Side left, right;

    VsRenderer(Fighter a, Fighter b, int animA, int animB) {
        left = new Side(a, Math.floorMod(animA, Poses.COUNT));
        right = new Side(b, Math.floorMod(animB, Poses.COUNT));
    }

    /** Apariencia de un entrenador, detectada al empezar la batalla. */
    static final class Side {
        final Fighter fighter;
        final int anim;
        Identifier texture;
        boolean slim;
        LivingEntity entity; // NPC con modelo propio
        PlayerEntityModel<LivingEntity> model;

        @SuppressWarnings("unchecked")
        Side(Fighter f, int anim) {
            this.fighter = f;
            this.anim = anim;
            MinecraftClient mc = MinecraftClient.getInstance();
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(f.uuid());
            if (!f.npc()) {
                SkinTextures skin = entry != null ? entry.getSkinTextures() : DefaultSkinHelper.getSkinTextures(f.uuid());
                texture = skin.texture();
                slim = skin.model() == SkinTextures.Model.SLIM;
            } else {
                LivingEntity found = find(mc, f);
                if (found != null) {
                    EntityRenderer<Entity> r = (EntityRenderer<Entity>) mc.getEntityRenderDispatcher().getRenderer((Entity) found);
                    if (r instanceof LivingEntityRenderer<?, ?> living && living.getModel() instanceof BipedEntityModel<?>) {
                        texture = r.getTexture(found);
                    } else {
                        entity = found;
                    }
                }
                if (texture == null) texture = DefaultSkinHelper.getSkinTextures(f.uuid()).texture();
            }
            model = new PlayerEntityModel<>(mc.getEntityModelLoader()
                .getModelPart(slim ? EntityModelLayers.PLAYER_SLIM : EntityModelLayers.PLAYER), slim);
            model.child = false;
        }

        private static LivingEntity find(MinecraftClient mc, Fighter f) {
            LivingEntity byName = null;
            for (Entity e : mc.world.getEntities()) {
                if (!(e instanceof LivingEntity living) || e == mc.player) continue;
                if (e.getUuid().equals(f.uuid())) return living;
                if (e.getName().getString().equals(f.name()) && e.squaredDistanceTo(mc.player) < 1024) byName = living;
            }
            return byName;
        }
    }

    private static float ease(float x) {
        x = MathHelper.clamp(x, 0, 1);
        return 1 - (1 - x) * (1 - x) * (1 - x);
    }

    void render(DrawContext ctx, float t, float duration) {
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        float out = ease((t - (duration - 0.45f)) / 0.45f);
        float in = ease(t / 0.35f);
        int top = (int) (h * 0.18f), bottom = (int) (h * 0.72f), mid = w / 2;
        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(0, 0, 800);

        int shade = (int) (220 * in * (1 - out)) << 24;
        ctx.fill(0, 0, w, h, shade);

        // Franjas azul y roja que entran desde los lados y salen abriéndose
        int lx = (int) (-w * (1 - in) - w * out);
        int rx = (int) (w * (1 - in) + w * out);
        for (int y = top; y < bottom; y += 2) {
            float f = (y - top) / (float) (bottom - top);
            int zig = (int) (Math.abs((f * 3) % 1 - 0.5f) * w * 0.07f); // borde en zigzag
            int cut = mid - (int) (w * 0.02f) + zig;
            float glow = 1 - Math.abs(f - 0.5f) * 2;
            ctx.fill(lx, y, lx + cut, y + 2, 0xFF000000 | ((int) (70 + 110 * glow) << 8) | (int) (170 + 80 * glow));
            ctx.fill(rx + cut, y, rx + w, y + 2, 0xFF000000 | ((int) (110 + 145 * glow) << 16) | ((int) (20 + 70 * glow) << 8));
        }
        // Líneas de velocidad
        for (int i = 0; i < 18; i++) {
            int y = top + 3 + (i * 37) % Math.max(1, bottom - top - 6);
            int len = w / 14 + (i * 13) % (w / 10 + 1);
            int x = (int) ((t * w * (0.9f + (i % 4) * 0.25f) + i * 97) % (w / 2 + len)) - len;
            ctx.fill(lx + x, y, lx + x + len, y + 1, 0xAAE0FFFF);
            ctx.fill(rx + w - x - len, y, rx + w - x, y + 1, 0xAAFFE080);
        }
        ctx.fill(lx, top - 4, rx + w, top, 0xFFFFFFFF);
        ctx.fill(lx, bottom, rx + w, bottom + 4, 0xFFFFFFFF);
        ctx.draw();

        // Entrenadores: cuerpo de cintura para arriba
        float scale = h * 0.34f;
        float slide = ease((t - 0.2f) / 0.55f);
        float lxp = MathHelper.lerp(slide, -w * 0.3f, w * 0.23f) - w * out;
        float rxp = MathHelper.lerp(slide, w * 1.3f, w * 0.77f) + w * out;
        ctx.enableScissor(0, 0, w, bottom);
        trainer(ctx, left, lxp, top + scale * 0.62f, scale, -0.4f, t - 0.3f);
        trainer(ctx, right, rxp, top + scale * 0.62f, scale, 0.4f, t - 0.3f);
        ctx.disableScissor();

        if (out == 0) {
            name(ctx, left.fighter.name(), lxp, bottom + 12);
            name(ctx, right.fighter.name(), rxp, bottom + 12);
        }

        // VS con golpe de entrada y destello
        float hit = t - 0.75f;
        if (hit > 0 && out < 0.5f) {
            float size = (h / 45f) * (1 + 2.5f * (1 - ease(hit / 0.2f)));
            int shake = hit < 0.4f ? (int) (MathHelper.sin(hit * 80) * 5 * (1 - hit / 0.4f)) : 0;
            m.push();
            m.translate(mid + shake, bottom - h * 0.04f, 400);
            m.scale(size, size, 1);
            var font = MinecraftClient.getInstance().textRenderer;
            int x = -font.getWidth("VS") / 2;
            for (int dx = -1; dx <= 1; dx++)
                for (int dy = -1; dy <= 1; dy++)
                    ctx.drawText(font, "VS", x + dx, -4 + dy, 0xFF101010, false);
            m.translate(0, 0, 1);
            ctx.drawText(font, "VS", x, -4, 0xFFFF9010, false);
            m.pop();
            if (hit < 0.25f) {
                m.push();
                m.translate(0, 0, 500);
                ctx.fill(0, 0, w, h, ((int) (200 * (1 - hit / 0.25f)) << 24) | 0xFFFFFF);
                m.pop();
            }
        }
        ctx.draw();
        m.pop();
    }

    private void name(DrawContext ctx, String name, float x, int y) {
        var font = MinecraftClient.getInstance().textRenderer;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 300);
        ctx.getMatrices().scale(2, 2, 1);
        ctx.drawText(font, name, -font.getWidth(name) / 2, 0, 0xFFFFFFFF, true);
        ctx.getMatrices().pop();
    }

    static void trainer(DrawContext ctx, Side s, float x, float y, float scale, float yaw, float t) {
        MatrixStack m = ctx.getMatrices();
        if (s.entity != null) {
            int half = (int) (scale * 0.8f);
            m.push();
            m.translate(0, 0, 200);
            InventoryScreen.drawEntity(ctx, (int) x - half, (int) y - half, (int) x + half, (int) y + half * 2,
                (int) (scale * 0.8f), 0.0625f, x - yaw * 80, y, s.entity);
            m.pop();
            return;
        }
        float[] body = Poses.apply(s.model, s.anim, Math.max(0, t));
        m.push();
        m.translate(x, y - body[1] * scale * 0.5f, 200);
        m.scale(scale, scale, -scale);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(yaw + body[0]));
        m.multiply(RotationAxis.POSITIVE_X.rotation(-body[2]));
        DiffuseLighting.enableGuiDepthLighting();
        var buffers = ctx.getVertexConsumers();
        s.model.render(m, buffers.getBuffer(RenderLayer.getEntityTranslucent(s.texture)),
            LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV, 0xFFFFFFFF);
        if (Poses.holdsBall(s.anim, t)) {
            ItemStack ball = new ItemStack(Registries.ITEM.get(Identifier.of("cobblemon", "poke_ball")));
            m.push();
            s.model.rightArm.rotate(m);
            m.translate(-0.06f, 0.68f, -0.05f);
            m.scale(0.6f, -0.6f, 0.6f);
            MinecraftClient mc = MinecraftClient.getInstance();
            mc.getItemRenderer().renderItem(ball, ModelTransformationMode.GROUND,
                LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV, m, buffers, mc.world, 0);
            m.pop();
        }
        ctx.draw();
        m.pop();
    }
}
