package com.example.game.labs;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.room.*;
import java.util.List;

@Database(entities={HubDb.Project.class,HubDb.Mark.class},version=1,exportSchema=false)
public abstract class HubDb extends RoomDatabase {
    @Entity(tableName="projects")
    public static class Project {
        @PrimaryKey public long id;
        public String title, info;
        public int stars;
        public long fetched;
    }
    @Entity(tableName="marks")
    public static class Mark {
        @PrimaryKey public long id;
        public boolean favorite;
        public String photo;
    }
    public static class Row {
        @Embedded public Project project;
        public boolean favorite;
        public String photo;
    }
    @Dao public interface Store {
        @Query("SELECT p.*, COALESCE(m.favorite,0) AS favorite,m.photo AS photo FROM projects p LEFT JOIN marks m ON p.id=m.id WHERE p.fetched=(SELECT MAX(fetched) FROM projects) OR m.favorite=1 OR m.photo IS NOT NULL ORDER BY favorite DESC,stars DESC,p.id")
        LiveData<List<Row>> watch();
        @Insert(onConflict=OnConflictStrategy.REPLACE) void put(List<Project> items);
        @Query("DELETE FROM projects WHERE fetched != :time AND id NOT IN (SELECT id FROM marks WHERE favorite=1 OR photo IS NOT NULL)")
        void prune(long time);
        @Transaction default void replace(List<Project> items,long time){put(items);prune(time);}
        @Query("SELECT * FROM marks WHERE id=:id") Mark read(long id);
        @Insert(onConflict=OnConflictStrategy.REPLACE) void write(Mark mark);
        @Transaction default void toggle(long id){
            Mark m=read(id);
            if(m==null){m=new Mark();m.id=id;}
            m.favorite=!m.favorite;
            write(m);
        }
        @Transaction default String attach(long id,String path){
            Mark m=read(id);
            if(m==null){m=new Mark();m.id=id;}
            String old=m.photo;
            m.photo=path;
            write(m);
            return old;
        }
    }
    public abstract Store store();
    private static HubDb db;
    public static synchronized Store from(Context c){
        if(db==null) db=Room.databaseBuilder(c.getApplicationContext(),HubDb.class,"tomoku-hub.db").build();
        return db.store();
    }
}
