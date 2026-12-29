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
    private static final long DURATION = 5000;
    private UUID lastBattle;
    private VsRenderer current;
    private long start;
    private int previewDelay = -1;
    private int previewCount;
    private int selected = -1;
    private int background;
    private final Map<UUID, Integer> choices = new HashMap<>();

    @Override
    public void onInitializeClient() {
        load();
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
            choices.put(payload.player(), payload.anim());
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
            play(new VsRenderer(a, b, mine, (previewCount + 1) % Poses.COUNT,
                background, (background + 1) % Backgrounds.COUNT));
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
        play(new VsRenderer(a, b, animFor(info.id(), a), animFor(info.id(), b),
            backgroundFor(a, 0), backgroundFor(b, 0)));
    }

    // La elección viaja como un solo número: (animación + 1) + 100 * fondo
    private int code() { return selected + 1 + 100 * background; }

    private Integer codeOf(Fighter f) {
        if (f.npc()) return null;
        if (f.uuid().equals(MinecraftClient.getInstance().player.getUuid())) return code();
        return choices.get(f.uuid());
    }

    private int animFor(UUID battle, Fighter f) {
        Integer c = codeOf(f);
        int anim = c == null ? -1 : c % 100 - 1;
        return anim >= 0 && anim < Poses.COUNT ? anim : pick(battle, f.uuid());
    }

    private int backgroundFor(Fighter f, int fallback) {
        Integer c = codeOf(f);
        int bg = c == null ? fallback : c / 100;
        return bg >= 0 && bg < Backgrounds.COUNT ? bg : fallback;
    }

    int selected() { return selected; }
    int background() { return background; }

    void select(int anim) { selected = anim; save(); }
    void selectBackground(int bg) { background = bg; save(); }

    private void save() {
        try {
            Files.writeString(configFile(), Integer.toString(code()));
        } catch (IOException e) {
            System.err.println("[TrainerIntro] No se pudo guardar: " + e);
        }
        send();
    }

    void preview() { previewDelay = 5; }

    private void send() {
        if (ClientPlayNetworking.canSend(Net.Select.ID)) ClientPlayNetworking.send(new Net.Select(code()));
    }

    private static Path configFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("trainerintro-v3.txt");
    }

    private void load() {
        try {
            int c = Integer.parseInt(Files.readString(configFile()).trim());
            int anim = c % 100 - 1, bg = c / 100;
            if (anim >= -1 && anim < Poses.COUNT) selected = anim;
            if (bg >= 0 && bg < Backgrounds.COUNT) background = bg;
        } catch (IOException | NumberFormatException e) {
            // primera vez: valores por defecto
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
