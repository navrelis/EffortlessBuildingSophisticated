package sophisticated.building.create.catnip.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.resources.Identifier;
import sophisticated.building.SophisticatedBuilding;

/**
 * GUI render pipelines of the mod. Catnip drew its stencilled icons through the GL stencil buffer; Minecraft render
 * pipelines (1.21.5+) have no stencil state, so a stencilled icon is drawn as one quad of the icon texture whose opaque
 * texels show the vertex colours (the gradient) and whose transparent texels are discarded
 * ({@code assets/effortlessbuildingexpanded/shaders/core/gui_stencil_gradient.fsh}).
 */
public final class GuiPipelines {

	/** The state of the textured GUI pipeline (a snippet until 26.3) with its own fragment shader. */
	private static final RenderPipeline STENCIL_GRADIENT_PIPELINE = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
		.withLocation(Identifier.fromNamespaceAndPath(SophisticatedBuilding.MODID, "pipeline/gui_stencil_gradient"))
		.withBindGroupLayout(BindGroupLayouts.PROJECTION)
		.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
		.withVertexShader("core/position_tex_color")
		.withFragmentShader(Identifier.fromNamespaceAndPath(SophisticatedBuilding.MODID, "core/gui_stencil_gradient"))
		.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
		.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
		.withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
		.withPrimitiveTopology(PrimitiveTopology.QUADS)
		.build();

	/** Quads (position, UV, colour) that show only their vertex colour, where the bound texture is not transparent. */
	public static final GuiPipeline STENCIL_GRADIENT = GuiPipeline.of(() -> STENCIL_GRADIENT_PIPELINE);

	private GuiPipelines() {
	}
}
