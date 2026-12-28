package trainerintro;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;

import java.util.List;
import java.util.UUID;

public class TrainerIntro implements ClientModInitializer {
    private static final long DURATION = 4500;
    private UUID lastBattle;
    private VsRenderer current;
    private long start;
    private int previewDelay = -1;
    private int previewCount;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        HudRenderCallback.EVENT.register((ctx, counter) -> {
            if (MinecraftClient.getInstance().currentScreen == null) draw(ctx);
        });
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) ->
            ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> draw(ctx)));
        // Comando /trainerintro para probar la pantalla sin una batalla
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) ->
            dispatcher.register(ClientCommandManager.literal("trainerintro").executes(c -> {
                previewDelay = 5;
                return 1;
            })));
    }

    private void tick(MinecraftClient client) {
        if (client.player == null) { current = null; lastBattle = null; return; }
        if (previewDelay >= 0 && previewDelay-- == 0) {
            UUID me = client.player.getUuid();
            String name = client.player.getName().getString();
            Fighter a = new Fighter(me, name, false);
            Fighter b = new Fighter(me, "Rival", false);
            play(new VsRenderer(a, b, previewCount, previewCount + 1));
            previewCount++;
        }
        BattleReader.Info info = BattleReader.read();
        if (info == null) { lastBattle = null; return; }
        if (info.id().equals(lastBattle)) return;
        List<Fighter> left = info.left();
        List<Fighter> right = info.right();
        if (left.isEmpty() || right.isEmpty()) return; // salvajes: sin presentación
        lastBattle = info.id();
        Fighter a = left.get(0), b = right.get(0);
        // Mismo id de batalla en ambos jugadores = misma animación en ambas pantallas
        play(new VsRenderer(a, b, pick(info.id(), a.uuid()), pick(info.id(), b.uuid())));
    }

    private static int pick(UUID battle, UUID fighter) {
        return Math.floorMod(battle.hashCode() * 31 + fighter.hashCode(), Poses.COUNT);
    }

    private void play(VsRenderer renderer) {
        current = renderer;
        start = System.currentTimeMillis();
    }

    private void draw(net.minecraft.client.gui.DrawContext ctx) {
        if (current == null) return;
        long elapsed = System.currentTimeMillis() - start;
        if (elapsed > DURATION) { current = null; return; }
        current.render(ctx, elapsed / 1000f, DURATION / 1000f);
    }
}
