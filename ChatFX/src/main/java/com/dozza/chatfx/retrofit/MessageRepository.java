package com.dozza.chatfx.retrofit;

import com.dozza.chatfx.dto.ResponseResult;
import com.dozza.chatfx.model.Message;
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

public class MessageRepository {
    private MessageService messageService;

    private ObjectMapper objectMapper;

    public MessageRepository(String token) {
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
        this.messageService = retrofit.create(MessageService.class);
    }

    private <T> T getData(Response<ResponseResult<T>> execute) throws IOException {
        if (execute.code() != 200) {
            String message = this.objectMapper.readValue(execute.errorBody().string(), new TypeReference<ResponseResult<T>>() {}).getMessage();
            throw new IllegalArgumentException(message);
        }

        return execute.body().getData();
    }

    public boolean send(Message message, long id) throws IOException {
        Response<ResponseResult<Boolean>> execute = this.messageService.send(message, id).execute();

        return this.getData(execute);
    }

    public List<User> getOnlineUsers() throws IOException {
        Response<ResponseResult<List<User>>> execute = this.messageService.getOnlineUsers().execute();

        return this.getData(execute);
    }

    public List<Message> get() throws IOException {
        Response<ResponseResult<List<Message>>> execute = this.messageService.get().execute();

        return this.getData(execute);
    }
}
