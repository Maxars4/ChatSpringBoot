package org.maxars.program;

import com.launchdarkly.eventsource.EventHandler;
import com.launchdarkly.eventsource.EventSource;
import org.maxars.model.Message;
import org.maxars.model.User;
import org.maxars.retrofit.MessageRepository;
import org.maxars.retrofit.UserRepository;
import org.maxars.util.SimpleEventHandler;

import java.io.IOException;
import java.net.URI;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class SseClientEventSourceApplication {
    public static void main(String[] args)  {
        try {
            UserRepository userRepository = new UserRepository();
            //User user = userRepository.add(new User("1", "1", "1"));
            String token = userRepository.login("2", "2");
            userRepository = new UserRepository(token);
            MessageRepository messageRepository = new MessageRepository(token);
            User user = userRepository.get();

            try (ExecutorService executorService = Executors.newSingleThreadExecutor()) {
                executorService.execute(() -> {
                    try {
                        while (true) {
                            System.out.println("Initialize event source");
                            EventHandler eventHandler = new SimpleEventHandler();
                            String url = "http://localhost:8080/chat/" + user.getId();
                            EventSource.Builder builder = new EventSource.Builder(eventHandler, URI.create(url));

                            try (EventSource eventSource = builder.build()) {
                                eventSource.start();

                                try {
                                    messageRepository.send(new Message("hello"), user.getId());
                                } catch (IOException e) {
                                    System.out.println("aa");
                                } catch (IllegalArgumentException e) {
                                    System.out.println(e.getMessage());
                                }

                                TimeUnit.MINUTES.sleep(1);
                            }
                        }
                    } catch (InterruptedException ignored) {
                    }
                });
            }
        } catch (IOException e) {
            System.out.println("aa");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}