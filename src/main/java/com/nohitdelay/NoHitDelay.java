package com.nohitdelay;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class NoHitDelay extends JavaPlugin implements Listener {

    private int hitDelay;
    private boolean enabled;

    @Override
    public void onEnable() {
        // 保存默认配置
        saveDefaultConfig();
        // 加载配置
        loadConfig();
        // 注册事件监听器
        getServer().getPluginManager().registerEvents(this, this);
        // 输出启动信息
        getLogger().info("NoHitDelay 插件已启用！当前攻击间隔: " + hitDelay + "tick");
    }

    @Override
    public void onDisable() {
        getLogger().info("NoHitDelay 插件已禁用！");
    }

    /**
     * 加载配置文件
     */
    private void loadConfig() {
        // 重新加载配置
        reloadConfig();
        FileConfiguration config = getConfig();
        
        // 设置默认值
        config.addDefault("enabled", true);
        config.addDefault("hit-delay", 10); // 默认为10tick (0.5秒)
        
        // 保存默认值
        config.options().copyDefaults(true);
        saveConfig();
        
        // 读取配置值
        enabled = config.getBoolean("enabled");
        hitDelay = config.getInt("hit-delay");
    }

    /**
     * 处理玩家攻击事件
     */
    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        // 如果插件未启用，直接返回
        if (!enabled) return;
        
        // 检查是否是玩家攻击
        if (event.getDamager() instanceof Player) {
            Player player = (Player) event.getDamager();
            // 设置玩家的攻击间隔
            player.setMaximumNoDamageTicks(hitDelay);
        }
        
        // 如果被攻击的是玩家
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            // 设置被攻击玩家的无敌时间
            player.setMaximumNoDamageTicks(hitDelay);
        }
    }

    /**
     * 处理命令
     */
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("nohitdelay")) {
            // 检查权限
            if (!sender.hasPermission("nohitdelay.admin")) {
                sender.sendMessage("§c你没有权限执行此命令！");
                return true;
            }

            if (args.length == 0) {
                // 显示帮助信息
                sender.sendMessage("§6===== NoHitDelay 帮助 =====");
                sender.sendMessage("§7/nohitdelay reload §f- 重新加载配置");
                sender.sendMessage("§7/nohitdelay toggle §f- 启用/禁用插件");
                sender.sendMessage("§7/nohitdelay set <ticks> §f- 设置攻击间隔");
                sender.sendMessage("§7/nohitdelay status §f- 查看当前状态");
                return true;
            }

            if (args[0].equalsIgnoreCase("reload")) {
                // 重新加载配置
                loadConfig();
                sender.sendMessage("§a配置已重新加载！当前攻击间隔: " + hitDelay + "tick");
                return true;
            }

            if (args[0].equalsIgnoreCase("toggle")) {
                // 切换启用状态
                enabled = !enabled;
                getConfig().set("enabled", enabled);
                saveConfig();
                sender.sendMessage(enabled ? "§a插件已启用！" : "§c插件已禁用！");
                return true;
            }

            if (args[0].equalsIgnoreCase("set")) {
                if (args.length < 2) {
                    sender.sendMessage("§c请指定攻击间隔！使用方法: /nohitdelay set <ticks>");
                    return true;
                }

                try {
                    int newDelay = Integer.parseInt(args[1]);
                    if (newDelay < 0) {
                        sender.sendMessage("§c攻击间隔不能小于0！");
                        return true;
                    }

                    hitDelay = newDelay;
                    getConfig().set("hit-delay", hitDelay);
                    saveConfig();
                    sender.sendMessage("§a攻击间隔已设置为 " + hitDelay + "tick！");
                    
                    // 更新所有在线玩家
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        player.setMaximumNoDamageTicks(hitDelay);
                    }
                } catch (NumberFormatException e) {
                    sender.sendMessage("§c请输入有效的数字！");
                }
                return true;
            }

            if (args[0].equalsIgnoreCase("status")) {
                // 显示当前状态
                sender.sendMessage("§6===== NoHitDelay 状态 =====");
                sender.sendMessage("§7插件状态: " + (enabled ? "§a启用" : "§c禁用"));
                sender.sendMessage("§7当前攻击间隔: §f" + hitDelay + "tick");
                return true;
            }

            // 未知命令
            sender.sendMessage("§c未知命令！使用 /nohitdelay 查看帮助。");
            return true;
        }
        return false;
    }
}