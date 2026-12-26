package vn.lichgiadinhviet.app.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import vn.lichgiadinhviet.app.data.local.AppDatabase
import vn.lichgiadinhviet.app.data.repository.SettingsRepository
import vn.lichgiadinhviet.calendar.VietnameseCalendarEngine
import vn.lichgiadinhviet.calendar.VietnameseCalendarEngineImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideCalendarEngine(): VietnameseCalendarEngine = VietnameseCalendarEngineImpl()

    /** Application context for classes that take a plain Context (reminders, backup). */
    @Provides
    @Singleton
    fun provideAppContext(@ApplicationContext context: Context): Context = context

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.NAME)
            .addMigrations(*AppDatabase.MIGRATIONS)
            .build()

    @Provides
    @Singleton
    fun provideSettingsRepository(@ApplicationContext context: Context): SettingsRepository =
        SettingsRepository(context)
}
