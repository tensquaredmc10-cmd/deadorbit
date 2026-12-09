package com.deadorbit.crafting;

import com.deadorbit.registry.ModRecipes;
import net.minecraft.world.item.crafting.RecipeType;

public enum Station {
    FABRICATOR("fabricating"), PURIFIER("purifying");

    public final String recipeName;
    Station(String recipeName) { this.recipeName = recipeName; }

    public RecipeType<StationRecipe> type() {
        return this == FABRICATOR ? ModRecipes.FABRICATING.get() : ModRecipes.PURIFYING.get();
    }
}
