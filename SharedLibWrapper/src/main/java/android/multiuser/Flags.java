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

package android.multiuser;

/** Standalone defaults for the platform feature flags. */
public final class Flags {
    private Flags() {}

    public static boolean addLauncherUserConfig() {
        return false;
    }
    public static boolean allowMainUserToAccessBlockedNumberProvider() {
        return false;
    }
    public static boolean allowResolverSheetForPrivateSpace() {
        return false;
    }
    public static boolean backupActivatedForAllUsers() {
        return false;
    }
    public static boolean blockPrivateSpaceCreation() {
        return false;
    }
    public static boolean cacheProfileTypeReadOnly() {
        return false;
    }
    public static boolean cacheUserRestrictionsReadOnly() {
        return false;
    }
    public static boolean cacheUserStartRealtimeReadOnly() {
        return false;
    }
    public static boolean cacheUserUnlockRealtimeReadOnly() {
        return false;
    }
    public static boolean consistentMaxUsers() {
        return false;
    }
    public static boolean createInitialUser() {
        return false;
    }
    public static boolean credentialCapture() {
        return false;
    }
    public static boolean demoteMainUser() {
        return false;
    }
    public static boolean disablePrivateSpaceItemsOnHome() {
        return false;
    }
    public static boolean dontShowOtherUsersAppsToAdmin() {
        return false;
    }
    public static boolean enableBiometricsToUnlockPrivateSpace() {
        return false;
    }
    public static boolean enableExplicitStaticOverlayAllowlisting() {
        return false;
    }
    public static boolean enableMovingContentIntoPrivateSpace() {
        return false;
    }
    public static boolean enablePermissionToAccessHiddenProfiles() {
        return false;
    }
    public static boolean enablePrivateSpaceAutolockOnRestarts() {
        return false;
    }
    public static boolean enableSystemUserOnlyForServicesAndProviders() {
        return false;
    }
    public static boolean fixAvatarContentProviderNullAuthority() {
        return false;
    }
    public static boolean hsuAllowlistActivities() {
        return false;
    }
    public static boolean hsuAllowlistNotifications() {
        return false;
    }
    public static boolean hsuAppManagement() {
        return false;
    }
    public static boolean hsuDeviceProvisioner() {
        return false;
    }
    public static boolean hsuDisableNotifications() {
        return false;
    }
    public static boolean hsuNotAdmin() {
        return false;
    }
    public static boolean hsuNotAdminForBugreports() {
        return false;
    }
    public static boolean hsuNotAdminNoExemptions() {
        return false;
    }
    public static boolean moveQuietModeOperationsToSeparateThread() {
        return false;
    }
    public static boolean perfettoMultiuserTable() {
        return false;
    }
    public static boolean profilesForAll() {
        return false;
    }
    public static boolean propertyInvalidatedCacheBypassMismatchedUids() {
        return false;
    }
    public static boolean queryUserTypeSupported() {
        return false;
    }
    public static boolean saveGlobalAndGuestRestrictionsOnSystemUserXml() {
        return false;
    }
    public static boolean saveGlobalAndGuestRestrictionsOnSystemUserXmlReadOnly() {
        return false;
    }
    public static boolean setupwizardUsernamePopulation() {
        return false;
    }
    public static boolean stopPreviousUserApps() {
        return false;
    }
    public static boolean supportCommunalProfile() {
        return false;
    }
    public static boolean supportCommunalProfileNextgen() {
        return false;
    }
    public static boolean unicornModeRefactoringForHsumReadOnly() {
        return false;
    }
    public static boolean upgradeUserSummaryBehaviour() {
        return false;
    }
    public static boolean userFilterRefactoring() {
        return false;
    }
    public static boolean userRemovalMinorApis2026() {
        return false;
    }
    public static boolean userRestrictionConfigWifiSharedPrivate() {
        return false;
    }
    public static boolean userSwitchingDialogAnimateUserAvatar() {
        return false;
    }
    public static boolean userSwitchingDialogSignoutMessage() {
        return false;
    }
    public static boolean userSwitchingDialogUseSystemWallpaper() {
        return false;
    }
}
