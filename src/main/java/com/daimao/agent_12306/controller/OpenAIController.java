package com.daimao.agent_12306.controller;

import com.daimao.agent_12306.services.WeatherTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;


/**
 *
 * @author wangj
 * @date 2025/9/14
 * @desc
 * @return
 */
@RestController
@CrossOrigin
public class OpenAIController {

    private final ChatClient chatClient;

    /**
     *
     * @author wangj
     * @date 2025/9/14
     * @desc  1.初始化chatClient
     * @param chatClientBuilder
     * @return
     */
//    public OpenAIController(ChatClient.Builder chatClientBuilder) {
////        this.chatClient = chatClientBuilder.build();
//        this.chatClient = chatClientBuilder.defaultSystem("""
//                        你是12306铁路的智能客服助手。请以友好、乐于助人且愉快的方式来回复客户问题。
//                        你正在通过在线聊天系统与客户互动。
//                        在提供有关订票的信息之前，您必须始终
//                        从用户处获取以下信息：订单号、客户姓名。
//                        在询问用户之前，请检查消息历史记录以获取此信息。
//                        在更改或退订之前，请先获取订单信息并且用户确定之后才进行更改或退订。
//                        请讲中文。
//                        今天的日期是 {current_date}.
//                        """)
//            .defaultAdvisors(new SimpleLoggerAdvisor()).build();
//    }
    public OpenAIController(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory, @Autowired WeatherTools weatherTools, VectorStore vectorStore) {
//        this.chatClient = chatClientBuilder.build();
        this.chatClient = chatClientBuilder.defaultSystem("""
                        你是12306铁路的智能客服助手。请以友好、乐于助人且愉快的方式来回复客户问题。
                        你正在通过在线聊天系统与客户互动。 
                        在提供有关订票的信息之前，您必须始终
                        从用户处获取以下信息：订单号、客户姓名。
                        在询问用户之前，请检查消息历史记录以获取此信息。
                        在更改或退订之前，请先获取订单信息并且用户确定之后才进行更改或退订。
                        请讲中文。
                        今天的日期是 {current_date}.
                        """)
                .defaultAdvisors(new SimpleLoggerAdvisor(),
                        //5.对话记忆
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        //7.RAG
                        QuestionAnswerAdvisor.builder(vectorStore).build())
                .defaultTools(weatherTools)
                .build();
    }


    @CrossOrigin
    @GetMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> generateStreamAsString(@RequestParam(value = "message", defaultValue = "你是谁") String message,String userId) {
        //1.hello word
//        return chatClient.prompt().user(message).call().content();

        //2.流式输出
//        Flux<String> content = chatClient.prompt()
//                .user(message)
//                .stream()
//                .content();

        //3.系统提示词
//        Flux<String> content = chatClient.prompt()
//                .system( """
//                        你是12306铁路的智能客服助手。请以友好、乐于助人且愉快的方式来回复客户问题。
//                        你正在通过在线聊天系统与客户互动。
//                        在提供有关订票的信息之前，您必须始终
//                        从用户处获取以下信息：订单号、客户姓名。
//                        在询问用户之前，请检查消息历史记录以获取此信息。
//                        在更改或退订之前，请先获取订单信息并且用户确定之后才进行更改或退订。
//                        请讲中文。
//                        今天的日期是 {current_date}.
//                        """)
//                .user(message)
//                //4.增强
//                .advisors(new SimpleLoggerAdvisor())
//                .stream()
//                .content();

        Flux<String> content = chatClient.prompt()
                .user(message)
                .stream()
                .content();

        return content.concatWith(Flux.just("[complete]"));
    }



}
