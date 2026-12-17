package com.exquisite.a_mobile_kmm.core.di

import androidx.room.RoomDatabase
import com.exquisite.a_mobile_kmm.core.BuildKonfig
import com.exquisite.a_mobile_kmm.core.analytics.AnalyticsProvider
import com.exquisite.a_mobile_kmm.core.analytics.NoOpAnalyticsProvider
import com.exquisite.a_mobile_kmm.core.analytics.PostHogAnalyticsProvider
import com.exquisite.a_mobile_kmm.core.database.getDatabaseBuilder
import com.exquisite.a_mobile_kmm.core.database.room.AppDatabase
import com.exquisite.a_mobile_kmm.core.datastore.initDataStore
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.android.Android
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind


actual var platformModule: Module = module {
    single<HttpClientEngine> { Android.create() }
    single { initDataStore(androidContext()) }
    singleOf(::getDatabaseBuilder).bind<RoomDatabase.Builder<AppDatabase>>()
    single<AnalyticsProvider>(createdAtStart = true) {
        if (BuildKonfig.POSTHOG_API_KEY.isBlank()) {
            println("Analytics: POSTHOG_API_KEY not set - analytics disabled")
            NoOpAnalyticsProvider
        } else {
            PostHogAnalyticsProvider(androidContext())
        }
    }
}