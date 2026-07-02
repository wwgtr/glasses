package com.example

import android.content.Context
import android.content.SharedPreferences

object SecurePrefs {
    private val memoryPrefs = mutableMapOf<String, SharedPreferences>()

    fun getSecurePrefs(context: Context, name: String): SharedPreferences {
        return try {
            context.getSharedPreferences(name, Context.MODE_PRIVATE)
        } catch (t: Throwable) {
            synchronized(memoryPrefs) {
                memoryPrefs.getOrPut(name) {
                    InMemorySharedPreferences()
                }
            }
        }
    }

    private class InMemorySharedPreferences : SharedPreferences {
        private val map = mutableMapOf<String, Any?>()

        override fun getAll(): Map<String, *> = synchronized(map) { map.toMap() }

        override fun getString(key: String?, defValue: String?): String? = synchronized(map) {
            val v = if (key != null) map[key] else null
            v as? String ?: defValue
        }

        override fun getStringSet(key: String?, defValues: Set<String>?): Set<String>? = synchronized(map) {
            val v = if (key != null) map[key] else null
            v as? Set<String> ?: defValues
        }

        override fun getInt(key: String?, defValue: Int): Int = synchronized(map) {
            val v = if (key != null) map[key] else null
            v as? Int ?: defValue
        }

        override fun getLong(key: String?, defValue: Long): Long = synchronized(map) {
            val v = if (key != null) map[key] else null
            v as? Long ?: defValue
        }

        override fun getFloat(key: String?, defValue: Float): Float = synchronized(map) {
            val v = if (key != null) map[key] else null
            v as? Float ?: defValue
        }

        override fun getBoolean(key: String?, defValue: Boolean): Boolean = synchronized(map) {
            val v = if (key != null) map[key] else null
            v as? Boolean ?: defValue
        }

        override fun contains(key: String?): Boolean = synchronized(map) {
            if (key != null) map.containsKey(key) else false
        }

        override fun edit(): SharedPreferences.Editor {
            return InMemoryEditor()
        }

        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

        private inner class InMemoryEditor : SharedPreferences.Editor {
            private val tempMap = mutableMapOf<String, Any?>()
            private var clearCalled = false

            override fun putString(key: String?, value: String?): SharedPreferences.Editor = synchronized(this) {
                if (key != null) {
                    tempMap[key] = value
                }
                this
            }

            override fun putStringSet(key: String?, values: Set<String>?): SharedPreferences.Editor = synchronized(this) {
                if (key != null) {
                    tempMap[key] = values
                }
                this
            }

            override fun putInt(key: String?, value: Int): SharedPreferences.Editor = synchronized(this) {
                if (key != null) {
                    tempMap[key] = value
                }
                this
            }

            override fun putLong(key: String?, value: Long): SharedPreferences.Editor = synchronized(this) {
                if (key != null) {
                    tempMap[key] = value
                }
                this
            }

            override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = synchronized(this) {
                if (key != null) {
                    tempMap[key] = value
                }
                this
            }

            override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = synchronized(this) {
                if (key != null) {
                    tempMap[key] = value
                }
                this
            }

            override fun remove(key: String?): SharedPreferences.Editor = synchronized(this) {
                if (key != null) {
                    tempMap[key] = this // Sentinel to mark removal
                }
                this
            }

            override fun clear(): SharedPreferences.Editor = synchronized(this) {
                clearCalled = true
                this
            }

            override fun commit(): Boolean {
                apply()
                return true
            }

            override fun apply() {
                synchronized(this@InMemorySharedPreferences.map) {
                    if (clearCalled) {
                        this@InMemorySharedPreferences.map.clear()
                    }
                    for ((k, v) in tempMap) {
                        if (k != null) {
                            if (v === this) {
                                this@InMemorySharedPreferences.map.remove(k)
                            } else {
                                this@InMemorySharedPreferences.map[k] = v
                            }
                        }
                    }
                }
            }
        }
    }
}
