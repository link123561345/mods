package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Снимки для журнала: кадр без интерфейса и руки, уменьшенный и сохранённый в папке игры. */
@EventBusSubscriber(modid = "pocketsun", value = Dist.CLIENT)
public final class Snapshots {
    private static final int W = 480, H = 270;

    private record Order(String expedition, String key) {
    }

    private static final ArrayDeque<Order> QUEUE = new ArrayDeque<>();
    private static int wait, late;
    private static final Map<String, ResourceLocation> LOADED = new HashMap<>();

    public static void ask(String expedition, String key) {
        if (QUEUE.isEmpty()) {
            wait = 34;
            late = 0;
        }
        QUEUE.add(new Order(expedition, key));
    }

    private static Path file(String expedition, String key) {
        // имена приходят с сервера: ничего, кроме букв, цифр и подчёркивания
        return Minecraft.getInstance().gameDirectory.toPath().resolve("collapse_planet").resolve(expedition.replaceAll("[^a-z0-9]", "")).resolve(key.replaceAll("[^a-z0-9_]", "") + ".png");
    }

    private static boolean free(Minecraft mc) {
        return mc.level != null && mc.player != null && mc.screen == null && mc.getCameraEntity() == mc.player && !Director.running() && !LandingScene.running() && !Voyage.running();
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) QUEUE.clear();
        // пока местность ещё дорисовывается, снимать рано, но и вечно ждать не будем
        else if (!QUEUE.isEmpty() && free(mc) && wait > 0 && (mc.levelRenderer.hasRenderedAllSections() || ++late > 300)) wait--;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void render(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || QUEUE.isEmpty() || wait > 0 || !free(mc)) return;
        Order order = QUEUE.poll();
        wait = 6;
        NativeImage full = Screenshot.takeScreenshot(mc.getMainRenderTarget());
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.SPYGLASS_USE, 1.4f, 0.6f));
        Path to = file(order.expedition, order.key);
        Util.ioPool().execute(() -> {
            try (full; NativeImage small = shrink(full)) {
                Files.createDirectories(to.getParent());
                small.writeToFile(to);
                mc.execute(() -> drop(order.expedition, order.key));
            } catch (Exception e) {
                com.mojang.logging.LogUtils.getLogger().warn("Снимок для журнала не сохранился: {}", e.toString());
            }
        });
    }

    /** Середина кадра 16:9, каждая точка - среднее по своему квадрату. */
    private static NativeImage shrink(NativeImage from) {
        NativeImage to = new NativeImage(W, H, false);
        int w = Math.min(from.getWidth(), from.getHeight() * 16 / 9), h = w * 9 / 16, x0 = (from.getWidth() - w) / 2, y0 = (from.getHeight() - h) / 2;
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
            int ax = x0 + x * w / W, bx = Math.max(ax + 1, x0 + (x + 1) * w / W), ay = y0 + y * h / H, by = Math.max(ay + 1, y0 + (y + 1) * h / H), n = 0;
            long r = 0, g = 0, b = 0;
            for (int j = ay; j < by; j++) for (int i = ax; i < bx; i++) {
                int c = from.getPixelRGBA(Math.min(i, from.getWidth() - 1), Math.min(j, from.getHeight() - 1));
                r += c & 255;
                g += c >> 8 & 255;
                b += c >> 16 & 255;
                n++;
            }
            to.setPixelRGBA(x, y, 0xFF000000 | (int) (b / n) << 16 | (int) (g / n) << 8 | (int) (r / n));
        }
        return to;
    }

    // ------------------------------------------------------------------ показ

    /** Снимок этого места или null, если его ещё нет. */
    static ResourceLocation photo(String expedition, String key) {
        String name = expedition + "/" + key;
        if (LOADED.containsKey(name)) return LOADED.get(name);
        ResourceLocation at = null;
        Path path = file(expedition, key);
        if (Files.isRegularFile(path)) try (InputStream in = Files.newInputStream(path)) {
            DynamicTexture texture = new DynamicTexture(NativeImage.read(in));
            texture.setFilter(true, false);
            at = ResourceLocation.fromNamespaceAndPath("pocketsun", "journal/" + key);
            Minecraft.getInstance().getTextureManager().register(at, texture);
        } catch (Exception e) {
            at = null;
        }
        LOADED.put(name, at);
        return at;
    }

    private static void drop(String expedition, String key) {
        ResourceLocation old = LOADED.remove(expedition + "/" + key);
        if (old != null) Minecraft.getInstance().getTextureManager().release(old);
    }

    /** Окно закрыто: память видеокарты больше не нужна. */
    static void release() {
        for (ResourceLocation at : LOADED.values()) if (at != null) Minecraft.getInstance().getTextureManager().release(at);
        LOADED.clear();
    }

    private Snapshots() {
    }
}
