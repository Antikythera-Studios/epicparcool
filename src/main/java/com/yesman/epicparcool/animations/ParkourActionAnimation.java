package com.yesman.epicparcool.animations;

import net.minecraft.world.phys.Vec3;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.api.animation.JointTransform;
import yesman.epicfight.api.animation.Keyframe;
import yesman.epicfight.api.animation.Pose;
import yesman.epicfight.api.animation.TransformSheet;
import yesman.epicfight.api.animation.property.AnimationProperty.ActionAnimationProperty;
import yesman.epicfight.api.animation.property.MoveCoordFunctions;
import yesman.epicfight.api.animation.property.MoveCoordFunctions.MoveCoordSetter;
import yesman.epicfight.api.animation.types.ActionAnimation;
import yesman.epicfight.api.animation.types.DynamicAnimation;
import yesman.epicfight.api.animation.types.LinkAnimation;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.api.utils.math.Vec3f;
import yesman.epicfight.main.EpicFightSharedConstants;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

/// An [ActionAnimation] that keeps the body where it was when the animation begins.
public class ParkourActionAnimation extends ActionAnimation {
	/// Moves the player to the destination keyframe at an even speed, from the tick after the animation starts.
	public static final MoveCoordSetter GLIDE_TO_DESTINATION = (self, entitypatch, transformSheet) -> {
		ActionAnimation animation = (ActionAnimation)self.getRealAnimation().get();
		Vec3 origin = animation.getProperty(ActionAnimationProperty.DEST_LOCATION_PROVIDER).orElse(MoveCoordFunctions.NO_DEST).get(self, entitypatch);
		Vec3 start = entitypatch.getOriginal().position();

		if (origin == null) {
			transformSheet.readFrom(TransformSheet.EMPTY_SHEET_PROVIDER.apply(start));
			return;
		}

		float yRot = animation.getProperty(ActionAnimationProperty.DEST_COORD_YROT_PROVIDER).map(provider -> provider.get(self, entitypatch)).orElseGet(entitypatch::getYRot);
		int destination = animation.getProperty(ActionAnimationProperty.COORD_DEST_KEYFRAME_INDEX).orElse(0);
		Keyframe[] coord = animation.getCoord().getKeyframes();
		Vec3f departure = Vec3f.fromDoubleVector(start);
		Vec3f arrival = toWorld(coord[destination], origin, yRot);

		if (self instanceof LinkAnimation linkAnimation) {
			float moveStart = Math.min(EpicFightSharedConstants.A_TICK, linkAnimation.getTotalTime());
			float moveTime = linkAnimation.getTotalTime() - moveStart;
			float remainingTime = Math.max(coord[destination].time() - linkAnimation.getNextStartTime(), EpicFightSharedConstants.A_TICK);
			transformSheet.readFrom(new TransformSheet(new Keyframe[] {
				new Keyframe(0.0F, JointTransform.translation(departure)),
				new Keyframe(moveStart, JointTransform.translation(departure)),
				new Keyframe(linkAnimation.getTotalTime() + 0.001F, JointTransform.translation(Vec3f.interpolate(departure, arrival, moveTime / (moveTime + remainingTime), null)))
			}));
			return;
		}

		Keyframe[] path = new Keyframe[coord.length - Math.max(destination - 1, 0)];

		for (int i = 0; i < path.length; i++) {
			Keyframe keyframe = coord[coord.length - path.length + i];
			path[i] = new Keyframe(keyframe.time(), JointTransform.translation(toWorld(keyframe, origin, yRot)));
		}

		if (destination > 0) {
			path[0] = new Keyframe(0.0F, JointTransform.translation(departure));
		}

		transformSheet.readFrom(new TransformSheet(path));
	};

	public ParkourActionAnimation(float transitionTime, AnimationAccessor<? extends ActionAnimation> accessor, AssetAccessor<? extends Armature> armature) {
		super(transitionTime, accessor, armature);
	}

	public ParkourActionAnimation(float transitionTime, float postDelay, AnimationAccessor<? extends ActionAnimation> accessor, AssetAccessor<? extends Armature> armature) {
		super(transitionTime, postDelay, accessor, armature);
	}

	/// The path comes from the animation file, which is not read before the animation is needed.
	@Override
	public TransformSheet getCoord() {
		this.getAnimationClip();
		return super.getCoord();
	}

	/// The body is already positioned relative to the movement when the animation has its own path.
	@Override
	public void correctRootJoint(DynamicAnimation animation, Pose pose, LivingEntityPatch<?> entitypatch, float time, float partialTicks) {
		if (this.getProperty(ActionAnimationProperty.COORD).isEmpty()) {
			super.correctRootJoint(animation, pose, entitypatch, time, partialTicks);
		}
	}

	/// An animation starts within a tick the player already moved in, so gliding waits for the next one.
	@Override
	protected void move(LivingEntityPatch<?> entitypatch, AssetAccessor<? extends DynamicAnimation> animation) {
		boolean firstStep = animation.get().isLinkAnimation() && entitypatch.getAnimator().getPlayerFor(this.getAccessor()).getPrevElapsedTime() <= 0.0F;

		if (!firstStep || this.getProperty(ActionAnimationProperty.COORD_SET_BEGIN).orElse(null) != GLIDE_TO_DESTINATION) {
			super.move(entitypatch, animation);
		}
	}

	private static Vec3f toWorld(Keyframe keyframe, Vec3 origin, float yRot) {
		Vec3f position = keyframe.transform().translation().copy();
		position.rotate(-yRot, Vec3f.Y_AXIS);
		return position.multiply(-1.0F, 1.0F, -1.0F).add(origin);
	}
}
