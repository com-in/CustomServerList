package org.customserverlist.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.customserverlist.CustomServerList;
import org.customserverlist.config.CustomEntry;
import org.customserverlist.config.EntryManager;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

public final class EntryEditorScreen extends EntryScreen {
    private final Screen parent;
    private final CustomEntry entry;
    private final boolean creating;
    private String sortOrder;
    private Component message;
    private List<EditBox> fields = List.of();
    private static final List<String> FIELD_KEYS = List.of("id", "name", "description_line_1", "description_line_2", "icon", "order", "url");
    private int titleY;
    private final CustomEntryRow preview;
    private int left, contentWidth;

    public EntryEditorScreen(Screen parent, CustomEntry existing) {
        super(existing == null ? Component.translatable("customserverlist.editor.create") : Component.translatable("customserverlist.editor.edit"));
        this.parent = parent;
        this.creating = existing == null;
        this.entry = creating ? new CustomEntry() : existing.copy();
        preview = new CustomEntryRow(entry, this);
        this.sortOrder = Integer.toString(entry.sortOrder);
    }

    @Override
    protected void init() {
        contentWidth = Math.min(392, width - 16);
        left = (width - contentWidth) / 2;
        int labelWidth = 0;
        for (String key : FIELD_KEYS) {
            labelWidth = Math.max(labelWidth, font.width(label(key)));
        }
        int x = left + labelWidth + 8;
        int fieldWidth = left + contentWidth - x;
        int step = Math.max(19, Math.min(26, (height - 66) / 9));
        int buttonStep = Math.max(21, step);
        int gap = Math.max(0, step - 19);
        int total = 52 + 6 * step + 2 * buttonStep + 20 + 2 * gap;
        titleY = (height - total) / 2;
        int y = titleY + 52;

        int orderWidth = 56;
        int idWidth = fieldWidth - orderWidth - font.width(label("order")) - 18;
        EditBox id = field(x, y, idWidth, "id", entry.id, value -> entry.id = value);
        EditBox order = field(x + fieldWidth - orderWidth, y, orderWidth, "order", sortOrder, value -> sortOrder = value);
        id.setEditable(creating);
        if (!creating) id.setTooltip(Tooltip.create(label("id_locked")));
        EditBox name = richField(x, y += step, fieldWidth, "name", entry.name, value -> entry.name = value);
        EditBox description1 = richField(x, y += step, fieldWidth, "description_line_1", entry.descriptionLine1, value -> entry.descriptionLine1 = value);
        EditBox description2 = richField(x, y += step, fieldWidth, "description_line_2", entry.descriptionLine2, value -> entry.descriptionLine2 = value);
        EditBox icon = field(x, y += step, fieldWidth - 64, "icon", entry.icon, value -> {
            if (!value.equals(entry.icon)) {
                entry.icon = value;
                preview.close();
            }
        });
        addRenderableWidget(Button.builder(label("choose_png"), b -> chooseIcon())
                .bounds(x + fieldWidth - 60, y, 60, 18).build()).setTooltip(Tooltip.create(label("icon_hint")));
        EditBox url = field(x, y += step, fieldWidth, "url", entry.url, value -> entry.url = value);
        fields = List.of(id, name, description1, description2, icon, order, url);

        int columnWidth = (contentWidth - 8) / 3;
        int middle = left + columnWidth + 4;
        int right = middle + columnWidth + 4;
        y += step + gap;
        button(displayLabel(), left, y, columnWidth, button -> {
            entry.display = switch (entry.display) {
                case "singleplayer" -> "multiplayer";
                case "multiplayer" -> "both";
                default -> "singleplayer";
            };
            button.setMessage(displayLabel());
        }).setTooltip(Tooltip.create(label("display_hint")));
        button(actionLabel(), middle, y, columnWidth, button -> {
            entry.action = "none".equals(entry.action) ? "open_url" : "none";
            button.setMessage(actionLabel());
            message = null;
        }).setTooltip(Tooltip.create(label("action_hint")));
        toggle("enabled", right, y, columnWidth, entry.enabled, value -> entry.enabled = value);

        y += buttonStep;
        toggle("pinned", left, y, columnWidth, entry.pinned, value -> entry.pinned = value);
        toggle("allow_delete", middle, y, columnWidth, entry.allowDelete, value -> entry.allowDelete = value);
        toggle("allow_edit", right, y, columnWidth, entry.allowEdit, value -> entry.allowEdit = value);

        y += buttonStep + gap;
        int half = (contentWidth - 4) / 2;
        button(Component.translatable("customserverlist.editor.save"), left, y, half, button -> save());
        button(Component.translatable("customserverlist.editor.cancel"), left + half + 4, y, half, button -> onClose());
    }

    private void chooseIcon() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            String selected = TinyFileDialogs.tinyfd_openFileDialog(label("choose_png").getString(), "",
                    stack.pointers(stack.UTF8("*.png")), "PNG", false);
            if (selected == null) return;
            Path source = Path.of(selected);
            minecraft.setScreen(new IconCropScreen(this, source, IconImporter.read(source), path -> {
                entry.icon = path;
                message = null;
            }));
        } catch (IOException | RuntimeException e) {
            CustomServerList.LOGGER.warn("Could not import PNG", e);
            message = label("icon_error");
        }
    }

    private static Component label(String key) {
        return Component.translatable("customserverlist.editor." + key);
    }

    private EditBox richField(int x, int y, int width, String key, String value, Consumer<String> responder) {
        Consumer<String> update = text -> {
            message = null;
            responder.accept(text);
        };
        StyledBox box = addRenderableWidget(new StyledBox(font, x, y, width - 64, label(key), value, update));
        box.setTooltip(Tooltip.create(label(key + "_hint")));
        addRenderableWidget(Button.builder(Component.translatable("customserverlist.format.settings"), b ->
                minecraft.setScreen(new TextFormatScreen(this, label(key), box.line.encoded(), update, key.equals("name"))))
                .bounds(x + width - 60, y, 60, 18).build());
        return box;
    }

    private EditBox field(int x, int y, int width, String key, String value, Consumer<String> responder) {
        EditBox box = new EditBox(font, x, y, width, 18, label(key));
        box.setTooltip(Tooltip.create(label(key + "_hint")));
        box.setMaxLength(Math.max(512, value == null ? 0 : value.length()));
        box.setValue(value == null ? "" : value);
        box.setResponder(valueText -> {
            message = null;
            responder.accept(valueText);
        });
        return addRenderableWidget(box);
    }

    private Button button(Component label, int x, int y, int width, Button.OnPress onPress) {
        return addRenderableWidget(Button.builder(label, onPress).bounds(x, y, width, 20).build());
    }

    private void toggle(String key, int x, int y, int width, boolean initialValue, Consumer<Boolean> responder) {
        Component label = label(key);
        addRenderableWidget(new CycleButton.Builder<Boolean>(
                value -> Component.translatable("options.generic_value", label, Component.translatable(value ? "options.on" : "options.off")))
                .withValues(true, false)
                .withInitialValue(initialValue)
                .displayOnlyValue()
                .create(x, y, width, 20, label, (button, value) -> responder.accept(value))).setTooltip(Tooltip.create(label(key + "_hint")));
    }

    private Component displayLabel() {
        return switch (entry.display) {
            case "singleplayer" -> Component.translatable("customserverlist.editor.singleplayer");
            case "multiplayer" -> Component.translatable("customserverlist.editor.multiplayer");
            default -> Component.translatable("customserverlist.editor.both");
        };
    }

    private Component actionLabel() {
        return "open_url".equals(entry.action) ? Component.translatable("customserverlist.editor.action_url") : Component.translatable("customserverlist.editor.action_none");
    }

    private void save() {
        CustomEntry saved = entry.copy();
        saved.id = saved.id.trim();
        saved.name = saved.name.trim();
        saved.icon = saved.icon == null ? "" : saved.icon.trim();
        saved.url = saved.url == null ? "" : saved.url.trim();

        try {
            saved.sortOrder = Integer.parseInt(sortOrder.trim());
            if (creating) {
                EntryManager.add(saved);
            } else {
                EntryManager.update(saved);
            }
            onClose();
        } catch (NumberFormatException e) {
            message = Component.translatable("customserverlist.editor.order_error");
        } catch (EntryManager.ValidationException e) {
            message = Component.translatable(e.translationKey(), (Object[]) e.arguments());
        } catch (IOException | IllegalArgumentException | IllegalStateException e) {
            CustomServerList.LOGGER.warn("Could not save entry", e);
            message = Component.translatable("customserverlist.editor.save_error");
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (message == null) {
            graphics.drawCenteredString(font, title, width / 2, titleY, 0xFFFFFF);
        } else {
            graphics.drawCenteredString(font, font.plainSubstrByWidth(message.getString(), width - 16), width / 2, titleY, 0xFF5555);
        }
        graphics.fill(left, titleY + 12, left + contentWidth, titleY + 48, 0xAA000000);
        preview.render(graphics, left + 3, titleY + 14, contentWidth - 6);
        for (int i = 0; i < fields.size(); i++) {
            EditBox box = fields.get(i);
            if (box.getValue().isEmpty() && !box.isFocused()) {
                String hint = label(FIELD_KEYS.get(i) + "_example").getString();
                graphics.drawString(font, font.plainSubstrByWidth(hint, box.getInnerWidth()),
                        box.getX() + 4, box.getY() + 5, 0x80FFFFFF, false);
            }
            Component label = box.getMessage();
            graphics.drawString(font, label, box.getX() - font.width(label) - 6, box.getY() + 5, box.isFocused() ? 0xFFFFA0 : 0xE0E0E0);
        }
    }

    @Override
    public void removed() {
        preview.close();
        super.removed();
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
