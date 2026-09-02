package com.example.githubautomation.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.example.githubautomation.database.dao.CodeReviewDao;
import com.example.githubautomation.database.dao.WorkflowDao;
import com.example.githubautomation.database.dao.CIPipelineDao;
import com.example.githubautomation.database.entity.CodeReview;
import com.example.githubautomation.database.entity.Workflow;
import com.example.githubautomation.database.entity.CIPipeline;

@Database(
    entities = {CodeReview.class, Workflow.class, CIPipeline.class},
    version = 1,
    exportSchema = false
)
public abstract class AutomationDatabase extends RoomDatabase {

    private static volatile AutomationDatabase INSTANCE;

    public abstract CodeReviewDao codeReviewDao();
    public abstract WorkflowDao workflowDao();
    public abstract CIPipelineDao ciPipelineDao();

    public static AutomationDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AutomationDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AutomationDatabase.class,
                            "automation_database.db"
                    )
                    .fallbackToDestructiveMigration()
                    .build();
                }
            }
        }
        return INSTANCE;
    }
}
