package me.wyne.wutils.common.block;

import me.wyne.wutils.common.item.ItemUtils;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Container;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * Block-breaking helpers that reproduce vanilla "natural" break behavior (drops, tool damage,
 * experience orbs) for breaks that Bukkit does not otherwise treat as natural, such as breaks
 * triggered by custom mechanics rather than a {@link BlockBreakEvent}.
 */
public final class BlockUtils {

    private static final ItemStack EMPTY_TOOL = new ItemStack(Material.AIR);
    /** Block types excluded from {@link #breakActuallyNaturally(Block, ItemStack, Player)}. */
    public static final @NotNull Set<@NotNull Material> UNBREAKABLE_BLOCKS = Set.of(
            Material.BARRIER, Material.BEDROCK, Material.JIGSAW, Material.STRUCTURE_BLOCK,
            Material.COMMAND_BLOCK, Material.CHAIN_COMMAND_BLOCK, Material.REPEATING_COMMAND_BLOCK,
            Material.END_GATEWAY, Material.END_PORTAL, Material.END_PORTAL_FRAME, Material.NETHER_PORTAL,
            Material.MOVING_PISTON, Material.WATER, Material.LAVA,
            Material.BUBBLE_COLUMN, Material.AIR, Material.CAVE_AIR, Material.VOID_AIR,
            Material.STRUCTURE_VOID
    );

    /**
     * Breaks {@code block} as if mined naturally: rolls drops for {@code tool}, fires a
     * {@link NaturalBlockBreakEvent} (which callers can cancel or adjust), then applies the
     * drops, spawns an experience orb when applicable, and damages the tool.
     * <p>
     * {@code tool} may be {@code null} to mean an empty hand. No-op for blocks in
     * {@link #UNBREAKABLE_BLOCKS}, and drops nothing while {@code player} is in creative mode.
     */
    public static void breakActuallyNaturally(@NotNull Block block, @Nullable ItemStack tool, @NotNull Player player) {
        if (tool == null)
            tool = EMPTY_TOOL;
        var blockType = block.getType();
        if (UNBREAKABLE_BLOCKS.contains(blockType)) return;
        boolean silkTouch = false;
        if (NaturalBlockBreakEvent.EXP_DROPS.containsKey(blockType)
                && player.getGameMode() != GameMode.CREATIVE
                && player.getGameMode() != GameMode.ADVENTURE
                && tool.getType() != Material.AIR
                && tool.hasItemMeta()) {
            var meta = tool.getItemMeta();
            silkTouch = meta != null && meta.hasEnchant(Enchantment.SILK_TOUCH);
        }
        breakActuallyNaturally(block, tool, player, silkTouch, true);
    }

    /**
     * Variant of {@link #breakActuallyNaturally(Block, ItemStack, Player)} for hot loops (such as
     * multi-block mining) where the caller has already inspected {@code tool}'s Silk Touch state
     * and optionally chooses to batch tool durability damage instead of damaging per block.
     *
     * @return {@code true} if the block was broken, {@code false} if unbreakable or cancelled
     */
    public static boolean breakActuallyNaturally(@NotNull Block block, @Nullable ItemStack tool, @NotNull Player player,
                                                 boolean silkTouch, boolean damageTool) {
        if (tool == null)
            tool = EMPTY_TOOL;
        var blockType = block.getType();
        if (UNBREAKABLE_BLOCKS.contains(blockType)) return false;
        var drops = block.getDrops(tool, player);
        var naturalBreakEvent = new NaturalBlockBreakEvent(block, player);
        naturalBreakEvent.setDropItems(!drops.isEmpty());
        naturalBreakEvent.setDamageTool(damageTool);
        if (tool.getType() != Material.AIR && !silkTouch &&
                (blockType == Material.SPAWNER || !drops.isEmpty()))
            setExpDrop(naturalBreakEvent);
        naturalBreakEvent.callEvent();
        if (naturalBreakEvent.isCancelled()) return false;
        if (!naturalBreakEvent.isDropItems()) {
            var state = block.getState();
            if (state instanceof Container container) {
                container.getInventory().clear();
            }
        }
        block.setType(Material.AIR);
        if (naturalBreakEvent.damageTool())
            ItemUtils.damageNaturally(tool, player);
        if (naturalBreakEvent.getExpToDrop() > 0) {
            var exp = (ExperienceOrb) block.getWorld().spawnEntity(block.getLocation().toCenterLocation(), EntityType.EXPERIENCE_ORB);
            exp.setExperience(naturalBreakEvent.getExpToDrop());
        }
        if (naturalBreakEvent.isDropItems() && player.getGameMode() != GameMode.CREATIVE) {
            ItemUtils.dropActuallyNaturally(drops, naturalBreakEvent);
        }
        return true;
    }

    /**
     * Sets {@code event}'s experience drop to a random amount from {@link NaturalBlockBreakEvent#EXP_DROPS}
     * for the broken block's type. No-op in creative/adventure mode or for block types with no
     * configured experience range.
     */
    public static void setExpDrop(@NotNull BlockBreakEvent event) {
        if (event.getPlayer().getGameMode() == GameMode.CREATIVE || event.getPlayer().getGameMode() == GameMode.ADVENTURE) return;
        if (!NaturalBlockBreakEvent.EXP_DROPS.containsKey(event.getBlock().getType())) return;
        event.setExpToDrop(NaturalBlockBreakEvent.EXP_DROPS.get(event.getBlock().getType()).getRandom());
    }

    /**
     * Converts a cardinal {@code face} to the yaw a player would need to face that direction.
     * Non-cardinal faces (including diagonals) yield {@code 0.0f}.
     */
    public static float getYaw(@NotNull BlockFace face) {
        return switch (face) {
            case SOUTH -> 0.0f;
            case WEST -> 90.0f;
            case NORTH -> 180.0f;
            case EAST -> 270.0f;
            default -> 0.0f;
        };
    }

}
