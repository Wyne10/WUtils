package me.wyne.wutils.common.kotlin.world

import me.wyne.wutils.common.world.WorldUtils
import org.bukkit.HeightMap
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.util.Vector

fun World.getHighestBlockAtAsync(x: Int, z: Int) =
    WorldUtils.getHighestBlockAtAsync(this, x, z)

fun World.getHighestBlockAtAsync(x: Int, z: Int, heightMap: HeightMap) =
    WorldUtils.getHighestBlockAtAsync(this, x, z, heightMap)

fun World.getHighestLocationAtAsync(x: Int, z: Int) =
    WorldUtils.getHighestLocationAtAsync(this, x, z)

fun World.getHighestLocationAtAsync(x: Int, z: Int, heightMap: HeightMap) =
    WorldUtils.getHighestLocationAtAsync(this, x, z, heightMap)

fun World.getHighestBlockAtAsync(x: Double, z: Double) =
    WorldUtils.getHighestBlockAtAsync(this, x, z)

fun World.getHighestBlockAtAsync(x: Double, z: Double, heightMap: HeightMap) =
    WorldUtils.getHighestBlockAtAsync(this, x, z, heightMap)

fun World.getHighestLocationAtAsync(x: Double, z: Double) =
    WorldUtils.getHighestLocationAtAsync(this, x, z)

fun World.getHighestLocationAtAsync(x: Double, z: Double, heightMap: HeightMap) =
    WorldUtils.getHighestLocationAtAsync(this, x, z, heightMap)

fun World.getHighestBlockAtAsync(vector: Vector) =
    WorldUtils.getHighestBlockAtAsync(this, vector)

fun World.getHighestBlockAtAsync(vector: Vector, heightMap: HeightMap) =
    WorldUtils.getHighestBlockAtAsync(this, vector, heightMap)

fun World.getHighestLocationAtAsync(vector: Vector) =
    WorldUtils.getHighestLocationAtAsync(this, vector)

fun World.getHighestLocationAtAsync(vector: Vector, heightMap: HeightMap) =
    WorldUtils.getHighestLocationAtAsync(this, vector, heightMap)

fun Location.getHighestBlockAtAsync() =
    WorldUtils.getHighestBlockAtAsync(this)

fun Location.getHighestBlockAtAsync(heightMap: HeightMap) =
    WorldUtils.getHighestBlockAtAsync(this, heightMap)

fun Location.toHighestLocationAsync() =
    WorldUtils.getHighestLocationAtAsync(this)

fun Location.toHighestLocationAsync(heightMap: HeightMap) =
    WorldUtils.getHighestLocationAtAsync(this, heightMap)
