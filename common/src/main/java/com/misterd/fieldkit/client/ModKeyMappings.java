package com.misterd.fieldkit.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.blay09.mods.kuma.api.InputBinding;
import net.blay09.mods.kuma.api.Kuma;
import net.blay09.mods.kuma.api.ManagedKeyMapping;
import com.misterd.fieldkit.Cobblemon:FieldKit;

import static com.misterd.fieldkit.Cobblemon:FieldKit.id;

public class ModKeyMappings {

    public static ManagedKeyMapping yourKey;

    public static void initialize() {
        yourKey = Kuma.createKeyMapping(id("your_key"))
                .withDefault(InputBinding.key(InputConstants.KEY_B))
                .handleScreenInput(event -> {
                    Cobblemon:FieldKit.logger.info("B was pressed - " + Cobblemon:FieldKit.MOD_ID);
                    return true;
                })
                .build();
    }
}
