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
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Vector3f;

/** Dibuja la pantalla VS. */
final class VsRenderer {
    private final Side left, right;
    private final int style;

    VsRenderer(Fighter a, Fighter b, int animA, int animB, int style) {
        left = new Side(a, Math.floorMod(animA, Poses.COUNT));
        right = new Side(b, Math.floorMod(animB, Poses.COUNT));
        this.style = style;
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
        scene(ctx, 0, 0, ctx.getScaledWindowWidth(), ctx.getScaledWindowHeight(), t, duration, true);
    }

    /** Solo el entrenador izquierdo, para la vista previa. */
    void solo(DrawContext ctx, float x, float y, float scale, float t) {
        trainer(ctx, left, x, y, scale, -0.3f, t);
    }

    /** Dibuja la presentación dentro del rectángulo dado. */
    void scene(DrawContext ctx, int ox, int oy, int w, int h, float t, float duration, boolean full) {
        float out = ease((t - (duration - 0.45f)) / 0.45f);
        float in = ease(t / 0.35f);
        Backgrounds.Layout l = Backgrounds.layout(style);
        MatrixStack m = ctx.getMatrices();
        ctx.enableScissor(ox, oy, ox + w, oy + h);
        m.push();
        m.translate(ox, oy, full ? 800 : 0);
        Backgrounds.draw(ctx, style, w, h, t, in, out);
        ctx.draw();

        float scale = h * l.scale();
        float slide = ease((t - 0.2f) / 0.55f);
        float lxp = MathHelper.lerp(slide, -w * 0.3f, w * l.lx()) - w * out;
        float rxp = MathHelper.lerp(slide, w * 1.3f, w * l.rx()) + w * out;
        // solo Espada y Escudo recorta abajo, con la barra negra (primer plano)
        ctx.enableScissor(ox, oy, ox + w, oy + (int) (h * l.cutBottom()));
        trainer(ctx, left, lxp, h * l.ly(), scale, -0.4f, t - 0.3f);
        trainer(ctx, right, rxp, h * l.ry(), scale, 0.4f, t - 0.3f);
        ctx.disableScissor();

        if (full && out == 0 && slide == 1) {
            name(ctx, left.fighter.name(), w * l.nameLx(), (int) (h * l.nameLy()));
            name(ctx, right.fighter.name(), w * l.nameRx(), (int) (h * l.nameRy()));
        }

        // VS con golpe de entrada, chispas y destello
        float hit = t - 0.75f;
        if (hit > 0 && out < 0.5f) {
            float size = (h / 45f) * (1 + 2.5f * (1 - ease(hit / 0.2f)) + 0.04f * MathHelper.sin(t * 6));
            int shake = hit < 0.4f ? (int) (MathHelper.sin(hit * 80) * 5 * (1 - hit / 0.4f)) : 0;
            int cx = w / 2 + shake, cy = (int) (h * l.vsY());
            if (hit < 0.7f) {
                m.push();
                m.translate(cx, cy, 380);
                for (int i = 0; i < 16; i++) {
                    float a = i * MathHelper.TAU / 16;
                    float r = h * (0.08f + hit * (0.45f + (i % 3) * 0.12f));
                    int px = (int) (MathHelper.cos(a) * r), py = (int) (MathHelper.sin(a) * r);
                    ctx.fill(px, py, px + 3, py + 3, i % 2 == 0 ? 0xFFFFE860 : 0xFFFFFFFF);
                }
                m.pop();
            }
            m.push();
            m.translate(cx, cy, 400);
            m.scale(size, size, 1);
            var font = MinecraftClient.getInstance().textRenderer;
            int x = -font.getWidth("VS") / 2;
            for (int dx = -1; dx <= 1; dx++)
                for (int dy = -1; dy <= 1; dy++)
                    ctx.drawText(font, "VS", x + dx, -4 + dy, 0xFF101010, false);
            m.translate(0, 0, 1);
            ctx.drawText(font, "VS", x, -4, 0xFFFF9010, false);
            m.pop();
            if (full && hit < 0.25f) {
                m.push();
                m.translate(0, 0, 500);
                ctx.fill(0, 0, w, h, ((int) (200 * (1 - hit / 0.25f)) << 24) | 0xFFFFFF);
                m.pop();
            }
        }
        ctx.draw();
        m.pop();
        ctx.disableScissor();
    }

    private static void name(DrawContext ctx, String name, float x, int y) {
        var font = MinecraftClient.getInstance().textRenderer;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 300);
        ctx.getMatrices().scale(2, 2, 1);
        int half = font.getWidth(name) / 2 + 8;
        ctx.fill(-half, -4, half, 12, 0xD0101020);
        ctx.fill(-half, 11, half, 12, 0xFFFFC233);
        ctx.getMatrices().translate(0, 0, 1);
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
        ctx.draw();
        m.pop();
        ball(ctx, s, x, y, scale, yaw, t);
    }

    private static final Identifier BALL = Identifier.of("cobblemontrainerintro", "textures/ball.png");

    /** Posición en pantalla de la mano derecha en el instante dado. */
    private static Vector3f hand(Side s, float x, float y, float scale, float yaw, float t) {
        float[] body = Poses.apply(s.model, s.anim, Math.max(0, t));
        MatrixStack m = new MatrixStack();
        m.translate(x, y - body[1] * scale * 0.5f, 0);
        m.scale(scale, scale, -scale);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(yaw + body[0]));
        m.multiply(RotationAxis.POSITIVE_X.rotation(-body[2]));
        s.model.rightArm.rotate(m);
        m.translate(-0.06f, 0.68f, -0.08f);
        return m.peek().getPositionMatrix().transformPosition(new Vector3f());
    }

    private static void ball(DrawContext ctx, Side s, float x, float y, float scale, float yaw, float t) {
        float release = Poses.release(s.anim);
        if (release <= 0 || t < 0) return;
        float bx, by, spin = 0, flight = t - release;
        if (flight <= 0) {
            Vector3f p = hand(s, x, y, scale, yaw, t);
            bx = p.x;
            by = p.y;
        } else { // lanzada: arco hacia el centro
            if (flight > 1.3f) return;
            Vector3f p = hand(s, x, y, scale, yaw, release);
            float dir = yaw < 0 ? 1 : -1;
            bx = p.x + dir * scale * 1.9f * flight;
            by = p.y - scale * 0.9f * flight + scale * 1.1f * flight * flight;
            spin = dir * flight * 14;
            for (int i = 1; i <= 6; i++) {
                float past = Math.max(0, flight - i * 0.035f);
                int tx = (int) (p.x + dir * scale * 1.9f * past);
                int ty = (int) (p.y - scale * 0.9f * past + scale * 1.1f * past * past);
                ctx.getMatrices().push();
                ctx.getMatrices().translate(0, 0, 340);
                ctx.fill(tx - 2, ty - 2, tx + 2, ty + 2, ((200 - i * 28) << 24) | 0xFFF2A0);
                ctx.getMatrices().pop();
            }
        }
        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(bx, by, 350);
        float size = scale * 0.36f / 16f;
        m.scale(size, size, 1);
        m.multiply(RotationAxis.POSITIVE_Z.rotation(spin));
        ctx.drawTexture(BALL, -8, -8, 0, 0, 16, 16, 16, 16);
        m.pop();
    }
}
