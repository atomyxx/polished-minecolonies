package dev.afana.minecoloniesbeauty.client.buildings;

import com.minecolonies.api.colony.buildings.registry.BuildingEntry;
import com.minecolonies.api.crafting.IGenericRecipe;
import com.minecolonies.api.IMinecoloniesAPI;
import com.ldtteam.structurize.storage.StructurePacks;
import com.ldtteam.structurize.storage.StructurePackMeta;
import dev.afana.minecoloniesbeauty.client.dining.DishRecipes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.*;

public final class BuildingScrollScreen extends Screen {
    private static final ResourceLocation PAPER = ResourceLocation.fromNamespaceAndPath("minecolonies", "textures/gui/builderhut/builder_paper.png");
    private static final List<ResourceLocation> TABS = java.util.stream.IntStream.rangeClosed(1,4)
        .mapToObj(i -> ResourceLocation.fromNamespaceAndPath("minecolonies", "textures/gui/modules/tab_left_side"+i+".png")).toList();
    private final BuildingCatalog catalog = new BuildingCatalog();
    private final net.minecraft.client.multiplayer.ClientLevel sourceLevel = Minecraft.getInstance().level;
    private final Map<BuildingEntry, List<DishRecipes.Preview>> crafts = new HashMap<>();
    private final List<Node> nodes = new ArrayList<>();
    private record Node(BuildingEntry building, int x, int y, int w) {}
    private record Slot(ItemStack stack, int x, int y) {}
    private final List<Slot> slots=new ArrayList<>();
    private boolean recipesLoaded, materialsStarted;
    private BuildingEntry selected;
    private int page, scroll, contentHeight, recipeIndex, left, right, top, bottom;
    private String query = "";
    private Screen parent;
    private String initialPath="", groupFilter="";
    private int frameLeft, frameWidth, frameTop, frameHeight;
    private boolean scrollbarDragging;
    private double scrollbarGrab;
    private boolean contextApplied;
    private List<List<IGenericRecipe>> recipeGroups=List.of();
    private EditBox search;
    private List<IGenericRecipe> workerRecipes = List.of();
    private String recipeError = "";
    private List<StructurePackMeta> packs = List.of();
    private List<BlueprintMaterials.Variant> variants = List.of();
    private int packIndex, variantIndex, level = 1, generation;
    private BlueprintMaterials counting;
    private List<ItemStack> materials = List.of();
    private String materialStatus = "Select a structure pack and level.";
    public BuildingScrollScreen() { super(Component.literal("Buildings info")); }
    public BuildingScrollScreen(Screen parent,String path,net.minecraft.world.level.block.Block block){
        this();this.parent=parent;initialPath=path;
        if(block!=null)selected=catalog.buildings.stream().filter(b->b.getBuildingBlock()==block).findFirst().orElse(null);
        catalog.loadGroups(com.ldtteam.structurize.storage.StructurePacks.getSelectedPack());
    }
    // Leave search unfocused until the user clicks it or navigates with Tab.
    @Override protected void setInitialFocus() { }
    @Override protected void init() {
        frameWidth=Math.min(width-64,Math.max(330,width*2/3));frameLeft=(width-frameWidth)/2;
        frameHeight=Math.min(244,height-24);frameTop=(height-frameHeight)/2;
        left = frameLeft+18; right = frameLeft+frameWidth-18; top = frameTop+68; bottom = frameTop+frameHeight-16;
        if(!contextApplied){contextApplied=true;
            String path=initialPath.replace('\\','/');groupFilter=path;
            if(selected!=null){var initial=selected;select(initial);return;}
        }
        addRenderableWidget(Button.builder(Component.literal(selected == null && groupFilter.isEmpty() ? "Close" : "Back"), b -> back())
            .bounds(right - 49, frameTop+22, 49, 18).build());
        if (selected == null) {
            search = new EditBox(font, left, frameTop+44, right-left, 18, Component.literal("Search"));
            search.setHint(Component.literal("Search").withStyle(s -> s.withColor(0x888888)));
            search.setValue(query);
            search.setResponder(value -> { query=value; scroll=0; });
            addRenderableWidget(search);
        } else {
            String[] tabs = {"Info", "Craft", "Worker recipes", "Research", "Materials"};
            for (int i=0;i<tabs.length;i++) {
                final int index=i==0?4:i-1;
                final ResourceLocation tabTexture=TABS.get(i%TABS.size());
                var button = new Button(frameLeft-31,frameTop+18+i*30,32,26,Component.empty(),b -> changePage(index),supplier -> Component.literal(index==4?"Info":tabs[index+1])) {
                    @Override public void renderWidget(GuiGraphics graphics,int mx,int my,float partial) {
                        graphics.blit(tabTexture,getX(),getY(),32,26,0,0,32,26,32,26);
                    }
                };
                button.setTooltip(Tooltip.create(Component.literal(tabs[i]))); addRenderableWidget(button);
            }
            if (page == 1 && recipeGroups.size()>1) {
                addRenderableWidget(Button.builder(Component.literal("<"), b -> {recipeIndex--; scroll=0;})
                    .bounds(right-62,frameTop+44,28,18).build());
                addRenderableWidget(Button.builder(Component.literal(">"), b -> {recipeIndex++; scroll=0;})
                    .bounds(right-28,frameTop+44,28,18).build());
            }
            if(page==1 && !workerRecipes.isEmpty())addRenderableWidget(Button.builder(Component.literal("Find recipe"),b ->
                minecraft.setScreen(new CatalogChoiceScreen(this,"Worker recipes",recipeGroups.stream().map(BuildingScrollScreen::recipeName).toList(),recipeGroups.stream().map(r->r.get(0).getPrimaryOutput()).toList(),i->{recipeIndex=i;scroll=0;})))
                .bounds(Math.max(left+85,right-162),frameTop+44,94,18).build());
            if (page == 3) materialControls();
            if (page == 4) top=frameTop+48;
        }
    }
    private void changePage(int index) {
        page=index; scroll=0; recipeIndex=0;
        if(page==1 && !recipesLoaded) {
            recipesLoaded=true;
            try { workerRecipes=catalog.recipes(selected);
                var groups=new LinkedHashMap<String,List<IGenericRecipe>>();
                for(var recipe:workerRecipes)groups.computeIfAbsent(recipe.getPrimaryOutput().copyWithCount(1).save(Minecraft.getInstance().level.registryAccess()).toString(),key->new ArrayList<>()).add(recipe);
                recipeGroups=List.copyOf(groups.values());
            }
            catch (RuntimeException ex) { workerRecipes=List.of(); recipeError="Recipe data could not be read for this building.";
                com.mojang.logging.LogUtils.getLogger().warn("Buildings info recipe analysis: {}",selected.getRegistryName(),ex); }
        }
        if(page==3 && !materialsStarted){materialsStarted=true;scanVariants();}
        rebuildWidgets();
    }
    private void select(BuildingEntry entry) {
        selected=entry; page=4; scroll=0; recipeIndex=0; recipeError="";
        recipesLoaded=false;materialsStarted=false;workerRecipes=List.of();
        packs=StructurePacks.getPackMetas().stream().filter(p -> !p.isDisabled()).sorted(Comparator.comparing(StructurePackMeta::getName)).toList();
        packIndex=0; var active=StructurePacks.getSelectedPack();
        for(int i=0;i<packs.size();i++) if(packs.get(i)==active) packIndex=i;
        level=1; rebuildWidgets();
    }
    private void materialControls() {
        top=frameTop+70;int levelWidth=98,variantWidth=variants.size()>1?Math.max(55,(right-left-levelWidth)/3):0;
        int packWidth=right-left-levelWidth-2-(variantWidth>0?variantWidth+3:0);
        String packName=packs.isEmpty()?"Structure pack":packs.get(packIndex).getName();
        var packButton=Button.builder(Component.literal(font.plainSubstrByWidth(packName,packWidth-8)),b->{
            if(!packs.isEmpty())minecraft.setScreen(new CatalogChoiceScreen(this,"Structure pack",packs.stream().map(StructurePackMeta::getName).toList(),i->{packIndex=i;scanVariants();rebuildWidgets();}));
        }).bounds(left,frameTop+44,packWidth,18).build();packButton.setTooltip(Tooltip.create(Component.literal(packName)));addRenderableWidget(packButton);
        if(variantWidth>0){
            var variant=Button.builder(Component.literal("Blueprint"),b->minecraft.setScreen(new CatalogChoiceScreen(this,"Blueprint",variants.stream().map(BlueprintMaterials.Variant::label).toList(),i->{variantIndex=i;loadVariant();rebuildWidgets();})))
                .bounds(left+packWidth+3,frameTop+44,variantWidth,18).build();
            variant.setTooltip(Tooltip.create(Component.literal(variants.get(variantIndex).label())));addRenderableWidget(variant);
        }
        for(int i=1;i<=5;i++){final int n=i;var button=Button.builder(Component.literal(""+i),b->{level=n;scanVariants();rebuildWidgets();}).bounds(right-98+(i-1)*20,frameTop+44,18,18).build();button.active=level!=i;addRenderableWidget(button);}
    }
    private void scanVariants() {
        int token=++generation; variants=List.of();materials=List.of();counting=null;variantIndex=0;
        if(packs.isEmpty()) {materialStatus="No local structure packs are available.";return;}
        materialStatus="Finding blueprints...";
        var pack=packs.get(packIndex);
        BlueprintMaterials.variants(pack,selected,level).whenComplete((found,error) -> Minecraft.getInstance().execute(() -> {
            if(token!=generation || Minecraft.getInstance().level!=sourceLevel) return;
            if(error!=null) {materialStatus="Could not read this structure pack.";return;}
            variants=found;
            if(found.isEmpty()) materialStatus="";
            else loadVariant();
            if(Minecraft.getInstance().screen==this)rebuildWidgets();
        }));
    }
    private void loadVariant() {
        int token=++generation;counting=null;materials=List.of();scroll=0;materialStatus="Loading blueprint...";
        StructurePacks.getBlueprintFuture(packs.get(packIndex).getName(),variants.get(variantIndex).path(),net.minecraft.client.Minecraft.getInstance().level.registryAccess())
            .whenComplete((blueprint,error) -> Minecraft.getInstance().execute(() -> {
                if(token!=generation || Minecraft.getInstance().level!=sourceLevel)return;
                if(error!=null || blueprint==null) {materialStatus="Blueprint unavailable. Try another variant.";return;}
                counting=new BlueprintMaterials(blueprint);materialStatus="Calculating materials...";
            }));
    }
    @Override public void tick() {

        if(counting!=null && counting.tick()) {
            materials=counting.items(); materialStatus=counting.skipped()>0 ? "Partial estimate: "+counting.skipped()+" unsupported blocks." : "Full level estimate; site substitutions and entities may differ.";
            counting=null;
        }
    }
    private List<DishRecipes.Preview> crafts(BuildingEntry entry) { return crafts.computeIfAbsent(entry,b -> DishRecipes.find(new ItemStack(b.getBuildingBlock()))); }
    @Override public void render(GuiGraphics g,int mx,int my,float partial) {
        renderBackground(g,mx,my,partial);
        g.blit(PAPER,frameLeft,frameTop,frameWidth,frameHeight,10,7,172,226,192,240);
        String titleText=selected==null?"Buildings info":BuildingCatalog.name(selected);
        text(g,titleText,left,frameTop+25,right-left-58,0x302418);
        nodes.clear();slots.clear();contentHeight=0;
        g.enableScissor(left,top,right,bottom);
        if(selected==null) renderTree(g,mx,my);
        else switch(page) {
            case 0 -> renderCraft(g);
            case 1 -> renderWorker(g);
            case 2 -> renderResearch(g);
            case 3 -> renderMaterials(g,mx,my);
            case 4 -> renderMain(g);
        }
        g.flush();g.disableScissor();
        if(selected!=null) {
            String[] names={"Craft","Worker recipes","Research","Materials","Info"};
            if(page!=3 && page!=4)g.drawString(font,names[page],left,frameTop+49,0x493D29,false);
        }
        for (var widget : renderables) widget.render(g,mx,my,partial);
        if(selected!=null) {
            var icons=List.of(Items.LECTERN,Items.CRAFTING_TABLE,Items.IRON_AXE,Items.BOOK,Items.BRICKS);
            for(int i=0;i<5;i++)g.renderItem(new ItemStack(icons.get(i)),frameLeft-25,frameTop+23+i*30);
        }
        int max=Math.max(0,contentHeight-(bottom-top)); scroll=Math.min(scroll,max);
        if(max>0) {
            int track=bottom-top,thumb=Math.max(12,track*track/Math.max(track,contentHeight));
            g.fill(right+3,top,right+5,bottom,0x555F5036);
            int thumbY=top+(track-thumb)*scroll/max; g.fill(right+2,thumbY,right+6,thumbY+thumb,0xFF85713F);
        }
        if(selected==null && my>=top && my<bottom) for(var node:nodes) if(hit(mx,my,node.x,node.y,node.w,39)) { craftTooltip(g,node.building,mx,my);break; }
        if(selected!=null && my>=top && my<bottom)for(var slot:slots)if(hit(mx,my,slot.x,slot.y,16,16)){g.renderTooltip(font,slot.stack,mx,my);break;}
    }
    private void renderTree(GuiGraphics g,int mx,int my) {
        int columns=Math.max(1,(right-left)/140), gap=9,cell=(right-left-(columns-1)*gap)/columns;
        int y=top-scroll;
        for(String group:catalog.groups()) {
            if(!groupFilter.isEmpty() && catalog.groups().stream().anyMatch(gp->gp.equalsIgnoreCase(groupFilter)||gp.startsWith(groupFilter+"/")) && !group.equalsIgnoreCase(groupFilter)&&!group.startsWith(groupFilter+"/"))continue;
            var entries=catalog.buildings.stream().filter(b -> catalog.folder(b).equals(group))
                .filter(b -> BuildingCatalog.name(b).toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))).toList();
            if(entries.isEmpty())continue;
            g.drawString(font,BuildingCatalog.title(group),left,y+3,0x4E3822,false); y+=19;
            for(int i=0;i<entries.size();i++) {
                var b=entries.get(i);int nx=left+(i%columns)*(cell+gap),ny=y+(i/columns)*46;
                nodes.add(new Node(b,nx,ny,cell));
                if(ny+39<top || ny>=bottom)continue;
                boolean hover=my>=top&&my<bottom&&hit(mx,my,nx,ny,cell,39);
                g.fill(nx,ny,nx+cell,ny+39,hover?0xFFE9D797:0xAACDBD91);
                g.renderOutline(nx,ny,cell,39,hover?0xFF8D6128:0xFFAA9870);
                g.renderItem(new ItemStack(b.getBuildingBlock()),nx+5,ny+10);
                var lines=font.split(Component.literal(BuildingCatalog.name(b)),Math.max(20,cell-29));
                for(int j=0;j<Math.min(2,lines.size());j++)g.drawString(font,lines.get(j),nx+26,ny+6+j*10,0x302418,false);
                if(!BuildingCatalog.research(b).isEmpty())g.drawString(font,"Research",nx+26,ny+28,0x775217,false);
            }
            y+=((entries.size()+columns-1)/columns)*46+10;
        }
        contentHeight=y-(top-scroll);
    }
    private static String recipeName(List<IGenericRecipe> recipes){return dev.afana.minecoloniesbeauty.buildings.RecipeLabels.label(recipes.get(0).getPrimaryOutput().getHoverName().getString(),recipes.stream().map(r->Objects.toString(r.getRecipeId(),"null")).toList());}
    private void renderMain(GuiGraphics g){
        int y=top-scroll, iconSize=Math.min(96,(right-left)/3), iconX=right-iconSize;
        g.flush();g.pose().pushPose();g.pose().translate(iconX,y,0);g.pose().scale(iconSize/16f,iconSize/16f,1);
        g.renderItem(new ItemStack(selected.getBuildingBlock()),0,0);g.flush();g.pose().popPose();
        var blocks=BuildingWiki.blocks(BuildingCatalog.id(selected));
        int cursor=y;
        boolean fullWidth=false;
        for(int i=0;i<blocks.size();i++) {
            var block=blocks.get(i);
            // Keep a table's introductory paragraph with the table, below the illustration.
            if(block.table() || (i+1<blocks.size() && blocks.get(i+1).table())) {
                cursor=Math.max(cursor,y+iconSize+8);fullWidth=true;
            }
            if(block.table())cursor=wikiTable(g,block.rows(),cursor);
            else cursor=flowParagraph(g,block.text(),cursor,fullWidth?Integer.MIN_VALUE:y+iconSize,iconX);
            cursor+=8;
        }
        contentHeight=Math.max(cursor,y+iconSize)-y+8;
    }
    private int flowParagraph(GuiGraphics g,String text,int cursor,int imageBottom,int iconX) {
        for(String segment:text.split("\n",-1)) {
            String remaining=segment;
            do {
                int lineWidth=cursor<imageBottom?iconX-left-10:right-left-5;
                String line=font.plainSubstrByWidth(remaining,Math.max(1,lineWidth));
                if(line.length()<remaining.length()) {
                    int space=line.lastIndexOf(' ');
                    if(space>0)line=line.substring(0,space);
                }
                if(line.isEmpty()&&!remaining.isEmpty())line=remaining.substring(0,1);
                g.drawString(font,line,left,cursor,0x493D29,false);cursor+=11;
                remaining=remaining.substring(line.length()).stripLeading();
            } while(!remaining.isEmpty());
        }
        return cursor;
    }
    private int wikiTable(GuiGraphics g,List<List<String>> rows,int y) {
        int columns=rows.stream().mapToInt(List::size).max().orElse(1),tableWidth=right-left-5;
        for(int rowIndex=0;rowIndex<rows.size();rowIndex++) {
            var row=rows.get(rowIndex);
            var cells=new ArrayList<List<net.minecraft.util.FormattedCharSequence>>();
            int rowHeight=17;
            for(int col=0;col<columns;col++) {
                int colWidth=(col+1)*tableWidth/columns-col*tableWidth/columns;
                var text=Component.literal(col<row.size()?row.get(col):"");
                if(rowIndex==0)text.withStyle(net.minecraft.ChatFormatting.BOLD);
                var lines=font.split(text,Math.max(1,colWidth-8));cells.add(lines);
                rowHeight=Math.max(rowHeight,lines.size()*11+6);
            }
            g.fill(left,y,left+tableWidth,y+rowHeight,rowIndex==0?0x55A48A50:rowIndex%2==0?0x18A48A50:0x08A48A50);
            g.fill(left,y,left+tableWidth,y+1,0xFFAA9870);
            for(int col=0;col<columns;col++) {
                int x=left+col*tableWidth/columns;
                g.fill(x,y,x+1,y+rowHeight,0xFFAA9870);
                var lines=cells.get(col);
                for(int line=0;line<lines.size();line++)g.drawString(font,lines.get(line),x+4,y+4+line*11,0x493D29,false);
            }
            g.fill(left+tableWidth-1,y,left+tableWidth,y+rowHeight,0xFFAA9870);
            y+=rowHeight;
        }
        g.fill(left,y,left+tableWidth,y+1,0xFFAA9870);
        return y+1;
    }
    private void renderCraft(GuiGraphics g) {
        var list=crafts(selected);
        if(list.isEmpty()){paragraph(g,"No player crafting recipe is registered for this building block.",top-scroll);return;}
        recipeIndex=(int)((System.currentTimeMillis()/3000)%list.size());
        g.drawString(font,"Recipe "+(recipeIndex+1)+" / "+list.size(),left,top-scroll+4,0x493D29,false);
        preview(g,list.get(recipeIndex),left+12,top-scroll+25);contentHeight=110;
    }
    private void renderWorker(GuiGraphics g) {
        if(workerRecipes.isEmpty()) {paragraph(g,recipeError.isEmpty()?"No crafting recipes are registered for this building. Some workers gather resources or provide services instead.":recipeError,top-scroll);return;}
        recipeIndex=Math.floorMod(recipeIndex,recipeGroups.size());var variants=recipeGroups.get(recipeIndex);var recipe=variants.get((int)((System.currentTimeMillis()/3000)%variants.size()));
        int y=top-scroll;
        y=paragraph(g,recipeName(variants),y)+8;
        var recipePreview=DishRecipes.workerPreview(recipe);
        preview(g,recipePreview,left+10,y);
        y+=Math.max(3,(recipePreview.inputs().size()+2)/3)*18+16;
        if(recipe.getRestrictions()!=null)for(var line:recipe.getRestrictions().get())y=paragraph(g,line.getString(),y)+4;
        var extra=new ArrayList<ItemStack>(recipe.getAdditionalOutputs());
        for(var output:recipe.getAllMultiOutputs())if(!ItemStack.isSameItemSameComponents(output,recipe.getPrimaryOutput()))extra.add(output);
        if(!extra.isEmpty()) { y=paragraph(g,"Additional / alternative outputs",y)+5;for(var stack:extra){item(g,stack,left+4,y);text(g,stack.getHoverName().getString(),left+25,y+4,right-left-28,0x302418);y+=21;} }
        if(recipe.getLootTable()!=null)y=paragraph(g,"Loot varies: "+recipe.getLootTable(),y)+5;
        contentHeight=y-(top-scroll)+10;
    }
    private void renderResearch(GuiGraphics g) {
        int y=top-scroll;var required=BuildingCatalog.research(selected);
        if(required.isEmpty())y=paragraph(g,"No research is required to unlock this building.",y);
        else for(var research:required) {
            y=paragraph(g,Component.translatable(research.getName().getKey()).getString()+" — Research tier "+research.getDepth(),y)+5;
            var tree=IMinecoloniesAPI.getInstance().getGlobalResearchTree();var parent=research.getParent()==null?null:tree.getResearch(research.getParent());
            if(parent!=null)y=paragraph(g,"Prerequisite: "+Component.translatable(parent.getName().getKey()).getString(),y)+4;
            for(var req:research.getResearchRequirements())y=paragraph(g,req.getDesc().getString(),y)+4;
            for(var cost:research.getCostList())y=paragraph(g,cost.count()+" x "+java.util.Arrays.stream(cost.getItems()).findFirst().map(stack->stack.getHoverName().getString()).orElse("?"),y)+4;
            y+=12;
        }
        contentHeight=y-(top-scroll)+12;
    }
    private void renderMaterials(GuiGraphics g,int mx,int my) {
        int y=paragraph(g,materialStatus,top-scroll)+8;
        for(var stack:materials){
            if(y+18>=top&&y<bottom){item(g,stack,left+2,y);text(g,stack.getHoverName().getString(),left+24,y+4,right-left-70,0x302418);g.drawString(font,""+stack.getCount(),right-font.width(""+stack.getCount())-3,y+4,0x302418,false);}
            y+=22;
        }
        contentHeight=y-(top-scroll)+6;
    }
    private int paragraph(GuiGraphics g,String value,int y) {var lines=font.split(Component.literal(value),Math.max(50,right-left-5));for(var line:lines){g.drawString(font,line,left,y,0x493D29,false);y+=11;}return y;}
    private void text(GuiGraphics g,String value,int x,int y,int max,int color) {g.drawString(font,font.plainSubstrByWidth(value,Math.max(1,max)),x,y,color,false);}
    private void item(GuiGraphics g,ItemStack stack,int x,int y) {g.renderItem(stack,x,y);g.renderItemDecorations(font,stack,x,y);if(!stack.isEmpty())slots.add(new Slot(stack,x,y));}
    private void preview(GuiGraphics g,DishRecipes.Preview p,int x,int y) {
        long tick=System.currentTimeMillis()/1500;
        for(int i=0;i<p.inputs().size();i++) {
            int sx=x+i%3*18,sy=y+i/3*18;
            if(p.grid()){g.fill(sx-1,sy-1,sx+17,sy+17,0xFF7C7057);g.fill(sx,sy,sx+16,sy+16,0xFFB7A982);}
            var options=p.inputs().get(i);if(!options.isEmpty())item(g,options.get((int)(tick%options.size())),sx,sy);
        }
        g.drawString(font,">",x+61,y+21,0xA0808080,false);item(g,p.output(),x+78,y+18);
    }
    private void craftTooltip(GuiGraphics g,BuildingEntry entry,int mx,int my) {
        var list=crafts(entry);int w=174,h=list.isEmpty()?37:93;
        int x=Math.max(4,Math.min(mx+12,width-w-4)),y=Math.max(4,Math.min(my+12,height-h-4));
        g.flush();g.pose().pushPose();g.pose().translate(0,0,500);
        g.fill(x-1,y-1,x+w+1,y+h+1,0xFF514474);g.fill(x,y,x+w,y+h,0xF0100010);
        text(g,BuildingCatalog.name(entry),x+5,y+5,w-10,0xFFFFFF);
        if(!list.isEmpty())preview(g,list.get((int)((System.currentTimeMillis()/3000)%list.size())),x+6,y+21);
        g.drawString(font,"Click to view building",x+5,y+h-12,0xAAAAAA,false);
        g.flush();g.pose().popPose();
    }
    private static boolean hit(double mx,double my,int x,int y,int w,int h){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
    @Override public boolean mouseClicked(double mx,double my,int button) {
        if(button==0&&contentHeight>bottom-top&&mx>=right-2&&mx<=right+9&&my>=top&&my<bottom){
            int track=bottom-top,thumb=Math.max(12,track*track/contentHeight),max=contentHeight-track;
            double thumbY=top+(double)(track-thumb)*scroll/max;
            scrollbarGrab=my>=thumbY&&my<thumbY+thumb?my-thumbY:thumb/2.0;scrollbarDragging=true;dragScrollbar(my);return true;
        }
        if(super.mouseClicked(mx,my,button))return true;
        if(selected==null&&button==0&&my>=top&&my<bottom)for(var node:nodes)if(hit(mx,my,node.x,node.y,node.w,39)){select(node.building);return true;}
        return false;
    }
    private void dragScrollbar(double y){int track=bottom-top,thumb=Math.max(12,track*track/Math.max(1,contentHeight)),max=Math.max(0,contentHeight-track);scroll=(int)Math.max(0,Math.min(max,(y-top-scrollbarGrab)*max/Math.max(1,track-thumb)));}
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){if(scrollbarDragging&&button==0){dragScrollbar(y);return true;}return super.mouseDragged(x,y,button,dx,dy);}
    @Override public boolean mouseReleased(double x,double y,int button){if(button==0&&scrollbarDragging){scrollbarDragging=false;return true;}return super.mouseReleased(x,y,button);}
    @Override public boolean mouseScrolled(double mx,double my,double horizontal,double delta) {scroll=Math.max(0,Math.min(Math.max(0,contentHeight-bottom+top),scroll-(int)(delta*24)));return true;}
    @Override public boolean keyPressed(int key,int scan,int modifiers) {if(key==256){back();return true;}return super.keyPressed(key,scan,modifiers);}
    private void back() {if(selected==null&&!groupFilter.isEmpty()){groupFilter="";scroll=0;rebuildWidgets();return;}if(selected!=null){selected=null;scroll=0;generation++;counting=null;rebuildWidgets();}else onClose();}
    @Override public void onClose(){generation++;minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
