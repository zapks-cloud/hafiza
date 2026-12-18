package com.zaid.hafiza.di;

import android.content.Context;

import androidx.room.Room;

import com.zaid.hafiza.data.AppDatabase;
import com.zaid.hafiza.data.ClipDao;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public final class AppModule {

    private AppModule() { }

    @Provides
    @Singleton
    public static AppDatabase provideDatabase(@ApplicationContext Context context) {
        return Room.databaseBuilder(context, AppDatabase.class, "hafiza.db")
                .fallbackToDestructiveMigration(false)
                .build();
    }

    @Provides
    public static ClipDao provideClipDao(AppDatabase database) {
        return database.clips();
    }
}
