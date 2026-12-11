package dev.afana.minecoloniesbeauty.composter;

import com.electronwill.nightconfig.core.CommentedConfig;
import dev.afana.minecoloniesbeauty.ServerConfig;
import dev.afana.minecoloniesbeauty.mixin.SafeStockRequestMixin;
import org.junit.jupiter.api.Test;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import static org.junit.jupiter.api.Assertions.*;

/** Executes the callback logic; does not substitute for a transformed Forge runtime test. */
class PendingStockReserveTest {
    private static class RequestHook extends SafeStockRequestMixin { }

    private int effective(RequestHook request, int stored) throws Exception {
        var callback = new CallbackInfoReturnable<Integer>("getLeftOver", true, stored);
        var method = SafeStockRequestMixin.class.getDeclaredMethod("beauty$effectiveReserve", CallbackInfoReturnable.class);
        method.setAccessible(true);
        method.invoke(request, callback);
        return callback.getReturnValue();
    }

    @Test void disablingAndReenablingUsesFallbackWithoutDiscardingOverride() throws Exception {
        ServerConfig.SPEC.setConfig(CommentedConfig.inMemory());
        try {
            for (int stored : new int[]{0, 4, 128}) {
                var request = new RequestHook();
                request.beautyFallback(64);
                ServerConfig.COMPOSTER_STOCK.set(true);
                assertEquals(stored, effective(request, stored));
                ServerConfig.COMPOSTER_STOCK.set(false);
                assertEquals(64, effective(request, stored));
                ServerConfig.CRUSHER_PROCESSING.set(true);
                assertEquals(64, effective(request, stored));
                ServerConfig.CRUSHER_PROCESSING.set(false);
                assertEquals(64, effective(request, stored));
                ServerConfig.COMPOSTER_STOCK.set(true);
                assertEquals(stored, effective(request, stored));
                assertEquals(64, request.beautyFallback());
            }
        } finally {
            ServerConfig.COMPOSTER_STOCK.set(true);
            ServerConfig.CRUSHER_PROCESSING.set(true);
        }
    }

    @Test void unmarkedNativeAndCrusherRequestsKeepTheirOwnReserve() throws Exception {
        ServerConfig.SPEC.setConfig(CommentedConfig.inMemory());
        try {
            ServerConfig.COMPOSTER_STOCK.set(false);
            assertEquals(37, effective(new RequestHook(), 37));
        } finally {
            ServerConfig.COMPOSTER_STOCK.set(true);
        }
    }
}
