package turt1s.chatscrolllock.mixin;

import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Keeps the chat where you scrolled it when new messages arrive or the chat
 * is rebuilt (duplicate stacking, deleted messages), instead of snapping back.
 */
@Mixin(value = ChatHud.class, priority = 500)
public abstract class ChatHudMixin {
    @Shadow private int scrolledLines;
    @Shadow private boolean hasUnreadNewMessages;
    @Shadow private List<ChatHudLine.Visible> visibleMessages;
    @Shadow public abstract boolean isChatFocused();
    @Shadow public abstract int getVisibleLineCount();

    @Unique private int csl$addDepth;
    @Unique private int csl$refreshDepth;
    @Unique private int csl$savedScroll;
    @Unique private int csl$added;
    @Unique private boolean csl$focused;
    @Unique private int csl$refreshSaved;

    @Unique
    private void csl$apply(int target) {
        int max = Math.max(0, visibleMessages.size() - getVisibleLineCount());
        scrolledLines = Math.max(0, Math.min(target, max));
        hasUnreadNewMessages = scrolledLines > 0;
    }

    @Inject(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V", at = @At("HEAD"))
    private void csl$addHead(Text message, MessageSignatureData sig, MessageIndicator ind, CallbackInfo ci) {
        if (csl$addDepth++ == 0) {
            csl$savedScroll = scrolledLines;
            csl$added = 0;
            csl$focused = isChatFocused();
        }
    }

    @Inject(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V", at = @At("RETURN"))
    private void csl$addReturn(Text message, MessageSignatureData sig, MessageIndicator ind, CallbackInfo ci) {
        if (--csl$addDepth == 0 && csl$focused && csl$savedScroll > 0) {
            csl$apply(csl$savedScroll + csl$added);
        }
        if (csl$addDepth < 0) csl$addDepth = 0;
    }

    @Inject(method = "addVisibleMessage", at = @At(value = "INVOKE", target = "Ljava/util/List;addFirst(Ljava/lang/Object;)V"))
    private void csl$countLine(ChatHudLine line, CallbackInfo ci) {
        if (csl$refreshDepth == 0) csl$added++;
    }

    @Inject(method = "refresh", at = @At("HEAD"))
    private void csl$refreshHead(CallbackInfo ci) {
        if (csl$refreshDepth++ == 0) csl$refreshSaved = scrolledLines;
    }

    @Inject(method = "refresh", at = @At("RETURN"))
    private void csl$refreshReturn(CallbackInfo ci) {
        if (--csl$refreshDepth == 0 && csl$addDepth == 0) {
            if (csl$refreshSaved > 0) csl$apply(csl$refreshSaved);
            else scrolledLines = 0;
        }
        if (csl$refreshDepth < 0) csl$refreshDepth = 0;
    }
}
