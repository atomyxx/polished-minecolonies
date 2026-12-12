package dev.afana.minecoloniesbeauty.client;

import com.ldtteam.blockui.BOScreen;
import com.ldtteam.blockui.Pane;
import com.ldtteam.blockui.controls.Text;
import com.minecolonies.api.colony.IVisitorViewData;
import com.minecolonies.api.entity.citizen.Skill;
import com.minecolonies.core.client.gui.citizen.MainWindowCitizen;
import dev.afana.minecoloniesbeauty.BeautyAddon;
import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.skills.ProfessionSkills;
import dev.afana.minecoloniesbeauty.skills.SkillSelection;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

@net.neoforged.fml.common.EventBusSubscriber(modid = BeautyAddon.MOD_ID, value = Dist.CLIENT)
public final class CitizenMenuEvents {
    private record OriginalHeading(Component text, double scale, int x, int y, int width, int height, boolean wrap, boolean decoration) { }
    private static final Map<Text, OriginalHeading> ORIGINAL_HEADINGS = new WeakHashMap<>();
    private static final Map<MainWindowCitizen, SkillSelection> SELECTIONS = new WeakHashMap<>();

    @SubscribeEvent
    public static void beforeRender(ScreenEvent.Render.Pre event) {
        if (!(event.getScreen() instanceof BOScreen screen)
                || !(screen.getWindow() instanceof MainWindowCitizen window)) return;
        Text title = window.findPaneOfTypeByID("name", Text.class);
        // BOScreen may render before its first tick calls onOpened().
        if (title == null || title.isTextEmpty()) return;
        if (!ClientConfig.CITIZEN_MENU.get()) {
            SELECTIONS.remove(window);
            styleSkills(window, List.of());
            OriginalHeading original = ORIGINAL_HEADINGS.remove(title);
            if (original != null) {
                title.setText(original.text());
                title.setTextScale(original.scale());
                title.setPosition(original.x(), original.y()); title.setSize(original.width(), original.height());
                title.setTextWrap(original.wrap());
                Pane decoration = window.findPaneByID("deco1");
                if (decoration != null) decoration.setVisible(original.decoration());
            }
            return;
        }
        var citizen = window.getCitizen();
        styleSkills(window, SELECTIONS.computeIfAbsent(window, key -> new SkillSelection()).selected());
        ORIGINAL_HEADINGS.computeIfAbsent(title, pane -> new OriginalHeading(pane.getText().copy(), pane.getTextScale(),
            pane.getX(), pane.getY(), pane.getWidth(), pane.getHeight(), pane.isTextWrap(),
            window.findPaneByID("deco1") != null && window.findPaneByID("deco1").isVisible()));
        Component role = citizen instanceof IVisitorViewData
            ? Component.translatable("polishedminecolonies.role.visitor")
            : citizen.isChild() ? Component.translatable("polishedminecolonies.role.child")
            : citizen.getJobComponent();
        if (!title.getTextAsList().equals(List.of(role.copy(), Component.literal(citizen.getName())))) {
            title.setPosition(title.getX(), 16); title.setSize(title.getWidth(), 28);
            title.setTextWrap(true); title.setTextScale(1.05);
            title.setText(List.of(role.copy(), Component.literal(citizen.getName())));
            // Use the decorative gap for the heading; health and all lower controls stay in place.
            Pane decoration = window.findPaneByID("deco1");
            if (decoration != null) decoration.hide();
        }
    }

    @SubscribeEvent
    public static void afterRender(ScreenEvent.Render.Post event) {
        if (!ClientConfig.CITIZEN_MENU.get() || !(event.getScreen() instanceof BOScreen screen)
                || !(screen.getWindow() instanceof MainWindowCitizen window)) return;
        for (Skill skill : Skill.values()) {
            String id = skill.name().toLowerCase(Locale.ROOT);
            Pane value = window.findPaneByID(id);
            if (value == null || value.getParent() == null) continue;
            // BlockUI performs the coordinate transforms and scrolling/clipping checks.
            // The row covers the localized label, icon, and numeric value alike.
            boolean hovered = hovered(value);
            if (hovered) {
                // BlockUI uses a different depth projection. A higher vanilla Z alone is insufficient.
                event.getGuiGraphics().flush();
                com.mojang.blaze3d.systems.RenderSystem.clear(256, Minecraft.ON_OSX);
                event.getGuiGraphics().pose().pushPose();
                event.getGuiGraphics().pose().translate(0, 0, 500);
                event.getGuiGraphics().renderComponentTooltip(Minecraft.getInstance().font,
                    tooltip(id, SELECTIONS.computeIfAbsent(window, key -> new SkillSelection())), event.getMouseX(), event.getMouseY());
                event.getGuiGraphics().pose().popPose();
                break;
            }
        }
    }

    @SubscribeEvent
    public static void click(ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getButton() != 0 || !ClientConfig.CITIZEN_MENU.get()
            || !(event.getScreen() instanceof BOScreen screen)
            || !(screen.getWindow() instanceof MainWindowCitizen window)) return;
        for (Skill skill : Skill.values()) {
            String id = skill.name().toLowerCase(Locale.ROOT);
            Pane value = window.findPaneByID(id);
            if (value == null || value.getParent() == null || !hovered(value)) continue;
            Pane buttons = window.findPaneByID(id + "_bts");
            if (buttons != null && buttons.shouldDraw() && buttons.wasCursorInPane()) return;
            SELECTIONS.computeIfAbsent(window, key -> new SkillSelection()).toggle(id);
            event.setCanceled(true);
            return;
        }
    }

    private static boolean hovered(Pane value) {
        for (Pane pane = value.getParent(); pane != null; pane = pane.getParent())
            if (!pane.shouldDraw() || !pane.wasCursorInPane()) return false;
        return true;
    }

    private static void styleSkills(MainWindowCitizen window, List<String> selected) {
        for (Skill skill : Skill.values()) {
            String id = skill.name().toLowerCase(Locale.ROOT);
            Pane value = window.findPaneByID(id);
            if (value == null || value.getParent() == null) continue;
            for (Pane child : value.getParent().getChildren()) {
                if (child instanceof Text text && text.getText().getStyle().isBold() != selected.contains(id))
                    text.setText(text.getText().copy().withStyle(style -> style.withBold(selected.contains(id))));
            }
        }
    }

    static List<Component> tooltip(String skill, SkillSelection selection) {
        List<Component> lines = new ArrayList<>();
        List<String> active = selection.selected().isEmpty() ? List.of(skill) : selection.selected();
        MutableComponent heading = Component.empty();
        for (String selected : active) {
            if (!heading.getString().isEmpty()) heading.append(" + ");
            heading.append(skillName(selected));
        }
        lines.add(heading);
        lines.add(Component.translatable("polishedminecolonies.tooltip.order").withStyle(ChatFormatting.GRAY));
        var entries = selection.entries(skill).stream()
            .sorted(Comparator.comparing((ProfessionSkills.Entry e) -> !e.primary().equals(active.size() == 1 ? active.get(0) : skill))
                .thenComparing(e -> Component.translatable(e.translationKey()).getString()))
            .toList();
        for (var entry : entries) {
            lines.add(Component.empty()
                .append(Component.translatable(entry.translationKey()))
                .append("  ").append(coloredSkill(entry.primary(), active, true))
                .append("  ").append(coloredSkill(entry.secondary(), active, false)));
        }
        if (entries.isEmpty()) lines.add(Component.translatable("polishedminecolonies.tooltip.none"));
        return lines;
    }

    private static MutableComponent coloredSkill(String skill, List<String> active, boolean primary) {
        return skillName(skill).withStyle(active.contains(skill)
            ? (primary ? ChatFormatting.GREEN : ChatFormatting.YELLOW) : ChatFormatting.WHITE);
    }
    private static MutableComponent skillName(String skill) {
        return Component.translatable("com.minecolonies.coremod.gui.citizen.skills." + skill);
    }
    private CitizenMenuEvents() { }
}


