package org.maxars.retrofit;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import okhttp3.OkHttpClient;
import org.maxars.dto.ResponseResult;
import org.maxars.model.Message;
import org.maxars.security.BasicAuthInterceptor;
import org.maxars.util.Constants;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

import java.io.IOException;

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

    public String addEmitter(long id) throws IOException {
        Response<ResponseResult<String>> execute = this.messageService.addEmitter(id).execute();

        return this.getData(execute);
    }

    public void send(Message message, long id) throws IOException {
        Response<ResponseResult<String>> execute = this.messageService.send(message, id).execute();

        this.getData(execute);
    }
}
