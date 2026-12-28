package trainerintro;

import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.math.MathHelper;

/** Animaciones por fotogramas clave. Cada fila: segundo, seguido de los ángulos. */
final class Poses {
    // columnas: t, brazoD x, y, z, brazoI x, y, z, cabeza x, y, torso y, pierna D z, pierna I z
    private static final float[][][] ANIMS = {
        { // 0: lanzamiento
            {0f,    0,0,0.1f,      0,0,-0.1f,     0,0,      0,     0,0},
            {0.9f,  0.9f,0,0.5f,   -0.8f,0,-0.3f, 0.1f,0,   0.35f, 0.15f,-0.15f},
            {1.3f,  -2.9f,0,0.3f,  0.4f,0,-0.4f,  -0.15f,0, -0.25f,0.15f,-0.15f},
            {1.7f,  -1.4f,0,0.1f,  0.6f,0,-0.4f,  0.05f,0,  -0.35f,0.15f,-0.15f}},
        { // 1: señalar al rival
            {0f,    0,0,0.1f,      0,0,-0.1f,     0.3f,0,   0,     0,0},
            {0.8f,  0.2f,0,0.2f,   0,0,-0.2f,     0.3f,0,   0,     0.1f,-0.1f},
            {1.2f,  -1.65f,-0.25f,0, 0.2f,0,-0.6f, -0.05f,0, -0.2f, 0.12f,-0.12f},
            {2.0f,  -1.55f,-0.2f,0,  0.2f,0,-0.6f, 0,0,      -0.2f, 0.12f,-0.12f}},
        { // 2: brazos cruzados
            {0f,    0,0,0.1f,          0,0,-0.1f,         0,0,      0, 0,0},
            {0.7f,  -0.5f,0,0.6f,      -0.5f,0,-0.6f,     0.2f,0,   0, 0.1f,-0.1f},
            {1.3f,  -0.95f,-0.75f,0,   -0.85f,0.75f,0,    0.1f,0,   0, 0.1f,-0.1f},
            {1.9f,  -0.95f,-0.75f,0,   -0.85f,0.75f,0,    -0.15f,0, 0, 0.1f,-0.1f}},
        { // 3: ajustarse la gorra
            {0f,    0,0,0.1f,          0,0,-0.1f,     0,0,          0,      0,0},
            {0.9f,  -2.5f,-0.55f,0,    0,0,-0.15f,    0.35f,0.1f,   0.1f,   0.08f,-0.08f},
            {1.2f,  -2.65f,-0.55f,0,   0,0,-0.15f,    0.45f,-0.15f, 0.1f,   0.08f,-0.08f},
            {1.8f,  -2.45f,-0.55f,0,   0,0,-0.5f,     -0.05f,0,     -0.15f, 0.08f,-0.08f}},
        { // 4: desafío con puños
            {0f,    0,0,0.1f,          0,0,-0.1f,         0,0,      0, 0,0},
            {0.8f,  0.5f,0,0.4f,       0.5f,0,-0.4f,      0.3f,0,   0, 0.2f,-0.2f},
            {1.15f, -1.5f,0,0.9f,      -1.5f,0,-0.9f,     -0.2f,0,  0, 0.25f,-0.25f},
            {1.8f,  -1.2f,-0.5f,0.2f,  -1.2f,0.5f,-0.2f,  0.1f,0,   0, 0.25f,-0.25f}}
    };
    static final int COUNT = ANIMS.length;

    static boolean holdsBall(int anim) { return anim == 0; }

    static void apply(PlayerEntityModel<?> m, int anim, float time) {
        float[][] k = ANIMS[anim];
        int i = 0;
        while (i < k.length - 2 && time > k[i + 1][0]) i++;
        float p = MathHelper.clamp((time - k[i][0]) / (k[i + 1][0] - k[i][0]), 0, 1);
        p = p * p * (3 - 2 * p);
        float[] v = new float[k[i].length];
        for (int j = 1; j < v.length; j++) v[j] = MathHelper.lerp(p, k[i][j], k[i + 1][j]);
        float breath = MathHelper.sin(time * 3f) * 0.03f;
        m.rightArm.setAngles(v[1] + breath, v[2], v[3]);
        m.leftArm.setAngles(v[4] - breath, v[5], v[6]);
        m.head.setAngles(v[7], v[8], 0);
        m.body.setAngles(0, v[9], 0);
        m.rightLeg.setAngles(0, 0, v[10]);
        m.leftLeg.setAngles(0, 0, v[11]);
        m.hat.copyTransform(m.head);
        m.jacket.copyTransform(m.body);
        m.rightSleeve.copyTransform(m.rightArm);
        m.leftSleeve.copyTransform(m.leftArm);
        m.rightPants.copyTransform(m.rightLeg);
        m.leftPants.copyTransform(m.leftLeg);
    }
}
