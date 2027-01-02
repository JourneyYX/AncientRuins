package com.ancientruins.command;

import com.ancientruins.entity.EntitySkeletonKnight;
import com.ancientruins.structure.MegaHall;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

/**
 * 调试用命令：
 * <ul>
 *   <li>/ancientruins place —— 在脚下生成一座主厅</li>
 *   <li>/ancientruins boss  —— 在面前约 4 格处生成一只骷髅骑士</li>
 * </ul>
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
        return "/ancientruins <place|boss>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length < 1) {
            throw new CommandException("用法：" + getUsage(sender));
        }

        String sub = args[0].toLowerCase();
        if ("place".equals(sub)) {
            handlePlace(sender);
        } else if ("boss".equals(sub)) {
            handleBoss(sender);
        } else {
            throw new CommandException("用法：" + getUsage(sender));
        }
    }

    private void handlePlace(ICommandSender sender) throws CommandException {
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

    private void handleBoss(ICommandSender sender) throws CommandException {
        World world = sender.getEntityWorld();

        // 朝向：优先按命令执行者面朝方向，控制台/命令方块则朝 +Z
        Vec3d look = Vec3d.ZERO;
        Entity senderEntity = sender.getCommandSenderEntity();
        if (senderEntity != null) {
            look = senderEntity.getLookVec();
        }
        double dx = look.x;
        double dz = look.z;
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1.0E-4D) {
            dx = 0.0D;
            dz = 1.0D;
        } else {
            dx /= len;
            dz /= len;
        }

        BlockPos pos = sender.getPosition();
        double x = pos.getX() + 0.5D + dx * 4.0D;
        double y = pos.getY();
        double z = pos.getZ() + 0.5D + dz * 4.0D;

        if (!world.isAirBlock(new BlockPos(x, y, z)) || !world.isAirBlock(new BlockPos(x, y + 1.0D, z))) {
            throw new CommandException("前方 4 格位置被方块挡住了，先清出一点空地再生成。");
        }

        EntitySkeletonKnight boss = new EntitySkeletonKnight(world);
        float yaw = senderEntity != null ? senderEntity.rotationYaw : 0.0F;
        boss.setLocationAndAngles(x, y, z, yaw, 0.0F);
        boss.setCustomNameTag("骷髅骑士");
        boss.setAlwaysRenderNameTag(false);
        boss.enablePersistence();
        if (!world.spawnEntity(boss)) {
            throw new CommandException("生成骷髅骑士失败，请换个位置再试。");
        }

        sender.sendMessage(new TextComponentString(
            TextFormatting.DARK_RED + "[AncientRuins] 骷髅骑士已生成：100 血，普攻 / 冲锋 / 重劈（v1.7 技能测试版，屏幕上方有血条与预警提示）"
        ));
    }
}
