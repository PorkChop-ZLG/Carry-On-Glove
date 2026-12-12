package com.zonlong.carryonglove.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.zonlong.carryonglove.CarryOnGlove;
import com.zonlong.carryonglove.compat.CuriosCompat;
import com.zonlong.carryonglove.registry.ModItems;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import tschipp.carryon.common.carry.CarryOnDataManager;

final class GloveLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            CarryOnGlove.MOD_ID, "textures/entity/carryon_glove.png");
    private final Pair gloves;
    private final Pair armored;

    static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer renderer) {
                renderer.addLayer(new GloveLayer(renderer, skin == PlayerSkin.Model.SLIM));
            }
        }
    }

    private GloveLayer(PlayerRenderer renderer, boolean slim) {
        super(renderer);
        // Skin sleeves extend 0.25 pixels. Chest armor uses the wide arm mesh plus 1 pixel.
        gloves = Pair.bake(slim, 0.32F);
        armored = Pair.bake(false, 1.06F);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float limbSwing, float limbAmount, float partialTick, float age, float yaw, float pitch) {
        if (player.isInvisible() || player.isSpectator() || CarryOnDataManager.getCarryData(player).isCarrying()) {
            return;
        }
        boolean showGloves = player.getMainHandItem().is(ModItems.CARRYON_GLOVE.get())
                || (CarryOnGlove.CURIOS_LOADED && CuriosCompat.hasVisibleGlove(player));
        if (!showGloves) {
            return;
        }

        Pair pair = player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ArmorItem ? armored : gloves;
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        renderGlove(pair.left, getParentModel().leftArm, pose, buffer, light);
        renderGlove(pair.right, getParentModel().rightArm, pose, buffer, light);
    }

    private static void renderGlove(ModelPart glove, ModelPart arm, PoseStack pose, VertexConsumer buffer, int light) {
        if (arm.visible) {
            glove.copyFrom(arm);
            glove.render(pose, buffer, light, OverlayTexture.NO_OVERLAY);
        }
    }

    private record Pair(ModelPart left, ModelPart right) {
        static Pair bake(boolean slim, float padding) {
            MeshDefinition mesh = new MeshDefinition();
            int width = slim ? 3 : 4;
            int u = slim ? 16 : 0;
            for (boolean left : new boolean[]{true, false}) {
                float x = left ? -1 : 1 - width;
                mesh.getRoot().addOrReplaceChild(left ? "left" : "right", CubeListBuilder.create().mirror(left)
                        .texOffs(u, 0).addBox(x, 6, -2, width, 4, 4, new CubeDeformation(padding))
                        .texOffs(u, 8).addBox(x, 4.5F, -2, width, 2, 4,
                                new CubeDeformation(padding + 0.2F, 0.1F, padding + 0.2F)), PartPose.ZERO);
            }
            ModelPart root = LayerDefinition.create(mesh, 32, 16).bakeRoot();
            return new Pair(root.getChild("left"), root.getChild("right"));
        }
    }
}
