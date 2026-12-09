package com.deadorbit.client;

import com.deadorbit.DeadOrbit;
import com.deadorbit.entity.Survivor;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SurvivorRenderer extends GeoEntityRenderer<Survivor> {
    public SurvivorRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<>(DeadOrbit.id("survivor"), true) {
            @Override
            public ResourceLocation getTextureResource(Survivor s) { return DeadOrbit.id("textures/entity/survivor_" + s.survivorName() + ".png"); }
        });
        this.shadowRadius = 0.5f;
    }
}
