package com.saveetha.physiocure;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.gson.Gson;
import com.saveetha.physiocure.adapter.ChatAdapter;
import com.saveetha.physiocure.databinding.FragmentChatBinding;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatFragment extends Fragment {

    private FragmentChatBinding binding;
    private ChatAdapter adapter;
    private List<ChatMessage> messages = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentChatBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new ChatAdapter(messages);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerView.setAdapter(adapter);

        binding.sendButton.setOnClickListener(v -> {
            String userMessage = binding.messageInput.getText().toString().trim();
            if (!userMessage.isEmpty()) {
                addMessage(new ChatMessage(userMessage, true));
                binding.messageInput.setText("");
                callGeminiApi(userMessage);
            }
        });
    }

    private void addMessage(ChatMessage message) {
        messages.add(message);
        adapter.setMessages(messages);
        binding.recyclerView.scrollToPosition(messages.size() - 1);
    }

    private void callGeminiApi(String userMessage) {
        GeminiApi api = RetrofitClient.getRetrofit().create(GeminiApi.class);

        // Instruction Content with role "user"
        String instructionText = "You are a helpful assistant for the Physiocure app. " +
                "You should answer questions only related to Physiocure's services, treatments, and policies. " +
                "If the question is outside this domain, politely say that you can only answer questions related to Physiocure.";
        GeminiRequest.Part instructionPart = new GeminiRequest.Part(instructionText);
        GeminiRequest.Content instructionContent = new GeminiRequest.Content(Collections.singletonList(instructionPart), "user");

        // User message Content with role "user"
        GeminiRequest.Part userPart = new GeminiRequest.Part(userMessage);
        GeminiRequest.Content userContent = new GeminiRequest.Content(Collections.singletonList(userPart), "user");

        // Combine contents
        List<GeminiRequest.Content> contents = new ArrayList<>();
        contents.add(instructionContent);
        contents.add(userContent);

        GeminiRequest request = new GeminiRequest(contents);

        // Log the request
        Log.d("GeminiAPI", "Request JSON: " + new Gson().toJson(request));

        // Send the request
        Call<GeminiResponse> call = api.generateContent( request);
        call.enqueue(new Callback<GeminiResponse>() {
            @Override
            public void onResponse(Call<GeminiResponse> call, Response<GeminiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    GeminiResponse geminiResponse = response.body();
                    if (geminiResponse.getCandidates() != null && !geminiResponse.getCandidates().isEmpty()) {
                        GeminiResponse.Candidate candidate = geminiResponse.getCandidates().get(0);
                        if (candidate.getContent() != null && candidate.getContent().getParts() != null
                                && !candidate.getContent().getParts().isEmpty()) {
                            String reply = candidate.getContent().getParts().get(0).getText();
                            addMessage(new ChatMessage(reply.trim(), false));
                            return;
                        }
                    }
                } else {
                    Log.e("GeminiAPI", "Response error: " + response.code() + " " + response.message());
                }
                addMessage(new ChatMessage("Sorry, I couldn't understand that.", false));
            }

            @Override
            public void onFailure(Call<GeminiResponse> call, Throwable t) {
                addMessage(new ChatMessage("Error: " + t.getMessage(), false));
            }
        });
    }



}
