package com.misterd.fieldkit.fabric;

import com.misterd.fieldkit.fabric.datagen.FieldKitBlockTagsProvider;
import com.misterd.fieldkit.fabric.datagen.FieldKitProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class DataGenerators implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
        pack.addProvider(FieldKitBlockTagsProvider::new);
        pack.addProvider(FieldKitProvider::new);
    }
}