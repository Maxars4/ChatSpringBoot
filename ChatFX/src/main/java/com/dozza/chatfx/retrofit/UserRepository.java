package com.dozza.chatfx.retrofit;

import com.dozza.chatfx.dto.ResponseResult;
import com.dozza.chatfx.model.User;
import com.dozza.chatfx.security.BasicAuthInterceptor;
import com.dozza.chatfx.util.Constants;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import okhttp3.OkHttpClient;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

import java.io.IOException;
import java.util.List;

public class UserRepository {
    private UserService userService;

    private ObjectMapper objectMapper;

    public UserRepository(String token) {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(new BasicAuthInterceptor(token))
                .build();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Constants.URL)
                .addConverterFactory(JacksonConverterFactory.create(this.objectMapper))
                .client(client)
                .build();
        this.userService = retrofit.create(UserService.class);
    }

    public UserRepository() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        OkHttpClient client = new OkHttpClient.Builder()
                .build();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Constants.URL)
                .addConverterFactory(JacksonConverterFactory.create(this.objectMapper))
                .client(client)
                .build();
        this.userService = retrofit.create(UserService.class);
    }

    private <T> T getData(Response<ResponseResult<T>> execute) throws IOException {
        if (execute.code() != 200) {
            String message = this.objectMapper.readValue(execute.errorBody().string(), new TypeReference<ResponseResult<T>>() {}).getMessage();
            throw new IllegalArgumentException(message);
        }

        return execute.body().getData();
    }

    public User add(User user) throws IOException {
        Response<ResponseResult<User>> execute = this.userService.post(user).execute();

        return this.getData(execute);
    }

    public String login(String login, String password) throws IOException {
        Response<ResponseResult<String>> execute = this.userService.login(login, password).execute();

        return this.getData(execute);
    }

    public List<User> getAll() throws IOException {
        Response<ResponseResult<List<User>>> execute = this.userService.getAll().execute();

        return this.getData(execute);
    }

    public User get() throws IOException {
        Response<ResponseResult<User>> execute = this.userService.get().execute();

        return this.getData(execute);
    }

    public User get(long id) throws IOException {
        Response<ResponseResult<User>> execute = this.userService.get(id).execute();

        return this.getData(execute);
    }

    public User delete(long id) throws IOException {
        Response<ResponseResult<User>> execute = this.userService.delete(id).execute();

        return this.getData(execute);
    }
}
