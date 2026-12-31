package com.trolmastercard.sexmod.common.command;

import com.trolmastercard.sexmod.common.world.gen.ConfigWorldGenHandler;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraft.util.text.event.HoverEvent;
import net.minecraft.util.text.ITextComponent;

/**
 * Finds the nearest generated girl house and provides a clickable teleport
 * action, matching modern Minecraft's locate-command chat interaction.
 */
public final class CommandLocateGirlHouse extends CommandBase {
   private final String girlName;
   private final String displayName;
   private final String commandName;

   public CommandLocateGirlHouse(String girlName) {
      this.girlName = girlName.toLowerCase(java.util.Locale.ROOT);
      this.displayName = Character.toUpperCase(this.girlName.charAt(0)) + this.girlName.substring(1) + "'s house";
      this.commandName = "locatenearest" + this.girlName + "house";
   }

   @Override
   public String getName() {
      return this.commandName;
   }

   @Override
   public String getUsage(ICommandSender sender) {
      return "/" + this.commandName;
   }

   @Override
   public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
      Entity target = sender.getCommandSenderEntity();
      if (target != null && target.dimension != 0) {
         sender.sendMessage(new TextComponentString(
            TextFormatting.YELLOW + this.displayName + " only generates in the Overworld."
         ));
         return;
      }

      BlockPos found = ConfigWorldGenHandler.getInstance().findNearestGirlHouse(
         this.girlName, sender.getEntityWorld(), sender.getPosition()
      );
      if (found == null) {
         sender.sendMessage(new TextComponentString(
            TextFormatting.RED + "No generated " + this.displayName + " found in this world yet."
         ));
         return;
      }

      sendFound(sender, this.displayName, found);
   }

   /** Shared modern-style coordinate + click-to-teleport chat output. */
   public static void sendFound(ICommandSender sender, String structureName, BlockPos pos) {
      TextComponentString message = new TextComponentString(
         TextFormatting.YELLOW + structureName + " found at "
            + TextFormatting.GRAY + pos.getX() + " "
            + pos.getY() + " " + pos.getZ() + " "
      );
      TextComponentString teleport = new TextComponentString("[Click to teleport]");
      teleport.getStyle()
         .setColor(TextFormatting.AQUA)
         .setUnderlined(Boolean.TRUE)
         .setClickEvent(new ClickEvent(
            ClickEvent.Action.RUN_COMMAND,
            "/tp @s " + pos.getX() + " " + pos.getY() + " " + pos.getZ()
         ))
         .setHoverEvent(new HoverEvent(
            HoverEvent.Action.SHOW_TEXT,
            new TextComponentString(TextFormatting.YELLOW + "Teleport to " + structureName)
         ));
      message.appendSibling(teleport);
      sender.sendMessage(message);
   }
}
