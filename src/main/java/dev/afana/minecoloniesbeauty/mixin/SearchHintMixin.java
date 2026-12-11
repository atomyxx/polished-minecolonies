package dev.afana.minecoloniesbeauty.mixin;

import com.ldtteam.blockui.BOGuiGraphics;
import com.ldtteam.blockui.controls.TextField;
import dev.afana.minecoloniesbeauty.client.composter.ComposterWindow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TextField.class, remap = false)
public abstract class SearchHintMixin {
    @Inject(method = "drawSelf", at = @At("RETURN"))
    private void beauty$searchHint(BOGuiGraphics graphics, double mouseX, double mouseY, CallbackInfo callback) {
        TextField field = (TextField) (Object) this;
        if (field.getText().isEmpty() && (field.getID().equals("beautySearch")
            || field.getID().equals("search") && field.getWindow() instanceof dev.afana.minecoloniesbeauty.client.tavern.TavernGuestsWindow
            || field.getID().equals("input") && field.getWindow() instanceof ComposterWindow)) {
            graphics.drawString("Search", field.getX(), field.getY(),
                0xFF888888, false);
        }
    }
}


