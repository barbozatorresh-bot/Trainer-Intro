package trainerintro;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TrainerIntro implements ClientModInitializer {
    private static final long DURATION = 4500;
    private UUID lastBattle;
    private VsRenderer current;
    private long start;
    private int previewDelay = -1;
    private int previewCount;
    private int selected = -1;
    private final Map<UUID, Integer> choices = new HashMap<>();

    @Override
    public void onInitializeClient() {
        selected = load();
        KeyBinding menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.trainerintro.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_BRACKET, "category.trainerintro"));
        KeyBinding numpadKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.trainerintro.menu_numpad", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_KP_ADD, "category.trainerintro"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean open = false;
            while (menuKey.wasPressed()) open = true;
            while (numpadKey.wasPressed()) open = true;
            if (open && client.player != null && client.currentScreen == null) {
                client.setScreen(new MenuScreen(this));
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.Sync.ID, (payload, context) -> {
            if (payload.anim() < 0 || payload.anim() >= Poses.COUNT) choices.remove(payload.player());
            else choices.put(payload.player(), payload.anim());
        });
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> send());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> choices.clear());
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
            int mine = selected >= 0 ? selected : previewCount % Poses.COUNT;
            play(new VsRenderer(a, b, mine, (previewCount + 1) % Poses.COUNT));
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
        play(new VsRenderer(a, b, animFor(info.id(), a), animFor(info.id(), b)));
    }

    private int animFor(UUID battle, Fighter f) {
        if (!f.npc()) {
            if (f.uuid().equals(MinecraftClient.getInstance().player.getUuid()) && selected >= 0) return selected;
            Integer chosen = choices.get(f.uuid());
            if (chosen != null) return chosen;
        }
        return pick(battle, f.uuid());
    }

    int selected() { return selected; }

    void select(int anim) {
        selected = anim;
        try {
            Files.writeString(configFile(), Integer.toString(anim));
        } catch (IOException e) {
            System.err.println("[TrainerIntro] No se pudo guardar: " + e);
        }
        send();
    }

    void preview() { previewDelay = 5; }

    private void send() {
        if (ClientPlayNetworking.canSend(Net.Select.ID)) ClientPlayNetworking.send(new Net.Select(selected));
    }

    private static Path configFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("trainerintro.txt");
    }

    private static int load() {
        try {
            int saved = Integer.parseInt(Files.readString(configFile()).trim());
            return saved >= 0 && saved < Poses.COUNT ? saved : -1;
        } catch (IOException | NumberFormatException e) {
            return -1;
        }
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
