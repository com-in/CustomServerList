package org.customserverlist.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.StringDecomposer;

import java.util.function.Consumer;

final class StyledBox extends EditBox {
    final StyledLine line;
    private int anchor;
    private int oldCursor;
    private int oldAnchor;

    StyledBox(Font font, int x, int y, int width, Component label, String source, Consumer<String> changed) {
        super(font, x, y, width, 18, label);
        line = new StyledLine(source == null ? "" : source);
        setMaxLength(Math.max(512, line.text().length()));
        setValue(line.text());
        oldCursor = getCursorPosition();
        oldAnchor = anchor;
        setResponder(value -> {
            int cursor = getCursorPosition();
            line.update(value, cursor, Math.min(oldCursor, oldAnchor), Math.max(oldCursor, oldAnchor));
            oldCursor = cursor;
            oldAnchor = anchor;
            changed.accept(line.encoded());
        });
        setFormatter((part, offset) -> sink -> StringDecomposer.iterateFormatted(
                line.encoded(offset, offset + part.length()), Style.EMPTY, sink));
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (!isBordered()) {
            graphics.fill(getX() - 6, getY() - 8, getX() + getWidth() + 6, getY() + getHeight(), 0xDD000000);
        }
        super.renderWidget(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void insertText(String value) {
        // Ctrl+A changes the anchor after the cursor callback.
        oldCursor = getCursorPosition();
        oldAnchor = anchor;
        super.insertText(value);
    }

    @Override
    public void setHighlightPos(int position) {
        super.setHighlightPos(position);
        anchor = Math.max(0, Math.min(position, getValue().length()));
    }

    @Override
    protected void onDrag(double mouseX, double mouseY, double dx, double dy) {
        int start = anchor;
        super.onClick(mouseX, mouseY);
        setHighlightPos(start);
    }

    void apply(char code) {
        int cursor = getCursorPosition();
        line.apply(Math.min(cursor, anchor), Math.max(cursor, anchor), code);
    }
}
