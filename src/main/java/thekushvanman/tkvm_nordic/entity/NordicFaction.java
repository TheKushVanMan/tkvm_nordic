package thekushvanman.tkvm_nordic.entity;

import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.Entity;

/**
 * Marker for every Nordic unit: villagers, Thralls, Kriegsmen, Drengr, Einherjar and the Konungr.
 * Members ignore damage from each other and come to each other's aid when one is attacked.
 */
public interface NordicFaction {

    /**
     * Logs a unit being discarded (removed without dying), with a stack trace naming what did it.
     * Units are meant to persist, so this should not happen outside commands like /kill @e or peaceful mode.
     */
    static void logDiscard(Entity entity, Entity.RemovalReason reason) {
        if (reason == Entity.RemovalReason.DISCARDED && !entity.level().isClientSide()) {
            LogUtils.getLogger().warn("[tkvm_nordic] {} at {} was discarded without dying; stack trace shows what removed it",
                    entity.getType().getDescriptionId(), entity.blockPosition(), new Throwable("removed by"));
        }
    }
}
