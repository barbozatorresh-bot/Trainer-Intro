package trainerintro;

import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.math.MathHelper;

/**
 * Animaciones por fotogramas clave.
 * Columnas: 0 segundo | 1-3 brazo derecho x,y,z | 4-6 brazo izquierdo x,y,z |
 * 7 cabeza arriba/abajo | 8 cabeza giro | 9 cabeza ladeo | 10 torso |
 * 11 pierna der. | 12 pierna izq. | 13 giro del cuerpo | 14 salto | 15 inclinación
 */
final class Poses {
    private static final float[] REST = {0, 0,0,0.1f, 0,0,-0.1f, 0,0,0, 0, 0,0, 0,0,0};

    private record Anim(String name, float ballUntil, float waveR, float waveL, float[][] keys) {}

    private static float[] k(float... v) {
        float[] full = new float[16];
        System.arraycopy(v, 0, full, 0, v.length);
        return full;
    }

    private static Anim a(String name, float ball, float[]... keys) {
        return wave(name, ball, 0, 0, keys);
    }

    private static Anim wave(String name, float ball, float waveR, float waveL, float[]... keys) {
        float[][] all = new float[keys.length + 1][];
        all[0] = REST;
        System.arraycopy(keys, 0, all, 1, keys.length);
        return new Anim(name, ball, waveR, waveL, all);
    }

    private static final float Y = 99; // la Poké Ball se ve siempre

    private static final Anim[] ANIMS = {
        a("Lanzamiento", 1.35f,
            k(0.9f, 0.9f,0,0.5f, -0.8f,0,-0.3f, 0.1f,0,0, 0.35f, 0.15f,-0.15f),
            k(1.3f, -2.9f,0,0.3f, 0.4f,0,-0.4f, -0.15f,0,0, -0.25f, 0.15f,-0.15f),
            k(1.7f, -1.4f,0,0.1f, 0.6f,0,-0.4f, 0.05f,0,0, -0.35f, 0.15f,-0.15f)),
        a("Señalar al rival", 0,
            k(0.8f, 0.2f,0,0.2f, 0,0,-0.2f, 0.3f,0,0, 0, 0.1f,-0.1f),
            k(1.2f, -1.65f,-0.25f,0, 0.2f,0,-0.6f, -0.05f,0,0, -0.2f, 0.12f,-0.12f)),
        a("Brazos cruzados", 0,
            k(0.7f, -0.5f,0,0.6f, -0.5f,0,-0.6f, 0.2f,0,0, 0, 0.1f,-0.1f),
            k(1.3f, -0.95f,-0.75f,0, -0.85f,0.75f,0, 0.1f,0,0, 0, 0.1f,-0.1f),
            k(1.9f, -0.95f,-0.75f,0, -0.85f,0.75f,0, -0.15f,0,0, 0, 0.1f,-0.1f)),
        a("Ajustarse la gorra", 0,
            k(0.9f, -2.5f,-0.55f,0, 0,0,-0.15f, 0.35f,0.1f,0, 0.1f, 0.08f,-0.08f),
            k(1.2f, -2.65f,-0.55f,0, 0,0,-0.15f, 0.45f,-0.15f,0, 0.1f, 0.08f,-0.08f),
            k(1.8f, -2.45f,-0.55f,0, 0,0,-0.5f, -0.05f,0,0, -0.15f, 0.08f,-0.08f)),
        a("Desafío con puños", 0,
            k(0.8f, 0.5f,0,0.4f, 0.5f,0,-0.4f, 0.3f,0,0, 0, 0.2f,-0.2f),
            k(1.15f, -1.5f,0,0.9f, -1.5f,0,-0.9f, -0.2f,0,0, 0, 0.25f,-0.25f),
            k(1.8f, -1.2f,-0.5f,0.2f, -1.2f,0.5f,-0.2f, 0.1f,0,0, 0, 0.25f,-0.25f)),
        a("Sostener Poké Ball", Y,
            k(0.9f, -0.9f,-0.3f,0, 0,0,-0.15f, 0.35f,0,0, 0, 0.1f,-0.1f),
            k(1.6f, -1.1f,-0.4f,0, 0,0,-0.15f, -0.1f,0,0, -0.15f, 0.1f,-0.1f)),
        a("Sacar Poké Ball", Y,
            k(0.7f, 0.3f,0.4f,0.3f, 0,0,-0.2f, 0.25f,-0.3f,0, 0.4f, 0.1f,-0.1f),
            k(1.3f, -2.2f,0,0.4f, 0,0,-0.3f, -0.2f,0,0, -0.2f, 0.15f,-0.15f)),
        a("Mostrar Poké Ball", Y,
            k(0.6f, -0.5f,-0.3f,0, 0,0,-0.4f, 0.1f,0,0, 0.2f, 0.1f,-0.1f),
            k(1.1f, -1.55f,0,0, 0,0,-0.6f, 0,0,0.1f, -0.3f, 0.15f,-0.15f, 0,0,0.05f)),
        a("Pose de confianza", 0,
            k(1.0f, -0.2f,0,0.75f, -0.2f,0,-0.75f, -0.25f,0,0, 0, 0.15f,-0.15f),
            k(1.6f, -0.2f,0,0.7f, -0.2f,0,-0.7f, -0.1f,-0.3f,0.15f, 0, 0.15f,-0.15f, 0.2f)),
        a("Brazo en alto", 0,
            k(0.7f, 0.3f,0,0.3f, 0,0,-0.2f, 0.3f,0,0),
            k(1.1f, -3.1f,0,0.15f, 0,0,-0.5f, -0.35f,0,0, 0, 0.15f,-0.15f, 0,0.12f),
            k(1.5f, -3.0f,0,0.2f, 0,0,-0.5f, -0.25f,0,0, 0, 0.15f,-0.15f)),
        a("Giro de entrada", 0,
            k(0.4f, 0,0,1.3f, 0,0,-1.3f, 0,0,0, 0, 0.1f,-0.1f, 0),
            k(1.2f, 0,0,1.3f, 0,0,-1.3f, 0,0,0, 0, 0.1f,-0.1f, 6.2832f),
            k(1.7f, -0.9f,-0.6f,0, 0,0,-0.8f, -0.1f,0,0, 0, 0.2f,-0.2f, 6.2832f)),
        a("Posición de combate", 0,
            k(0.8f, -0.9f,0,0.6f, -0.9f,0,-0.6f, 0.15f,0,0, 0.2f, 0.3f,-0.3f, 0,-0.08f,0),
            k(1.4f, -1.3f,-0.4f,0.2f, -0.6f,0.3f,-0.5f, 0.05f,0,0, -0.3f, 0.35f,-0.35f, 0,-0.1f,0)),
        wave("Saludo", 0, 0.35f, 0,
            k(0.8f, 0,0,2.6f, 0,0,-0.15f, -0.1f,0,0.15f, 0, 0.05f,-0.05f)),
        a("Cabeza ladeada", 0,
            k(0.8f, 0,0,0.25f, 0,0,-0.25f, 0.3f,0.3f,0),
            k(1.4f, -0.3f,0,0.6f, 0,0,-0.2f, 0.1f,-0.2f,0.35f, 0.2f, 0.1f,-0.1f)),
        a("Victoria", 0,
            k(0.6f, 0.2f,0,0.4f, 0.2f,0,-0.4f, 0.3f,0,0, 0, 0,0, 0,-0.15f),
            k(1.0f, 0,0,2.7f, 0,0,-2.7f, -0.3f,0,0, 0, 0.3f,-0.3f, 0,0.3f),
            k(1.4f, 0,0,2.5f, 0,0,-2.5f, -0.2f,0,0, 0, 0.2f,-0.2f)),
        a("Concentración", 0,
            k(1.0f, -1.3f,-0.8f,0, -1.3f,0.8f,0, 0.5f,0,0, 0, 0.05f,-0.05f),
            k(1.8f, -1.3f,-0.8f,0, -1.3f,0.8f,0, 0.5f,0,0, 0, 0.05f,-0.05f),
            k(2.2f, 0.3f,0,0.9f, 0.3f,0,-0.9f, -0.2f,0,0, 0, 0.2f,-0.2f)),
        a("Gran lanzamiento", 1.55f,
            k(0.6f, 0,0,0.6f, -1.5f,0,-0.3f, 0,0,0, 0.3f, 0.2f,-0.2f, 0.5f),
            k(1.2f, 2.2f,0,0.8f, -1.7f,0,-0.2f, 0.1f,0,0, 0.5f, 0.3f,-0.3f, 0.9f,-0.08f,-0.1f),
            k(1.55f, -2.8f,0,0.2f, 0.7f,0,-0.6f, -0.1f,0,0, -0.4f, 0.3f,-0.3f, -0.3f,0.1f,0.12f),
            k(2.0f, -0.6f,-0.4f,0, 0.9f,0,-0.6f, 0.1f,0,0, -0.5f, 0.3f,-0.3f, -0.3f,0,0.12f)),
        a("Veterano", Y,
            k(1.0f, -0.4f,0,0.3f, 0.5f,0,-0.2f, 0.35f,0,0, 0.2f, 0.08f,-0.08f, -0.5f),
            k(1.9f, -0.5f,0,0.3f, 0.5f,0,-0.2f, -0.05f,0.5f,0, 0.2f, 0.08f,-0.08f, -0.5f)),
        a("Entrada dinámica", 0,
            k(0.3f, 1.0f,0,0.5f, 1.0f,0,-0.5f, -0.3f,0,0, 0, 0.3f,-0.3f, 0,0.5f,0.15f),
            k(0.65f, -0.6f,0,1.2f, -0.6f,0,-1.2f, 0.2f,0,0, 0, 0.4f,-0.4f, 0,-0.2f,-0.05f),
            k(1.2f, -1.6f,-0.2f,0, 0.4f,0,-0.9f, -0.1f,0,0, -0.3f, 0.3f,-0.3f)),
        a("Reverencia", 0,
            k(0.9f, -0.9f,-0.9f,0, 0.3f,0,-0.3f, 0.6f,0,0, 0, 0,0, 0,-0.05f,0.25f),
            k(1.5f, -0.9f,-0.9f,0, 0.3f,0,-0.3f, 0.6f,0,0, 0, 0,0, 0,-0.05f,0.25f),
            k(2.1f, 0,0,0.3f, 0,0,-0.3f, -0.1f,0,0)),
        wave("Celebración", 0, 0.5f, -0.5f,
            k(0.7f, -2.8f,0,0.5f, -2.8f,0,-0.5f, -0.3f,0,0, 0, 0.2f,-0.2f, 0,0.1f)),
        a("Saludo militar", 0,
            k(0.6f, -1.6f,0,1.0f, 0,0,-0.1f, 0,0,0),
            k(0.9f, -2.3f,-0.9f,0.3f, 0,0,-0.1f, -0.05f,0,0)),
        a("Guardia de karate", 0,
            k(0.6f, 0.4f,0,0.4f, -1.6f,0,-0.3f, 0,0,0, 0.3f, 0.3f,-0.3f, -0.4f),
            k(1.0f, -1.6f,-0.2f,0, 0.4f,0,-0.4f, 0,0,0, -0.4f, 0.35f,-0.35f, 0.3f,-0.08f),
            k(1.6f, -1.0f,-0.5f,0.2f, -1.4f,0.4f,-0.2f, 0.05f,0,0, 0, 0.35f,-0.35f, 0,-0.08f)),
        a("Pensativo", 0,
            k(1.0f, -1.9f,-0.85f,0, -0.8f,0.8f,0, 0.2f,0.2f,0.15f),
            k(1.9f, -1.9f,-0.85f,0, -0.8f,0.8f,0, 0.1f,-0.25f,0.15f))
    };

    static final int COUNT = ANIMS.length;

    static String name(int anim) { return ANIMS[anim].name(); }

    /** 0 = sin Poké Ball; si no, segundo en que la suelta (99 = nunca). */
    static float release(int anim) { return ANIMS[anim].ballUntil(); }

    // Curva Catmull-Rom: el movimiento pasa por cada fotograma sin frenarse en seco
    private static float[] sample(float[][] k, float time) {
        time = MathHelper.clamp(time, 0, k[k.length - 1][0]);
        int i = 0;
        while (i < k.length - 2 && time > k[i + 1][0]) i++;
        float p = MathHelper.clamp((time - k[i][0]) / (k[i + 1][0] - k[i][0]), 0, 1);
        float[] a = k[Math.max(0, i - 1)], b = k[i], c = k[i + 1], d = k[Math.min(k.length - 1, i + 2)];
        float p2 = p * p, p3 = p2 * p;
        float[] v = new float[16];
        for (int j = 1; j < v.length; j++) {
            float m1 = (c[j] - a[j]) * 0.4f, m2 = (d[j] - b[j]) * 0.4f;
            v[j] = (2 * p3 - 3 * p2 + 1) * b[j] + (p3 - 2 * p2 + p) * m1
                 + (-2 * p3 + 3 * p2) * c[j] + (p3 - p2) * m2;
        }
        return v;
    }

    /** Devuelve {giro, salto, inclinación} del cuerpo completo. */
    static float[] apply(PlayerEntityModel<?> m, int anim, float time) {
        Anim an = ANIMS[anim];
        float[][] k = an.keys();
        float[] v = sample(k, time);
        float[] late = sample(k, time - 0.08f);   // la cabeza sigue al cuerpo
        float[] early = sample(k, time + 0.06f);  // el torso se adelanta
        // movimiento en reposo: el personaje nunca queda congelado
        float idle = MathHelper.clamp((time - k[k.length - 1][0]) * 2, 0, 1);
        float breath = MathHelper.sin(time * 3.2f) * 0.045f;
        float sway = MathHelper.sin(time * 2.1f) * 0.06f * idle;
        float swing = time > 0.8f ? MathHelper.sin(time * 9f) : 0;
        m.rightArm.setAngles(v[1] + breath, v[2], v[3] + breath + swing * an.waveR());
        m.leftArm.setAngles(v[4] - breath, v[5], v[6] - breath + swing * an.waveL());
        m.head.setAngles(late[7] + breath * 0.5f, late[8] + sway, late[9]);
        m.body.setAngles(0, early[10] + sway * 0.4f, 0);
        m.rightLeg.setAngles(-v[15] * 0.6f, 0, v[11]);
        m.leftLeg.setAngles(v[15] * 0.6f, 0, v[12]);
        m.hat.copyTransform(m.head);
        m.jacket.copyTransform(m.body);
        m.rightSleeve.copyTransform(m.rightArm);
        m.leftSleeve.copyTransform(m.leftArm);
        m.rightPants.copyTransform(m.rightLeg);
        m.leftPants.copyTransform(m.leftLeg);
        // caída y rebote al entrar
        float drop = time < 0.55f ? Math.abs(MathHelper.cos(time * 8.6f)) * (0.55f - time) * 0.6f : 0;
        float bounce = Math.abs(MathHelper.sin(time * 3.2f)) * 0.03f * idle;
        return new float[] {v[13] + sway * 0.5f, v[14] + drop + bounce, v[15]};
    }
}
