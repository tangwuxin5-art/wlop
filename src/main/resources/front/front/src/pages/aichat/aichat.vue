<template>
  <div class="aichat-container">
    <!-- 面包屑导航 -->
    <div class="breadcrumb-preview" :style='{"padding":"20px 7%","margin":"0px auto","borderColor":"#ddd","borderRadius":"0px","background":"none","borderWidth":"0 0 1px","width":"100%","borderStyle":"solid"}'>
      <el-breadcrumb :separator="'Ξ'" :style='{"fontSize":"14px","lineHeight":"1"}'>
        <el-breadcrumb-item class="item1" to="/"><a>首页</a></el-breadcrumb-item>
        <el-breadcrumb-item class="item2"><a>AI智能助手</a></el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- AI对话主区域 -->
    <div class="chat-main" :style='{"padding":"30px 7%","maxWidth":"1200px","margin":"0 auto"}'>

      <!-- 对话标题 -->
      <div class="chat-header" :style='{"textAlign":"center","padding":"20px","marginBottom":"30px","background":"linear-gradient(135deg, #667eea 0%, #764ba2 100%)","borderRadius":"10px","color":"white"}'>
        <h2 :style='{"margin":"0","fontSize":"28px","color":"white"}'>🤖 AI健康健身助手</h2>
        <p :style='{"margin":"10px 0 0","fontSize":"14px","color":"rgba(255,255,255,0.9)"}'>我可以回答您关于健身、饮食、健康管理等方面的问题</p>
      </div>

      <!-- 对话消息区域 -->
      <div class="chat-messages" ref="chatMessages" :style='{"height":"500px","overflowY":"auto","padding":"20px","marginBottom":"20px","background":"#f5f7fa","borderRadius":"10px","border":"1px solid #e4e7ed"}'>

        <!-- 欢迎消息 -->
        <div v-if="messages.length === 0" class="welcome-message" :style='{"textAlign":"center","padding":"40px 20px"}'>
          <div :style='{"fontSize":"60px","marginBottom":"20px"}'>👋</div>
          <h3 :style='{"margin":"0 0 10px","color":"#303133","fontSize":"20px"}'>您好！我是您的AI健康助手</h3>
          <p :style='{"margin":"0","color":"#909399","fontSize":"14px"}'>您可以问我任何问题，例如：</p>
          <div :style='{"marginTop":"20px","display":"flex","justifyContent":"center","flexWrap":"wrap","gap":"10px"}'>
            <el-tag
                v-for="(tag, index) in suggestedQuestions"
                :key="index"
                @click="askQuestion(tag)"
                :style='{"cursor":"pointer","margin":"5px","padding":"10px 15px","fontSize":"13px"}'
                effect="plain"
                type="info"
            >
              {{tag}}
            </el-tag>
          </div>
        </div>

        <!-- 消息列表 -->
        <div v-for="(msg, index) in messages" :key="index" :class="msg.role === 'user' ? 'user-message' : 'ai-message'">
          <div :style='{
					"marginBottom":"15px",
					"display":"flex",
					"flexDirection": msg.role === "user" ? "row-reverse" : "row",
					"alignItems":"flex-start"
				}'>
            <!-- 头像 -->
            <div :style='{"width":"40px","height":"40px","borderRadius":"50%","textAlign":"center","lineHeight":"40px","fontSize":"20px","flexShrink":"0","background":msg.role === "user" ? "#409EFF" : "#67C23A","color":"white","margin":msg.role === "user" ? "0 0 0 10px" : "0 10px 0 0"}'>
              {{msg.role === 'user' ? '👤' : '🤖'}}
            </div>

            <!-- 消息内容 -->
            <div :style='{
						"maxWidth":"70%",
						"padding":"12px 16px",
						"borderRadius":"10px",
						"background":msg.role === "user" ? "#409EFF" : "white",
						"color":msg.role === "user" ? "white" : "#303133",
						"boxShadow":"0 2px 4px rgba(0,0,0,0.1)",
						"wordBreak":"break-word"
					}'>
              <div :style='{"fontSize":"14px","lineHeight":"1.6","whiteSpace":"pre-wrap"}'>{{msg.content}}</div>
              <div :style='{"fontSize":"12px","marginTop":"5px","textAlign":"right","color":msg.role === "user" ? "rgba(255,255,255,0.7)" : "#909399"}'>
                {{msg.time}}
              </div>
            </div>
          </div>
        </div>

        <!-- 加载中 -->
        <div v-if="loading" :style='{"marginBottom":"15px","display":"flex","alignItems":"flex-start"}'>
          <div :style='{"width":"40px","height":"40px","borderRadius":"50%","textAlign":"center","lineHeight":"40px","fontSize":"20px","background":"#67C23A","color":"white","marginRight":"10px"}'>🤖</div>
          <div :style='{"padding":"12px 16px","borderRadius":"10px","background":"white","boxShadow":"0 2px 4px rgba(0,0,0,0.1)"}'>
            <div class="typing-indicator">
              <span></span><span></span><span></span>
            </div>
          </div>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="chat-input" :style='{"background":"white","padding":"20px","borderRadius":"10px","border":"1px solid #e4e7ed"}'>
        <el-input
            v-model="inputMessage"
            type="textarea"
            :rows="3"
            placeholder="请输入您的问题..."
            @keyup.enter.native="sendMessage"
            :style='{"marginBottom":"10px"}'
        ></el-input>
        <div :style='{"display":"flex","justifyContent":"space-between","alignItems":"center"}'>
          <div :style='{"fontSize":"12px","color":"#909399"}'>
            💡 提示：问题越具体，回答越精准
          </div>
          <el-button
              type="primary"
              @click="sendMessage"
              :disabled="!inputMessage.trim() || loading"
              :style='{"padding":"12px 30px","fontSize":"14px","borderRadius":"5px"}'
          >
            <span v-if="!loading">发送</span>
            <span v-else>思考中...</span>
          </el-button>
        </div>
      </div>

      <!-- 清空按钮 -->
      <div :style='{"textAlign":"center","marginTop":"20px"}'>
        <el-button
            @click="clearHistory"
            size="small"
            type="danger"
            icon="el-icon-delete"
            :style='{"fontSize":"12px"}'
        >
          清空对话历史
        </el-button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      baseUrl: this.$config.baseUrl,
      messages: [],
      inputMessage: '',
      loading: false,
      suggestedQuestions: [
        '如何制定健身计划？',
        '减肥期间应该怎么吃？',
        '增肌需要补充什么营养？',
        '每周运动几次比较合适？',
        '运动后肌肉酸痛怎么办？',
        '如何计算BMI指数？'
      ]
    }
  },
  created() {
    this.loadHistory();
  },
  methods: {
    async sendMessage() {
      if (!this.inputMessage.trim() || this.loading) return;

      const question = this.inputMessage.trim();
      const currentTime = this.getCurrentTime();

      this.messages.push({
        role: 'user',
        content: question,
        time: currentTime
      });

      this.inputMessage = '';
      this.scrollToBottom();
      this.loading = true;

      try {
        const response = await this.$http.post(this.baseUrl + '/aichat/chat', {
          question: question
        });

        if (response.data.code === 0) {
          const answer = response.data.data;

          this.messages.push({
            role: 'ai',
            content: answer,
            time: this.getCurrentTime()
          });
        } else {
          this.messages.push({
            role: 'ai',
            content: '抱歉，服务出现错误，请稍后再试。',
            time: this.getCurrentTime()
          });
        }
      } catch (error) {
        console.error('对话失败:', error);
        this.messages.push({
          role: 'ai',
          content: '网络错误，请检查网络连接后重试。',
          time: this.getCurrentTime()
        });
      } finally {
        this.loading = false;
        this.scrollToBottom();
      }
    },

    askQuestion(question) {
      this.inputMessage = question;
      this.sendMessage();
    },

    getCurrentTime() {
      const now = new Date();
      const hours = String(now.getHours()).padStart(2, '0');
      const minutes = String(now.getMinutes()).padStart(2, '0');
      return `${hours}:${minutes}`;
    },

    scrollToBottom() {
      this.$nextTick(() => {
        const container = this.$refs.chatMessages;
        if (container) {
          container.scrollTop = container.scrollHeight;
        }
      });
    },

    loadHistory() {
      const history = localStorage.getItem('aiChatHistory');
      if (history) {
        this.messages = JSON.parse(history);
      }
    },

    saveHistory() {
      localStorage.setItem('aiChatHistory', JSON.stringify(this.messages));
    },

    clearHistory() {
      this.$confirm('确定要清空所有对话记录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.messages = [];
        localStorage.removeItem('aiChatHistory');
        this.$message.success('已清空对话记录');
      }).catch(() => {});
    }
  },
  watch: {
    messages: {
      handler() {
        this.saveHistory();
      },
      deep: true
    }
  }
}
</script>

<style scoped>
.typing-indicator {
  display: flex;
  align-items: center;
  gap: 4px;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #909399;
  animation: typing 1.4s infinite;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.7;
  }
  30% {
    transform: translateY(-10px);
    opacity: 1;
  }
}

.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

@media (max-width: 768px) {
  .chat-main {
    padding: 15px !important;
  }

  .chat-messages {
    height: 400px !important;
  }
}
</style>


