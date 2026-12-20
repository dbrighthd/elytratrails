package dbrighthd.elytratrails.compat.etf;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import traben.entity_texture_features.ETFApi;

public final class EtfUtil {
    private EtfUtil() {}

    @Nullable
    public static String getTextureVariantFromEntity(
            @NotNull Entity entity,
            @NotNull Identifier baseTexture
    ) {
        try {
            String selectedPath = ETFApi.getCurrentETFVariantTextureOfEntity(entity, baseTexture).getPath();
            int selectedExtension = selectedPath.lastIndexOf('.');
            return selectedExtension >= 0 ? selectedPath.substring(0, selectedExtension) : selectedPath;
        } catch (Throwable ignored) {
            return null;
        }
    }

    @NotNull
    @SuppressWarnings("unchecked")
    public static <S extends LivingEntityRenderState> Identifier getTexture(
            @NotNull LivingEntityRenderer<?, S, ?> renderer,
            @NotNull EntityRenderState state
    ) {
        return renderer.getTextureLocation((S) state);
    }
}
