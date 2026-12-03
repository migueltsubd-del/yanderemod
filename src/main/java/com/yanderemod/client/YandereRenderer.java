package com.yanderemod.client;

import com.yanderemod.YandereEntity;
import com.yanderemod.YandereMod;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Dibuja a la companera con modelo de jugador (brazos delgados) y la skin del personaje elegido. */
public class YandereRenderer extends HumanoidMobRenderer<YandereEntity, PlayerModel<YandereEntity>> {

    public YandereRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(YandereEntity entity) {
        return new ResourceLocation(
                YandereMod.MODID, "textures/entity/" + entity.getCharacter().id + ".png");
    }
}
