package trainerintro;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Lee la batalla del cliente de Cobblemon (por reflexión). */
final class BattleReader {
    record Info(UUID id, List<Fighter> left, List<Fighter> right) {}

    private static boolean warned;

    static Info read() {
        try {
            Class<?> type = Class.forName("com.cobblemon.mod.common.client.CobblemonClient");
            Object client = type.getField("INSTANCE").get(null);
            Object battle = call(client, "getBattle");
            if (battle == null || (Boolean) call(battle, "getSpectating")) return null;
            List<Fighter> one = side(call(battle, "getSide1"));
            List<Fighter> two = side(call(battle, "getSide2"));
            UUID me = MinecraftClient.getInstance().player.getUuid();
            boolean swap = two.stream().anyMatch(f -> f.uuid().equals(me));
            return new Info((UUID) call(battle, "getBattleId"), swap ? two : one, swap ? one : two);
        } catch (Exception e) {
            if (!warned) {
                warned = true;
                System.err.println("[TrainerIntro] No se pudo leer la batalla: " + e);
            }
            return null;
        }
    }

    private static List<Fighter> side(Object side) throws Exception {
        List<Fighter> list = new ArrayList<>();
        for (Object actor : (List<?>) call(side, "getActors")) {
            String kind = ((Enum<?>) call(actor, "getType")).name();
            if (kind.equals("WILD")) continue;
            list.add(new Fighter((UUID) call(actor, "getUuid"),
                ((Text) call(actor, "getDisplayName")).getString(), kind.equals("NPC")));
        }
        return list;
    }

    private static Object call(Object target, String method) throws Exception {
        return target.getClass().getMethod(method).invoke(target);
    }
}
