package com.ancientruins.command;

import com.ancientruins.structure.MegaHall;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

/**
 * 调试用命令：/ancientruins place
 *
 * <p>在命令发送者脚下（以脚下一层为地板）立刻生成一座主厅，方便在游戏里直接看效果，
 * 调偏移量、改尺寸时不用开新世界找遗迹。</p>
 *
 * <p>只有 op（权限等级 2）能用，单机开作弊即可。</p>
 */
public class CommandAncientRuins extends CommandBase {

    @Override
    public String getName() {
        return "ancientruins";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/ancientruins place";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length < 1 || !"place".equalsIgnoreCase(args[0])) {
            throw new CommandException("用法：" + getUsage(sender));
        }

        World world = sender.getEntityWorld();
        BlockPos origin = sender.getPosition().down();   // 地板放在脚下一层

        if (origin.getY() < 3 || origin.getY() + MegaHall.VAULT_TOP + 4 > 250) {
            throw new CommandException("这里高度放不下主厅，换个地方（建议地面附近）再试。");
        }

        MegaHall.generate(world, origin);

        sender.sendMessage(new TextComponentString(
            TextFormatting.GREEN + "[AncientRuins] 主厅已生成，地板中心在 "
                + origin.getX() + ", " + origin.getY() + ", " + origin.getZ()
                + "（宽 " + (MegaHall.HALF_X * 2 + 1) + " × 深 " + (MegaHall.HALF_Z * 2 + 1)
                + " × 高 " + MegaHall.VAULT_TOP + "）"
        ));
    }
}
