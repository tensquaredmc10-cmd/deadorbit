package com.deadorbit.registry;

import com.deadorbit.DeadOrbit;
import com.deadorbit.crafting.Station;
import com.deadorbit.crafting.StationRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, DeadOrbit.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, DeadOrbit.MODID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<StationRecipe>> FABRICATING = TYPES.register("fabricating", () -> RecipeType.simple(DeadOrbit.id("fabricating")));
    public static final DeferredHolder<RecipeType<?>, RecipeType<StationRecipe>> PURIFYING = TYPES.register("purifying", () -> RecipeType.simple(DeadOrbit.id("purifying")));

    public static final DeferredHolder<RecipeSerializer<?>, StationRecipe.Serializer> FABRICATING_SERIALIZER = SERIALIZERS.register("fabricating", () -> new StationRecipe.Serializer(Station.FABRICATOR));
    public static final DeferredHolder<RecipeSerializer<?>, StationRecipe.Serializer> PURIFYING_SERIALIZER = SERIALIZERS.register("purifying", () -> new StationRecipe.Serializer(Station.PURIFIER));

    private ModRecipes() {}
}
