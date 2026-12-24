package com.yesman.epicparcool.client.screen;

import java.util.List;

import com.alrex.parcool.ParCool;
import com.alrex.parcool.common.stamina.StaminaTypes;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;

public class EpicParCoolConfigurations extends Screen {
	private static final List<String> STAMINA_TYPE_IDS = List.of(
		StaminaTypes.NONE_STAMINA.id().toString(),
		StaminaTypes.PARCOOL_STAMINA.id().toString(),
		StaminaTypes.HUNGER_STAMINA.id().toString(),
		"epicfight:epicfight"
	);

	private final Screen parentScreen;
	private String staminaType;

	public EpicParCoolConfigurations(Screen screen) {
		super(Component.translatable("gui.epicparcool.config_screen.title"));

		this.parentScreen = screen;
	}

	@Override
	protected void init() {
		if (this.staminaType == null) {
			this.staminaType = this.minecraft.level == null ? StaminaTypes.PARCOOL_STAMINA.id().toString() : ParCool.getConfig().server().staminaType.get();
		}

		CycleButton<String> staminaTypeButton = CycleButton.<String>builder(value -> Component.translatable("gui.epicparcool.widget.stamina_source." + ResourceLocation.tryParse(value).getPath()))
			.withValues(STAMINA_TYPE_IDS)
			.withInitialValue(this.staminaType)
			.withTooltip(value -> Tooltip.create(Component.translatable("gui.epicparcool.tooltip.config_screen.stamina_source")))
			.create(this.width / 2 - 100, 50, 200, 20, Component.translatable("gui.epicparcool.widget.config_screen.stamina_source"), (button, value) -> this.staminaType = value);

		staminaTypeButton.active = this.isEditable();

		this.addRenderableWidget(staminaTypeButton);
		this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.save()).bounds(this.width / 2 - 102, this.height - 28, 100, 20).build());
		this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose()).bounds(this.width / 2 + 2, this.height - 28, 100, 20).build());
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
		this.renderBackground(guiGraphics);
		guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 16777215);

		if (!this.isEditable()) {
			guiGraphics.drawCenteredString(this.font, Component.translatable("gui.epicparcool.config_screen.warn"), this.width / 2, 80, 16777215);
		}

		super.render(guiGraphics, mouseX, mouseY, partialTicks);
	}

	@Override
	public void onClose() {
		this.minecraft.setScreen(this.parentScreen);
	}

	/// ParCool keeps this setting in the world, so only its host can change it.
	private boolean isEditable() {
		return this.minecraft.hasSingleplayerServer();
	}

	private void save() {
		if (this.isEditable()) {
			ForgeConfigSpec.ConfigValue<String> config = ParCool.getConfig().server().staminaType;
			config.set(this.staminaType);
			config.save();
		}

		this.onClose();
	}
}
