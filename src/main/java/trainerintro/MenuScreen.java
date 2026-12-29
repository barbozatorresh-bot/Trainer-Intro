package trainerintro;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Menú con pestañas de animaciones y fondos, más vista previa. */
final class MenuScreen extends Screen {
    private final TrainerIntro mod;
    private VsRenderer.Side preview;
    private boolean backgrounds;
    private long start;

    MenuScreen(TrainerIntro mod) {
        super(Text.literal("TRAINER INTRO"));
        this.mod = mod;
    }

    private int panelRight() { return (int) (width * 0.66f); }

    @Override
    protected void init() {
        int tabW = (panelRight() - 20) / 2;
        addDrawableChild(new CardButton(8, 26, tabW, 18, "Animaciones", () -> !backgrounds, () -> tab(false)));
        addDrawableChild(new CardButton(12 + tabW, 26, tabW, 18, "Fondos", () -> backgrounds, () -> tab(true)));

        int total = backgrounds ? Backgrounds.COUNT : Poses.COUNT + 1;
        int columns = backgrounds ? 2 : 3;
        int rows = (total + columns - 1) / columns;
        int bw = (panelRight() - 16) / columns;
        int rh = Math.min(backgrounds ? 30 : 22, (height - 82) / rows);
        for (int i = 0; i < total; i++) {
            int value = backgrounds ? i : i - 1; // -1 = aleatoria
            String label = backgrounds ? Backgrounds.NAMES[i] : value < 0 ? "Aleatoria" : Poses.name(value);
            addDrawableChild(new CardButton(8 + (i % columns) * bw, 50 + (i / columns) * rh, bw - 3, rh - 2, label,
                () -> value == (backgrounds ? mod.background() : mod.selected()),
                () -> {
                    if (backgrounds) mod.selectBackground(value);
                    else mod.select(value);
                    showPreview();
                }));
        }
        addDrawableChild(new CardButton(8, height - 26, 80, 20, "Listo", () -> false, this::close));
        addDrawableChild(new CardButton(92, height - 26, 120, 20, "Probar pantalla VS", () -> false, () -> {
            close();
            mod.preview();
        }));
        showPreview();
    }

    private void tab(boolean value) {
        backgrounds = value;
        clearAndInit();
    }

    private void showPreview() {
        preview = new VsRenderer.Side(new Fighter(client.player.getUuid(),
            client.player.getName().getString(), false), Math.max(0, mod.selected()));
        start = System.currentTimeMillis();
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xE60B0E20, 0xF2251033);
        ctx.fill(0, 0, width, 20, 0xFFE8483C);
        ctx.fill(0, 20, width, 22, 0xFFFFFFFF);
        int x0 = panelRight() + 4, x1 = width - 8;
        ctx.fill(x0 - 2, 26, x1 + 2, height - 6, 0xFFFFC233);
        Backgrounds.draw(ctx, mod.background(), x0, x1, 28, height - 8, false, false,
            (System.currentTimeMillis() % 100000) / 1000f);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 6, 0xFFFFFF);
        int x = (panelRight() + 4 + width - 8) / 2;
        float t = ((System.currentTimeMillis() - start) % 4000) / 1000f;
        float scale = Math.min(height * 0.27f, width * 0.1f);
        VsRenderer.trainer(ctx, preview, x, height * 0.42f, scale, 0.35f, t);
        String label = mod.selected() < 0 ? "Aleatoria" : Poses.name(mod.selected());
        ctx.fill(panelRight() + 4, height - 24, width - 8, height - 8, 0xCC000000);
        ctx.drawCenteredTextWithShadow(textRenderer, label, x, height - 20, 0xFFDD55);
    }

    @Override
    public boolean shouldPause() { return false; }
}
