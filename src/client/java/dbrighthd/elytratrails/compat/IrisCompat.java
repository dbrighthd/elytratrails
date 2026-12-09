package dbrighthd.elytratrails.compat;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dbrighthd.elytratrails.rendering.TrailPipelines;
import net.fabricmc.loader.api.FabricLoader;
import net.irisshaders.iris.api.v0.IrisApi;
import net.irisshaders.iris.api.v0.IrisProgram;
import net.irisshaders.iris.pipeline.IrisPipelines;
import net.irisshaders.iris.pipeline.programs.ShaderKey;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;

import static dbrighthd.elytratrails.ElytraTrailsClient.getConfig;

public class IrisCompat {
    static {
        if (!FabricLoader.getInstance().isModLoaded("iris")) {
            throw new RuntimeException("iris isn't loaded.");
        }
    }

    public static void registerPipelines() {
        if (getConfig().alwaysGlowWhenShaderTranslucent) {
            IrisApi.getInstance().assignPipeline(entityPipeline(TrailPipelines.TRANSLUCENT), IrisProgram.EMISSIVE_ENTITIES);
        } else {
            IrisApi.getInstance().assignPipeline(entityPipeline(TrailPipelines.TRANSLUCENT), IrisProgram.ENTITIES_TRANSLUCENT);
        }
        IrisApi.getInstance().assignPipeline(entityPipeline(TrailPipelines.CUTOUT_EMISSIVE_UNLIT), IrisProgram.EMISSIVE_ENTITIES);
        IrisApi.getInstance().assignPipeline(entityPipeline(TrailPipelines.TRANSLUCENT_EMISSIVE_UNLIT), IrisProgram.EMISSIVE_ENTITIES);
        IrisApi.getInstance().assignPipeline(entityPipeline(TrailPipelines.CUTOUT), IrisProgram.ENTITIES);
    }

    public static boolean isShadowPassing() {
        return IrisApi.getInstance().isRenderingShadowPass();
    }

    public static boolean isUsingShaders() {
        return IrisApi.getInstance().isShaderPackInUse();
    }

    private static RenderPipeline entityPipeline(EntityRenderPipelineVariant variant) {
        return RenderPipelines.entity(new RenderPipelines.EntityParameters(variant, null));
    }


}
