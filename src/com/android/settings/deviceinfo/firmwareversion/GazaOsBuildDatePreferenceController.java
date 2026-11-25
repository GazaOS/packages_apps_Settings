/*
 * Copyright (C) 2026 GazaOS Project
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

package com.android.settings.deviceinfo.firmwareversion;

import android.content.Context;
import android.os.SystemProperties;
import android.text.TextUtils;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;

/**
 * Provides the ROM build date summary from {@code ro.build.date}.
 */
public class GazaOsBuildDatePreferenceController extends BasePreferenceController {

    private static final String BUILD_DATE_PROPERTY = "ro.build.date";

    public GazaOsBuildDatePreferenceController(Context context, String preferenceKey) {
        super(context, preferenceKey);
    }

    @Override
    public int getAvailabilityStatus() {
        return AVAILABLE;
    }

    @Override
    public CharSequence getSummary() {
        String date = SystemProperties.get(BUILD_DATE_PROPERTY);
        return TextUtils.isEmpty(date) ? mContext.getString(R.string.unknown) : date;
    }
}
