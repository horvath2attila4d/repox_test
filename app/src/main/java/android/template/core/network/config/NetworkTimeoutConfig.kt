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

package android.template.core.network.config

@Suppress("MagicNumber")
object NetworkTimeoutConfig : INetworkTimeoutConfig {
    override val call: Long
        get() = 30_000L
    override val connect: Long
        get() = 30_000L
    override val read: Long
        get() = 30_000L
    override val write: Long
        get() = 30_000L
}
