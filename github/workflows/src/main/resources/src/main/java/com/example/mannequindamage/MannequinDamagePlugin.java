package com.example.mannequindamage;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;

public final class MannequinDamagePlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onHitMannequin(EntityDamageByEntityEvent event) {
        Entity target = event.getEntity();
        if (!isTargetMannequin(target)) {
            return;
        }

        Player attacker = resolveAttacker(event.getDamager());
        if (attacker == null) {
            return;
        }

        double rawDamage = event.getFinalDamage();

        // 마네킹이 죽지 않도록 피해 적용을 취소하되, 계산된 데미지는 액션바에 표시합니다.
        event.setCancelled(true);

        String formatted = formatDamage(rawDamage);
        Component actionBar = Component.text("피해: ", NamedTextColor.GRAY)
                .append(Component.text(formatted, NamedTextColor.GOLD));

        attacker.sendActionBar(actionBar);
    }

    private boolean isTargetMannequin(Entity entity) {
        // [미확인/버전 확인 필요] Paper 26.3에서 엔티티 타입명이 MANNEQUIN인지 확인하세요.
        if (!entity.getType().name().equalsIgnoreCase("MANNEQUIN")) {
            return false;
        }
        return entity.getScoreboardTags().contains("dummy")
                || entity.getScoreboardTags().contains("shop");
    }

    private Player resolveAttacker(Entity damager) {
        if (damager instanceof Player player) {
            return player;
        }
        if (damager instanceof org.bukkit.entity.Projectile projectile
                && projectile.getShooter() instanceof Player player) {
            return player;
        }
        return null;
    }

    private String formatDamage(double damage) {
        if (Math.abs(damage - Math.rint(damage)) < 1e-6) {
            return Long.toString(Math.round(damage));
        }
        return String.format(Locale.US, "%.1f", damage);
    }
}
