package org.customserverlist.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.customserverlist.CustomServerList;
import org.customserverlist.config.EntryManager;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.function.Consumer;

final class IconCropScreen extends EntryScreen {
    private final EntryEditorScreen parent;
    private final Path source;
    private final IconImporter.Crop crop;
    private final Consumer<String> apply;
    private DynamicTexture texture;
    private ResourceLocation location, sourceLocation;
    private int left, top, size, controls;
    private boolean dragging, dirty = true, failed;

    IconCropScreen(EntryEditorScreen parent, Path source, BufferedImage image, Consumer<String> apply) {
        super(label("title"));
        this.parent = parent;
        this.source = source;
        this.crop = new IconImporter.Crop(image);
        this.apply = apply;
    }

    private static Component label(String key) {
        return Component.translatable("customserverlist.crop." + key);
    }

    @Override
    protected void init() {
        size = Math.min(256, Math.min(width - 136, height - 90));
        left = (width - size - 112) / 2;
        top = (height - size) / 2 - 4;
        controls = left + size + 16;
        int y = top + (size - 130) / 2 + 62;
        button(Component.literal("-"), controls, y, 46, b -> zoom(0.8));
        button(Component.literal("+"), controls + 50, y, 46, b -> zoom(1.25));
        button(label("reset"), controls, y + 24, 96, b -> reset(false));
        button(label("fit"), controls, y + 48, 96, b -> reset(true));
        int half = (size + 108) / 2;
        button(label("save"), left, top + size + 16, half, b -> save());
        button(Component.translatable("gui.cancel"), left + half + 4, top + size + 16, half, b -> onClose());
        if (texture == null) {
            BufferedImage image = crop.source();
            NativeImage original = new NativeImage(image.getWidth(), image.getHeight(), false);
            copyPixels(image, original);
            sourceLocation = minecraft.getTextureManager().register("customserverlist_original", new DynamicTexture(original));
            texture = new DynamicTexture(64, 64, true);
            location = minecraft.getTextureManager().register("customserverlist_crop", texture);
            dirty = true;
        }
    }

    private void button(Component text, int x, int y, int width, Button.OnPress action) {
        addRenderableWidget(Button.builder(text, action).bounds(x, y, width, 20).build());
    }

    private void save() {
        try {
            apply.accept(IconImporter.save(source, EntryManager.directory(), crop.render()));
            onClose();
        } catch (IOException | SecurityException e) {
            CustomServerList.LOGGER.warn("Could not save cropped icon", e);
            failed = true;
        }
    }

    private void reset(boolean fit) {
        crop.reset(fit);
        dirty = true;
    }

    private void zoom(double factor) {
        crop.zoom(factor);
        dirty = true;
    }

    private boolean inside(double x, double y) {
        return x >= left && x < left + size && y >= top && y < top + size;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        dragging = button == 0 && inside(x, y);
        return dragging || super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (!dragging || button != 0) return super.mouseDragged(x, y, button, dx, dy);
        crop.pan(dx / size, dy / size);
        dirty = true;
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        dragging = false;
        return super.mouseReleased(x, y, button);
    }

    // Minecraft 1.20.1 only passes the vertical scroll delta.
    public boolean mouseScrolled(double x, double y, double delta) {
        return mouseScrolled(x, y, 0, delta);
    }

    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (!inside(x, y) || vertical == 0) return false;
        zoom(Math.pow(1.15, vertical));
        return true;
    }

    private static void copyPixels(BufferedImage image, NativeImage pixels) {
        int[] row = new int[image.getWidth()];
        for (int y = 0; y < image.getHeight(); y++) {
            image.getRGB(0, y, row.length, 1, row, 0, row.length);
            for (int x = 0; x < row.length; x++) {
                int argb = row[x];
                pixels.setPixelRGBA(x, y, (argb & 0xFF00FF00) | ((argb & 255) << 16) | ((argb >> 16) & 255));
            }
        }
    }

    private void drawBackground(GuiGraphics graphics, int x, int y, int side) {
        graphics.renderOutline(x - 1, y - 1, side + 2, side + 2, 0xFFE0E0E0);
        for (int i = 0; i < 12; i++) {
            for (int j = 0; j < 12; j++) {
                graphics.fill(x + i * side / 12, y + j * side / 12,
                        x + (i + 1) * side / 12, y + (j + 1) * side / 12,
                        (i + j) % 2 == 0 ? 0xFF555555 : 0xFF404040);
            }
        }
    }

    private void drawCrop(GuiGraphics graphics) {
        drawBackground(graphics, left, top, size);
        graphics.enableScissor(left, top, left + size, top + size);
        graphics.pose().pushPose();
        try {
            // Map the same source rectangle used by the PNG export directly onto the viewport.
            float scale = (float) (size / crop.side());
            graphics.pose().translate(left, top, 0);
            graphics.pose().scale(scale, scale, 1);
            graphics.pose().translate(-crop.left(), -crop.top(), 0);
            int w = crop.source().getWidth();
            int h = crop.source().getHeight();
            graphics.blit(sourceLocation, 0, 0, 0, 0, w, h, w, h);
        } finally {
            graphics.pose().popPose();
            graphics.disableScissor();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (dirty) {
            copyPixels(crop.render(), texture.getPixels());
            texture.upload();
            dirty = false;
        }
        graphics.drawCenteredString(font, title, width / 2, top - 34, 0xFFFFFF);
        graphics.drawCenteredString(font, label(failed ? "error" : "help"), width / 2, top - 18, failed ? 0xFF5555 : 0xCCCCCC);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        drawCrop(graphics);
        int y = top + (size - 130) / 2;
        drawBackground(graphics, controls + 32, y, 32);
        graphics.blit(location, controls + 32, y, 32, 32, 0, 0, 64, 64, 64, 64);
        RenderSystem.disableBlend();
        graphics.drawCenteredString(font, "64 × 64 PNG", controls + 48, y + 40, 0xFFFFFF);
    }

    @Override
    public void removed() {
        if (texture != null) {
            minecraft.getTextureManager().release(sourceLocation);
            minecraft.getTextureManager().release(location);
            texture = null;
        }
        super.removed();
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
