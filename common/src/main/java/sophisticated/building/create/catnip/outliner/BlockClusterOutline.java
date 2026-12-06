package sophisticated.building.create.catnip.outliner;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;

import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;
import sophisticated.building.create.catnip.data.Iterate;
import sophisticated.building.create.catnip.render.BindableTexture;
import sophisticated.building.create.catnip.render.OutlineRenderTypes;
import sophisticated.building.create.catnip.render.SuperRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.phys.Vec3;

/**
 * Adapted from Catnip ({@code sophisticated.building.create.catnip.outliner.BlockClusterOutline}, MIT License, Copyright (c) 2022
 * The Create Team, see LICENSE_Ponder.txt).
 */
public class BlockClusterOutline extends Outline {

	private final Cluster cluster;
	//The positions the cluster was built from (own copy), so an equal selection can reuse the finished cluster;
	//null when built from something other than a Set
	@Nullable
	private final Set<BlockPos> positions;

	protected final Vector3f pos0Temp = new Vector3f();
	protected final Vector3f pos1Temp = new Vector3f();
	protected final Vector3f pos2Temp = new Vector3f();
	protected final Vector3f pos3Temp = new Vector3f();
	protected final Vector3f normalTemp = new Vector3f();
	protected final Vector3f originTemp = new Vector3f();

	public BlockClusterOutline(Iterable<BlockPos> positions) {
		cluster = new Cluster();
		positions.forEach(cluster::include);
		this.positions = positions instanceof Set<BlockPos> set ? new HashSet<>(set) : null;
	}

	private BlockClusterOutline(Cluster cluster, Set<BlockPos> positions) {
		this.cluster = cluster;
		this.positions = positions;
	}

	/**
	 * A new outline (fresh params) that shares this outline's finished cluster, if {@code selection} holds exactly the
	 * positions it was built from; otherwise null. The cluster is never changed after it is built.
	 */
	@Nullable
	BlockClusterOutline withSamePositions(Iterable<BlockPos> selection) {
		if (positions == null || !(selection instanceof Set<BlockPos> set) || !positions.equals(set))
			return null;
		return new BlockClusterOutline(cluster, positions);
	}

	@Override
	public void render(PoseStack ms, SuperRenderTypeBuffer buffer, Vec3 camera, float pt) {
		params.loadColor(colorTemp);
		Vector4f color = colorTemp;
		int lightmap = params.lightmap;
		boolean disableLineNormals = params.disableLineNormals;

		if (params.seeThrough)
			renderSeeThrough(ms, buffer, camera, color, lightmap);
		renderFaces(ms, buffer, camera, pt, color, lightmap);
		renderEdges(ms, buffer, camera, pt, color, lightmap, disableLineNormals);
	}

	/** Dim copy of faces and edges without depth test, drawn in the early phase so the normal outline stays on top. */
	protected void renderSeeThrough(PoseStack ms, SuperRenderTypeBuffer buffer, Vec3 camera, Vector4f color, int lightmap) {
		if (cluster.isEmpty())
			return;
		Vector4f dim = new Vector4f(color.x(), color.y(), color.z(), color.w() * 0.35f);

		ms.pushPose();
		ms.translate(cluster.anchor.getX() - camera.x, cluster.anchor.getY() - camera.y,
			cluster.anchor.getZ() - camera.z);
		PoseStack.Pose pose = ms.last();

		if (params.faceTexture != null) {
			Vector4f faint = new Vector4f(color.x(), color.y(), color.z(), color.w() * 0.15f);
			VertexConsumer faces = buffer.getEarlyBuffer(OutlineRenderTypes.outlineXrayFaces(params.faceTexture.getLocation()));
			cluster.visibleFaces.forEach((face, axisDirection) -> {
				Direction direction = Direction.get(axisDirection, face.axis);
				BlockPos pos = face.pos;
				if (axisDirection == AxisDirection.POSITIVE)
					pos = pos.relative(direction.getOpposite());
				bufferBlockFace(pose, faces, pos, direction, faint, lightmap);
			});
		}

		float lineWidth = params.getLineWidth();
		if (lineWidth != 0) {
			VertexConsumer edges = buffer.getEarlyBuffer(OutlineRenderTypes.outlineXray());
			cluster.visibleEdges.forEach(edge -> {
				BlockPos pos = edge.pos;
				Vector3f origin = originTemp;
				origin.set(pos.getX(), pos.getY(), pos.getZ());
				Direction direction = Direction.get(AxisDirection.POSITIVE, edge.axis);
				bufferCuboidLine(pose, edges, origin, direction, 1, lineWidth, dim, lightmap, params.disableLineNormals);
			});
		}

		ms.popPose();
	}

	protected void renderFaces(PoseStack ms, SuperRenderTypeBuffer buffer, Vec3 camera, float pt, Vector4f color, int lightmap) {
		BindableTexture faceTexture = params.faceTexture;
		if (faceTexture == null)
			return;
		if (cluster.isEmpty())
			return;

		ms.pushPose();
		ms.translate(cluster.anchor.getX() - camera.x, cluster.anchor.getY() - camera.y,
			cluster.anchor.getZ() - camera.z);

		PoseStack.Pose pose = ms.last();
		RenderType renderType = OutlineRenderTypes.outlineTranslucent(faceTexture.getLocation(), true);
		VertexConsumer consumer = buffer.getLateBuffer(renderType);

		cluster.visibleFaces.forEach((face, axisDirection) -> {
			Direction direction = Direction.get(axisDirection, face.axis);
			BlockPos pos = face.pos;
			if (axisDirection == AxisDirection.POSITIVE)
				pos = pos.relative(direction.getOpposite());
			bufferBlockFace(pose, consumer, pos, direction, color, lightmap);
		});

		ms.popPose();
	}

	protected void renderEdges(PoseStack ms, SuperRenderTypeBuffer buffer, Vec3 camera, float pt, Vector4f color, int lightmap, boolean disableNormals) {
		float lineWidth = params.getLineWidth();
		if (lineWidth == 0)
			return;
		if (cluster.isEmpty())
			return;

		ms.pushPose();
		ms.translate(cluster.anchor.getX() - camera.x, cluster.anchor.getY() - camera.y,
			cluster.anchor.getZ() - camera.z);

		PoseStack.Pose pose = ms.last();
		VertexConsumer consumer = buffer.getBuffer(OutlineRenderTypes.outlineSolid());

		cluster.visibleEdges.forEach(edge -> {
			BlockPos pos = edge.pos;
			Vector3f origin = originTemp;
			origin.set(pos.getX(), pos.getY(), pos.getZ());
			Direction direction = Direction.get(AxisDirection.POSITIVE, edge.axis);
			bufferCuboidLine(pose, consumer, origin, direction, 1, lineWidth, color, lightmap, disableNormals);
		});

		ms.popPose();
	}

	public static void loadFaceData(Direction face, Vector3f pos0, Vector3f pos1, Vector3f pos2, Vector3f pos3, Vector3f normal) {
		switch (face) {
			case DOWN: {
				// 0 1 2 3
				pos0.set(0, 0, 1);
				pos1.set(0, 0, 0);
				pos2.set(1, 0, 0);
				pos3.set(1, 0, 1);
				normal.set(0, -1, 0);
				break;
			}
			case UP: {
				// 4 5 6 7
				pos0.set(0, 1, 0);
				pos1.set(0, 1, 1);
				pos2.set(1, 1, 1);
				pos3.set(1, 1, 0);
				normal.set(0, 1, 0);
				break;
			}
			case NORTH: {
				// 7 2 1 4
				pos0.set(1, 1, 0);
				pos1.set(1, 0, 0);
				pos2.set(0, 0, 0);
				pos3.set(0, 1, 0);
				normal.set(0, 0, -1);
				break;
			}
			case SOUTH: {
				// 5 0 3 6
				pos0.set(0, 1, 1);
				pos1.set(0, 0, 1);
				pos2.set(1, 0, 1);
				pos3.set(1, 1, 1);
				normal.set(0, 0, 1);
				break;
			}
			case WEST: {
				// 4 1 0 5
				pos0.set(0, 1, 0);
				pos1.set(0, 0, 0);
				pos2.set(0, 0, 1);
				pos3.set(0, 1, 1);
				normal.set(-1, 0, 0);
				break;
			}
			case EAST: {
				// 6 3 2 7
				pos0.set(1, 1, 1);
				pos1.set(1, 0, 1);
				pos2.set(1, 0, 0);
				pos3.set(1, 1, 0);
				normal.set(1, 0, 0);
				break;
			}
		}
	}

	public static void addPos(float x, float y, float z, Vector3f pos0, Vector3f pos1, Vector3f pos2, Vector3f pos3) {
		pos0.add(x, y, z);
		pos1.add(x, y, z);
		pos2.add(x, y, z);
		pos3.add(x, y, z);
	}

	protected void bufferBlockFace(PoseStack.Pose pose, VertexConsumer consumer, BlockPos pos, Direction face, Vector4f color, int lightmap) {
		Vector3f pos0 = pos0Temp;
		Vector3f pos1 = pos1Temp;
		Vector3f pos2 = pos2Temp;
		Vector3f pos3 = pos3Temp;
		Vector3f normal = normalTemp;

		loadFaceData(face, pos0, pos1, pos2, pos3, normal);
		addPos(pos.getX() + face.getStepX() / 128f,
			pos.getY() + face.getStepY() / 128f,
			pos.getZ() + face.getStepZ() / 128f,
			pos0, pos1, pos2, pos3);

		bufferQuad(pose, consumer, pos0, pos1, pos2, pos3, color, lightmap, normal);
	}

	private static class Cluster {

		private BlockPos anchor;
		private final Map<MergeEntry, AxisDirection> visibleFaces;
		private final Set<MergeEntry> visibleEdges;

		public Cluster() {
			visibleEdges = new HashSet<>();
			visibleFaces = new HashMap<>();
		}

		public boolean isEmpty() {
			return anchor == null;
		}

		public void include(BlockPos pos) {
			if (anchor == null)
				anchor = pos;

			pos = pos.subtract(anchor);

			// 6 FACES
			for (Axis axis : Iterate.axes) {
				Direction direction = Direction.get(AxisDirection.POSITIVE, axis);
				for (int offset : Iterate.zeroAndOne) {
					MergeEntry entry = new MergeEntry(axis, pos.relative(direction, offset));
					if (visibleFaces.remove(entry) == null)
						visibleFaces.put(entry, offset == 0 ? AxisDirection.NEGATIVE : AxisDirection.POSITIVE);
				}
			}

			// 12 EDGES
			for (Axis axis : Iterate.axes) {
				for (Axis axis2 : Iterate.axes) {
					if (axis == axis2)
						continue;
					for (Axis axis3 : Iterate.axes) {
						if (axis == axis3)
							continue;
						if (axis2 == axis3)
							continue;

						Direction direction = Direction.get(AxisDirection.POSITIVE, axis2);
						Direction direction2 = Direction.get(AxisDirection.POSITIVE, axis3);

						for (int offset : Iterate.zeroAndOne) {
							BlockPos entryPos = pos.relative(direction, offset);
							for (int offset2 : Iterate.zeroAndOne) {
								entryPos = entryPos.relative(direction2, offset2);
								MergeEntry entry = new MergeEntry(axis, entryPos);
								if (!visibleEdges.remove(entry))
									visibleEdges.add(entry);
							}
						}
					}

					break;
				}
			}

		}

	}

	private static class MergeEntry {

		private final Axis axis;
		private final BlockPos pos;

		public MergeEntry(Axis axis, BlockPos pos) {
			this.axis = axis;
			this.pos = pos;
		}

		@Override
		public boolean equals(Object o) {
			if (this == o)
				return true;
			if (!(o instanceof MergeEntry))
				return false;
			MergeEntry other = (MergeEntry) o;

			return this.axis == other.axis && this.pos.equals(other.pos);
		}

		@Override
		public int hashCode() {
			return this.pos.hashCode() * 31 + axis.ordinal();
		}
	}

}
