package dev.chlats.murdermystery.game;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class BlockStateHelper {
    private final Map<Location, BlockData> blockDataMap = new HashMap<>();
    private final Map<Location, Material> blockTypeMap = new HashMap<>();

    public void saveBlockState(@NotNull Location location) {
        Block block = location.getBlock();
        blockDataMap.put(location, block.getBlockData());
        blockTypeMap.put(location, block.getType());
    }

    public void restoreBlockState(@NotNull Location location) {
        Block block = location.getBlock();
        if (blockDataMap.containsKey(location) && blockTypeMap.containsKey(location)) {
            block.setType(blockTypeMap.get(location));
            block.setBlockData(blockDataMap.get(location));
        }
    }

    public void clear() {
        blockDataMap.clear();
        blockTypeMap.clear();
    }
}
