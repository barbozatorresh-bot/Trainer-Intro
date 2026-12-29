package trainerintro;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** Poké Ball 3D cerrada, con la misma geometría y textura que la de Cobblemon. */
final class BallModel {
    private static final Identifier TEXTURE = Identifier.of("cobblemon", "textures/poke_balls/poke_ball.png");
    private static ModelPart model;

    private static ModelPart model() {
        if (model == null) {
            ModelData data = new ModelData();
            data.getRoot().addChild("ball", ModelPartBuilder.create()
                // mitad inferior
                .uv(32, 20).cuboid(-4, 0, -4, 8, 4, 8, new Dilation(0.25f))
                .uv(32, 0).cuboid(-4, 0, -4, 8, 4, 8)
                // tapa y botón
                .uv(0, 0).cuboid(-4, -4, -4, 8, 4, 8)
                .uv(0, 0).cuboid(-1, -1, -4.255f, 2, 2, 0)
                .uv(0, 20).cuboid(-4, -4, -4, 8, 4, 8, new Dilation(0.26f)),
                ModelTransform.NONE);
            model = TexturedModelData.of(data, 64, 32).createModel();
        }
        return model;
    }

    /** size = ancho en píxeles de pantalla; flight = segundos en el aire (0 = en la mano). */
    static void draw(DrawContext ctx, float x, float y, float z, float size, float yaw, float flight) {
        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(x, y, z);
        float k = size * 2; // 8 unidades del modelo = medio bloque
        m.scale(k, k, -k);
        m.multiply(RotationAxis.POSITIVE_X.rotation(0.42f + flight * 9f)); // gira y muestra sus caras
        m.multiply(RotationAxis.POSITIVE_Y.rotation(yaw * 1.6f + flight * 6f));
        DiffuseLighting.enableGuiDepthLighting();
        model().render(m, ctx.getVertexConsumers().getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE)),
            LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV);
        ctx.draw();
        m.pop();
    }
}
