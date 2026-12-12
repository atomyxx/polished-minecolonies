package dev.afana.minecoloniesbeauty.mixin;

import com.minecolonies.core.colony.buildings.workerbuildings.BuildingComposter;
import dev.afana.minecoloniesbeauty.composter.ComposterStock;
import dev.afana.minecoloniesbeauty.composter.StockRules;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.HashMap;
import java.util.Map;

@Mixin(value = BuildingComposter.class, remap = false)
public abstract class ComposterBuildingMixin implements ComposterStock {
    @Unique private final Map<String, Integer> beauty$stock = new HashMap<>();
    @Override public Map<String, Integer> beautyStock() { return beauty$stock; }
    @Inject(method = "serializeNBT(Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/nbt/CompoundTag;", at = @At("RETURN"))
    private void beauty$save(CallbackInfoReturnable<CompoundTag> callback) {
        CompoundTag values = new CompoundTag();
        beauty$stock.forEach(values::putInt);
        callback.getReturnValue().put("minecoloniesbeauty_stock", values);
    }
    @Inject(method = "deserializeNBT(Lnet/minecraft/core/HolderLookup$Provider;Lnet/minecraft/nbt/CompoundTag;)V", at = @At("RETURN"))
    private void beauty$load(net.minecraft.core.HolderLookup.Provider registries, CompoundTag tag, CallbackInfo callback) {
        beauty$stock.clear();
        CompoundTag values = tag.getCompound("minecoloniesbeauty_stock");
        for (String key : values.getAllKeys()) {
            int value = values.getInt(key);
            if (beauty$stock.size() < 4096 && values.contains(key, 3) && ResourceLocation.tryParse(key) != null && value >= 0 && StockRules.valid(value))
                beauty$stock.put(key, value);
        }
    }
}
