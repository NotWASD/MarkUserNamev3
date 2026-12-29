package dev.markuser.mixin;

import dev.markuser.MarkUser;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void markuser$addText(Entity entity, EntityRenderState state, float partialTick, CallbackInfo ci) {
        if (!(entity instanceof Player player) || state.nameTag == null) return;
        String text = MarkUser.MARKS.get(player.getGameProfile().name().toLowerCase(Locale.ROOT));
        if (text == null) return;
        state.nameTag = state.nameTag.copy()
                .append(Component.literal(" [" + text + "]").withStyle(ChatFormatting.YELLOW));
    }
}
