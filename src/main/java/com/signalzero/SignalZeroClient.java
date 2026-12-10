package com.signalzero;

import com.signalzero.entity.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

public class SignalZeroClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.MOTORCYCLE, VehicleRenderer::new);
        EntityRendererRegistry.register(ModEntities.HUMMER, VehicleRenderer::new);
        EntityRendererRegistry.register(ModEntities.KAMAZ, VehicleRenderer::new);
        EntityRendererRegistry.register(ModEntities.BTR, VehicleRenderer::new);

        EntityRendererRegistry.register(ModEntities.FREQ_STALKER, MonsterRenderer::new);
        EntityRendererRegistry.register(ModEntities.PERIMETER_SHADOW, MonsterRenderer::new);
        EntityRendererRegistry.register(ModEntities.MIMIC, MonsterRenderer::new);
        EntityRendererRegistry.register(ModEntities.FINAL_ENTITY, BossRenderer::new);
    }

    private static void box(BlockRenderManager brm, MatrixStack m, VertexConsumerProvider vc, BlockState s, float x, float y, float z, float sx, float sy, float sz, int l) {
        m.push();
        m.translate(x - sx / 2f, y, z - sz / 2f);
        m.scale(sx, sy, sz);
        brm.renderBlockAsEntity(s, m, vc, l, OverlayTexture.DEFAULT_UV);
        m.pop();
    }

    public static class VehicleRenderer extends EntityRenderer<SignalVehicleEntity> {
        private final BlockRenderManager brm;
        public VehicleRenderer(EntityRendererFactory.Context ctx) { super(ctx); this.brm = ctx.getBlockRenderManager(); }

        @Override
        public void render(SignalVehicleEntity e, float yaw, float tickDelta, MatrixStack m, VertexConsumerProvider vc, int l) {
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-e.getYaw()));
            BlockState tire = Blocks.BLACK_CONCRETE.getDefaultState();
            BlockState armor = Blocks.GREEN_TERRACOTTA.getDefaultState();
            BlockState metal = Blocks.IRON_BLOCK.getDefaultState();
            BlockState glass = Blocks.TINTED_GLASS.getDefaultState();
            BlockState light = Blocks.GLOWSTONE.getDefaultState();

            switch (e.vehicleType) {
                case 1 -> { // Мотоцикл
                    box(brm, m, vc, tire, 0, 0, 0.8f, 0.3f, 0.7f, 0.7f, l);
                    box(brm, m, vc, tire, 0, 0, -0.8f, 0.3f, 0.7f, 0.7f, l);
                    box(brm, m, vc, Blocks.RED_CONCRETE.getDefaultState(), 0, 0.5f, 0, 0.45f, 0.5f, 1.5f, l);
                    box(brm, m, vc, metal, 0, 1.0f, 0.5f, 0.9f, 0.15f, 0.15f, l);
                    box(brm, m, vc, light, 0, 0.85f, 0.8f, 0.25f, 0.25f, 0.2f, 15728880);
                }
                case 2 -> { // Хаммер H1
                    for (float wx : new float[]{-1.1f, 1.1f})
                        for (float wz : new float[]{-1.3f, 1.3f})
                            box(brm, m, vc, tire, wx, 0, wz, 0.45f, 0.9f, 0.9f, l);
                    box(brm, m, vc, armor, 0, 0.55f, 0, 2.2f, 0.8f, 3.8f, l);
                    box(brm, m, vc, armor, 0, 1.35f, -0.3f, 2.1f, 0.75f, 2.3f, l);
                    box(brm, m, vc, glass, 0, 1.4f, 0.86f, 1.8f, 0.5f, 0.1f, l);
                    box(brm, m, vc, light, -0.8f, 0.85f, 1.92f, 0.3f, 0.25f, 0.1f, 15728880);
                    box(brm, m, vc, light, 0.8f, 0.85f, 1.92f, 0.3f, 0.25f, 0.1f, 15728880);
                }
                case 3 -> { // КамАЗ Тайфун-К
                    for (float wx : new float[]{-1.25f, 1.25f})
                        for (float wz : new float[]{-2.1f, -0.8f, 1.8f})
                            box(brm, m, vc, tire, wx, 0, wz, 0.5f, 1.1f, 1.1f, l);
                    box(brm, m, vc, armor, 0, 0.7f, 0, 2.5f, 0.9f, 5.6f, l);
                    box(brm, m, vc, armor, 0, 1.6f, 1.8f, 2.4f, 1.2f, 1.8f, l);
                    box(brm, m, vc, Blocks.GRAY_CONCRETE.getDefaultState(), 0, 1.6f, -0.9f, 2.5f, 1.3f, 3.5f, l);
                    box(brm, m, vc, glass, 0, 1.85f, 2.72f, 2.1f, 0.6f, 0.1f, l);
                }
                case 4 -> { // БТР-82А с поворотной башней
                    for (float wx : new float[]{-1.35f, 1.35f})
                        for (float wz : new float[]{-2.2f, -0.8f, 0.8f, 2.2f})
                            box(brm, m, vc, tire, wx, 0, wz, 0.55f, 1.15f, 1.15f, l);
                    box(brm, m, vc, armor, 0, 0.7f, 0, 2.7f, 1.15f, 6.2f, l);
                    // Поворотная башня со стволом
                    m.push();
                    m.translate(0, 1.85f, 0.4f);
                    m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-(e.getTurretYaw() - e.getYaw())));
                    box(brm, m, vc, Blocks.POLISHED_DEEPSLATE.getDefaultState(), 0, 0, 0, 1.4f, 0.75f, 1.5f, l);
                    box(brm, m, vc, metal, 0, 0.3f, 1.6f, 0.22f, 0.22f, 2.2f, l);
                    m.pop();
                }
            }
            m.pop();
            super.render(e, yaw, tickDelta, m, vc, l);
        }

        @Override
        public Identifier getTexture(SignalVehicleEntity entity) { return Identifier.ofVanilla("textures/block/green_terracotta.png"); }
    }

    public static class MonsterRenderer extends EntityRenderer<SignalMonsterEntity> {
        private final BlockRenderManager brm;
        public MonsterRenderer(EntityRendererFactory.Context ctx) { super(ctx); this.brm = ctx.getBlockRenderManager(); }

        @Override
        public void render(SignalMonsterEntity e, float yaw, float tickDelta, MatrixStack m, VertexConsumerProvider vc, int l) {
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-e.getYaw()));
            BlockState dark = Blocks.BLACKSTONE.getDefaultState();
            BlockState eye = Blocks.PURPLE_CONCRETE.getDefaultState();
            if (e.monsterType == 3) { // Двойник в облике Стива
                box(brm, m, vc, Blocks.BLUE_CONCRETE.getDefaultState(), -0.2f, 0, 0, 0.35f, 0.9f, 0.35f, l);
                box(brm, m, vc, Blocks.BLUE_CONCRETE.getDefaultState(), 0.2f, 0, 0, 0.35f, 0.9f, 0.35f, l);
                box(brm, m, vc, Blocks.CYAN_CONCRETE.getDefaultState(), 0, 0.9f, 0, 0.8f, 0.9f, 0.4f, l);
                box(brm, m, vc, Blocks.TERRACOTTA.getDefaultState(), 0, 1.8f, 0, 0.6f, 0.6f, 0.6f, l);
            } else {
                float h = (e.monsterType == 2) ? 4.0f : 3.0f;
                box(brm, m, vc, dark, -0.35f, 0, 0, 0.3f, h * 0.5f, 0.3f, l);
                box(brm, m, vc, dark, 0.35f, 0, 0, 0.3f, h * 0.5f, 0.3f, l);
                box(brm, m, vc, Blocks.OBSIDIAN.getDefaultState(), 0, h * 0.5f, 0, 1.0f, h * 0.35f, 0.6f, l);
                box(brm, m, vc, dark, 0, h * 0.85f, 0, 0.75f, 0.7f, 0.75f, l);
                box(brm, m, vc, eye, -0.2f, h * 0.9f, 0.39f, 0.18f, 0.15f, 0.05f, 15728880);
                box(brm, m, vc, eye, 0.2f, h * 0.9f, 0.39f, 0.18f, 0.15f, 0.05f, 15728880);
            }
            m.pop();
            super.render(e, yaw, tickDelta, m, vc, l);
        }

        @Override
        public Identifier getTexture(SignalMonsterEntity entity) { return Identifier.ofVanilla("textures/block/blackstone.png"); }
    }

    public static class BossRenderer extends EntityRenderer<FinalBossEntity> {
        private final BlockRenderManager brm;
        public BossRenderer(EntityRendererFactory.Context ctx) { super(ctx); this.brm = ctx.getBlockRenderManager(); }

        @Override
        public void render(FinalBossEntity e, float yaw, float tickDelta, MatrixStack m, VertexConsumerProvider vc, int l) {
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(e.age * 0.5f));
            box(brm, m, vc, Blocks.OBSIDIAN.getDefaultState(), 0, 10, 0, 35, 55, 35, 15728880);
            box(brm, m, vc, Blocks.NETHERITE_BLOCK.getDefaultState(), 0, 30, 0, 95, 8, 95, 15728880);
            box(brm, m, vc, Blocks.REDSTONE_BLOCK.getDefaultState(), 0, 5, 0, 22, 10, 22, 15728880);
            m.pop();
            super.render(e, yaw, tickDelta, m, vc, l);
        }

        @Override
        public Identifier getTexture(FinalBossEntity entity) { return Identifier.ofVanilla("textures/block/obsidian.png"); }
    }
}
