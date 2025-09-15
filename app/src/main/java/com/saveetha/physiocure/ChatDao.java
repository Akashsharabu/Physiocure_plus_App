package com.saveetha.physiocure;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ChatDao {
    @Query("SELECT * FROM chat_messages ORDER BY id ASC")
    LiveData<List<ChatMessage>> getAllMessages();

    @Insert
    void insert(ChatMessage message);
}
