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

package android.security;

/**
 * Standalone defaults for the platform security feature flags.
 *
 * The generated flag class is not on the boot classpath of a normal app. Keeping every
 * flag disabled gives the baseline launcher a stable, self-contained configuration.
 */
public final class Flags {
    private Flags() {}

    public static boolean aapmApi() {
        return false;
    }
    public static boolean aapmApiV2() {
        return false;
    }
    public static boolean aapmFeatureDisableInsecureWifiAutojoin() {
        return false;
    }
    public static boolean aapmFeatureDisableInsecureWifiAutojoinV2() {
        return false;
    }
    public static boolean aapmFeatureUsbDataProtection() {
        return false;
    }
    public static boolean aapmFeatureUsbDataProtectionDelayDisableAutoOnly() {
        return false;
    }
    public static boolean aapmFeatureUsbDataProtectionDelayRetry() {
        return false;
    }
    public static boolean aapmFeatureUsbDataProtectionDisableDataForChargerUponLock() {
        return false;
    }
    public static boolean aapmFeatureUsbDataProtectionErrorReporting() {
        return false;
    }
    public static boolean aflApi() {
        return false;
    }
    public static boolean apkPqcHybridSigning() {
        return false;
    }
    public static boolean appLockApis() {
        return false;
    }
    public static boolean appLockCore() {
        return false;
    }
    public static boolean asmIgnoreGracePeriodExemption() {
        return false;
    }
    public static boolean asmOptSystemIntoEnforcement() {
        return false;
    }
    public static boolean asmRestrictionsEnabled() {
        return false;
    }
    public static boolean asmRestrictionsV2() {
        return false;
    }
    public static boolean asmToastsEnabled() {
        return false;
    }
    public static boolean autoSimPinManagement() {
        return false;
    }
    public static boolean blockNullActionIntents() {
        return false;
    }
    public static boolean certificateTransparencyConfiguration() {
        return false;
    }
    public static boolean conscryptNetworkSecurityConfig() {
        return false;
    }
    public static boolean contentUriPermissionApis() {
        return false;
    }
    public static boolean deprecateBundleDefuse() {
        return false;
    }
    public static boolean deprecateUsesCleartextTraffic2() {
        return false;
    }
    public static boolean dynamicInstrumentationApi() {
        return false;
    }
    public static boolean dynamicInstrumentationAppClassloader() {
        return false;
    }
    public static boolean enableAutoSimPinUi() {
        return false;
    }
    public static boolean enableDeviceCertificates() {
        return false;
    }
    public static boolean enableIntentFirewallComponentClassFilter() {
        return false;
    }
    public static boolean enableIntentFirewallExtraKeyValueFilter() {
        return false;
    }
    public static boolean enableIntentMatchingFlags() {
        return false;
    }
    public static boolean enableServiceSideCredentialTypeCache() {
        return false;
    }
    public static boolean enableTalismanService() {
        return false;
    }
    public static boolean enableUnclampedLockouts() {
        return false;
    }
    public static boolean enableWeaverGetTimeout() {
        return false;
    }
    public static boolean enableWeaverWarmup() {
        return false;
    }
    public static boolean encryptedClientHelloConfiguration() {
        return false;
    }
    public static boolean enforceIntentFilterMatch() {
        return false;
    }
    public static boolean extendAapmToA11yServices() {
        return false;
    }
    public static boolean extendEcmToAllSettings() {
        return false;
    }
    public static boolean failOnParcelSizeMismatch() {
        return false;
    }
    public static boolean failedAuthLockToggle() {
        return false;
    }
    public static boolean frpEnforcement() {
        return false;
    }
    public static boolean fsverityApi() {
        return false;
    }
    public static boolean implicitShareLaunchingIdentityForResult() {
        return false;
    }
    public static boolean implicitUriGrantsRestrictedForSendAction() {
        return false;
    }
    public static boolean implicitUriGrantsRestrictedForSendmultipleImagecaptureActions() {
        return false;
    }
    public static boolean internalLogEventListener() {
        return false;
    }
    public static boolean keyinfoUnlockedDeviceRequired() {
        return false;
    }
    public static boolean keystoreGrantApi() {
        return false;
    }
    public static boolean lockscreenIndicateDuplicateGuesses() {
        return false;
    }
    public static boolean lockscreenLargerTimeoutTimeUnits() {
        return false;
    }
    public static boolean lockscreenTimeoutDeactivatePinPad() {
        return false;
    }
    public static boolean lockscreenTimeoutShortlink() {
        return false;
    }
    public static boolean mgf1DigestSetterV2() {
        return false;
    }
    public static boolean moveNotifyLockCredentialCalls() {
        return false;
    }
    public static boolean preventIntentRedirect() {
        return false;
    }
    public static boolean preventIntentRedirectAbortOrThrowException() {
        return false;
    }
    public static boolean preventIntentRedirectCollectNestedKeysOnServerIfNotCollected() {
        return false;
    }
    public static boolean preventIntentRedirectShowToast() {
        return false;
    }
    public static boolean preventIntentRedirectShowToastIfNestedKeysNotCollectedRW() {
        return false;
    }
    public static boolean preventIntentRedirectThrowExceptionIfNestedKeysNotCollected() {
        return false;
    }
    public static boolean protectDeviceConfigFlags() {
        return false;
    }
    public static boolean secureLockDevice() {
        return false;
    }
    public static boolean secureLockdown() {
        return false;
    }
    public static boolean serviceUprobestats() {
        return false;
    }
    public static boolean shouldTrustManagerListenForPrimaryAuth() {
        return false;
    }
    public static boolean strictModeViolationForImplicitUriGrantsEnabled() {
        return false;
    }
    public static boolean subscribeToKeyguardLockedStatePermPrivFlag() {
        return false;
    }
    public static boolean talismanServiceApi() {
        return false;
    }
    public static boolean unlockedStorageApi() {
        return false;
    }
    public static boolean uprobestatsBridgeService() {
        return false;
    }

}
