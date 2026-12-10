/*
 * Copyright (C) 2025 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.wm.shell;

/**
 * Standalone defaults for the WM Shell feature flags.
 *
 * WM Shell is part of SystemUI and is not on the boot classpath of a normal app, so the
 * launcher cannot link against the real generated class. Keeping the flags disabled gives
 * the baseline product a stable, self-contained configuration.
 */
public final class Flags {
    private Flags() {}

    public static boolean addOneOffHandlerLeashes() {
        return false;
    }
    public static boolean bbevSquareCornersFix() {
        return false;
    }
    public static boolean bubbleDismissMagnetizeCollisionPrevention() {
        return false;
    }
    public static boolean bubblesFixIssuesWithRepeatedFoldUnfold() {
        return false;
    }
    public static boolean bugDontRemoveTaskBubble() {
        return false;
    }
    public static boolean consolidateSplitKeyboardShortcutControllers() {
        return false;
    }
    public static boolean disableBubbleAnythingDesktopWindowing() {
        return false;
    }
    public static boolean disableBubbleScrimLargeScreens() {
        return false;
    }
    public static boolean enable2x1Split() {
        return false;
    }
    public static boolean enableAutoTaskStackController() {
        return false;
    }
    public static boolean enableBubbleAnything() {
        return false;
    }
    public static boolean enableBubbleBar() {
        return false;
    }
    public static boolean enableBubbleBarOnPhones() {
        return false;
    }
    public static boolean enableBubblePinning() {
        return false;
    }
    public static boolean enableBubbleStashing() {
        return false;
    }
    public static boolean enableBubbleToFullscreen() {
        return false;
    }
    public static boolean enableBubbleTransitionPlanner() {
        return false;
    }
    public static boolean enableCreateAnyBubble() {
        return false;
    }
    public static boolean enableFlexibleSplit() {
        return false;
    }
    public static boolean enableFlexibleTwoAppSplit() {
        return false;
    }
    public static boolean enableGsf() {
        return false;
    }
    public static boolean enableMagneticSplitDivider() {
        return false;
    }
    public static boolean enableNewBubbleAnimations() {
        return false;
    }
    public static boolean enableOptionalBubbleOverflow() {
        return false;
    }
    public static boolean enablePip2() {
        return false;
    }
    public static boolean enablePip2OnTv() {
        return false;
    }
    public static boolean enablePipBoxShadowsV2() {
        return false;
    }
    public static boolean enablePipUmoExperience() {
        return false;
    }
    public static boolean enableShellModes() {
        return false;
    }
    public static boolean enableShellTopTaskTracking() {
        return false;
    }
    public static boolean enableTaskbarOnPhones() {
        return false;
    }
    public static boolean enableTinyTaskbar() {
        return false;
    }
    public static boolean fixAdjustAccessibilityActionsForStackViewState() {
        return false;
    }
    public static boolean fixBubbleBarFlickOnPinningAnimation() {
        return false;
    }
    public static boolean fixBubbleBarNotCollapsedIfAnimatingBubble() {
        return false;
    }
    public static boolean fixBubbleBarStashingWithHardwareKeyboard() {
        return false;
    }
    public static boolean fixBubbleBarVisibilityUpdateDropped() {
        return false;
    }
    public static boolean fixBubbleImeClipping() {
        return false;
    }
    public static boolean fixBubbleInsetsWhenInvisible() {
        return false;
    }
    public static boolean fixBubbleNotificationShowingInLockScreen() {
        return false;
    }
    public static boolean fixBubbleSwipeUpDismissBubbleBar() {
        return false;
    }
    public static boolean fixBubbledTaskHeight() {
        return false;
    }
    public static boolean fixBubblesHandleUserEducation() {
        return false;
    }
    public static boolean fixBubblesStackVisibleInImmersive() {
        return false;
    }
    public static boolean fixBubblesStashIncorrectProgress() {
        return false;
    }
    public static boolean fixBubblesStashingOnHome() {
        return false;
    }
    public static boolean fixDismissFlyoutPersistentTaskbar() {
        return false;
    }
    public static boolean fixFlickerWhenAppBubbleFromOverflow() {
        return false;
    }
    public static boolean fixMarkTaskAsTrimmable() {
        return false;
    }
    public static boolean fixPipToBubbleRelaunch() {
        return false;
    }
    public static boolean fixReduceShadowAlpha() {
        return false;
    }
    public static boolean fixSwipeUpNotificationShadeWithBubbleBar() {
        return false;
    }
    public static boolean fixTaskbarScrimViewOnHome() {
        return false;
    }
    public static boolean fixVerifyBubbleTaskIdOnRemoval() {
        return false;
    }
    public static boolean launchBubbleOnMainDisplay() {
        return false;
    }
    public static boolean resolveTrampolineDestinationPackages() {
        return false;
    }
    public static boolean taskViewTransitionsRefactor() {
        return false;
    }
    public static boolean updateBubbleBarTaskbarIntersection() {
        return false;
    }
    public static boolean updateBubbleBoundsDuringRotation() {
        return false;
    }
    public static boolean useBubbleIconFromActivityInfo() {
        return false;
    }

}
