package com.deadorbit.client;

import com.deadorbit.DeadOrbit;
import com.deadorbit.entity.DOZombie;
import com.deadorbit.entity.zombie.DroneHost;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class DOZombieModel<T extends DOZombie> extends DefaultedEntityGeoModel<T> {
    private final String name;
    private final ResourceLocation evolvedTex;

    public DOZombieModel(String name) {
        super(DeadOrbit.id(name), true);
        this.name = name;
        this.evolvedTex = DeadOrbit.id("textures/entity/" + name + "_evolved.png");
    }

    @Override
    public ResourceLocation getTextureResource(T animatable) {
        return animatable.isEvolved() ? evolvedTex : super.getTextureResource(animatable);
    }

    @Override
    public void setCustomAnimations(T animatable, long instanceId, AnimationState<T> state) {
        super.setCustomAnimations(animatable, instanceId, state);
        if (animatable instanceof DroneHost host) {
            GeoBone drone = getAnimationProcessor().getBone("drone");
            if (drone != null) drone.setHidden(!host.hasDrone());
        }
    }
}
