package com.example.feedapp.data.stream;

import com.example.feedapp.data.model.Post;
import com.example.feedapp.data.model.Video;
import com.example.feedapp.metrics.MetricsEmitter;
import com.example.feedapp.utils.Logger;
import okhttp3.*;
import org.json.JSONObject;

public class WebSocketChangeStream {
    private static final String TAG = "WebSocketChangeStream";
    private WebSocket webSocket;
    private ChangeStreamRepository changeStreamRepository;
    private OkHttpClient client = new OkHttpClient();
    
    public WebSocketChangeStream(ChangeStreamRepository changeStreamRepository) {
        this.changeStreamRepository = changeStreamRepository;
    }
    
    public void connect(String wsUrl) {
        Request request = new Request.Builder().url(wsUrl).build();
        webSocket = client.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onMessage(WebSocket webSocket, String text) {
                processMessage(text);
            }
            
            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                MetricsEmitter.emitError("WebSocketChangeStream", "CONNECTION_FAILED", t.getMessage());
            }
        });
    }
    
    private void processMessage(String message) {
        try {
            JSONObject json = new JSONObject(message);
            String type = json.getString("type");
            String entityType = json.getString("entityType");
            
            if ("post".equals(entityType)) {
                Post post = parsePost(json.getJSONObject("data"));
                ChangeEvent<Post> event = new ChangeEvent<>(
                    post.id, 
                    ChangeEvent.ChangeType.valueOf(type.toUpperCase()), 
                    post, 
                    System.currentTimeMillis()
                );
                changeStreamRepository.processChangeEvent(event);
            } else if ("video".equals(entityType)) {
                Video video = parseVideo(json.getJSONObject("data"));
                ChangeEvent<Video> event = new ChangeEvent<>(
                    video.id,
                    ChangeEvent.ChangeType.valueOf(type.toUpperCase()),
                    video,
                    System.currentTimeMillis()
                );
                changeStreamRepository.processChangeEvent(event);
            }
        } catch (Exception e) {
            MetricsEmitter.emitError("WebSocketChangeStream", "MESSAGE_PARSE_FAILED", e.getMessage());
        }
    }
    
    private Post parsePost(JSONObject data) throws Exception {
        return new Post(
            data.getString("id"),
            data.getString("title"),
            data.getString("content"),
            data.getString("authorId"),
            data.getString("communityId")
        );
    }
    
    private Video parseVideo(JSONObject data) throws Exception {
        return new Video(
            data.getString("id"),
            data.getString("title"),
            data.getString("description"),
            data.getString("videoUrl"),
            data.getString("thumbnailUrl"),
            data.getString("authorId"),
            data.getInt("likes"),
            data.getInt("views")
        );
    }
    
    public void disconnect() {
        if (webSocket != null) {
            webSocket.close(1000, "Disconnecting");
        }
    }
}