package com.dozza.chatfx.retrofit;

import com.dozza.chatfx.dto.ResponseResult;
import com.dozza.chatfx.model.User;
import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;

public interface UserService {
    @POST("user")
    Call<ResponseResult<User>> post(@Body User user);

    @POST("user/auth")
    Call<ResponseResult<String>> login(@Query("login") String login, @Query("password") String password);

    @GET("user/all")
    Call<ResponseResult<List<User>>> getAll();

    @GET("user")
    Call<ResponseResult<User>> get();

    @GET("user/{id}")
    Call<ResponseResult<User>> get(@Path("id") long id);

    @DELETE("user/{id}")
    Call<ResponseResult<User>> delete(@Path("id") long id);
}
