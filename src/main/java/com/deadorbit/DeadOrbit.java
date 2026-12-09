package com.deadorbit;

import com.deadorbit.config.DeadOrbitConfig;
import com.deadorbit.registry.*;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(DeadOrbit.MODID)
public final class DeadOrbit {
    public static final String MODID = "deadorbit";
    public static final Logger LOG = LogUtils.getLogger();

    public DeadOrbit(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, DeadOrbitConfig.SPEC, "deadorbit-common.toml");
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModArmorMaterials.MATERIALS.register(modBus);
        ModRecipes.TYPES.register(modBus);
        ModRecipes.SERIALIZERS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModComponents.COMPONENTS.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModAttachments.ATTACHMENTS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModLootModifiers.MODIFIERS.register(modBus);
        LOG.info("DEAD ORBIT: Pod 07 online.");
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
