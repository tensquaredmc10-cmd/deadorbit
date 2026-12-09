package com.deadorbit.item;

import com.deadorbit.block.SignalEmitterBlock;
import com.deadorbit.entity.zombie.Keeper;
import com.deadorbit.registry.ModBlocks;
import com.deadorbit.registry.ModSounds;
import com.deadorbit.story.DialogueManager;
import com.deadorbit.story.Quests;
import com.deadorbit.story.StoryData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Records Tone Fragments from Signal Emitters. Hold it near an idle Keeper to analyse its hum.
 * Use in the air to replay everything recorded so far.
 */
public class SignalRecorderItem extends Item {
    public static final float[] PITCH = {0.6f, 0.75f, 0.9f, 0.67f, 1.0f, 1.2f, 0.8f};

    public SignalRecorderItem(Properties p) { super(p); }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockState st = level.getBlockState(ctx.getClickedPos());
        if (!(ctx.getPlayer() instanceof ServerPlayer p)) return st.getBlock() instanceof SignalEmitterBlock || st.is(ModBlocks.SEALED_BLAST_DOOR.get()) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        StoryData sd = StoryData.get(p.serverLevel());
        if (st.getBlock() instanceof SignalEmitterBlock) {
            int f = st.getValue(SignalEmitterBlock.FRAGMENT);
            if (sd.hasFragment(f)) {
                p.displayClientMessage(Component.literal("Tone Fragment " + f + " already recorded.").withStyle(ChatFormatting.GRAY), true);
            } else {
                sd.addFragment(f);
                level.playSound(null, ctx.getClickedPos(), ModSounds.ITEM_SIGNAL_RECORDER_CAPTURE.get(), SoundSource.PLAYERS, 1f, 1f);
                level.playSound(null, ctx.getClickedPos(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 1.5f, PITCH[f - 1]);
                p.server.getPlayerList().broadcastSystemMessage(Component.literal("TONE FRAGMENT " + f + " RECORDED  (" + sd.fragmentCount() + "/7)").withStyle(ChatFormatting.AQUA), false);
                Quests.check(p.serverLevel());
            }
            return InteractionResult.SUCCESS;
        }
        if (st.is(ModBlocks.SEALED_BLAST_DOOR.get())) {
            DialogueManager.open(p, sd.fragmentCount() >= 6 ? "w_door_override" : "w_door_recorder_weak", -1, ctx.getClickedPos());
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof Keeper k) || !(player instanceof ServerPlayer p)) return InteractionResult.PASS;
        int frag = 1 + Math.floorMod(k.getUUID().hashCode(), 7);
        int match = 9 + Math.floorMod(k.getUUID().hashCode() >> 3, 23);
        p.displayClientMessage(Component.literal("Hum analysis: partial match to Tone Fragment " + frag + " (" + match + "%)").withStyle(ChatFormatting.DARK_AQUA), true);
        p.level().playSound(null, k.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.8f, PITCH[frag - 1]);
        StoryData.get(p.serverLevel()).setFlag("analysed_hum");
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel sl && player instanceof ServerPlayer p) {
            StoryData sd = StoryData.get(sl);
            StringBuilder b = new StringBuilder("Recorded: ");
            for (int i = 1; i <= 7; i++) {
                b.append(sd.hasFragment(i) ? "[" + i + "] " : "[ ] ");
                if (sd.hasFragment(i)) sl.playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.7f, PITCH[i - 1]);
            }
            p.displayClientMessage(Component.literal(b.toString()).withStyle(ChatFormatting.AQUA), true);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
