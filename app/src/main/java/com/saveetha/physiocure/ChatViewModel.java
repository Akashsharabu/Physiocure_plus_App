package com.saveetha.physiocure;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

public class ChatViewModel extends AndroidViewModel {

    private ChatDao chatDao;
    private LiveData<List<ChatMessage>> messages;

    public ChatViewModel(@NonNull Application application) {
        super(application);
        ChatDatabase db = ChatDatabase.getDatabase(application);
        chatDao = db.chatDao();
        messages = chatDao.getAllMessages();
    }

    public LiveData<List<ChatMessage>> getMessages() {
        return messages;
    }

    public void sendMessage(String userMessage) {
        new Thread(() -> {
            // Insert user's message
            chatDao.insert(new ChatMessage(userMessage, true));

            // Insert bot response
            String response = getBotResponse(userMessage);
            chatDao.insert(new ChatMessage(response, false));
        }).start();
    }

    private String getBotResponse(String userMessage) {
        if (userMessage.toLowerCase().contains("physiocure")) {
            return "Physiocure is dedicated to providing advanced physiotherapy solutions to improve health and wellness.";
        } else if (userMessage.toLowerCase().contains("help")) {
            return "I can guide you through Physiocure's services and how to use the app.";
        } else {
            return "Please ask about Physiocure for more information.";
        }
    }
}
