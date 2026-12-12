package org.customserverlist.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

final class TextFormatScreen extends EntryScreen {
    private static final String COLORS = "0123456789abcdef";
    private static final String STYLES = "lonmkr";
    private final EntryEditorScreen parent;
    private final Consumer<String> apply;
    private final boolean name;
    private final Button[] swatches = new Button[COLORS.length()];
    private final Button[] tools = new Button[STYLES.length()];
    private Button colorButton;
    private String draft;
    private StyledBox input;
    private int left, top, span, bottom;
    private boolean palette, refocus;

    TextFormatScreen(EntryEditorScreen parent, Component title, String value, Consumer<String> apply, boolean name) {
        super(title);
        this.parent = parent;
        this.apply = apply;
        this.name = name;
        draft = value;
    }

    private static Component label(String key) {
        return Component.translatable("customserverlist.format." + key);
    }

    @Override
    protected void init() {
        span = Math.min(392, width - 24);
        left = (width - span) / 2;
        top = Math.max(26, (height - 140) / 2);
        bottom = height - top - 16;
        int right = left + span;
        int resetWidth = Math.max(38, font.width(label("r")) + 10);
        int toolX = right - resetWidth - 5 * 23;
        colorButton = button(Component.literal("A"), toolX - 29, top, 24, b -> showPalette(!palette));
        colorButton.setTooltip(Tooltip.create(label("color")));
        for (int i = 0; i < tools.length; i++) {
            char code = STYLES.charAt(i);
            Component icon = switch (code) {
                case 'k' -> Component.literal("?");
                case 'r' -> label("r");
                default -> Component.literal("BIUS".substring(i, i + 1)).withStyle(ChatFormatting.getByCode(code));
            };
            tools[i] = button(icon, toolX + i * 23, top, code == 'r' ? resetWidth : 21, b -> format(code));
            tools[i].setTooltip(Tooltip.create(label(String.valueOf(code))));
        }

        input = addRenderableWidget(new StyledBox(font, left + 7, top + 32, span - 14, title, draft, value -> draft = value));
        input.setBordered(false);
        for (int i = 0; i < swatches.length; i++) {
            char code = COLORS.charAt(i);
            int x = left + 4 + i * (span - 6) / 16;
            int next = left + 4 + (i + 1) * (span - 6) / 16;
            swatches[i] = button(Component.empty(), x, bottom - 24, next - x - 2, b -> format(code));
            swatches[i].setTooltip(Tooltip.create(label("color_" + code)));
        }
        button(label("apply"), left, bottom + 24, span / 2 - 2, b -> {
            apply.accept(input.line.encoded());
            onClose();
        });
        button(Component.translatable("gui.cancel"), left + span / 2 + 2, bottom + 24, span - span / 2 - 2, b -> onClose());
        showPalette(false);
        setInitialFocus(input);
    }

    private Button button(Component text, int x, int y, int width, Button.OnPress action) {
        return addRenderableWidget(Button.builder(text, action).bounds(x, y, width, 20).build());
    }

    private void showPalette(boolean value) {
        palette = value;
        input.setHeight(bottom - top - (palette ? 58 : 33));
        for (Button swatch : swatches) swatch.visible = palette;
    }

    private void format(char code) {
        input.apply(code);
        draft = input.line.encoded();
        showPalette(false);
        refocus = true;
    }

    @Override
    public void tick() {
        if (refocus) {
            setFocused(input);
            refocus = false;
        }
    }

    private static void underline(GuiGraphics graphics, Button button, int color) {
        graphics.fill(button.getX() + 2, button.getY() + 16, button.getX() + button.getWidth() - 2,
                button.getY() + 19, color);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawString(font, title, left, top + 6, 0xFFFFFF);
        graphics.renderOutline(left, top + 23, span, bottom - top - 23, input.isFocused() ? 0xFF80C8FF : 0xFF909090);
        graphics.drawCenteredString(font, label("help"), width / 2, bottom + 7, 0xCCCCCC);
        String style = input.line.at(input.getCursorPosition());
        for (int i = 0; i < tools.length; i++) {
            if (style.indexOf(STYLES.charAt(i)) >= 0) underline(graphics, tools[i], 0xFF80C8FF);
        }
        underline(graphics, colorButton, name ? 0xFFFFFFFF : 0xFFAAAAAA);
        for (int i = 0; i < swatches.length; i++) {
            char code = COLORS.charAt(i);
            int color = 0xFF000000 | ChatFormatting.getByCode(code).getColor();
            boolean selected = style.indexOf(code) >= 0;
            if (selected) underline(graphics, colorButton, color);
            if (!palette) continue;
            Button b = swatches[i];
            int x = b.getX(), y = b.getY();
            graphics.fill(x + 3, y + 3, x + b.getWidth() - 3, y + 17, color);
            if (selected) graphics.renderOutline(x + 1, y + 1, b.getWidth() - 2, 18, 0xFFFFFFFF);
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
