package com.misterd.fieldkit.mixin;

import com.google.gson.JsonElement;
import com.misterd.fieldkit.FieldKit;
import com.misterd.fieldkit.util.FieldKitFeatures;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(value = RecipeManager.class, priority = 900)
public abstract class RecipeManagerMixin {

    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("HEAD"))
    private void fieldkit$removeDisabledRecipes(Map<ResourceLocation, JsonElement> recipes, ResourceManager resourceManager, ProfilerFiller profiler, CallbackInfo ci) {
        recipes.entrySet().removeIf(recipe -> recipe.getKey().getNamespace().equals(FieldKit.MOD_ID) && fieldkit$isDisabled(recipe.getValue()));
    }

    @Unique
    private static boolean fieldkit$isDisabled(JsonElement recipe) {
        if (!recipe.isJsonObject() || !GsonHelper.isObjectNode(recipe.getAsJsonObject(), "result")) return false;

        String result = GsonHelper.getAsString(recipe.getAsJsonObject().getAsJsonObject("result"), "id", "");
        ResourceLocation id = ResourceLocation.tryParse(result);
        return id != null && !FieldKitFeatures.isEnabled(BuiltInRegistries.ITEM.get(id));
    }
}