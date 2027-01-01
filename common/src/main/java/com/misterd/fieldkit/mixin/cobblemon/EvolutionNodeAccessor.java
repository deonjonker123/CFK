package com.misterd.fieldkit.mixin.cobblemon;

import com.cobblemon.mod.common.api.pokedex.entry.PokedexEntry;
import com.cobblemon.mod.common.api.pokedex.entry.PokedexForm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.cobblemon.mod.common.client.gui.pokedex.widgets.EvolutionTreeWidget$EvolutionNode", remap = false)
public interface EvolutionNodeAccessor {
    @Accessor(value = "pokedexEntry", remap = false)
    PokedexEntry fieldkit$getEntry();

    @Accessor(value = "pokedexForm", remap = false)
    PokedexForm fieldkit$getForm();
}