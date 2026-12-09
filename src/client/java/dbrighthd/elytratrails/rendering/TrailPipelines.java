package dbrighthd.elytratrails.rendering;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import dbrighthd.elytratrails.config.ConfigManager;
import dbrighthd.elytratrails.util.ShaderChecksUtil;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.VariantValuesList;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.function.BiFunction;


public class TrailPipelines {


    private static final VariantValuesList<EntityRenderPipelineVariant> VALUES = new VariantValuesList<>();
    public static final EntityRenderPipelineVariant TRANSLUCENT_EMISSIVE_UNLIT = VALUES.add(
            new EntityRenderPipelineVariant(
                    "elytratrails_translucent_emissive_unlit",
                    new ColorTargetState(BlendFunction.TRANSLUCENT),
                    new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true),
                    EntityRenderPipelineVariant.Lighting.NONE,
                    true,
                    true,
                    true,
                    false,
                    false,
                    true,
                    false,
                    false,
                    false
            )
    );

    public static final EntityRenderPipelineVariant TRANSLUCENT = VALUES.add(
            new EntityRenderPipelineVariant(
                    "elytratrails_translucent_lit",
                    new ColorTargetState(BlendFunction.TRANSLUCENT),
                    new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true),
                    EntityRenderPipelineVariant.Lighting.PER_FACE,
                    true,
                    true,
                    true,
                    false,
                    false,
                    false,
                    false,
                    false,
                    false
            )
    );



    public static final EntityRenderPipelineVariant CUTOUT_EMISSIVE_UNLIT = VALUES.add(
            new EntityRenderPipelineVariant(
                    "elytratrails_cutout_emissive_unlit",
                    ColorTargetState.DEFAULT,
                    DepthStencilState.DEFAULT,
                    EntityRenderPipelineVariant.Lighting.NONE,
                    true,
                    true,
                    true,
                    false,
                    false,
                    true,
                    false,
                    false,
                    false
            )
    );

    public static final EntityRenderPipelineVariant CUTOUT = VALUES.add(
            new EntityRenderPipelineVariant(
                    "elytratrails_cutout_lit",
                    ColorTargetState.DEFAULT,
                    DepthStencilState.DEFAULT,
                    EntityRenderPipelineVariant.Lighting.PER_FACE,
                    true,
                    true,
                    true,
                    false,
                    false,
                    false,
                    false,
                    false,
                    false
            )
    );

    private static final BiFunction<Identifier, Boolean, RenderType> ENTITY_TRANSLUCENT_EMISSIVE_UNLIT = Util.memoize(
            (texture, affectsOutline) -> {
                RenderSetup state = RenderSetup.builder(
                                stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(TRANSLUCENT_EMISSIVE_UNLIT, stage))
                        )
                        .withTexture("Sampler0", texture)
                        .useOverlay()
                        .affectsCrumbling()
                        .sortOnUpload()
                        .setOutline(affectsOutline ? RenderSetup.OutlineProperty.AFFECTS_OUTLINE : RenderSetup.OutlineProperty.NONE)
                        .createRenderSetup();
                return RenderType.create("elytratrails_entity_translucent_emissive_unlit", state);
            });

    private static final BiFunction<Identifier, Boolean, RenderType> ENTITY_TRANSLUCENT = Util.memoize(
            (texture, affectsOutline) -> {
                RenderSetup state = RenderSetup.builder(
                                stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(TRANSLUCENT, stage))
                        )
                        .withTexture("Sampler0", texture)
                        .useOverlay()
                        .affectsCrumbling()
                        .sortOnUpload()
                        .setOutline(affectsOutline ? RenderSetup.OutlineProperty.AFFECTS_OUTLINE : RenderSetup.OutlineProperty.NONE)
                        .createRenderSetup();
                return RenderType.create("elytratrails_entity_translucent", state);
            });

    private static final BiFunction<Identifier, Boolean, RenderType> ENTITY_CUTOUT_EMISSIVE_UNLIT = Util.memoize(
            (texture, affectsOutline) -> {
                RenderSetup state = RenderSetup.builder(
                                stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(CUTOUT_EMISSIVE_UNLIT, stage))
                        )
                        .withTexture("Sampler0", texture)
                        .useOverlay()
                        .affectsCrumbling()
                        .sortOnUpload()
                        .setOutline(affectsOutline ? RenderSetup.OutlineProperty.AFFECTS_OUTLINE : RenderSetup.OutlineProperty.NONE)
                        .createRenderSetup();
                return RenderType.create("elytratrails_entity_cutout_emissive_unlit", state);
            });
    private static final BiFunction<Identifier, Boolean, RenderType> ENTITY_CUTOUT = Util.memoize(
            (texture, affectsOutline) -> {
                RenderSetup state = RenderSetup.builder(
                                stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(CUTOUT, stage))
                        )
                        .withTexture("Sampler0", texture)
                        .useOverlay()
                        .affectsCrumbling()
                        .sortOnUpload()
                        .setOutline(affectsOutline ? RenderSetup.OutlineProperty.AFFECTS_OUTLINE : RenderSetup.OutlineProperty.NONE)
                        .createRenderSetup();
                return RenderType.create("elytratrails_entity_cutout", state);
            });
    public static RenderType entityTranslucentEmissiveUnlit(Identifier texture) {
        return ENTITY_TRANSLUCENT_EMISSIVE_UNLIT.apply(texture,true);
    }

    public static RenderType entityCutoutEmissiveUnlit(Identifier texture) {
        return ENTITY_CUTOUT_EMISSIVE_UNLIT.apply(texture,true);
    }

    public static RenderType entityTranslucentCull(Identifier texture) {
        return ENTITY_TRANSLUCENT.apply(texture,true);
    }

    @SuppressWarnings("unused")
    public static RenderType entityCutoutLit(Identifier texture) {
        return ENTITY_CUTOUT.apply(texture,true);
    }

    public static void init() {
    }

}
