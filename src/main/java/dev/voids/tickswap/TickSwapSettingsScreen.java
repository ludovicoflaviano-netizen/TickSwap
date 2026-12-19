package dev.voids.tickswap;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class TickSwapSettingsScreen extends Screen {
    private final Screen parent;
    public TickSwapSettingsScreen(Screen parent) { super(Text.literal("TickSwap Settings")); this.parent=parent; }
    @Override protected void init() {
        int w=220, x=(width-w)/2, y=55, gap=26;
        addDrawableChild(ButtonWidget.builder(toggle("Enabled",TickSwapConfig.enabled), b->{TickSwapConfig.enabled=!TickSwapConfig.enabled; rebuild();}).dimensions(x,y,w,20).build()); y+=gap;
        addDrawableChild(ButtonWidget.builder(toggle("Safe mode",TickSwapConfig.safeMode), b->{TickSwapConfig.safeMode=!TickSwapConfig.safeMode; rebuild();}).dimensions(x,y,w,20).build()); y+=gap;
        addDrawableChild(ButtonWidget.builder(toggle("Auto-detect hotbar items",TickSwapConfig.autoDetect), b->{TickSwapConfig.autoDetect=!TickSwapConfig.autoDetect; rebuild();}).dimensions(x,y,w,20).build()); y+=gap;
        addDrawableChild(ButtonWidget.builder(toggle("Action messages",TickSwapConfig.showMessages), b->{TickSwapConfig.showMessages=!TickSwapConfig.showMessages; rebuild();}).dimensions(x,y,w,20).build()); y+=gap;
        addDrawableChild(ButtonWidget.builder(Text.literal("Action delay: "+TickSwapConfig.delayTicks+" ticks  [+]"), b->{TickSwapConfig.delayTicks=TickSwapConfig.delayTicks%10+1; rebuild();}).dimensions(x,y,w,20).build()); y+=gap;
        addDrawableChild(ButtonWidget.builder(Text.literal("Return delay: "+TickSwapConfig.returnDelayTicks+" ticks  [+]"), b->{TickSwapConfig.returnDelayTicks=TickSwapConfig.returnDelayTicks%10+1; rebuild();}).dimensions(x,y,w,20).build()); y+=gap;
        addDrawableChild(ButtonWidget.builder(Text.literal("Save settings"), b->{TickSwapConfig.save(); close();}).dimensions(x,y,w,20).build()); y+=gap;
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b->close()).dimensions(x,y,w,20).build());
    }
    private Text toggle(String name,boolean value) { return Text.literal(name+": "+(value?"ON":"OFF")); }
    private void rebuild() { clearChildren(); init(); }
    @Override public void close() { TickSwapConfig.save(); if(client!=null) client.setScreen(parent); }
    @Override public void render(DrawContext context,int mouseX,int mouseY,float delta) { renderBackground(context,mouseX,mouseY,delta); context.drawCenteredTextWithShadow(textRenderer,title,width/2,25,0xFFFFFF); super.render(context,mouseX,mouseY,delta); }
}