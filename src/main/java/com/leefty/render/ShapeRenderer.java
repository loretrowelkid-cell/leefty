package com.leefty.render;

import java.util.OptionalDouble;
import java.util.OptionalInt;

import com.leefty.Leefty;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Zeichnet gefuellte Boxen und Box-Umrisse durch Waelle hindurch. Basiert auf dem
 * Custom-Render-Pipeline-Beispiel der Fabric-Docs fuer 1.21.11.
 * Koordinaten werden in Weltkoordinaten (double) uebergeben und hier kamerarelativ umgerechnet.
 */
public final class ShapeRenderer {
	public static final ShapeRenderer INSTANCE = new ShapeRenderer();

	private static final int MAX_VERTICES = 120_000;

	private static final RenderPipeline PIPELINE = RenderPipelines.register(
			RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
					.withLocation(Identifier.fromNamespaceAndPath(Leefty.ID, "pipeline/xray_filled"))
					.withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
					.build());

	private static final ByteBufferBuilder ALLOCATOR = new ByteBufferBuilder(RenderType.SMALL_BUFFER_SIZE);
	private static final Vector4f COLOR_MODULATOR = new Vector4f(1f, 1f, 1f, 1f);
	private static final Vector3f MODEL_OFFSET = new Vector3f();
	private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();

	private BufferBuilder buffer;
	private MappableRingBuffer vertexBuffer;
	private final Matrix4f pose = new Matrix4f();
	private double camX;
	private double camY;
	private double camZ;
	private int vertices;

	private ShapeRenderer() {
	}

	public void begin(Matrix4fc poseMatrix, Vec3 camera) {
		pose.set(poseMatrix);
		camX = camera.x;
		camY = camera.y;
		camZ = camera.z;
		vertices = 0;
	}

	/** Gefuellte Box. */
	public void box(AABB b, int argb) {
		box(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, argb);
	}

	/** Umriss aus zwoelf duennen Balken; {@code thickness} in Bloecken. */
	public void outline(AABB b, double thickness, int argb) {
		double h = thickness / 2;
		double x0 = b.minX, y0 = b.minY, z0 = b.minZ, x1 = b.maxX, y1 = b.maxY, z1 = b.maxZ;
		for (double y : new double[] {y0, y1}) {
			for (double z : new double[] {z0, z1}) {
				box(x0 - h, y - h, z - h, x1 + h, y + h, z + h, argb);
			}
		}
		for (double x : new double[] {x0, x1}) {
			for (double z : new double[] {z0, z1}) {
				box(x - h, y0 - h, z - h, x + h, y1 + h, z + h, argb);
			}
		}
		for (double x : new double[] {x0, x1}) {
			for (double y : new double[] {y0, y1}) {
				box(x - h, y - h, z0 - h, x + h, y + h, z1 + h, argb);
			}
		}
	}

	public void box(double ax, double ay, double az, double bx, double by, double bz, int argb) {
		if (vertices + 24 > MAX_VERTICES) {
			return;
		}
		if (buffer == null) {
			buffer = new BufferBuilder(ALLOCATOR, PIPELINE.getVertexFormatMode(), PIPELINE.getVertexFormat());
		}
		float x0 = (float) (ax - camX), y0 = (float) (ay - camY), z0 = (float) (az - camZ);
		float x1 = (float) (bx - camX), y1 = (float) (by - camY), z1 = (float) (bz - camZ);
		float a = ((argb >>> 24) & 255) / 255f;
		float r = ((argb >> 16) & 255) / 255f;
		float g = ((argb >> 8) & 255) / 255f;
		float bl = (argb & 255) / 255f;

		// vorne
		v(x0, y0, z1, r, g, bl, a); v(x1, y0, z1, r, g, bl, a); v(x1, y1, z1, r, g, bl, a); v(x0, y1, z1, r, g, bl, a);
		// hinten
		v(x1, y0, z0, r, g, bl, a); v(x0, y0, z0, r, g, bl, a); v(x0, y1, z0, r, g, bl, a); v(x1, y1, z0, r, g, bl, a);
		// links
		v(x0, y0, z0, r, g, bl, a); v(x0, y0, z1, r, g, bl, a); v(x0, y1, z1, r, g, bl, a); v(x0, y1, z0, r, g, bl, a);
		// rechts
		v(x1, y0, z1, r, g, bl, a); v(x1, y0, z0, r, g, bl, a); v(x1, y1, z0, r, g, bl, a); v(x1, y1, z1, r, g, bl, a);
		// oben
		v(x0, y1, z1, r, g, bl, a); v(x1, y1, z1, r, g, bl, a); v(x1, y1, z0, r, g, bl, a); v(x0, y1, z0, r, g, bl, a);
		// unten
		v(x0, y0, z0, r, g, bl, a); v(x1, y0, z0, r, g, bl, a); v(x1, y0, z1, r, g, bl, a); v(x0, y0, z1, r, g, bl, a);
		vertices += 24;
	}

	private void v(float x, float y, float z, float r, float g, float b, float a) {
		buffer.addVertex(pose, x, y, z).setColor(r, g, b, a);
	}

	/** Baut den gesammelten Puffer und zeichnet ihn. */
	public void flush(Minecraft client) {
		if (buffer == null) {
			return;
		}
		if (vertices == 0) {
			buffer = null;
			return;
		}
		MeshData built = buffer.buildOrThrow();
		MeshData.DrawState drawState = built.drawState();
		VertexFormat format = drawState.format();

		GpuBuffer gpuVertices = upload(drawState, format, built);
		draw(client, built, drawState, gpuVertices);

		vertexBuffer.rotate();
		buffer = null;
	}

	private GpuBuffer upload(MeshData.DrawState drawState, VertexFormat format, MeshData built) {
		int size = drawState.vertexCount() * format.getVertexSize();
		if (vertexBuffer == null || vertexBuffer.size() < size) {
			if (vertexBuffer != null) {
				vertexBuffer.close();
			}
			vertexBuffer = new MappableRingBuffer(() -> Leefty.ID + " shapes",
					GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_MAP_WRITE, size);
		}
		CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
		try (GpuBuffer.MappedView view = encoder.mapBuffer(
				vertexBuffer.currentBuffer().slice(0, built.vertexBuffer().remaining()), false, true)) {
			MemoryUtil.memCopy(built.vertexBuffer(), view.data());
		}
		return vertexBuffer.currentBuffer();
	}

	private void draw(Minecraft client, MeshData built, MeshData.DrawState drawState, GpuBuffer gpuVertices) {
		built.sortQuads(ALLOCATOR, RenderSystem.getProjectionType().vertexSorting());
		GpuBuffer indices = PIPELINE.getVertexFormat().uploadImmediateIndexBuffer(built.indexBuffer());
		VertexFormat.IndexType indexType = built.drawState().indexType();

		GpuBufferSlice transforms = RenderSystem.getDynamicUniforms()
				.writeTransform(RenderSystem.getModelViewMatrix(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);
		try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
				() -> Leefty.ID + " shapes",
				client.getMainRenderTarget().getColorTextureView(), OptionalInt.empty(),
				client.getMainRenderTarget().getDepthTextureView(), OptionalDouble.empty())) {
			pass.setPipeline(PIPELINE);
			RenderSystem.bindDefaultUniforms(pass);
			pass.setUniform("DynamicTransforms", transforms);
			pass.setVertexBuffer(0, gpuVertices);
			pass.setIndexBuffer(indices, indexType);
			pass.drawIndexed(0, 0, drawState.indexCount(), 1);
		}
		built.close();
	}

	public void close() {
		ALLOCATOR.close();
		if (vertexBuffer != null) {
			vertexBuffer.close();
			vertexBuffer = null;
		}
	}
}
