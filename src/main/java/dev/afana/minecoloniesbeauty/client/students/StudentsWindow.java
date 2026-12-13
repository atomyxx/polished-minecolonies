package dev.afana.minecoloniesbeauty.client.students;
import com.ldtteam.blockui.*;
import com.ldtteam.blockui.controls.*;
import com.ldtteam.blockui.views.*;
import com.minecolonies.api.colony.buildings.views.IBuildingView;
import com.minecolonies.core.client.gui.AbstractBuildingWindow;
import dev.afana.minecoloniesbeauty.students.*;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.util.List;
import com.minecolonies.api.colony.ICitizenDataView;
import com.minecolonies.api.colony.buildings.HiringMode;
import com.minecolonies.core.colony.buildings.moduleviews.WorkerBuildingModuleView;

public final class StudentsWindow extends AbstractBuildingWindow<IBuildingView> {
    private List<StudentsNetwork.Student> students = List.of();
    private final ScrollingList list;
    private final ScrollingList.DataProvider provider;
    private final List<WorkerBuildingModuleView> modules;
    private final List<com.minecolonies.api.entity.citizen.Skill> trainedSkills;
    private List<ICitizenDataView> candidates = List.of();
    private boolean showEmployed;
    private int ticks;
    private int refreshDelay;
    public StudentsWindow(IBuildingView building) {
        super(building,ResourceLocation.fromNamespaceAndPath("polishedminecolonies","gui/students_" +
            (building.getBuildingType() == com.minecolonies.api.colony.buildings.ModBuildings.library.get() ? "library" : "training") + ".xml"));
        list = findPaneOfTypeByID("students",ScrollingList.class);
        var allowed = com.minecolonies.core.util.BuildingUtils.getAllowedJobs(building.getColony().getWorld(), building.getID());
        modules = building.getModuleViews(WorkerBuildingModuleView.class).stream()
            .filter(m -> m.getMaxInhabitants() > 0 && (allowed.test(m.getJobEntry()) || !m.getAssignedCitizens().isEmpty())).toList();
        trainedSkills = building.getBuildingType() == com.minecolonies.api.colony.buildings.ModBuildings.library.get()
            ? List.of(com.minecolonies.api.entity.citizen.Skill.Intelligence)
            : modules.stream().flatMap(m -> java.util.stream.Stream.of(m.getPrimarySkill(),m.getSecondarySkill())).distinct().toList();
        provider = new ScrollingList.DataProvider() {
            public int getElementCount() { return students.size() + candidates.size(); }
            @Override public void modifyRowSize(int index, ScrollingListContainer.RowSizeModifier size) {
                size.setHeight(index < students.size() ? 18 + students.get(index).progress().stream().mapToInt(p -> p.limit().isEmpty() ? 22 : 31).sum() : 28);
            }
            public void updateElement(int index, Pane row) {
                var card = row.findPaneOfTypeByID("progress",ProgressCard.class);
                if (card == null) { card = new ProgressCard(); card.setID("progress"); ((View)row).addChild(card); }
                card.setSize(row.getWidth(),row.getHeight());
                boolean assigned = index < students.size();
                card.student = assigned ? students.get(index) : null;
                var citizen = assigned ? buildingView.getColony().getCitizen(card.student.id()) : candidates.get(index - students.size());
                card.candidate = assigned ? null : citizen;
                card.trainedSkills = trainedSkills;
                var action = row.findPaneOfTypeByID("action",ButtonImage.class);
                if (action == null) {
                    action = new ButtonImage(); action.setID("action"); action.setSize(40, 17);
                    action.setTextOffset(0, 0);
                    action.setTextRenderBox(40, 17);
                    action.setTextAlignment(com.ldtteam.blockui.Alignment.MIDDLE);
                    ((View)row).addChild(action);
                }
                action.setPosition(row.getWidth()-42,2);
                action.setText(Component.literal(assigned ? "Fire" : "Hire"));
                var target = citizen == null ? null : modules.stream()
                    .filter(m -> !m.isFull() && (showEmployed || m.canAssign(citizen))).findFirst().orElse(null);
                action.setEnabled(citizen != null && buildingView.allowsAssignment() && (assigned || target != null));
                action.setHandler(b -> {
                    if (citizen == null) return;
                    if (assigned) {
                        for (var m : modules) if (m.getAssignedCitizens().contains(citizen.getId())) m.removeCitizen(citizen);
                    } else {
                        if (target == null || target.isFull()) return;
                        if (citizen.getWorkBuilding() != null) {
                            var old = buildingView.getColony().getClientBuildingManager().getBuilding(citizen.getWorkBuilding());
                            if (old != null) for (var m : old.getModuleViews(WorkerBuildingModuleView.class))
                                if (m.getAssignedCitizens().contains(citizen.getId())) m.removeCitizen(citizen);
                        }
                        target.addCitizen(citizen);
                    }
                    query(); refreshCandidates(); refreshDelay=10;
                });
                var restore = row.findPaneOfTypeByID("returnToWork",ButtonImage.class);
                if(restore==null) {
                    restore=new ButtonImage();restore.setID("returnToWork");restore.setSize(88, 17);
                    restore.setTextOffset(0, 0);
                    restore.setTextRenderBox(88, 17);
                    restore.setTextAlignment(com.ldtteam.blockui.Alignment.MIDDLE);
                    restore.setText(Component.literal("Return to work"));((View)row).addChild(restore);
                    PaneBuilders.tooltipBuilder().hoverPane(restore).append(Component.literal("Return to the previous workplace if a position is still free.")).build();
                }
                restore.setPosition(row.getWidth()-132,2);
                restore.setVisible(assigned && card.student.canReturn());
                restore.setEnabled(buildingView.allowsAssignment());
                restore.setHandler(b->{
                    if(citizen!=null && buildingView.allowsAssignment())
                        StudentsNetwork.CHANNEL.sendToServer(new StudentsNetwork.ReturnToWork(buildingView.getID(),citizen.getId()));
                    query(); refreshDelay=10;
                });

            }
        };
        list.setDataProvider(provider);
        findPaneOfTypeByID("employed",Button.class).setHandler(b -> {
            showEmployed = !showEmployed; b.setText(Component.literal(showEmployed ? "Yes" : "No")); refreshCandidates();
        });
        findPaneOfTypeByID("mode",Button.class).setHandler(b -> {
            if (modules.isEmpty()) return;
            int next = (modules.get(0).getHiringMode().ordinal() + 1) % HiringMode.values().length;
            if (HiringMode.values()[next] == HiringMode.LOCKED) next = (next + 1) % HiringMode.values().length;
            for (var m : modules) m.setHiringMode(HiringMode.values()[next]); refreshCandidates();
        });
        refreshCandidates();
        StudentsNetwork.receiver = StudentsWindow::receive;
    }
    @Override public void onOpened() { super.onOpened(); query(); }
    @Override public void onUpdate() {
        super.onUpdate();
        if (!dev.afana.minecoloniesbeauty.client.ClientServices.students()) {
            Minecraft.getInstance().setScreen(null);
            return;
        }
        if (++ticks % 100 == 0) { query(); refreshCandidates(); }
        if(refreshDelay>0 && --refreshDelay==0) { query();refreshCandidates(); }
    }
    @Override public void onClosed() {
        StudentsNetwork.receiver = ignored -> { };
        super.onClosed();
    }
    private void refreshCandidates() {
        candidates = buildingView.getColony().getCitizens().values().stream()
            .filter(c -> !c.isChild() && modules.stream().noneMatch(m -> m.getAssignedCitizens().contains(c.getId())))
            .filter(c -> students.stream().noneMatch(s -> s.id() == c.getId()))
            .filter(c -> showEmployed || modules.stream().anyMatch(m -> m.canAssign(c)))
            .sorted(java.util.Comparator.comparingDouble(this::trainingScore)
                .thenComparing(ICitizenDataView::getName).thenComparingInt(ICitizenDataView::getId)).toList();
        // BlockUI only updates visible rows. After a role/height change, stale off-screen
        // panes can retain old coordinates and overlap the new rows. Reflow every row first.
        double scroll=list.getScrollY();
        list.setScrollY(0);
        ((ScrollingListContainer)list.getContainer()).refreshElementPanes(provider,Integer.MAX_VALUE,
            ((dev.afana.minecoloniesbeauty.mixin.RecipeListProviderAccessor)list).beauty$childSpacing(),true);
        list.setScrollY(scroll);
        list.refreshElementPanes();
        var mode = findPaneOfTypeByID("mode",Button.class); mode.setEnabled(!modules.isEmpty() && buildingView.allowsAssignment());
        if (!modules.isEmpty()) mode.setText(Component.translatable(modules.get(0).getHiringMode().getTranslationKey()));
    }
    private void query() {
        if (!dev.afana.minecoloniesbeauty.client.ClientServices.students()) return;
        var c = Minecraft.getInstance().getConnection();
        if (c == null || !StudentsNetwork.CHANNEL.isRemotePresent(c.getConnection())) {
            findPaneOfTypeByID("status",Text.class).setText(Component.literal("Install the addon on the server to view live progress.")); return;
        }
        StudentsNetwork.CHANNEL.sendToServer(new StudentsNetwork.Query(buildingView.getID()));
    }
    private double trainingScore(ICitizenDataView citizen) {
        if(trainedSkills.isEmpty())return 0;
        var skills=citizen.getCitizenSkillHandler();
        return StudentProgress.trainingScore(skills.getLevel(trainedSkills.get(0)),
            trainedSkills.size()>1?skills.getLevel(trainedSkills.get(1)):0,trainedSkills.size()>1);
    }
    private static void receive(StudentsNetwork.Snapshot snapshot) {
        if (Minecraft.getInstance().screen instanceof BOScreen screen && screen.getWindow() instanceof StudentsWindow window
            && window.buildingView.getID().equals(snapshot.pos())) {
            window.students = snapshot.students();
            window.refreshCandidates();
            window.findPaneOfTypeByID("status",Text.class).setText(Component.literal(snapshot.message()));
        }
    }
    private static final class ProgressCard extends Pane {
        private StudentsNetwork.Student student;
        private ICitizenDataView candidate;
        private List<com.minecolonies.api.entity.citizen.Skill> trainedSkills = List.of();
        private void small(BOGuiGraphics g,String text,int x,int y,int color){
            g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(0.75f,0.75f,1);
            g.drawString(Minecraft.getInstance().font,text,0,0,color,false);g.flush();g.pose().popPose();
        }
        @Override public void drawSelf(BOGuiGraphics g, double mx, double my) {
            var font = Minecraft.getInstance().font;
            int x = getX() + 3, y = getY() + 4, width = getWidth() - 8;
            if (student == null) {
                if (candidate == null) return;
                g.drawString(font,font.plainSubstrByWidth(candidate.getJobComponent().getString()+": "+candidate.getName(),width-42),x,y,0x3030AA,false);
                int sx=x;
                for (int i=0;i<trainedSkills.size();i++) {
                    var skill=trainedSkills.get(i);
                    String value=skill.name()+": "+candidate.getCitizenSkillHandler().getLevel(skill);
                    small(g,"§l"+value,sx,y+11,i==0?0x008800:0xBA8900);
                    sx+=(int)(font.width("§l"+value)*0.75)+6;
                }
                return;
            }
            g.fill(getX(),getY(),getX()+getWidth(),getY()+getHeight()-1,0x204F8C30);

            g.drawString(font,font.plainSubstrByWidth(student.name(),width-(student.canReturn()?132:42)),x,y,0x3030AA,false);
            int top = y + 11;
            int skillIndex=0;
            for (var p : student.progress()) {
                String label = p.skill().name() + " XP: " + StudentProgress.number(p.xp()) + " / " + StudentProgress.number(p.required());
                small(g,label,x,top,0x494331);
                int left = x + 20, right = x + width - 22, barY = top + 10;
                g.fill(left,barY,right,barY + 7,0xFF24251D);
                int filled = (int)Math.floor((right - left - 2) * StudentProgress.fraction(p.xp(),p.required()));
                g.fill(left + 1,barY + 1,left + 1 + filled,barY + 6,skillIndex==0?0xFF5DAB35:0xFFD1AF20);
                g.fill(left + 1,barY + 1,left + 1 + filled,barY + 2,skillIndex==0?0xFF98D650:0xFFFFDD55);
                small(g,Integer.toString(p.level()),x,barY,0x302918);
                small(g,p.level() >= 99 ? "MAX" : Integer.toString(p.level() + 1),right + 4,barY,0x302918);
                if (!p.limit().isEmpty()) small(g,p.limit(),x,top + 20,0x97520E);
                top += p.limit().isEmpty() ? 22 : 31;skillIndex++;
            }
        }
    }
}
