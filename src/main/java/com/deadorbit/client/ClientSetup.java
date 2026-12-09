package com.deadorbit.client;

import com.deadorbit.DeadOrbit;
import com.deadorbit.entity.DOZombie;
import com.deadorbit.registry.ModEntities;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

import java.util.function.Supplier;

@EventBusSubscriber(modid = DeadOrbit.MODID, value = Dist.CLIENT)
public final class ClientSetup {
    public static final KeyMapping DODGE = new KeyMapping("key.deadorbit.dodge", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.deadorbit");

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        geo(e, ModEntities.KEEPER, "keeper", 1f, 0.5f);
        geo(e, ModEntities.BURNOUT, "burnout", 1f, 0.5f);
        geo(e, ModEntities.PLATED, "plated", 1.05f, 0.6f);
        geo(e, ModEntities.SPITTER, "spitter", 1f, 0.5f);
        geo(e, ModEntities.SHRIEKER, "shrieker", 1f, 0.5f);
        geo(e, ModEntities.LEAPER, "leaper", 1f, 0.6f);
        geo(e, ModEntities.GHOST, "ghost", 1f, 0.3f);
        geo(e, ModEntities.DRONE_HOST, "drone_host", 1f, 0.5f);
        geo(e, ModEntities.SECURITY_DRONE, "security_drone", 1f, 0.3f);
        geo(e, ModEntities.CRAWLER, "crawler", 1f, 0.35f);
        geo(e, ModEntities.JUGGERNAUT, "juggernaut", 1f, 1.1f);
        geo(e, ModEntities.HIVE_NODE, "hive_node", 1f, 1.0f);
        e.registerEntityRenderer(ModEntities.ACID_GLOB.get(), ThrownItemRenderer::new);
        e.registerEntityRenderer(ModEntities.SURVIVOR.get(), SurvivorRenderer::new);
        geo(e, ModEntities.LATTICE_CONDUIT, "lattice_conduit", 1f, 0.6f);
        e.registerEntityRenderer(ModEntities.KEEPER_OF_ALL.get(), BossRenderer::new);
        e.registerEntityRenderer(ModEntities.HOVER_BIKE.get(), ctx -> new software.bernie.geckolib.renderer.GeoEntityRenderer<>(ctx,
                new software.bernie.geckolib.model.DefaultedEntityGeoModel<com.deadorbit.entity.HoverBike>(DeadOrbit.id("hover_bike"))) {
            { addRenderLayer(new software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer<>(this)); shadowRadius = 0.7f; }
        });
        e.registerEntityRenderer(ModEntities.SCRAMBLER_GRENADE.get(), ThrownItemRenderer::new);
    }

    private static <T extends DOZombie> void geo(EntityRenderersEvent.RegisterRenderers e, Supplier<EntityType<T>> type, String name, float scale, float shadow) {
        e.registerEntityRenderer(type.get(), ctx -> new DOZombieRenderer<>(ctx, name, scale, shadow));
    }

    public static final KeyMapping WRIST_LASER = new KeyMapping("key.deadorbit.repulsor", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.deadorbit");
    public static final KeyMapping SHOULDER_ROCKET = new KeyMapping("key.deadorbit.use_power", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.categories.deadorbit");

    public static final KeyMapping CYCLE_POWER = new KeyMapping("key.deadorbit.cycle_power", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, "key.categories.deadorbit");

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent e) { e.register(DODGE); e.register(WRIST_LASER); e.register(SHOULDER_ROCKET); e.register(CYCLE_POWER); }

    @SubscribeEvent
    public static void hud(RegisterGuiLayersEvent e) { e.registerAboveAll(DeadOrbit.id("vitals"), Hud::render); }

    private ClientSetup() {}
}
