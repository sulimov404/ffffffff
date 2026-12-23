package com.addonstudio.ai.generator

import com.addonstudio.ai.domain.model.BlueprintMob
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class GeoModelGenerator {
    fun generate(mob: BlueprintMob): String {
        val identifier = "geometry.${mob.id.replace(':', '_')}"
        val bodyHeight = if (mob.archetype == "dragon") 10 else 8
        val bones = buildJsonArray {
            add(
                bone(
                    name = "body",
                    pivot = intArray(0, bodyHeight, 0),
                    cubes = buildJsonArray {
                        add(cube(intArray(-4, 4, -2), intArray(8, bodyHeight, 4), intArray(0, 16)))
                    }
                )
            )
            add(
                bone(
                    name = "head",
                    parent = "body",
                    pivot = intArray(0, bodyHeight + 4, 0),
                    cubes = buildJsonArray {
                        add(cube(intArray(-4, bodyHeight + 4, -4), intArray(8, 8, 8), intArray(32, 0)))
                    }
                )
            )
            add(
                bone(
                    name = "leg_left",
                    parent = "body",
                    pivot = intArray(-2, 4, 0),
                    cubes = buildJsonArray {
                        add(cube(intArray(-4, 0, -2), intArray(3, 4, 4), intArray(0, 32)))
                    }
                )
            )
            add(
                bone(
                    name = "leg_right",
                    parent = "body",
                    pivot = intArray(2, 4, 0),
                    cubes = buildJsonArray {
                        add(cube(intArray(1, 0, -2), intArray(3, 4, 4), intArray(0, 32)))
                    }
                )
            )
            add(
                bone(
                    name = "arm_left",
                    parent = "body",
                    pivot = intArray(-4, bodyHeight, 0),
                    cubes = buildJsonArray {
                        add(cube(intArray(-7, 4, -2), intArray(3, 8, 4), intArray(16, 32)))
                    }
                )
            )
            add(
                bone(
                    name = "arm_right",
                    parent = "body",
                    pivot = intArray(4, bodyHeight, 0),
                    cubes = buildJsonArray {
                        add(cube(intArray(4, 4, -2), intArray(3, 8, 4), intArray(16, 32)))
                    }
                )
            )
        }
        val root = buildJsonObject {
            put("format_version", "1.12.0")
            put(
                "minecraft:geometry",
                buildJsonArray {
                    add(
                        buildJsonObject {
                            put(
                                "description",
                                buildJsonObject {
                                    put("identifier", identifier)
                                    put("texture_width", 64)
                                    put("texture_height", 64)
                                    put("visible_bounds_width", 4)
                                    put("visible_bounds_height", 4)
                                    put(
                                        "visible_bounds_offset",
                                        buildJsonArray {
                                            add(0.0)
                                            add(2.0)
                                            add(0.0)
                                        }
                                    )
                                }
                            )
                            put("bones", bones)
                        }
                    )
                }
            )
        }
        return root.toString()
    }

    fun generateAnimation(mob: BlueprintMob): String {
        val name = "animation.${mob.id.replace(':', '_')}.walk"
        val root = buildJsonObject {
            put("format_version", "1.8.0")
            put(
                "animations",
                buildJsonObject {
                    put(
                        name,
                        buildJsonObject {
                            put("loop", true)
                            put(
                                "bones",
                                buildJsonObject {
                                    put("leg_left", legRotation(25.0))
                                    put("leg_right", legRotation(-25.0))
                                    put(
                                        "head",
                                        buildJsonObject {
                                            put(
                                                "rotation",
                                                buildJsonObject {
                                                    put("0.0", doubleArray(0.0, 0.0, 0.0))
                                                    put("0.5", doubleArray(0.0, 8.0, 0.0))
                                                    put("1.0", doubleArray(0.0, 0.0, 0.0))
                                                }
                                            )
                                        }
                                    )
                                }
                            )
                        }
                    )
                }
            )
        }
        return root.toString()
    }

    private fun legRotation(angle: Double) = buildJsonObject {
        put(
            "rotation",
            buildJsonObject {
                put("0.0", doubleArray(angle, 0.0, 0.0))
                put("0.5", doubleArray(-angle, 0.0, 0.0))
                put("1.0", doubleArray(angle, 0.0, 0.0))
            }
        )
    }

    private fun bone(
        name: String,
        pivot: JsonArray,
        cubes: JsonArray,
        parent: String? = null
    ): JsonObject = buildJsonObject {
        put("name", name)
        if (parent != null) put("parent", parent)
        put("pivot", pivot)
        put("cubes", cubes)
    }

    private fun cube(origin: JsonArray, size: JsonArray, uv: JsonArray): JsonObject = buildJsonObject {
        put("origin", origin)
        put("size", size)
        put("uv", uv)
    }

    private fun intArray(vararg values: Int): JsonArray = buildJsonArray {
        values.forEach { add(it) }
    }

    private fun doubleArray(vararg values: Double): JsonArray = buildJsonArray {
        values.forEach { add(it) }
    }
}
