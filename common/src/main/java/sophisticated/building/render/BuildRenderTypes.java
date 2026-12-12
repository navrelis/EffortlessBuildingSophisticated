package sophisticated.building.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import sophisticated.building.SophisticatedBuilding;

import java.util.Optional;

/**
 * Render types of the mirror lines and planes. Both are drawn without depth test, so they stay visible through blocks.
 * Minecraft 1.21.5 moved the GL state (shader, blending, depth, culling, write masks) into render pipelines; since
 * 1.21.11 a render type is a pipeline plus a {@link RenderSetup}, and the line width is a vertex attribute
 * ({@link #LINE_WIDTH}). Since 26.1 depth test and depth writes are one optional depth stencil state; without one the
 * pipeline neither tests nor writes depth. Since 26.2 render types have no buffer size (the level's submits share one
 * staged vertex buffer).
 */
public final class BuildRenderTypes {

	/** Width of the mirror lines in pixels; every vertex of {@link #LINES} carries it. */
	public static final float LINE_WIDTH = 2.0F;

	/** Lines of the vanilla line shader (camera-facing quads); every vertex needs the line direction as normal. */
	private static final RenderPipeline LINES_PIPELINE = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
			// vanilla's MATRICES_FOG_SNIPPET, private on Forge
			.withBindGroupLayout(BindGroupLayouts.PROJECTION)
			.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			.withBindGroupLayout(BindGroupLayouts.FOG)
			.withLocation(Identifier.fromNamespaceAndPath(SophisticatedBuilding.MODID, "pipeline/lines"))
			// 26.4 has no lines snippet any more: its state is spelled out here
			.withVertexShader("core/rendertype_lines")
			.withFragmentShader("core/rendertype_lines")
			.withCull(false)
			.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH)
			.withPrimitiveTopology(PrimitiveTopology.LINES)
			.withColorTargetState(ColorTargetState.DEFAULT)
			.withDepthStencilState(Optional.empty())
			.build();

	/**
	 * Translucent planes as quads (position, colour), visible from both sides, without depth writes.
	 */
	private static final RenderPipeline PLANES_PIPELINE = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
			.withLocation(Identifier.fromNamespaceAndPath(SophisticatedBuilding.MODID, "pipeline/planes"))
			.withBindGroupLayout(BindGroupLayouts.PROJECTION)
			.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			.withVertexShader("core/position_color")
			.withFragmentShader("core/position_color")
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
			.withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withDepthStencilState(Optional.empty())
			.withCull(false)
			.build();

	public static final RenderType LINES = RenderType.create("sb_lines", RenderSetup.nonOitBuilder(LINES_PIPELINE)
			.setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
			.createRenderSetup());

	public static final RenderType PLANES = RenderType.create("sb_planes", RenderSetup.nonOitBuilder(PLANES_PIPELINE)
			.setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
			.createRenderSetup());

	private BuildRenderTypes() {
	}
}
