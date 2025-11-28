package com.example.feedapp.ui.home;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.feedapp.data.model.Post;
import com.example.feedapp.R;
import java.util.ArrayList;
import java.util.List;

public class FeedAdapter extends RecyclerView.Adapter<FeedAdapter.FeedViewHolder> {
    private List<Post> posts = new ArrayList<>();
    private OnPostClickListener listener;
    private OnPostDeleteListener deleteListener;
    private Context context;
    
    public interface OnPostClickListener {
        void onPostClick(Post post);
    }
    
    public interface OnPostDeleteListener {
        void onPostDelete(Post post);
    }
    
    public void setOnPostClickListener(OnPostClickListener listener) {
        this.listener = listener;
    }
    
    public void setOnPostDeleteListener(OnPostDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
    }
    
    public Context getContext() {
        return context;
    }
    
    public void deleteItem(int position) {
        if (position >= 0 && position < posts.size()) {
            Post postToDelete = posts.get(position);
            if (deleteListener != null) {
                deleteListener.onPostDelete(postToDelete);
            }
            posts.remove(position);
            notifyItemRemoved(position);
        }
    }

    @NonNull
    @Override
    public FeedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_feed, parent, false);
        FeedViewHolder holder = new FeedViewHolder(view);
        view.setOnClickListener(v -> {
            int position = holder.getAdapterPosition();
            if (position != RecyclerView.NO_POSITION && listener != null) {
                listener.onPostClick(posts.get(position));
            }
        });
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull FeedViewHolder holder, int position) {
        Post post = posts.get(position);
        holder.communityTextView.setText(post.communityId);
        holder.titleTextView.setText(post.title);
        holder.contentTextView.setText(post.content);
    }

    @Override
    public int getItemCount() {
        return posts.size();
    }

    public void setPosts(List<Post> posts) {
        this.posts = posts;
        notifyDataSetChanged();
    }

    static class FeedViewHolder extends RecyclerView.ViewHolder {
        TextView communityTextView;
        TextView titleTextView;
        TextView contentTextView;

        FeedViewHolder(View itemView) {
            super(itemView);
            communityTextView = itemView.findViewById(R.id.communityTextView);
            titleTextView = itemView.findViewById(R.id.titleTextView);
            contentTextView = itemView.findViewById(R.id.contentTextView);
        }
    }
}