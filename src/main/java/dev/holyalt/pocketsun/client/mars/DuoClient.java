package dev.holyalt.pocketsun.client.mars;

import java.io.File;
import net.minecraft.client.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

@EventBusSubscriber(modid = "pocketsun", value = Dist.CLIENT)
public final class DuoClient {
    static int finale, keys; static String last = "";
    static String me() { return Minecraft.getInstance().getUser().getName(); }
    static void say(String s) { System.out.println("PROBE " + me() + " " + s); }
    static void shot(String n) { Minecraft mc = Minecraft.getInstance(); new File("../shots/screenshots").mkdirs(); Screenshot.grab(new File("../shots"), me() + "_" + n + ".png", mc.getMainRenderTarget(), c -> say("shot " + n + " fps " + mc.getFps())); }

    @SubscribeEvent public static void chat(ClientChatReceivedEvent.System e) {
        String s = e.getMessage().getString(); if (!s.startsWith("@")) { say("chat: " + s); return; }
        e.setCanceled(true); Minecraft mc = Minecraft.getInstance(); String[] a = s.split(" ");
        switch (a[0]) {
            case "@shot" -> shot(a[1]);
            case "@w" -> keys = Integer.parseInt(a[1]);
            case "@jump" -> { jump = Integer.parseInt(a[1]); hover = a.length > 2; }
            case "@guide" -> { try { var q = Class.forName("dev.holyalt.pocketsun.client.mars.Handbook").getDeclaredField("page"); q.setAccessible(true); q.set(null, a.length > 1 ? Integer.parseInt(a[1]) : 1); } catch (Exception x) { x.printStackTrace(); } MarsScreens.guide(); }
            case "@respawn" -> { if (mc.player != null) mc.player.respawn(); mc.setScreen(null); }
            case "@map" -> { try { var sc = mc.screen; var k = sc.getClass(); var w = k.getDeclaredField("wide"); w.setAccessible(true); var ch = k.getDeclaredField("chosen"); ch.setAccessible(true); if (a[1].equals("io") || a[1].equals("titan")) { w.setBoolean(sc, false); ch.setInt(sc, a[1].equals("io") ? 3 : 2); break; } if (!w.getBoolean(sc)) { w.setBoolean(sc, true); var z = k.getDeclaredField("zoom"); z.setAccessible(true); z.setFloat(sc, 0); } ch.setInt(sc, a[1].equals("mercury") ? 1 : a[1].equals("neptune") ? 10 : a[1].equals("pluto") ? 11 : a[1].equals("eris") ? 14 : a[1].equals("belt") ? 5 : 2); } catch (Exception x) { x.printStackTrace(); } }
            case "@scope" -> { try { var q = mc.screen.getClass().getDeclaredField("look"); q.setAccessible(true); var bt = (net.minecraft.client.gui.components.AbstractButton) q.get(mc.screen); say("кнопка телескопа " + bt.active); bt.onPress(); } catch (Exception x) { say("scope " + x); } }
            case "@auto" -> auto = true;
            case "@pick" -> { try { var sc = (StarMapScreen) mc.screen; var k = StarMapScreen.class; var w = k.getDeclaredField("wide"); w.setAccessible(true); w.setBoolean(sc, a[1].equals("wide")); var z = k.getDeclaredField("zoom"); z.setAccessible(true); z.setFloat(sc, 1); var b = k.getDeclaredMethod("bodies"); b.setAccessible(true); Object[] all = (Object[]) b.invoke(sc); var ch = k.getDeclaredField("chosen"); ch.setAccessible(true); ch.setInt(sc, -1); for (int i = 0; i < all.length; i++) if (all[i].toString().contains("name=" + a[2] + ",")) ch.setInt(sc, i); say("карта тел " + all.length + " выбрано " + ch.getInt(sc)); } catch (Exception x) { x.printStackTrace(); } }
            case "@jei" -> { try { var it = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("pocketsun", a[1])); if (Jei.r == null) say("JEI НЕТ"); else Jei.r.getRecipesGui().show(Jei.r.getJeiHelpers().getFocusFactory().createFocus(mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT, mezz.jei.api.constants.VanillaTypes.ITEM_STACK, new net.minecraft.world.item.ItemStack(it))); } catch (Exception x) { x.printStackTrace(); } }
            case "@focus" -> { try { var w = StarMapScreen.class.getDeclaredField("focus"); w.setAccessible(true); w.setInt(mc.screen, Integer.parseInt(a[1])); } catch (Exception x) { x.printStackTrace(); } }
            case "@grand" -> { try { var g = (GrandScreen) mc.screen; var f = GrandScreen.class.getDeclaredField("chosen"); f.setAccessible(true); f.setInt(g, Integer.parseInt(a[1])); } catch (Exception x) { x.printStackTrace(); } }
            case "@inv" -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
            case "@hub" -> HubScreen.show(Integer.parseInt(a[1]));
            case "@close" -> mc.setScreen(null);
            case "@journal" -> { if (mc.screen instanceof JournalScreen j) j.show(Integer.parseInt(a[1]), a.length > 2 ? a[2] : null); else say("НЕТ ЖУРНАЛА " + mc.screen); }
            case "@view" -> mc.options.setCameraType(a[1].equals("back") ? CameraType.THIRD_PERSON_BACK : a[1].equals("front") ? CameraType.THIRD_PERSON_FRONT : CameraType.FIRST_PERSON);
            case "@fly" -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(new dev.holyalt.pocketsun.mars.MarsNetwork.Action(20 + Integer.parseInt(a[1])));
            case "@refill" -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(new dev.holyalt.pocketsun.mars.MarsNetwork.Action(10 + Integer.parseInt(a[1])));
            case "@cmd" -> mc.player.connection.sendCommand(s.substring(5));
        }
    }

    static boolean auto;
    static float ask(TelescopeScreen q, String n, Object... v) throws Exception { for (var w : TelescopeScreen.class.getDeclaredMethods()) if (w.getName().equals(n)) { w.setAccessible(true); return (float) w.invoke(q, v); } return 0; }
    static void set(TelescopeScreen q, String n, float v) throws Exception { var w = TelescopeScreen.class.getDeclaredField(n); w.setAccessible(true); w.setFloat(q, v); }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e) {
        if (auto && Minecraft.getInstance().screen instanceof TelescopeScreen q) try { var w = TelescopeScreen.class.getDeclaredField("age"); w.setAccessible(true); float t = w.getInt(q); set(q, "aimX", ask(q, "drift", t, false)); set(q, "aimY", ask(q, "drift", t, true)); set(q, "focus", ask(q, "sharp", t)); } catch (Exception x) { say("auto " + x); }
        Minecraft mc = Minecraft.getInstance(); String now = mc.screen == null ? "-" : mc.screen.getClass().getSimpleName();
        if (!now.equals(last)) say("screen " + (last = now) + (mc.player == null ? "" : " at " + mc.player.level().dimension().location().getPath() + " " + mc.player.blockPosition().toShortString()));
        if (mc.screen instanceof dev.holyalt.pocketsun.client.FinaleScreen f && ++finale == (me().equals("Alice") ? 120 : 280)) { shot("finale"); try { var q = f.getClass().getDeclaredMethod("finish"); q.setAccessible(true); q.invoke(f); say("finale skipped"); } catch (Exception x) { x.printStackTrace(); } }
        if (jump > 0) { jump--; mc.options.keyJump.setDown(jump > 0); mc.options.keyShift.setDown(jump > 0 && hover); }
        if (keys > 0) { keys--; mc.options.keyUp.setDown(keys > 0); }
        if (LandingScene.running() && scene++ % 60 == 30) shot("landing" + scene);
        if (false && voyage++ == 100) shot("voyage" + mc.player.tickCount);
        if (mc.player != null && mc.getConnection() != null && mc.player.tickCount == 100) say("joined, hp " + mc.player.getHealth());
    }
    static int scene, voyage, jump; static boolean hover;
    @mezz.jei.api.JeiPlugin public static class Jei implements mezz.jei.api.IModPlugin { static mezz.jei.api.runtime.IJeiRuntime r; public net.minecraft.resources.ResourceLocation getPluginUid() { return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("pocketsun", "probe"); } public void onRuntimeAvailable(mezz.jei.api.runtime.IJeiRuntime q) { r = q; say("JEI готов, видов рецептов pocketsun " + q.getRecipeManager().createRecipeCategoryLookup().get().filter(c -> c.getRecipeType().getUid().getNamespace().equals("pocketsun")).map(c -> c.getRecipeType().getUid().getPath() + ":" + q.getRecipeManager().createRecipeLookup(c.getRecipeType()).get().count()).toList()); } }
}
