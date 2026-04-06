package com.pvptier.mod;

import com.pvptier.mod.commands.PvPTierCommands;
import com.pvptier.mod.config.PvPTierConfig;
import com.pvptier.mod.data.PlayerDataManager;
import com.pvptier.mod.handlers.CombatEventHandler;
import com.pvptier.mod.network.ServerPacketHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PvPTierMod implements ModInitializer {
    public static final String MOD_ID = "pvptiermod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    
    private static PvPTierMod instance;
    private PlayerDataManager playerDataManager;
    private CombatEventHandler combatEventHandler;
    private PvPTierConfig config;

    @Override
    public void onInitialize() {
        instance = this;
        
        LOGGER.info("Initializing PvP Tier Mod for Minecraft 1.21");
        
        // Load configuration
        config = PvPTierConfig.load();
        
        // Initialize data manager
        playerDataManager = new PlayerDataManager();
        
        // Initialize combat event handler
        combatEventHandler = new CombatEventHandler(playerDataManager);
        combatEventHandler.register();
        
        // Register commands
        PvPTierCommands.register();
        
        // Register server packet handler
        ServerPacketHandler.register();
        
        // Register server lifecycle events
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            playerDataManager.loadAllPlayerData();
        });
        
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            playerDataManager.saveAllPlayerData();
        });
        
        // Register player connection events
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            playerDataManager.loadPlayerData(handler.getPlayer());
        });
        
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            playerDataManager.savePlayerData(handler.getPlayer());
        });
        
        LOGGER.info("PvP Tier Mod initialized successfully!");
    }

    public static PvPTierMod getInstance() {
        return instance;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public CombatEventHandler getCombatEventHandler() {
        return combatEventHandler;
    }

    public PvPTierConfig getConfig() {
        return config;
    }
}
