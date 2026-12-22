package turt1s.pvptweaks.mixin;

import net.minecraft.client.GuiMessage;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import turt1s.pvptweaks.TweaksConfig;

import java.util.List;

/**
 * Chat Scroll Lock: keeps the chat where you scrolled it when new messages arrive or the chat
 * is rebuilt (duplicate stacking, deleted messages), instead of snapping back.
 */
@Mixin(value = ChatComponent.class, priority = 500)
public abstract class ChatComponentMixin {
    @Shadow private int chatScrollbarPos;
    @Shadow private boolean newMessageSinceScroll;
    @Shadow private List<GuiMessage.Line> trimmedMessages;
    @Shadow public abstract boolean isChatFocused();
    @Shadow public abstract int getLinesPerPage();

    @Unique private int csl$addDepth;
    @Unique private int csl$refreshDepth;
    @Unique private int csl$savedScroll;
    @Unique private int csl$added;
    @Unique private boolean csl$focused;
    @Unique private int csl$refreshSaved;

    @Unique
    private void csl$apply(int target) {
        int max = Math.max(0, trimmedMessages.size() - getLinesPerPage());
        chatScrollbarPos = Math.max(0, Math.min(target, max));
        newMessageSinceScroll = chatScrollbarPos > 0;
    }

    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V", at = @At("HEAD"))
    private void csl$addHead(Component message, MessageSignature sig, GuiMessageTag tag, CallbackInfo ci) {
        if (csl$addDepth++ == 0) {
            csl$savedScroll = chatScrollbarPos;
            csl$added = 0;
            csl$focused = isChatFocused();
        }
    }

    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V", at = @At("RETURN"))
    private void csl$addReturn(Component message, MessageSignature sig, GuiMessageTag tag, CallbackInfo ci) {
        if (--csl$addDepth == 0 && csl$focused && csl$savedScroll > 0 && TweaksConfig.chatScrollLock) {
            csl$apply(csl$savedScroll + csl$added);
        }
        if (csl$addDepth < 0) csl$addDepth = 0;
    }

    @Inject(method = "addMessageToDisplayQueue", at = @At(value = "INVOKE", target = "Ljava/util/List;addFirst(Ljava/lang/Object;)V"))
    private void csl$countLine(GuiMessage message, CallbackInfo ci) {
        if (csl$refreshDepth == 0) csl$added++;
    }

    @Inject(method = "refreshTrimmedMessages", at = @At("HEAD"))
    private void csl$refreshHead(CallbackInfo ci) {
        if (csl$refreshDepth++ == 0) csl$refreshSaved = chatScrollbarPos;
    }

    @Inject(method = "refreshTrimmedMessages", at = @At("RETURN"))
    private void csl$refreshReturn(CallbackInfo ci) {
        if (--csl$refreshDepth == 0 && csl$addDepth == 0 && TweaksConfig.chatScrollLock) {
            if (csl$refreshSaved > 0) csl$apply(csl$refreshSaved);
            else chatScrollbarPos = 0;
        }
        if (csl$refreshDepth < 0) csl$refreshDepth = 0;
    }
}
