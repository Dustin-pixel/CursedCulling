package com.cursedculling.client;

import com.cursedculling.CursedCulling;
import com.cursedculling.entity.CurseEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Placeholder renderer: a humanoid body with a curse texture. Size comes from the SCALE
 * attribute, so higher-grade curses are bigger automatically. Swap in a custom model
 * (Blockbench → Java export) when you have one.
 */
public class CurseRenderer extends HumanoidMobRenderer<CurseEntity, HumanoidModel<CurseEntity>> {
    private static final ResourceLocation TEXTURE = CursedCulling.id("textures/entity/curse.png");

    public CurseRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5f);
    }

    @Override
    public ResourceLocation getTextureLocation(CurseEntity entity) {
        return TEXTURE;
    }
}
