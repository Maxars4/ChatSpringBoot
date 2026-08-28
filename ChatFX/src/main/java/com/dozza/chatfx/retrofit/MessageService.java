package com.dozza.chatfx.retrofit;

import com.dozza.chatfx.dto.ResponseResult;
import com.dozza.chatfx.model.Message;
import com.dozza.chatfx.model.User;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

import java.util.List;

public interface MessageService {
    @POST("chat/message/{id}")
    Call<ResponseResult<Boolean>> send(@Body Message message, @Path("id") long id);

    @GET("chat/online")
    Call<ResponseResult<List<User>>> getOnlineUsers();

    @GET("chat")
    Call<ResponseResult<List<Message>>> get();
}
