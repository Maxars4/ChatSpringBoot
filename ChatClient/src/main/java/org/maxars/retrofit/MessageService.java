package org.maxars.retrofit;

import org.maxars.dto.ResponseResult;
import org.maxars.model.Message;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface MessageService {
    @POST("chat/{id}")
    Call<ResponseResult<String>> addEmitter(@Path("id") long id);

    @POST("chat/message/{id}")
    Call<ResponseResult<String>> send(@Body Message message, @Path("id") long id);

}
