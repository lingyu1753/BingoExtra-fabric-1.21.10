package com.bingoextra.callback.block;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

import static com.bingoextra.BingoExtra.LOGGER;

public class DyeTransformer implements UseBlockCallback {

    public static class DyeTransformedBlockRecipes {
        private final DyeColor dyeColor;
        private final Block originalBlock;
        private final Block transformedBlock;

        public DyeTransformedBlockRecipes(DyeColor dyeColor, Block originalBlock, Block transformedBlock) {
            this.dyeColor = dyeColor;
            this.originalBlock = originalBlock;
            this.transformedBlock = transformedBlock;
        }

        public DyeColor getDyeColor() {
            return dyeColor;
        }

        public Block getOriginalBlock() {
            return originalBlock;
        }

        public Block getTransformedBlock() {
            return transformedBlock;
        }
    }

    public static final List<DyeTransformedBlockRecipes> recipes = new ArrayList<>();

    public static void createRecipes() {
        recipes.add(new DyeTransformedBlockRecipes(DyeColor.RED, Blocks.STONE, Blocks.REDSTONE_ORE));
        recipes.add(new DyeTransformedBlockRecipes(DyeColor.RED, Blocks.DEEPSLATE, Blocks.DEEPSLATE_REDSTONE_ORE));
    }

    public DyeTransformer() {
        LOGGER.info("callback.block.DyeTransformer init");
        createRecipes();
    }

    @Override
    public ActionResult interact(PlayerEntity player, World world, Hand hand, BlockHitResult hitResult) {
        ItemStack stack = player.getStackInHand(hand);
        if (!(stack.getItem() instanceof DyeItem dyeItem)) {
            return ActionResult.PASS; // 检查是否手持染料
        }

        BlockPos pos = hitResult.getBlockPos();
        BlockState clickedState = world.getBlockState(pos);
        DyeColor dyeColor = dyeItem.getColor(); // Yarn 中 DyeItem 使用 getColor()
        DyeTransformedBlockRecipes matchedRecipe = findMatchingRecipe(clickedState.getBlock(), dyeColor); // 查找匹配的配方

        if (matchedRecipe == null) {
            return ActionResult.PASS; // 如果没有匹配的配方，直接返回
        }

        if (world.isClient()) {
            return ActionResult.SUCCESS; // 在客户端直接返回成功
        }

        // 消耗染料（创造模式不消耗）
        if (!player.getAbilities().creativeMode) {
            stack.decrement(1);
        }

        // 转换方块
        BlockState newState = matchedRecipe.getTransformedBlock().getDefaultState();
        world.setBlockState(pos, newState); // 设置新的方块状态

        // 播放音效
        world.playSound(null, pos, SoundEvents.ITEM_DYE_USE, SoundCategory.BLOCKS, 1.0F, 1.0F);

        return ActionResult.SUCCESS;
    }

    private DyeTransformedBlockRecipes findMatchingRecipe(Block originalBlock, DyeColor dyeColor) {
        for (DyeTransformedBlockRecipes recipe : recipes) {
            if (recipe.getOriginalBlock() == originalBlock && recipe.getDyeColor() == dyeColor) {
                return recipe;
            }
        }
        return null;
    }
}