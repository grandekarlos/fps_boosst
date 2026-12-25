package example.autototem;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AutoTotem implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("autototem");

    private static final int OFFHAND_BUTTON = 40;
    private static final int COOLDOWN_TICKS = 3;
    private int cooldown = 0;
    private boolean enabled = true;

    private KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        LOGGER.info("[autototem] initializing");

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.autototem.toggle",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            "category.autototem"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);

        LOGGER.info("[autototem] keybind registered, tick handler registered");
    }

    private void tick(MinecraftClient mc) {
        if (toggleKey == null) return;

        while (toggleKey.wasPressed()) {
            enabled = !enabled;
            LOGGER.info("[autototem] toggled -> {}", enabled);
            if (mc.player != null) {
                mc.player.sendMessage(
                    Text.literal("Auto Totem: ")
                        .append(Text.literal(enabled ? "ON" : "OFF")
                            .formatted(enabled ? Formatting.GREEN : Formatting.RED)),
                    true
                );
            }
        }

        if (!enabled) return;

        ClientPlayerEntity player = mc.player;
        if (player == null || mc.interactionManager == null) return;

        if (cooldown > 0) {
            cooldown--;
            return;
        }

        if (player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;

        if (player.getRecentDamageSource() != null
                && player.getRecentDamageSource().isOf(DamageTypes.LIGHTNING_BOLT)) {
            return;
        }

        for (int slot = 9; slot <= 44; slot++) {
            if (player.playerScreenHandler.getSlot(slot).getStack().isOf(Items.TOTEM_OF_UNDYING)) {
                LOGGER.info("[autototem] swapping totem from slot {}", slot);
                mc.interactionManager.clickSlot(
                    player.playerScreenHandler.syncId,
                    slot,
                    OFFHAND_BUTTON,
                    SlotActionType.SWAP,
                    player
                );
                cooldown = COOLDOWN_TICKS;
                return;
            }
        }
    }
}
