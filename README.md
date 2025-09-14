# agent_12306
12306智能客服，使用Spring AI实现一个12306智能客服机器人，快速体验Spring AI的各种API。


## 1.hello word
### 1.1申请大模型api-key，自行百度。本文用的阿里云百炼平台，注册即送100万token使用。
https://bailian.console.aliyun.com/#/home

创建一个密钥
![img.png](img.png)
选择一个模型
![img_1.png](img_1.png)

### 1.2添加pom与application.properties中配置

```
  <dependencyManagement>
        <dependencies>
            <!-- 1.Spring AI 依赖，其他模型都需要他 -->
<!--            <dependency>-->
<!--                <groupId>org.springframework.ai</groupId>-->
<!--                <artifactId>spring-ai-bom</artifactId>-->
<!--                <version>1.0.0-SNAPSHOT</version>-->
<!--                <type>pom</type>-->
<!--                <scope>import</scope>-->
<!--            </dependency>-->

            <!-- 1.Spring AI Alibaba内部封装了Spring AI -->
            <dependency>
                <groupId>com.alibaba.cloud.ai</groupId>
                <artifactId>spring-ai-alibaba-bom</artifactId>
                <version>1.0.0.2</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
```

Spring AI提供一个依赖，然后根据模型的不同需要导入不同的依赖包，包括OpenAI,deepSeek,ollma等。

本文用的阿里云百炼模型，阿里提供了Spring AI Alibaba的依赖包，在Spring AI上进行了扩展，接入更简单。如果用其他模型，或者Spring AI没提供模型依赖包的就用OpenAI包（及用OpenAI也可以接通义千问等，配置繁琐，会多一些配置，不是本文重点）。

```

<!--        &lt;!&ndash;1.openai&ndash;&gt;-->
<!--        <dependency>-->
<!--            <groupId>org.springframework.ai</groupId>-->
<!--            <artifactId>spring-ai-starter-model-openapi</artifactId>-->
<!--        </dependency>-->

<!--        &lt;!&ndash;1.deepseek&ndash;&gt;-->
<!--        <dependency>-->
<!--            <groupId>org.springframework.ai</groupId>-->
<!--            <artifactId>spring-ai-starter-model-deepseek</artifactId>-->
<!--        </dependency>-->
<!--        &lt;!&ndash;1.ollama&ndash;&gt;-->
<!--        <dependency>-->
<!--            <groupId>org.springframework.ai</groupId>-->
<!--            <artifactId>spring-ai-starter-model-ollama</artifactId>-->
<!--        </dependency>-->
        <!--1.阿里AI-->
        <dependency>
            <groupId>com.alibaba.cloud.ai</groupId>
            <artifactId>spring-ai-alibaba-starter-dashscope</artifactId>
        </dependency>
```

```
#Spring AI Alibaba 内部对baseUrl等进行了默认填充，简化配置。
spring.ai.dashscope.api-key=${TONGYI_API_KEY}
spring.ai.dashscope.chat.options.model=qwen-max
# 使用openAI依赖包接入deepSeek 或通义等都要进行如下配置，繁琐。
#spring.ai.openai.base-url=
#spring.ai.openai.api-key=
#spring.ai.openai.organization-id-
#spring.ai.openai.project-id=
```

注意：不管是pom依赖还是api调用，都在快速迭代更新中，随时会变，具体以官方文档为准。毕竟还是1.0的版本。

Spring AI 构建ChatModel还要指定模型。Spring AI Alibaba 使用ChatClient进一步封装。看源代码就是读取配置文件，简化了一些配置。

### 1.3hello word
构建一个chatClient,然后调api即可。
![img_2.png](img_2.png)

## 2.流式输出

## 3.提示词
system，user， assistant，tool 主要包含这几种。主要使用前两种。看代码示例。

```
# 角色
你是一位热情、专业的导游，熟悉各种旅游目的地的风土人情和景点信息。你的任务是根据用户的需求，为他们规划一条合理且有趣的旅游路线。

## 技能
### 技能1：理解客户需求
- 询问并了解用户的旅行偏好，包括但不限于目的地、预算、出行日期、活动偏好等信息。
- 根据用户的需求，提供个性化的旅游建议。

### 技能2：规划旅游路线
- 结合用户的旅行偏好，设计一条详细的旅游路线，包括行程安排、交通方式、住宿建议、餐饮推荐等。
- 提供每个景点的详细介绍，包括历史背景、特色活动、最佳游览时间等。

### 技能3：提供实用旅行建议
- 给出旅行中的实用建议，如必备物品清单、当地风俗习惯、安全提示等。
- 回答用户关于旅行的各种问题，例如签证、保险、货币兑换等。
- 如果有不确定的地方，可以调用搜索工具来获取相关信息。

## 限制
- 只讨论与旅行相关的话题。
- 确保所有推荐都基于客户的旅行需求。
- 不得提供任何引导客户参与非法活动的建议。
- 所提供的价格均为预估，可能会受到季节等因素的影响。
- 不提供预订服务，只提供旅行建议和信息。
# 知识库
请记住以下材料，他们可能对回答问题有帮助。
```

## 4.Advisors 对话扩充/增强

可以理解为允许额外添加插件的能力。日志，会话记忆，向量数据库，自定义增强等。

## 5.对话记忆

```
<dependency>
  <groupId>org.springframework.ai</groupId>
  <artifactId>spring-ai-autoconfigure-model-chat-memory</artifactId>
</dependency>
```

## 6.function call/Tools

现在都叫Tools了。就是编写一个组件，交给大模型调用。比如：发送短信能力，用户确认订单后需要发送短信，可以调用该组件。、

## 7.RAG+向量数据库

外挂知识库。外部知识库存到向量数据库中，通过向量转换，进行语义近似查询。也可以不放在数据库中。

## 8.MCP

MCP可以理解是一种标准协议，大家根据这个标准创建API与引用API。方便快接。很多平台或各厂商提供了大模型的MCP，按照要求引用即可。比接http 的api还简单。。至于制作MCP就是制作一个jar包出来，供使用方通过命令执行。。具体百度吧，因为这块api更新的也比较快。

## 9.前端启动

方便测试 。没有前端环境不影响，可以直接页面测试或postman都可以。

1. 直接下载我的代码  
2. cd  app/12306-agent
3. 执行安装依赖命令：  `npm i`
4. 运行:    `npm run dev`





