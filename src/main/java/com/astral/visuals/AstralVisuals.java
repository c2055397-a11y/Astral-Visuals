package com.astral.visuals;

import com.astral.visuals.core.Events;
import com.astral.visuals.core.ModuleManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

@Mod("astralvisuals")
public class AstralVisuals {
    public static final KeyBinding MENU = new KeyBinding("Open menu", GLFW.GLFW_KEY_RIGHT_SHIFT, "Astral Visuals");
    public static final KeyBinding ZOOM = new KeyBinding("Zoom", GLFW.GLFW_KEY_C, "Astral Visuals");

    public AstralVisuals() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::setup);
    }

    private void setup(FMLClientSetupEvent event) {
        ClientRegistry.registerKeyBinding(MENU);
        ClientRegistry.registerKeyBinding(ZOOM);
        ModuleManager.load();
        MinecraftForge.EVENT_BUS.register(new Events());
    }
}
