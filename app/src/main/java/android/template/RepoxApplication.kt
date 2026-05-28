/*
 * Copyright 2025 4DSOFT
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package android.template

import android.app.Application
import android.template.core.analytics.FirebaseTimberTree
import android.template.core.logging.Logging
import android.template.core.logging.logname.DailyLogRotation
import androidx.lifecycle.ProcessLifecycleOwner
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import java.io.File

@HiltAndroidApp
class RepoxApplication : Application() {
    private lateinit var logTree: Logging

    override fun onCreate() {
        super.onCreate()

        val logDirectory = File(filesDir, "logs")
        val logNameProvider = DailyLogRotation()

        logTree =
            Logging(
                logDirectory = logDirectory,
                logNameProvider = logNameProvider,
                encryptLogs = false,
            )

        ProcessLifecycleOwner.get().lifecycle.addObserver(ApplicationLifecycleObserver(logTree))

        Timber.plant(logTree)

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree(), FirebaseTimberTree(this))
        } else {
            Timber.plant(FirebaseTimberTree(this))
        }
    }

    override fun onTerminate() {
        super.onTerminate()
        logTree.flushAndClose()
    }
}
