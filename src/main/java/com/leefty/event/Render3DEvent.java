package com.leefty.event;

import com.leefty.render.ShapeRenderer;

import net.minecraft.world.phys.Vec3;

/** Weltkoordinaten-Rendering: Module fuettern {@link #shapes()} mit Boxen in Weltkoordinaten. */
public record Render3DEvent(ShapeRenderer shapes, float partialTick, Vec3 camera) implements Event {
}
