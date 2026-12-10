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

package android.appwidget.flags;

/** Standalone defaults for the platform feature flags. */
public final class Flags {
    private Flags() {}

    public static boolean appLockWidgetRemoval() {
        return false;
    }
    public static boolean drawDataParcel() {
        return false;
    }
    public static boolean engagementMetrics() {
        return false;
    }
    public static boolean generatedPreviews() {
        return false;
    }
    public static boolean notKeyguardCategory() {
        return false;
    }
    public static boolean remoteAdapterConversion() {
        return false;
    }
    public static boolean remoteDocumentFeatures2025q4() {
        return false;
    }
    public static boolean remoteDocumentSupport() {
        return false;
    }
    public static boolean remoteViewsProto() {
        return false;
    }
    public static boolean securityPolicyInteractAcrossUsers() {
        return false;
    }
    public static boolean supportResumeRestoreAfterReboot() {
        return false;
    }
    public static boolean throttleWidgetUpdates() {
        return false;
    }
    public static boolean useSmallerAppWidgetSystemRadius() {
        return false;
    }
    public static boolean widgetDisplayChanges() {
        return false;
    }
}
