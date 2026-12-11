package dev.afana.minecoloniesbeauty.client.resources;

import dev.afana.minecoloniesbeauty.resources.ResourceListLogic;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import java.util.List;

public final class ResourceTooltips {
    public static List<Component> details(ItemStack stack, int required, int available, int inventory, int delivery) {
        return List.of(stack.getHoverName(), ResourcePanel.tr("collect_detail", ResourceListLogic.toCollect(required, available, inventory)),
            ResourcePanel.tr("inventory_detail", inventory), ResourcePanel.tr("builder_detail", available, required),
            ResourcePanel.tr("delivery_detail", delivery));
    }
    private ResourceTooltips() { }
}
