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
    private int tab = -1;
    private static final String[] TABS = {"Poké Ball", "Combate", "Poses", "Gestos", "Estilo VS"};
    private static final int[][] GROUPS = {
        {0, 16, 5, 6, 7, 17},
        {1, 4, 11, 22, 9, 18, 10},
        {2, 3, 8, 13, 15, 23},
        {12, 14, 20, 19, 21}
    };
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
        if (tab < 0) { // abre la pestaña donde está tu animación
            tab = 0;
            for (int g = 0; g < GROUPS.length; g++)
                for (int anim : GROUPS[g]) if (anim == mod.selected()) tab = g;
        }
        styles = tab == 4;
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            button(TABS[i], 8 + i * 72, 20, 70, tab == i, () -> { tab = index; clearAndInit(); });
        }

        // una sola columna, alineada
        int total = styles ? Backgrounds.COUNT : GROUPS[tab].length;
        for (int n = 0; n < total; n++) {
            int value = styles ? n : GROUPS[tab][n];
            String label = styles ? Backgrounds.NAMES[value] : Poses.name(value);
            boolean chosen = value == (styles ? mod.background() : mod.selected());
            button(label, 8, 46 + n * 21, 186, chosen, () -> {
                if (styles) mod.selectBackground(value);
                else mod.select(value);
                clearAndInit();
            });
        }
        button("Listo", 8, 198, 68, false, this::close);
        button("Pantalla completa", 80, 198, 114, false, () -> {
            close();
            mod.preview();
        });
        button("Aleatoria", 200, 198, 168, mod.selected() < 0, () -> {
            mod.select(-1);
            clearAndInit();
        });

        String me = client.player.getName().getString();
        int anim = Math.max(0, mod.selected());
        preview = new VsRenderer(new Fighter(client.player.getUuid(), me, false),
            new Fighter(client.player.getUuid(), "Rival", false), anim, (anim + 1) % Poses.COUNT, mod.background());
        start = System.currentTimeMillis();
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
