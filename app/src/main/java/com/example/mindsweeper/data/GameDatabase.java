package com.example.mindsweeper.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.mindsweeper.model.GameStats;

@Database(entities = {GameStats.class}, version = 1, exportSchema = false)
@TypeConverters({Converters.class})  // 添加这行
public abstract class GameDatabase extends RoomDatabase {
    public abstract GameStatsDao gameStatsDao();

    private static volatile GameDatabase INSTANCE;

    public static GameDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (GameDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    GameDatabase.class,
                                    "mind_sweeper_db"
                            ).fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}