package com.astral.visuals.modules.misc;

import com.astral.visuals.core.BoolSetting;
import com.astral.visuals.core.Category;
import com.astral.visuals.core.ModeSetting;
import com.astral.visuals.core.Module;
import com.astral.visuals.core.NumberSetting;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.potion.Effects;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;

public class CustomSound extends Module {
    private final BoolSetting onKill = add(new BoolSetting("При убийстве", true));
    private final BoolSetting onTotem = add(new BoolSetting("При тотеме", true));
    private final ModeSetting sound = add(new ModeSetting("Звук", "ORB", "PLING", "LEVELUP"));
    private final NumberSetting volume = add(new NumberSetting("Громкость", 0, 1, 0.6f));
    private boolean hadTotem;

    public CustomSound() {
        super("CustomSound", "Звук на убийство и тотем", Category.MISC);
    }

    @Override
    public void onKill(LivingEntity e) {
        if (onKill.value) play();
    }

    @Override
    public void onTick() {
        boolean hasTotem = mc.player.getMainHandItem().getItem() == Items.TOTEM_OF_UNDYING
                || mc.player.getOffhandItem().getItem() == Items.TOTEM_OF_UNDYING;
        // тотем исчез из руки, здоровья мало и появилась регенерация — значит сработал
        if (onTotem.value && hadTotem && !hasTotem && mc.player.getHealth() <= 5
                && mc.player.hasEffect(Effects.REGENERATION)) {
            play();
        }
        hadTotem = hasTotem;
    }

    private void play() {
        if (volume.value <= 0 || mc.options.getSoundSourceVolume(SoundCategory.MASTER) <= 0) return;
        SoundEvent event = SoundEvents.EXPERIENCE_ORB_PICKUP;
        if (sound.get().equals("PLING")) event = SoundEvents.NOTE_BLOCK_PLING;
        if (sound.get().equals("LEVELUP")) event = SoundEvents.PLAYER_LEVELUP;
        mc.getSoundManager().play(SimpleSound.forUI(event, 1.0f, volume.value));
    }
}
