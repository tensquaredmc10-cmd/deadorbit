package com.deadorbit.client;

import com.deadorbit.DeadOrbit;
import com.deadorbit.item.DOArmorItem;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class DOArmorRenderer extends GeoArmorRenderer<DOArmorItem> {
    private DOArmorRenderer(String set) {
        super(new DefaultedItemGeoModel<>(DeadOrbit.id("armor/" + set)));
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    public static DOArmorRenderer create(String set) { return new DOArmorRenderer(set); }
}
