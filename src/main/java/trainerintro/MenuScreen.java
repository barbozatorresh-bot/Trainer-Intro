package trainerintro;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Menú con el aspecto de Minecraft: panel gris, botones normales y vista previa. */
final class MenuScreen extends Screen {
    private static final int W = 376, H = 222;
    private final TrainerIntro mod;
    private VsRenderer preview;
    private boolean styles;
    private int page = -1;
    private long start;

    MenuScreen(TrainerIntro mod) {
        super(Text.literal("Presentación de entrenador"));
        this.mod = mod;
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    private void button(String label, int x, int y, int w, boolean chosen, Runnable action) {
        Text text = chosen ? Text.literal("✔ " + label).formatted(Formatting.YELLOW) : Text.literal(label);
        addDrawableChild(ButtonWidget.builder(text, b -> action.run())
            .dimensions(left() + x, top() + y, w, 20).build());
    }

    @Override
    protected void init() {
        int total = styles ? Backgrounds.COUNT : Poses.COUNT + 1;
        int perPage = styles ? Backgrounds.COUNT : 12;
        int pages = (total + perPage - 1) / perPage;
        if (page < 0) page = styles ? 0 : (mod.selected() + 1) / 12;
        page = Math.floorMod(page, pages);

        button("Animaciones", 8, 20, 92, !styles, () -> tab(false));
        button("Estilo VS", 102, 20, 92, styles, () -> tab(true));

        for (int n = 0; n < perPage && page * perPage + n < total; n++) {
            int i = page * perPage + n;
            int value = styles ? i : i - 1; // -1 = aleatoria
            String label = styles ? Backgrounds.NAMES[i] : value < 0 ? "Aleatoria" : Poses.name(value);
            boolean chosen = value == (styles ? mod.background() : mod.selected());
            int x = styles ? 8 : 8 + (n % 2) * 94;
            int y = 46 + (styles ? n : n / 2) * 22;
            button(label, x, y, styles ? 186 : 92, chosen, () -> {
                if (styles) mod.selectBackground(value);
                else mod.select(value);
                clearAndInit();
            });
        }
        if (pages > 1) {
            button("<", 8, 176, 30, false, () -> { page--; clearAndInit(); });
            button(">", 164, 176, 30, false, () -> { page++; clearAndInit(); });
        }
        button("Listo", 8, 198, 92, false, this::close);
        button("Ver a pantalla completa", 102, 198, 140, false, () -> {
            close();
            mod.preview();
        });

        String me = client.player.getName().getString();
        int anim = Math.max(0, mod.selected());
        preview = new VsRenderer(new Fighter(client.player.getUuid(), me, false),
            new Fighter(client.player.getUuid(), "Rival", false), anim, (anim + 1) % Poses.COUNT, mod.background());
        start = System.currentTimeMillis();
    }

    private void tab(boolean value) {
        styles = value;
        page = -1;
        clearAndInit();
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        int x = left(), y = top();
        ctx.fill(x - 2, y - 2, x + W + 2, y + H + 2, 0xFF000000);
        ctx.fill(x, y, x + W, y + H, 0xFFFFFFFF);
        ctx.fill(x + 2, y + 2, x + W, y + H, 0xFF555555);
        ctx.fill(x + 2, y + 2, x + W - 2, y + H - 2, 0xFFC6C6C6);
        // recuadro hundido de la vista previa, como en el inventario
        ctx.fill(x + 199, y + 19, x + 369, y + 175, 0xFF373737);
        ctx.fill(x + 200, y + 20, x + 369, y + 175, 0xFFFFFFFF);
        ctx.fill(x + 200, y + 20, x + 368, y + 174, 0xFF202020);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawText(textRenderer, title, left() + 8, top() + 7, 0x404040, false);
        float t = ((System.currentTimeMillis() - start) % 5000) / 1000f;
        // miniatura de la presentación completa (o solo tu personaje en Animaciones)
        if (styles) preview.scene(ctx, left() + 200, top() + 50, 168, 94, t, 5f, false);
        else preview.solo(ctx, left() + 284, top() + 74, 52, t);
        String label = styles ? Backgrounds.NAMES[mod.background()]
            : mod.selected() < 0 ? "Aleatoria" : Poses.name(mod.selected());
        ctx.drawText(textRenderer, label, left() + 284 - textRenderer.getWidth(label) / 2, top() + 182, 0x404040, false);
    }

    @Override
    public boolean shouldPause() { return false; }
}
