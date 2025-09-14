package com.daimao.agent_12306;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.embedding.DashScopeEmbeddingModel;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.Resource;

/**
 * @ClassName SpringBootAgent12306Application
 * @Author daimao
 * @Date 2025/9/13
 * Version 1.0
 * @desc
 */
@SpringBootApplication
public class SpringBootAgent12306Application {

    public static void main(String[] args) {
        SpringApplication.run(SpringBootAgent12306Application.class, args);
    }

    @Bean
    public ChatMemory chatMemory(){
        //5.对话记忆
        return MessageWindowChatMemory.builder().maxMessages(100).build();
    }



    //7.向量数据库
    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    //7.RAG外挂 向量数据库写入数据，很多种方式，任选，正常初始化读取，获取vectorStore对象，往里赛数据也可以。
    @Bean
    CommandLineRunner ingestTermOfServiceToVectorStore(VectorStore vectorStore,
                                                       @Value("classpath:rag/12306退票规则.txt") Resource ragDocs) {
        return args -> {
            vectorStore.write(                                  // 3.写入
                    new TokenTextSplitter().transform(          // 2.转换
                            new TextReader(ragDocs).read())  // 1.读取
            );

        };
    }
    @Bean
    public EmbeddingModel embeddingModel() {
        return new DashScopeEmbeddingModel(DashScopeApi.builder().apiKey(System.getenv("TONGYI_API_KEY")).build());
    }

}
