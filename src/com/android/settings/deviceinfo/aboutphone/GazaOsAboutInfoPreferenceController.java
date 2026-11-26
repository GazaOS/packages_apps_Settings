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

package com.android.settings.deviceinfo.aboutphone;

import android.app.ActivityManager;
import android.app.settings.SettingsEnums;
import android.content.Context;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.SystemProperties;
import android.text.TextUtils;
import android.view.Display;
import android.view.View;
import android.widget.TextView;

import androidx.preference.PreferenceScreen;

import com.android.internal.os.PowerProfile;
import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;
import com.android.settings.core.SubSettingLauncher;
import com.android.settingslib.widget.LayoutPreference;

import java.util.Locale;

/**
 * Populates the GazaOS About Phone hardware summary card with live device details
 * when device-specific overlay strings are not provided, and opens GazaOS & Developer info on tap.
 */
public class GazaOsAboutInfoPreferenceController extends BasePreferenceController {

    public GazaOsAboutInfoPreferenceController(Context context, String key) {
        super(context, key);
    }

    @Override
    public int getAvailabilityStatus() {
        return AVAILABLE;
    }

    @Override
    public void displayPreference(PreferenceScreen screen) {
        super.displayPreference(screen);
        final LayoutPreference cardPref = screen.findPreference(getPreferenceKey());
        if (cardPref == null) {
            return;
        }

        bindFieldIfDefault(cardPref, R.id.device_message,
                R.string.lunaris_device_message, resolveDeviceName());
        bindFieldIfDefault(cardPref, R.id.processor_code_message,
                R.string.lunaris_processor_code_message, resolvePlatform());
        bindFieldIfDefault(cardPref, R.id.battery_type_message,
                R.string.lunaris_battery_type_message, resolveBatteryAndMemory());
        bindFieldIfDefault(cardPref, R.id.screen_message,
                R.string.lunaris_screen_message, resolveDisplayInfo());

        final View cardView = cardPref.findViewById(R.id.superior_info);
        if (cardView != null) {
            cardView.setOnClickListener(v -> new SubSettingLauncher(mContext)
                    .setDestination(GazaOsDevInfoFragment.class.getName())
                    .setTitleRes(R.string.gazaos_dev_info_title)
                    .setSourceMetricsCategory(SettingsEnums.DEVICEINFO)
                    .launch());
        }
    }

    private void bindFieldIfDefault(LayoutPreference pref, int viewId,
            int defaultStringRes, String dynamicValue) {
        if (TextUtils.isEmpty(dynamicValue)) {
            return;
        }
        final TextView tv = pref.findViewById(viewId);
        if (tv == null) {
            return;
        }
        final String defaultLabel = mContext.getString(defaultStringRes);
        final CharSequence current = tv.getText();
        if (TextUtils.isEmpty(current) || TextUtils.equals(current, defaultLabel)) {
            tv.setText(dynamicValue);
        }
    }

    private String resolveDeviceName() {
        String marketName = SystemProperties.get("ro.product.marketname");
        if (!TextUtils.isEmpty(marketName)) {
            return marketName;
        }
        return Build.MODEL;
    }

    private String resolvePlatform() {
        String soc = SystemProperties.get("ro.soc.model");
        if (TextUtils.isEmpty(soc)) {
            soc = SystemProperties.get("ro.board.platform");
        }
        if (TextUtils.isEmpty(soc)) {
            soc = Build.HARDWARE;
        }
        final String arch = Build.SUPPORTED_64_BIT_ABIS.length > 0 ? "ARM64" : "ARM";
        if (TextUtils.isEmpty(soc)) {
            return arch + " Architecture";
        }
        return soc.toUpperCase(Locale.ROOT) + " · " + arch;
    }

    private String resolveBatteryAndMemory() {
        final StringBuilder sb = new StringBuilder();
        try {
            final double capacity = new PowerProfile(mContext).getBatteryCapacity();
            if (capacity >= 500) {
                sb.append(Math.round(capacity)).append(" mAh");
            }
        } catch (Exception ignored) {
        }
        final ActivityManager am = mContext.getSystemService(ActivityManager.class);
        if (am != null) {
            final ActivityManager.MemoryInfo memInfo = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(memInfo);
            if (memInfo.totalMem > 0) {
                final long gb = Math.max(1L,
                        Math.round(memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)));
                if (sb.length() > 0) {
                    sb.append(" · ");
                }
                sb.append(gb).append(" GB RAM");
            }
        }
        return sb.toString();
    }

    private String resolveDisplayInfo() {
        final DisplayManager dm = mContext.getSystemService(DisplayManager.class);
        if (dm == null) {
            return "";
        }
        final Display display = dm.getDisplay(Display.DEFAULT_DISPLAY);
        if (display == null) {
            return "";
        }
        final Display.Mode mode = display.getMode();
        if (mode == null) {
            return "";
        }
        int peakHz = Math.round(mode.getRefreshRate());
        for (Display.Mode supported : display.getSupportedModes()) {
            peakHz = Math.max(peakHz, Math.round(supported.getRefreshRate()));
        }
        return mode.getPhysicalWidth() + "×" + mode.getPhysicalHeight() + " · " + peakHz + " Hz";
    }
}
