package com.yesman.epicparcool;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.yesman.epicparcool.client.event.ParCoolClientEvents;
import com.yesman.epicparcool.client.screen.EpicParCoolConfigurations;
import com.yesman.epicparcool.event.ParCoolEvents;

import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLConstructModEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import yesman.epicfight.api.animation.LivingMotion;
import yesman.epicfight.main.EpicFightSharedConstants;

@Mod(EpicParCool.MODID)
public class EpicParCool {
	public static final Logger LOGGER = LogUtils.getLogger();
	public static final String MODID = "epicparcool";
	
	public EpicParCool(FMLJavaModLoadingContext context) {
		IEventBus modEventBus = context.getModEventBus();

		modEventBus.addListener(ParCoolEvents::onSetup);
		modEventBus.addListener(this::constructMod);
		
		if (EpicFightSharedConstants.isPhysicalClient()) {
			modEventBus.addListener(ParCoolClientEvents::onSetup);
			context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () -> new ConfigScreenHandler.ConfigScreenFactory(EpicParCoolConfigurations::new));
		}
	}
	
	public void constructMod(FMLConstructModEvent event) {
		LivingMotion.ENUM_MANAGER.registerEnumCls(EpicParCool.MODID, ParcoolLivingMotions.class);
	}
}
