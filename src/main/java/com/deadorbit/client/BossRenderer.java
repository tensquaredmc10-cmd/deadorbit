package com.deadorbit.client;

import com.deadorbit.DeadOrbit;
import com.deadorbit.boss.KeeperOfAll;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class BossRenderer extends GeoEntityRenderer<KeeperOfAll> {
    public BossRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<>(DeadOrbit.id("keeper_of_all"), true));
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
        this.shadowRadius = 1.6f;
    }
}
