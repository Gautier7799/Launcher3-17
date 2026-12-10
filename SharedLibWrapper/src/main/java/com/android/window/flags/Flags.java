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

package com.android.window.flags;

/** Standalone defaults for the platform feature flags. */
public final class Flags {
    private Flags() {}

    public static boolean activityEmbeddingInteractiveDividerFlag() {
        return false;
    }
    public static boolean activityEmbeddingMetrics() {
        return false;
    }
    public static boolean activityStartInterceptorSpeedbumps() {
        return false;
    }
    public static boolean addBgColorForTransparentBubbles() {
        return false;
    }
    public static boolean aiDesksPlatform() {
        return false;
    }
    public static boolean allowDisableActivityRecordInputSink() {
        return false;
    }
    public static boolean allowDragAndDropWhenInteractiveBugfix() {
        return false;
    }
    public static boolean alwaysMoveTaskToBackOnBackPressedFeatureFlag() {
        return false;
    }
    public static boolean alwaysSeqIdLayout() {
        return false;
    }
    public static boolean alwaysSeqIdLayoutWear() {
        return false;
    }
    public static boolean alwaysUpdateWallpaperPermission() {
        return false;
    }
    public static boolean aodTransition() {
        return false;
    }
    public static boolean appCompatEnableBlurWallpaperInShell() {
        return false;
    }
    public static boolean appCompatPropertiesApi() {
        return false;
    }
    public static boolean appCompatRefactoringRoundedCornersAnimation() {
        return false;
    }
    public static boolean appCompatRefactoringUseActivityLeashForLetterboxing() {
        return false;
    }
    public static boolean appCompatUiFramework() {
        return false;
    }
    public static boolean appheaderLaunchColorBugfix() {
        return false;
    }
    public static boolean applyLifecycleOnPipChange() {
        return false;
    }
    public static boolean assistDisplayIdPublic() {
        return false;
    }
    public static boolean avoidIntermediateDestroyingState() {
        return false;
    }
    public static boolean balAdditionalStartModes() {
        return false;
    }
    public static boolean balAsmOptInNullTopActivity() {
        return false;
    }
    public static boolean balCoverIntentSender() {
        return false;
    }
    public static boolean balDontAddBalTokenInSetAllowBgActivityStarts() {
        return false;
    }
    public static boolean balDontBringExistingBackgroundTaskStackToFg() {
        return false;
    }
    public static boolean balIgnoreCallback() {
        return false;
    }
    public static boolean balReduceGracePeriod() {
        return false;
    }
    public static boolean balReportAbortedActivityStarts() {
        return false;
    }
    public static boolean balRespectAppSwitchStateWhenCheckBoundByForegroundUid() {
        return false;
    }
    public static boolean balSendIntentWithOptions() {
        return false;
    }
    public static boolean balStrictModeRo() {
        return false;
    }
    public static boolean betterDeskDeactivationInRecentsTransition() {
        return false;
    }
    public static boolean cameraCompatIgnoreRequestedOrientationAllowed() {
        return false;
    }
    public static boolean cameraCompatLandscapeCameraSupport() {
        return false;
    }
    public static boolean cameraCompatUnifyCameraPolicies() {
        return false;
    }
    public static boolean cameraCompatUpdateTreatmentOnRotation() {
        return false;
    }
    public static boolean changeDisplayFocusOnWallpaperTouch() {
        return false;
    }
    public static boolean changeMinAspectRatioPermission() {
        return false;
    }
    public static boolean closeFullscreenAndSplitscreenKeyboardShortcut() {
        return false;
    }
    public static boolean closeToSquareConfigIncludesStatusBar() {
        return false;
    }
    public static boolean commitKeyguardOcclusionBeforeWakingUp() {
        return false;
    }
    public static boolean consolidateRemoveStartingWindowFromTask() {
        return false;
    }
    public static boolean coverDisplayOptIn() {
        return false;
    }
    public static boolean crossDisplayTransitionV2() {
        return false;
    }
    public static boolean currentAnimatorScaleUsesSharedMemory() {
        return false;
    }
    public static boolean currentUserAccessUnassignedDisplays() {
        return false;
    }
    public static boolean defaultDeskWithoutWarmupMigration() {
        return false;
    }
    public static boolean deferResumeEndBeforeEnsureActivityConfigurationBugfix() {
        return false;
    }
    public static boolean deferResumeFocusInNonFocusedWindow() {
        return false;
    }
    public static boolean delegateRequestFullscreenHandlingToShell() {
        return false;
    }
    public static boolean density390Api() {
        return false;
    }
    public static boolean deprecateMakeTaskLaunchBehind() {
        return false;
    }
    public static boolean deprecateSurfaceAnimationFrameCallback() {
        return false;
    }
    public static boolean desktopAiPlatform() {
        return false;
    }
    public static boolean desktopHomescreenIconsApplaunchTransitions() {
        return false;
    }
    public static boolean desktopMinimizeLastTaskBugfix() {
        return false;
    }
    public static boolean desktopOverviewRotationTaskResizeBugfix() {
        return false;
    }
    public static boolean deviceEngagementMode() {
        return false;
    }
    public static boolean differentDisplayLaunchFocusRestriction() {
        return false;
    }
    public static boolean dimmingWallpaperForMaximizedAndTiled() {
        return false;
    }
    public static boolean disableDisplayForceFreeformOnPc() {
        return false;
    }
    public static boolean disableRestoreNonFullscreenBoundsOnConfigurationChange() {
        return false;
    }
    public static boolean enableAddWindowDecorationToAllTasks() {
        return false;
    }
    public static boolean enableAnimationOnBackNavigationInterception() {
        return false;
    }
    public static boolean enableAppRestartAfterUpdate() {
        return false;
    }
    public static boolean enableAppRestartAfterUpdateSplitScreen() {
        return false;
    }
    public static boolean enableAutoRecoveryFromSelfKill() {
        return false;
    }
    public static boolean enableAutoRotateOnSlateState() {
        return false;
    }
    public static boolean enableBackNavigationDesktopAppNoMinimize() {
        return false;
    }
    public static boolean enableBorderSettings() {
        return false;
    }
    public static boolean enableBoundsRestoringOnDragExit() {
        return false;
    }
    public static boolean enableBoxShadowSettings() {
        return false;
    }
    public static boolean enableBubbleRootTask() {
        return false;
    }
    public static boolean enableBugFixesForSecondaryDisplay() {
        return false;
    }
    public static boolean enableCaptionCompatInsetConversion() {
        return false;
    }
    public static boolean enableCloseLidWmShellBugfix() {
        return false;
    }
    public static boolean enableConnectedDisplaysWallpaperPresentations() {
        return false;
    }
    public static boolean enableConsolidatedWindowOptions() {
        return false;
    }
    public static boolean enableCrossDisplaySnapSupport() {
        return false;
    }
    public static boolean enableCrossDisplaysAppLaunchTransition() {
        return false;
    }
    public static boolean enableDesktopAppHandleAnimation() {
        return false;
    }
    public static boolean enableDesktopAppLaunchAlttabTransitions() {
        return false;
    }
    public static boolean enableDesktopAppLaunchTransitions() {
        return false;
    }
    public static boolean enableDesktopFirstBasedDefaultToDesktopBugfix() {
        return false;
    }
    public static boolean enableDesktopFirstExemptedSourceBugfix() {
        return false;
    }
    public static boolean enableDesktopFirstLaptopStateBugfix() {
        return false;
    }
    public static boolean enableDesktopFirstMultipleLaunchRootBugfix() {
        return false;
    }
    public static boolean enableDesktopFirstPolicyInLpm() {
        return false;
    }
    public static boolean enableDesktopFirstTopFullscreenBugfix() {
        return false;
    }
    public static boolean enableDesktopFirstUserChangeBugfix() {
        return false;
    }
    public static boolean enableDesktopImeBugfix() {
        return false;
    }
    public static boolean enableDesktopModeThroughDevOption() {
        return false;
    }
    public static boolean enableDesktopTaskbarInFullscreenMode() {
        return false;
    }
    public static boolean enableDesktopTaskbarOnFreeformDisplays() {
        return false;
    }
    public static boolean enableDesktopWallpaperActivityForSystemUser() {
        return false;
    }
    public static boolean enableDesktopWindowingAppHandleEducation() {
        return false;
    }
    public static boolean enableDesktopWindowingAppToWebEducation() {
        return false;
    }
    public static boolean enableDesktopWindowingBackNavigation() {
        return false;
    }
    public static boolean enableDesktopWindowingEnterTransitionBugfix() {
        return false;
    }
    public static boolean enableDesktopWindowingEnterTransitions() {
        return false;
    }
    public static boolean enableDesktopWindowingExitTransitions() {
        return false;
    }
    public static boolean enableDesktopWindowingExitTransitionsBugfix() {
        return false;
    }
    public static boolean enableDesktopWindowingFreeFloatingPip() {
        return false;
    }
    public static boolean enableDesktopWindowingMode() {
        return false;
    }
    public static boolean enableDesktopWindowingPersistence() {
        return false;
    }
    public static boolean enableDesktopWindowingSizeConstraints() {
        return false;
    }
    public static boolean enableDesktopWindowingTransitions() {
        return false;
    }
    public static boolean enableDesktopWindowingWallpaperActivity() {
        return false;
    }
    public static boolean enableDisplayDisconnectFullscreen() {
        return false;
    }
    public static boolean enableDisplayDisconnectInteraction() {
        return false;
    }
    public static boolean enableDisplayDisconnectPip() {
        return false;
    }
    public static boolean enableDisplayDisconnectSplitscreen() {
        return false;
    }
    public static boolean enableDisplayReconnectInteraction() {
        return false;
    }
    public static boolean enableDisplayWindowingModeSwitching() {
        return false;
    }
    public static boolean enableDrawingAppHandle() {
        return false;
    }
    public static boolean enableEnhancedAppToWebTransition() {
        return false;
    }
    public static boolean enableExperimentalBubblesController() {
        return false;
    }
    public static boolean enableFluidResizingForListedApps() {
        return false;
    }
    public static boolean enableFocusResetOnDisplayRemoval() {
        return false;
    }
    public static boolean enableFocusTransitionObserverCleanup() {
        return false;
    }
    public static boolean enableFreeformBoxShadowsV2() {
        return false;
    }
    public static boolean enableFreeformFallbackTransitionObserver() {
        return false;
    }
    public static boolean enableFullscreenInNewTaskPreference() {
        return false;
    }
    public static boolean enableFullscreenWindowControls() {
        return false;
    }
    public static boolean enableGameControlsHandleMenuEntry() {
        return false;
    }
    public static boolean enableHandleInputFix() {
        return false;
    }
    public static boolean enableHandlersDebuggingMode() {
        return false;
    }
    public static boolean enableHomeScreenPeeking() {
        return false;
    }
    public static boolean enableInputDispatcherLongMethodTracing() {
        return false;
    }
    public static boolean enableInteractionDependentTabTearingBounds() {
        return false;
    }
    public static boolean enableInteractivePictureInPicture() {
        return false;
    }
    public static boolean enableLauncherHandleGoHomeKeyboardShortcut() {
        return false;
    }
    public static boolean enableLessActivityRecreationOnConfigChange() {
        return false;
    }
    public static boolean enableMergeAnimations() {
        return false;
    }
    public static boolean enableMultiDisplaySplit() {
        return false;
    }
    public static boolean enableMultipleDesktopsDefaultActivationInDesktopFirstDisplays() {
        return false;
    }
    public static boolean enableNoResizeCursor() {
        return false;
    }
    public static boolean enableNonDefaultDisplaySplitBugfix() {
        return false;
    }
    public static boolean enableOpenByDefaultDialogFocusBugfix() {
        return false;
    }
    public static boolean enableOverflowButtonForTaskbarPinnedItems() {
        return false;
    }
    public static boolean enablePerDisplayDesktopWallpaperActivity() {
        return false;
    }
    public static boolean enablePinningAppWithContextMenu() {
        return false;
    }
    public static boolean enablePresentationStopsTopTaskBugfix() {
        return false;
    }
    public static boolean enablePreventDesktopInLocktaskmodeBugfix() {
        return false;
    }
    public static boolean enablePrivilegedAppTransparentWindowingExemptions() {
        return false;
    }
    public static boolean enableProjectedDisplayDesktopMode() {
        return false;
    }
    public static boolean enableRememberedBounds() {
        return false;
    }
    public static boolean enableRequestFullscreenRefactor() {
        return false;
    }
    public static boolean enableRequireMovableTaskApi() {
        return false;
    }
    public static boolean enableResizingMetrics() {
        return false;
    }
    public static boolean enableShellThreadLintCheck() {
        return false;
    }
    public static boolean enableSplitDismissAnimationV2() {
        return false;
    }
    public static boolean enableSteppedCascading() {
        return false;
    }
    public static boolean enableSysDecorsCallbacksViaWm() {
        return false;
    }
    public static boolean enableTaskPositionerRefactor() {
        return false;
    }
    public static boolean enableTaskPositionerRefactorClank() {
        return false;
    }
    public static boolean enableTaskPositionerRefactorForListedApps() {
        return false;
    }
    public static boolean enableTaskStackObserverInShell() {
        return false;
    }
    public static boolean enableTaskbarConnectedDisplays() {
        return false;
    }
    public static boolean enableTaskbarOverflow() {
        return false;
    }
    public static boolean enableTrampolineTaskAffinityBugfix() {
        return false;
    }
    public static boolean enableTransientGestureInSystemUi() {
        return false;
    }
    public static boolean enableUserPreferredHdrMode() {
        return false;
    }
    public static boolean enableVeilLessWindowMaximizationForListedApps() {
        return false;
    }
    public static boolean enableWindowDecorationRefactor() {
        return false;
    }
    public static boolean enableWindowRepositioningApi() {
        return false;
    }
    public static boolean enforceEdgeToEdge() {
        return false;
    }
    public static boolean engagementControlApi() {
        return false;
    }
    public static boolean ensureKeyguardDoesTransitionStartingBugFix() {
        return false;
    }
    public static boolean ensureWallpaperDrawnOnDisplaySwitch() {
        return false;
    }
    public static boolean excludeCaptionInsetsOptOutApi() {
        return false;
    }
    public static boolean fallbackTransitionPlayer() {
        return false;
    }
    public static boolean fifoPriorityForMajorUiProcesses() {
        return false;
    }
    public static boolean filterEventsFromIrrelevantDevicesInDragMoveResize() {
        return false;
    }
    public static boolean fixCrossActivityBackAnimationInBubbles() {
        return false;
    }
    public static boolean fixHideOverlayApi() {
        return false;
    }
    public static boolean fixMultiWindowTaskFocusChange() {
        return false;
    }
    public static boolean fixTfAdjacentFocus() {
        return false;
    }
    public static boolean fixWallpaperDimIssues26q2() {
        return false;
    }
    public static boolean fullscreenKeyIgnoresBubbleBugfix() {
        return false;
    }
    public static boolean grantManageKeyGesturesToRecents() {
        return false;
    }
    public static boolean handleOverviewDesktopScrimBugfix() {
        return false;
    }
    public static boolean homeActivityAlwaysPresent() {
        return false;
    }
    public static boolean homePackageWindowingExemptionsBugFix() {
        return false;
    }
    public static boolean idempotentWctResolution() {
        return false;
    }
    public static boolean ignoreCornerRadiusAndShadows() {
        return false;
    }
    public static boolean improveFluidResizingPerformance() {
        return false;
    }
    public static boolean inheritConsecutiveLaunchCallerUid() {
        return false;
    }
    public static boolean interceptTouchEventForAppHeaderDragMove() {
        return false;
    }
    public static boolean jankApi() {
        return false;
    }
    public static boolean keepShowWallpaperOnBottom() {
        return false;
    }
    public static boolean launchGamesInFullscreenByAllowlist() {
        return false;
    }
    public static boolean letterboxBackgroundWallpaper() {
        return false;
    }
    public static boolean liteTaskDescriptionChanged() {
        return false;
    }
    public static boolean maskPresentationFlagsOnInternalDisplays() {
        return false;
    }
    public static boolean mergePredictiveBackTransactionTogether() {
        return false;
    }
    public static boolean mirrorSurfaceApi() {
        return false;
    }
    public static boolean moveTaskToFrontOnDragResizingBugfix() {
        return false;
    }
    public static boolean moveToExternalDisplayShortcut() {
        return false;
    }
    public static boolean multiCrop() {
        return false;
    }
    public static boolean nestedTasksWithIndependentBoundsBugfix() {
        return false;
    }
    public static boolean noTransferFirstWindowDrawn() {
        return false;
    }
    public static boolean oneWaySetTaskDescription() {
        return false;
    }
    public static boolean onlyCacheLowResTaskSnapshot() {
        return false;
    }
    public static boolean partialTranslucentActivityEmbedding() {
        return false;
    }
    public static boolean pauseActivityByTf() {
        return false;
    }
    public static boolean perfectEdge() {
        return false;
    }
    public static boolean portWindowSizeAnimation() {
        return false;
    }
    public static boolean predictiveBackPrioritySystemNavigationObserver() {
        return false;
    }
    public static boolean predictiveBackSwipeEdgeNoneApi() {
        return false;
    }
    public static boolean predictiveBackSystemOverrideCallback() {
        return false;
    }
    public static boolean predictiveBackTimestampApi() {
        return false;
    }
    public static boolean prioritizeVisibleTaskDisplayOverSource() {
        return false;
    }
    public static boolean protectSetLaunchWindowingModeApi() {
        return false;
    }
    public static boolean quickBubbleSwitch() {
        return false;
    }
    public static boolean reduceChangedExclusionRectsMsgs() {
        return false;
    }
    public static boolean reduceWindowTraversalOnEntering() {
        return false;
    }
    public static boolean reenableAppHandleColorAnimations() {
        return false;
    }
    public static boolean refactorCaptionSandboxingToCore() {
        return false;
    }
    public static boolean refineAncestorSearchAndBounds() {
        return false;
    }
    public static boolean releaseAllTransitionSurfacesOnIdle() {
        return false;
    }
    public static boolean removeStartingWindowWhenCommitInvisible() {
        return false;
    }
    public static boolean reparentDeskLeafTasksIfRelaunched() {
        return false;
    }
    public static boolean reportMissedEnterAnimOnResume() {
        return false;
    }
    public static boolean repositoryBasedPersistenceBgThread() {
        return false;
    }
    public static boolean requestFullscreenApiPermission() {
        return false;
    }
    public static boolean respectRequestedTaskSnapshotResolution() {
        return false;
    }
    public static boolean respectSystemDefaultMinSize() {
        return false;
    }
    public static boolean returnWindowlessRootViewsInWmglobalGetwindowview() {
        return false;
    }
    public static boolean runtimeDensityResolutionForWindowLayout() {
        return false;
    }
    public static boolean runtimeDensityResolutionForWindowLayoutBugfix() {
        return false;
    }
    public static boolean safeRegionLetterboxingV1() {
        return false;
    }
    public static boolean screenCaptureExclusionFlags() {
        return false;
    }
    public static boolean screenRecordingCallbacks() {
        return false;
    }
    public static boolean scrollingFromLetterbox() {
        return false;
    }
    public static boolean scvhSetFocusableApi() {
        return false;
    }
    public static boolean scvhSurfaceControlLifetimeFix() {
        return false;
    }
    public static boolean sdkDesiredPresentTime() {
        return false;
    }
    public static boolean secureContentFailureUi() {
        return false;
    }
    public static boolean sendNewInsetsStateWithRotation() {
        return false;
    }
    public static boolean sharedSurfaceTransitionAnimation() {
        return false;
    }
    public static boolean showAppHandleLargeScreens() {
        return false;
    }
    public static boolean showDesktopExperienceDevOption() {
        return false;
    }
    public static boolean showDesktopWindowingDevOption() {
        return false;
    }
    public static boolean showHomeBehindDesktop() {
        return false;
    }
    public static boolean showImeLayeringTargetWhenAdding() {
        return false;
    }
    public static boolean showWhenLockedDesktopBugfix() {
        return false;
    }
    public static boolean skipDeactivationOfDeskWithNothingInFront() {
        return false;
    }
    public static boolean skipKillProcessForDesktopTaskCoreCloseTransition() {
        return false;
    }
    public static boolean sleepWakeTransitions() {
        return false;
    }
    public static boolean supportCustomDimColor() {
        return false;
    }
    public static boolean syncBeforeEnablingScreen() {
        return false;
    }
    public static boolean syncedDisplayModeUpdates() {
        return false;
    }
    public static boolean syncedInsetsAnimation() {
        return false;
    }
    public static boolean systemContentPriority() {
        return false;
    }
    public static boolean touchPassThroughOptIn() {
        return false;
    }
    public static boolean trackLaunchOriginator() {
        return false;
    }
    public static boolean transitInvisibleExistenceChange() {
        return false;
    }
    public static boolean transitMixpatcherBase() {
        return false;
    }
    public static boolean transitReadyTracking() {
        return false;
    }
    public static boolean transitTrackerPlumbing() {
        return false;
    }
    public static boolean transitionHandlerCujTags() {
        return false;
    }
    public static boolean unifyShellBinders() {
        return false;
    }
    public static boolean untrustedEmbeddingAnyAppPermission() {
        return false;
    }
    public static boolean untrustedEmbeddingStateSharing() {
        return false;
    }
    public static boolean updateDesktopScrimOnDesktopTaskLaunch() {
        return false;
    }
    public static boolean updateDesktopScrimOnDragResizeEnd() {
        return false;
    }
    public static boolean updateDesktopScrimOnFullscreenLaunch() {
        return false;
    }
    public static boolean updateDesktopScrimOnMoveTaskToDesk() {
        return false;
    }
    public static boolean updateDesktopScrimWhenLockedBugfix() {
        return false;
    }
    public static boolean updateDesktopScrimWhenMoveTaskToFrontBugfix() {
        return false;
    }
    public static boolean updateDimsWhenWindowShown() {
        return false;
    }
    public static boolean useClientSurface() {
        return false;
    }
    public static boolean useInputReportedFocusForAccessibility() {
        return false;
    }
    public static boolean useKnownDisplayIdForBaseContext() {
        return false;
    }
    public static boolean useSnapshotFixedRotation() {
        return false;
    }
    public static boolean vdmForceAppUniversalResizableApi() {
        return false;
    }
    public static boolean virtualDisplayCanCreateSystemApplicationOverlay() {
        return false;
    }
    public static boolean virtualGamepadDeveloperOptOut() {
        return false;
    }
    public static boolean virtualGamepadOverride() {
        return false;
    }
    public static boolean waitForPresentFenceOnDisplaySwitch() {
        return false;
    }
}
