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

package com.android.providers.media.flags;

/** Standalone defaults for the platform feature flags. */
public final class Flags {
    private Flags() {}

    public static boolean accessMediaOwnerPackageNamePermission() {
        return false;
    }
    public static boolean audioSampleColumns() {
        return false;
    }
    public static boolean cloudMediaProviderSearch() {
        return false;
    }
    public static boolean cloudProviderAlbumsAsCategoryApi() {
        return false;
    }
    public static boolean enableBackupAndRestore() {
        return false;
    }
    public static boolean enableCloudMediaProviderCapabilities() {
        return false;
    }
    public static boolean enableEmbeddedPhotopicker() {
        return false;
    }
    public static boolean enableEmbeddedPickerExpandedHighlightTypeApi() {
        return false;
    }
    public static boolean enableExclusionListForDefaultFolders() {
        return false;
    }
    public static boolean enableLocalMediaProviderCapabilities() {
        return false;
    }
    public static boolean enableMarkIsFavoriteStatusApi() {
        return false;
    }
    public static boolean enableMarkMediaAsFavoriteApi() {
        return false;
    }
    public static boolean enableMediaProcessingService() {
        return false;
    }
    public static boolean enableMediaSearch() {
        return false;
    }
    public static boolean enableMimeTypeFixForAndroid15() {
        return false;
    }
    public static boolean enableModernPhotopicker() {
        return false;
    }
    public static boolean enableOemMetadata() {
        return false;
    }
    public static boolean enableOemMetadataUpdate() {
        return false;
    }
    public static boolean enableOemMetadataUsingMimetype() {
        return false;
    }
    public static boolean enablePhotopickerDatescrubber() {
        return false;
    }
    public static boolean enablePhotopickerSearch() {
        return false;
    }
    public static boolean enablePhotopickerSelectionParamsApi() {
        return false;
    }
    public static boolean enablePhotopickerTranscoding() {
        return false;
    }
    public static boolean enablePhotopickerUiCustomizationParamsApi() {
        return false;
    }
    public static boolean enablePickerHighlightSearchResultsApis() {
        return false;
    }
    public static boolean enablePickerLocationMetadataApi() {
        return false;
    }
    public static boolean enableSpecialFormatColumn() {
        return false;
    }
    public static boolean enableStableUrisForExternalPrimaryVolume() {
        return false;
    }
    public static boolean enableStableUrisForPublicVolume() {
        return false;
    }
    public static boolean enableTrashAndRestoreByFilePathApi() {
        return false;
    }
    public static boolean enableUnicodeCheck() {
        return false;
    }
    public static boolean excludeUnreliableVolumes() {
        return false;
    }
    public static boolean indexMediaLatitudeLongitude() {
        return false;
    }
    public static boolean inferredMediaDate() {
        return false;
    }
    public static boolean mediaCognitionService() {
        return false;
    }
    public static boolean mediaStoreOpenFile() {
        return false;
    }
    public static boolean motionPhotoIntent() {
        return false;
    }
    public static boolean pickOrderedImages() {
        return false;
    }
    public static boolean pickerAccentColor() {
        return false;
    }
    public static boolean pickerDefaultTab() {
        return false;
    }
    public static boolean pickerPreSelectionExtra() {
        return false;
    }
    public static boolean pickerRecentSelection() {
        return false;
    }
    public static boolean revokeAccessOwnedPhotos() {
        return false;
    }
    public static boolean versionLockdown() {
        return false;
    }
}
