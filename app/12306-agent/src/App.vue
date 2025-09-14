<template>
  <div class="chat-app">
    <!-- 聊天窗口容器 -->
    <div class="chat-container">
      <!-- 头部标题 -->
      <div class="chat-header">
        <h3>12306智能客服</h3>
      </div>

      <!-- 消息显示区域 -->
      <div class="chat-messages" ref="messagesContainer">
        <div
          v-for="(activity, index) in activities"
          :key="index"
          :class="['message-item', getMessageClass(activity)]"
        >
          <div class="message-avatar">
            <el-avatar
              :size="36"
              :style="{ backgroundColor: 'transparent' }"
            >
              <img
                :src="activity.type === 'user' ? userAvatar : assistantAvatar"
                :alt="activity.type === 'user' ? '用户头像' : '助手头像'"
                class="avatar-image"
              />
            </el-avatar>
          </div>
          <div class="message-content">
            <div class="message-bubble">
              <div class="message-text" v-html="formatMessage(activity.content)"></div>
              <div class="message-time">{{ activity.timestamp }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="chat-input-container">
        <el-input
          v-model="msg"
          type="textarea"
          :rows="3"
          placeholder="请输入您的问题..."
          class="message-input"
          @keydown.enter.exact.prevent="sendMsg"
          resize="none"
        />
        <div class="input-actions">
          <el-button
            type="primary"
            @click="sendMsg"
            :disabled="!msg.trim()"
            class="send-button"
          >
            发送 (Enter)
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import { ref, onMounted, nextTick, watch } from "vue";
import { ElAvatar, ElInput, ElButton } from 'element-plus';

export default {
  components: {
    ElAvatar,
    ElInput,
    ElButton
  },
  setup() {
    // 用户头像和助手头像 (使用新的可用链接)
    const userAvatar = ref('https://api.dicebear.com/7.x/personas/svg?seed=user&backgroundColor=007bff'); // 用户头像
    const assistantAvatar = ref('https://api.dicebear.com/7.x/bottts/svg?seed=assistant&backgroundColor=4d7c0f'); // 助手头像

    const activities = ref([
      {
        content: '⭐欢迎来到12306！这里是智能客服，请问有什么可以帮您的?',
        timestamp: new Date().toLocaleTimeString(),
        type: 'assistant',
      },
    ]);
    const msg = ref('');
    const messagesContainer = ref(null);
    let eventSource: EventSource | null = null;
    let replyIndex = 0;
    let isCompleted = false;

    // 格式化消息内容
    const formatMessage = (content: string) => {
      if (content.startsWith('你:')) {
        return content.substring(2);
      }
      if (content === 'waiting...') {
        return '正在思考中...';
      }
      return content;
    };

    // 获取消息样式类
    const getMessageClass = (activity: any) => {
      return activity.type === 'user' ? 'user-message' : 'assistant-message';
    };

    // 滚动到最新消息
    const scrollToBottom = () => {
      nextTick(() => {
        if (messagesContainer.value) {
          (messagesContainer.value as HTMLElement).scrollTop = (messagesContainer.value as HTMLElement).scrollHeight;
        }
      });
    };

    // 监听消息变化，自动滚动
    watch(activities, () => {
      scrollToBottom();
    }, { deep: true });

    // 发送消息
    const sendMsg = () => {
      if (!msg.value.trim()) return;

      // 重置状态
      isCompleted = false;

      if (eventSource) {
        eventSource.close();
        eventSource = null;
      }

      // 添加用户消息
      activities.value.push({
        content: `你:${msg.value}`,
        timestamp: new Date().toLocaleTimeString(),
        type: 'user',
      });

      // 记录回复消息的索引位置
      replyIndex = activities.value.length;

      // 添加助手回复占位符
      activities.value.push({
        content: 'waiting...',
        timestamp: new Date().toLocaleTimeString(),
        type: 'assistant',
      });

      // SSE连接
      eventSource = new EventSource(`http://localhost:8080/chat?message=${encodeURIComponent(msg.value)}`);

      eventSource.onmessage = (event) => {
        if (event.data === '[complete]') {
          isCompleted = true;
          eventSource?.close();
          eventSource = null;
          return;
        }

        // 更新助手回复内容
        if (activities.value[replyIndex]) {
          if (activities.value[replyIndex].content === 'waiting...') {
            activities.value[replyIndex].content = event.data;
          } else {
            activities.value[replyIndex].content += event.data;
          }
        }
      };

      eventSource.onerror = (error) => {
        // 只有在未完成且连接仍存在时才显示错误
        if (!isCompleted && eventSource) {
          console.error('SSE Error:', error);
          if (activities.value[replyIndex]) {
            activities.value[replyIndex].content = '抱歉，服务暂时不可用，请稍后再试。';
          }
        }
        eventSource = null;
      };

      msg.value = '';
    };

    // 组件挂载时滚动到底部
    onMounted(() => {
      scrollToBottom();
    });

    return {
      userAvatar,
      assistantAvatar,
      activities,
      msg,
      messagesContainer,
      sendMsg,
      formatMessage,
      getMessageClass
    };
  },
};
</script>

<style scoped>
.chat-app {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.chat-container {
  width: 100%;
  max-width: 800px;
  height: 80vh;
  display: flex;
  flex-direction: column;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  overflow: hidden;
}

.chat-header {
  background: linear-gradient(90deg, #007bff, #0056b3);
  color: white;
  padding: 20px;
  text-align: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  z-index: 10;
}

.chat-header h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 500;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background-color: #f5f5f5;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.message-item {
  display: flex;
  gap: 12px;
  animation: fadeIn 0.3s ease-out;
}

.user-message {
  flex-direction: row-reverse;
}

.user-message .message-content {
  align-items: flex-end;
}

.message-avatar {
  flex-shrink: 0;
}

.avatar-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
}

.message-content {
  display: flex;
  flex-direction: column;
  max-width: 70%;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 18px;
  position: relative;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  word-wrap: break-word;
  word-break: break-word;
}

.user-message .message-bubble {
  background-color: #007bff;
  color: white;
  border-bottom-right-radius: 4px;
}

.assistant-message .message-bubble {
  background-color: white;
  color: #333;
  border-bottom-left-radius: 4px;
}

.message-text {
  line-height: 1.5;
  white-space: pre-wrap;
}

.message-time {
  font-size: 12px;
  margin-top: 8px;
  opacity: 0.7;
  text-align: right;
}

.user-message .message-time {
  color: rgba(255, 255, 255, 0.8);
}

.assistant-message .message-time {
  color: #999;
}

.chat-input-container {
  padding: 15px;
  background-color: white;
  border-top: 1px solid #eee;
}

.message-input {
  margin-bottom: 10px;
}

.input-actions {
  display: flex;
  justify-content: flex-end;
}

.send-button {
  padding: 10px 24px;
  font-size: 14px;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 滚动条样式 */
.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
  background: #f1f1f1;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .chat-container {
    height: 100vh;
    border-radius: 0;
  }

  .message-content {
    max-width: 85%;
  }

  .chat-header {
    padding: 15px;
  }

  .chat-header h3 {
    font-size: 18px;
  }
}
</style>
