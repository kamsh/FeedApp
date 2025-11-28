package com.example.feedapp.work;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.example.feedapp.data.repository.RepoFactory;
import com.example.feedapp.data.repository.CommentRepository;
import com.example.feedapp.data.repository.CommunityRepository;
import com.example.feedapp.data.remote.RetrofitClient;
import com.example.feedapp.data.remote.api.PostApi;
import com.example.feedapp.data.remote.api.CommentApi;
import com.example.feedapp.data.remote.api.CommunityApi;
import com.example.feedapp.data.model.Comment;
import com.example.feedapp.data.model.Community;
import retrofit2.Response;

import java.util.List;

public class SyncPostsWorker extends Worker {
    
    public SyncPostsWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            // Sync Posts
            PostApi postApi = RetrofitClient.getClient().create(PostApi.class);
            Response<List<PostApi.PostResponse>> postsResponse = postApi.getAllPosts().execute();
            
            // if (postsResponse.isSuccessful() && postsResponse.body() != null) {
            //     List<Post> posts = new ArrayList<>();
            //     for (PostApi.PostResponse postResponse : postsResponse.body()) {
            //         posts.add(new Post(
            //             String.valueOf(postResponse.id),
            //             postResponse.title,
            //             postResponse.body,
            //             "user" + postResponse.userId,
            //             "community" + (postResponse.id % 3 + 1)
            //         ));
            //     }
            //     PostRepository postRepository = RepoFactory.getPostRepository(getApplicationContext());
            //     postRepository.insertAll(posts);
            // }
            
            // Sync Communities
            CommunityApi communityApi = RetrofitClient.getClient().create(CommunityApi.class);
            Response<List<Community>> communitiesResponse = communityApi.getAllCommunities().execute();
            
            if (communitiesResponse.isSuccessful() && communitiesResponse.body() != null) {
                CommunityRepository communityRepository = RepoFactory.getCommunityRepository(getApplicationContext());
                communityRepository.insertAll(communitiesResponse.body());
            }
            
            // Sync Comments
            CommentApi commentApi = RetrofitClient.getClient().create(CommentApi.class);
            Response<List<Comment>> commentsResponse = commentApi.getAllComments().execute();
            
            if (commentsResponse.isSuccessful() && commentsResponse.body() != null) {
                CommentRepository commentRepository = RepoFactory.getCommentRepository(getApplicationContext());
                commentRepository.insertAll(commentsResponse.body());
            }
            
            return Result.success();
        } catch (Exception e) {
            return Result.failure();
        }
    }
}