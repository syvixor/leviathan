package dev.syvixor.leviathan;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Collects the live text and icons for the potion-effect and
 * armor-durability viewers.
 */
public final class HudContent {
    private HudContent() {
    }

    public static List<HudBox.Line> effectLines(Minecraft mc) {
        List<HudBox.Line> lines = new ArrayList<HudBox.Line>();
        EntityPlayer player = mc.thePlayer;
        if (player == null) {
            return lines;
        }

        List<PotionEffect> effects = new ArrayList<PotionEffect>(player.getActivePotionEffects());
        Collections.sort(effects, new Comparator<PotionEffect>() {
            @Override
            public int compare(PotionEffect a, PotionEffect b) {
                int byName = effectLabel(a).compareToIgnoreCase(effectLabel(b));
                if (byName != 0) {
                    return byName;
                }
                return Integer.compare(a.getPotionID(), b.getPotionID());
            }
        });

        for (PotionEffect effect : effects) {
            lines.add(HudBox.Line.withEffect(
                    effectLabel(effect),
                    formatDuration(effect.getDuration()),
                    effect
            ));
        }
        return lines;
    }

    public static List<HudBox.Line> armorLines(Minecraft mc) {
        List<HudBox.Line> lines = new ArrayList<HudBox.Line>();
        EntityPlayer player = mc.thePlayer;
        if (player == null) {
            return lines;
        }

        // 3 = helmet, 2 = chestplate, 1 = leggings, 0 = boots
        for (int slot = 3; slot >= 0; slot--) {
            ItemStack stack = player.getCurrentArmor(slot);
            if (stack == null) {
                continue;
            }

            int maxDamage = stack.getMaxDamage();
            String value = maxDamage > 0
                    ? (maxDamage - stack.getItemDamage()) + "/" + maxDamage
                    : "-";
            lines.add(HudBox.Line.withItem(value, stack));
        }
        return lines;
    }

    /** Shown in the config screen when the player has no active effects. */
    public static List<HudBox.Line> sampleEffectLines() {
        List<HudBox.Line> lines = new ArrayList<HudBox.Line>();
        lines.add(HudBox.Line.withEffect(
                "Speed II", "1:23",
                new PotionEffect(Potion.moveSpeed.getId(), 1660, 1)
        ));
        lines.add(HudBox.Line.withEffect(
                "Strength", "0:45",
                new PotionEffect(Potion.damageBoost.getId(), 900, 0)
        ));
        return lines;
    }

    /** Shown in the config screen when the player wears no armor. */
    public static List<HudBox.Line> sampleArmorLines() {
        List<HudBox.Line> lines = new ArrayList<HudBox.Line>();
        lines.add(HudBox.Line.withItem("363/363", damagedSample(Items.diamond_helmet, 0)));
        lines.add(HudBox.Line.withItem("264/528", damagedSample(Items.diamond_chestplate, 264)));
        lines.add(HudBox.Line.withItem("495/495", damagedSample(Items.diamond_leggings, 0)));
        lines.add(HudBox.Line.withItem("120/429", damagedSample(Items.diamond_boots, 309)));
        return lines;
    }

    private static ItemStack damagedSample(net.minecraft.item.Item item, int damage) {
        ItemStack stack = new ItemStack(item);
        if (damage > 0) {
            stack.setItemDamage(damage);
        }
        return stack;
    }

    private static String effectLabel(PotionEffect effect) {
        String name = I18n.format(effect.getEffectName());
        int amplifier = effect.getAmplifier();
        if (amplifier > 0) {
            name += " " + romanNumeral(amplifier + 1);
        }
        return name;
    }

    private static String formatDuration(int ticks) {
        int totalSeconds = Math.max(0, ticks / 20);
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;
        if (hours > 0) {
            return String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format(Locale.ROOT, "%d:%02d", minutes, seconds);
    }

    private static String romanNumeral(int number) {
        switch (number) {
            case 1:
                return "I";
            case 2:
                return "II";
            case 3:
                return "III";
            case 4:
                return "IV";
            case 5:
                return "V";
            case 6:
                return "VI";
            case 7:
                return "VII";
            case 8:
                return "VIII";
            case 9:
                return "IX";
            case 10:
                return "X";
            default:
                return Integer.toString(number);
        }
    }
}
