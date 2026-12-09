package com.deadorbit.client;

import com.deadorbit.entity.DOZombie;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class DOZombieRenderer<T extends DOZombie> extends GeoEntityRenderer<T> {
    public DOZombieRenderer(EntityRendererProvider.Context ctx, String name, float scale, float shadow) {
        super(ctx, new DOZombieModel<>(name));
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
        withScale(scale);
        this.shadowRadius = shadow;
    }
}
