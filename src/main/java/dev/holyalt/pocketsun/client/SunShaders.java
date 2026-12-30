package dev.holyalt.pocketsun.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.IOException;
import java.util.function.Consumer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SunShaders {
    static ShaderInstance cinemaLight, cinemaApply, cinemaBright, cinemaBlur, cinemaFinal;
    static ShaderInstance corona, flare, pulse, fireball, finale, space, hudSun, bar, plasma;
    public static ShaderInstance marsSky, marsDust, moonSky, voyage, beyond, entry;
    public static ShaderInstance venusSky, mercurySky, farSky, starMap, glass, telescope, deep, rock, voyager, iceSky, dwarfSky, kuiper, orbit, stationSky, rebirth;

    @SubscribeEvent
    public static void register(RegisterShadersEvent event) throws IOException {
        load(event, "cinema_light", s -> cinemaLight = s);
        load(event, "cinema_apply", s -> cinemaApply = s);
        load(event, "cinema_bright", s -> cinemaBright = s);
        load(event, "cinema_blur", s -> cinemaBlur = s);
        load(event, "cinema_final", s -> cinemaFinal = s);
        load(event, "corona", s -> corona = s);
        load(event, "flare", s -> flare = s);
        load(event, "pulse", s -> pulse = s);
        load(event, "fireball", s -> fireball = s);
        load(event, "finale", s -> finale = s);
        load(event, "entry", s -> entry = s);
        load(event, "space", s -> space = s);
        load(event, "hud_sun", s -> hudSun = s);
        load(event, "bar", s -> bar = s);
        load(event, "plasma", s -> plasma = s);
        load(event, "mars_dust", s -> marsDust = s);
        load(event, "moon_sky", s -> moonSky = s);
        load(event, "voyage", s -> voyage = s);
        load(event, "beyond", s -> beyond = s);
        load(event, "venus_sky", s -> venusSky = s);
        load(event, "mercury_sky", s -> mercurySky = s);
        load(event, "far_sky", s -> farSky = s);
        load(event, "star_map", s -> starMap = s);
        load(event, "glass", s -> glass = s);
        load(event, "telescope", s -> telescope = s);
        load(event, "deep", s -> deep = s);
        load(event, "voyager", s -> voyager = s);
        load(event, "ice_sky", s -> iceSky = s);
        load(event, "dwarf_sky", s -> dwarfSky = s);
        load(event, "kuiper", s -> kuiper = s);
        load(event, "orbit", s -> orbit = s);
        load(event, "station_sky", s -> stationSky = s);
        load(event, "rebirth", s -> rebirth = s);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath("pocketsun", "rock"), DefaultVertexFormat.POSITION_COLOR_NORMAL), s -> rock = s);
        load(event, "mars_sky", s -> marsSky = s);
    }

    private static void load(RegisterShadersEvent event, String name, Consumer<ShaderInstance> set) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.fromNamespaceAndPath("pocketsun", name), DefaultVertexFormat.POSITION_TEX_COLOR), set);
    }
}
