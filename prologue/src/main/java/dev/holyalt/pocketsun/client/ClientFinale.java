package dev.holyalt.pocketsun.client;

import net.minecraft.client.Minecraft;

public final class ClientFinale {
   private ClientFinale() {
   }

   public static void open() {
      Minecraft.getInstance().setScreen(new FinaleScreen());
   }
}
