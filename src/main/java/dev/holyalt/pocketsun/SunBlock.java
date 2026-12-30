package dev.holyalt.pocketsun;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class SunBlock extends Block {
   public SunBlock(Properties properties) {
      super(properties);
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Level level = context.getLevel();
      // один щелчок губит мир для всех, поэтому на сервере решает оператор
      if (level instanceof ServerLevel server && server.getServer().isDedicatedServer() && PocketSun.SUN_OPS.get() && context.getPlayer() != null && !context.getPlayer().hasPermissions(2)) {
         context.getPlayer().displayClientMessage(net.minecraft.network.chat.Component.translatable("pocketsun.sun.ops"), true);
         return null;
      }
      // после возвращения Земли второго раза не будет
      if (level instanceof ServerLevel home && dev.holyalt.pocketsun.mars.Ending.done(home)) {
         if (context.getPlayer() != null) context.getPlayer().displayClientMessage(net.minecraft.network.chat.Component.translatable("pocketsun.sun.once"), true);
         return null;
      }
      if (level.dimension() != Level.OVERWORLD) {
         return null;
      } else {
         return level instanceof ServerLevel server && !SunData.get(server.getServer()).isIdle() ? null : super.getStateForPlacement(context);
      }
   }

   protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
      if (level instanceof ServerLevel server && level.dimension() == Level.OVERWORLD && !oldState.is(this)) {
         Countdown.start(server, pos);
      }
   }
}
