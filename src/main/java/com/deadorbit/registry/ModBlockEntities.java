package com.deadorbit.registry;

import com.deadorbit.DeadOrbit;
import com.deadorbit.block.TerminalBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, DeadOrbit.MODID);

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TerminalBlockEntity>> TERMINAL = BLOCK_ENTITIES.register("terminal",
            () -> BlockEntityType.Builder.of(TerminalBlockEntity::new, ModBlocks.TERMINAL.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.deadorbit.block.AutoTurretBlockEntity>> AUTO_TURRET = BLOCK_ENTITIES.register("auto_turret",
            () -> BlockEntityType.Builder.of(com.deadorbit.block.AutoTurretBlockEntity::new, ModBlocks.AUTO_TURRET.get()).build(null));

    private ModBlockEntities() {}
}
