package trainerintro;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;

/** Botón propio del menú. */
final class CardButton extends PressableWidget {
    private final Runnable action;
    private final BooleanSupplier active_;

    CardButton(int x, int y, int w, int h, String label, BooleanSupplier chosen, Runnable action) {
        super(x, y, w, h, Text.literal(label));
        this.action = action;
        this.active_ = chosen;
    }

    @Override
    public void onPress() { action.run(); }

    @Override
    protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
        boolean on = active_.getAsBoolean(), over = isSelected();
        int x = getX(), y = getY();
        ctx.fill(x, y, x + width, y + height, on ? 0xFFFFC233 : over ? 0xFF7FD4FF : 0xFF2C3252);
        ctx.fill(x + 1, y + 1, x + width - 1, y + height - 1, on ? 0xFF4A3308 : over ? 0xFF24406A : 0xF0141830);
        ctx.fill(x + 1, y + 1, x + 4, y + height - 1, on ? 0xFFFFC233 : 0xFFE8483C);
        var font = MinecraftClient.getInstance().textRenderer;
        ctx.enableScissor(x + 4, y, x + width - 1, y + height);
        ctx.drawCenteredTextWithShadow(font, getMessage(), x + width / 2 + 1, y + (height - 8) / 2, on ? 0xFFE9A8 : 0xFFFFFF);
        ctx.disableScissor();
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}
