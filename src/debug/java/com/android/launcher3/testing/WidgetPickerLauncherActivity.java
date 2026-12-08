/*
 * Copyright (C) 2026 The Android Open Source Project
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

package com.android.launcher3.testing;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/**
 * Debug-only entry point that opens the widget picker from adb.
 *
 * The picker activity is guarded by a signature permission, so the test
 * harness cannot start it as the shell user. Running this activity inside
 * the launcher process exercises the same picker path as the home screen.
 */
public class WidgetPickerLauncherActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        startActivity(new Intent(Intent.ACTION_PICK).setPackage(getPackageName()));
        finish();
    }
}
