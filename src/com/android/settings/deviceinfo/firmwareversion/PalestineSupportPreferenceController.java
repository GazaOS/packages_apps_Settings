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
import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;

import androidx.appcompat.app.AlertDialog;
import androidx.preference.Preference;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;

/**
 * Displays GazaOS's Palestine solidarity statement and verified humanitarian relief links.
 */
public class PalestineSupportPreferenceController extends BasePreferenceController {

    private static final String TAG = "PalestineSupportCtrl";

    private static final String[] RELIEF_URLS = {
        "https://www.palestinercs.org/",
        "https://www.map.org.uk/",
        "https://www.unrwa.org/"
    };

    public PalestineSupportPreferenceController(Context context, String key) {
        super(context, key);
    }

    @Override
    public int getAvailabilityStatus() {
        return AVAILABLE;
    }

    @Override
    public boolean handlePreferenceTreeClick(Preference preference) {
        if (!TextUtils.equals(preference.getKey(), getPreferenceKey())) {
            return false;
        }
        Context dialogContext = preference.getContext();
        final CharSequence[] items = new CharSequence[] {
            dialogContext.getString(R.string.palestine_support_prcs),
            dialogContext.getString(R.string.palestine_support_map),
            dialogContext.getString(R.string.palestine_support_unrwa)
        };

        new AlertDialog.Builder(dialogContext)
                .setIcon(R.drawable.ic_palestine_flag)
                .setTitle(R.string.palestine_support_title)
                .setMessage(dialogContext.getString(R.string.palestine_support_message)
                        + "\n\n"
                        + dialogContext.getString(R.string.palestine_support_resources_hint))
                .setItems(items, (dialog, which) -> {
                    if (which >= 0 && which < RELIEF_URLS.length) {
                        openUrl(dialogContext, RELIEF_URLS[which]);
                    }
                })
                .setPositiveButton(R.string.palestine_support_prcs_short,
                        (dialog, which) -> openUrl(dialogContext, RELIEF_URLS[0]))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
        return true;
    }

    private static void openUrl(Context context, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Unable to open humanitarian relief URL: " + url, e);
        }
    }
}
