package trainerintro;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Menú para elegir la animación, con vista previa. */
final class MenuScreen extends Screen {
    private final TrainerIntro mod;
    private VsRenderer.Side preview;
    private long start;

    MenuScreen(TrainerIntro mod) {
        super(Text.literal("Elige tu animación"));
        this.mod = mod;
    }

    @Override
    protected void init() {
        int columns = 3, rows = (Poses.COUNT + 1 + columns - 1) / columns;
        int areaW = (int) (width * 0.68f);
        int bw = (areaW - 16) / columns;
        int rh = Math.min(22, (height - 56) / rows);
        for (int i = 0; i <= Poses.COUNT; i++) {
            int anim = i - 1; // -1 = aleatoria
            String label = anim < 0 ? "Aleatoria" : Poses.name(anim);
            addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                mod.select(anim);
                showPreview();
            }).dimensions(8 + (i % columns) * bw, 24 + (i / columns) * rh, bw - 2, rh - 2).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Listo"), b -> close())
            .dimensions(8, height - 26, 80, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Probar pantalla VS"), b -> {
            close();
            mod.preview();
        }).dimensions(94, height - 26, 120, 20).build());
        showPreview();
    }

    private void showPreview() {
        int anim = Math.max(0, mod.selected());
        preview = new VsRenderer.Side(new Fighter(client.player.getUuid(),
            client.player.getName().getString(), false), anim);
        start = System.currentTimeMillis();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, (int) (width * 0.34f), 8, 0xFFFFFF);
        int x = (int) (width * 0.84f);
        String label = mod.selected() < 0 ? "Aleatoria" : Poses.name(mod.selected());
        ctx.drawCenteredTextWithShadow(textRenderer, label, x, (int) (height * 0.82f), 0xFFDD55);
        float t = ((System.currentTimeMillis() - start) % 3500) / 1000f;
        float scale = Math.min(height * 0.27f, width * 0.1f);
        VsRenderer.trainer(ctx, preview, x, height * 0.38f, scale, 0.35f, t);
    }

    @Override
    public boolean shouldPause() { return false; }
}
