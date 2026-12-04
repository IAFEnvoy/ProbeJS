package moe.wolfgirl.probejs.mixins;

import moe.wolfgirl.probejs.GameStates;
import moe.wolfgirl.probejs.ProbeConfig;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RecipeManager.class, priority = 900)
public class RecipeManagerMixin {
    @Inject(method = "apply", at = @At("HEAD"))
    private void apply(RecipeMap recipes, ResourceManager resourceManager, ProfilerFiller profiler, CallbackInfo ci) {
        if (!ProbeConfig.INSTANCE.enabled.get()) return;
        GameStates.RECIPE_IDS.clear();
        for (RecipeHolder<?> holder : recipes.values()) {
            Identifier key = holder.id().identifier();
            if (!key.getPath().startsWith("kjs_")) {
                GameStates.RECIPE_IDS.add(key.toString());
            }
        }
    }
}
