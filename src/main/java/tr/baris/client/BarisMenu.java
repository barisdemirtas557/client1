package tr.baris.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class BarisMenu extends Screen {

    private ButtonWidget keysBtn;
    private ButtonWidget fpsBtn;

    public BarisMenu() {
        super(Text.literal("Baris Client"));
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "ON" : "OFF"));
    }

    @Override
    protected void init() {
        int w = 180;
        int h = 20;
        int x = this.width / 2 - w / 2;
        int y = this.height / 2 - 50;

        keysBtn = ButtonWidget.builder(label("Keystrokes", Config.showKeys), b -> {
            Config.showKeys = !Config.showKeys;
            b.setMessage(label("Keystrokes", Config.showKeys));
            Config.save();
        }).dimensions(x, y, w, h).build();

        fpsBtn = ButtonWidget.builder(label("FPS Counter", Config.showFps), b -> {
            Config.showFps = !Config.showFps;
            b.setMessage(label("FPS Counter", Config.showFps));
            Config.save();
        }).dimensions(x, y + 26, w, h).build();

        ButtonWidget boost = ButtonWidget.builder(Text.literal("Apply FPS Boost Settings"), b -> {
            BarisClient.applyFpsSettings(this.client);
        }).dimensions(x, y + 52, w, h).build();

        ButtonWidget close = ButtonWidget.builder(Text.literal("Close"), b -> this.close())
                .dimensions(x, y + 84, w, h).build();

        addDrawableChild(keysBtn);
        addDrawableChild(fpsBtn);
        addDrawableChild(boost);
        addDrawableChild(close);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 72, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
