package com.deadorbit.crafting;

import com.deadorbit.registry.ModRecipes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.List;

/** A Fabricator/Purifier recipe: pull counted ingredients straight from the player's inventory. */
public record StationRecipe(Station station, List<SizedIngredient> inputs, ItemStack result) implements Recipe<RecipeInput> {
    @Override public boolean matches(RecipeInput input, Level level) { return false; }
    @Override public ItemStack assemble(RecipeInput input, HolderLookup.Provider reg) { return result.copy(); }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(HolderLookup.Provider reg) { return result; }
    @Override public boolean isSpecial() { return true; }
    @Override public RecipeSerializer<?> getSerializer() { return station == Station.FABRICATOR ? ModRecipes.FABRICATING_SERIALIZER.get() : ModRecipes.PURIFYING_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return station.type(); }

    public static class Serializer implements RecipeSerializer<StationRecipe> {
        private final MapCodec<StationRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, StationRecipe> stream;

        public Serializer(Station st) {
            codec = RecordCodecBuilder.mapCodec(i -> i.group(
                    SizedIngredient.FLAT_CODEC.listOf().fieldOf("ingredients").forGetter(StationRecipe::inputs),
                    ItemStack.STRICT_CODEC.fieldOf("result").forGetter(StationRecipe::result)
            ).apply(i, (in, out) -> new StationRecipe(st, in, out)));
            stream = StreamCodec.composite(
                    SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()), StationRecipe::inputs,
                    ItemStack.STREAM_CODEC, StationRecipe::result,
                    (in, out) -> new StationRecipe(st, in, out));
        }

        @Override public MapCodec<StationRecipe> codec() { return codec; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, StationRecipe> streamCodec() { return stream; }
    }
}
