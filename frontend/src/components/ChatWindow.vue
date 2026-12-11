<template>
  <div class="chat-window">
    <div class="message-container" ref="messageContainer">
      <div class="message-item" v-for="msg in messageList" :key="msg.id" :class="{ 'self': isSelfMessage(msg) }">
        <div class="avatar-wrapper">
          <el-avatar :src="getMsgAvatar(msg)" size="medium"></el-avatar>
        </div>
        <div class="message-content">
          <div class="message-bubble" :class="{ 'self': isSelfMessage(msg) }">
            <span v-if="msg.messageType === 1 || !msg.messageType">{{ msg.content || '消息内容为空' }}</span>
            <img v-else-if="msg.messageType === 2" :src="msg.content" class="message-image" />
            <div v-else-if="msg.messageType === 3" class="product-card" @click="goToProduct(msg.productId)">
              <div class="product-info">
                <div class="product-name">{{ msg.content || '商品链接' }}</div>
                <div class="product-tag">点击查看商品</div>
              </div>
            </div>
          </div>
          <div class="message-time">{{ formatTime(msg.createTime) }}</div>
        </div>
      </div>
      <div v-if="messageList.length === 0" class="empty-message">
        <i class="el-icon-chat-round"></i>
        <p>暂无消息，发送一条消息开始聊天吧</p>
      </div>
    </div>

    <div class="message-input">
      <div class="input-area">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="2"
          placeholder="说点什么..."
          @keydown.enter.native="handleEnter"
        ></el-input>
        <el-button type="primary" size="small" @click="sendMessage" :disabled="!inputMessage.trim()" class="send-btn">
          发送
        </el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { getToken, getUserInfo } from "@/utils/storage";

export default {
  name: "ChatWindow",
  props: {
    session: {
      type: Object,
      required: true
    },
    userInfo: {
      type: Object,
      default: function() {
        return {};
      }
    }
  },
  data() {
    return {
      messageList: [],
      inputMessage: ""
    };
  },
  computed: {
    otherUserAvatar: function() {
      if (this.session && this.session.otherUserAvatar) {
        return this.session.otherUserAvatar;
      }
      return '/logo.png';
    },
    currentUserId: function() {
      var info = getUserInfo();
      return info ? info.id : null;
    }
  },
  created() {
    this.fetchMessages();
    this.markAsRead();
  },
  methods: {
    isSelfMessage: function(msg) {
      return msg.senderId === this.currentUserId;
    },

    getMsgAvatar: function(msg) {
      if (this.isSelfMessage(msg)) {
        return (this.userInfo && this.userInfo.userAvatar) || '/logo.png';
      }
      return this.otherUserAvatar;
    },

    fetchMessages: function() {
      if (!this.session || !this.session.id) return;

      var self = this;
      this.$axios.post("/chat/messages", {
        sessionId: this.session.id,
        current: 1,
        size: 100
      }).then(function(res) {
        if (res.data && res.data.code === 200) {
          self.messageList = res.data.data || [];
          self.$nextTick(function() {
            self.scrollToBottom();
          });
        }
      }).catch(function(err) {
        console.error("获取消息失败:", err);
      });
    },

    markAsRead: function() {
      if (!this.session || !this.session.id) return;
      this.$axios.post("/chat/read/" + this.session.id).catch(function(err) {
        console.error("标记已读失败:", err);
      });
    },

    handleEnter: function(event) {
      if (event.ctrlKey) {
        this.inputMessage += '\n';
      } else {
        event.preventDefault();
        if (!this.inputMessage.trim()) return;
        this.sendMessage();
      }
    },

    sendMessage: function() {
      if (!this.inputMessage.trim()) return;

      var messageDTO = {
        sessionId: this.session.id,
        receiverId: this.session.otherUserId || this.session.user2Id,
        messageType: 1,
        content: this.inputMessage.trim()
      };

      var self = this;
      var msgContent = this.inputMessage.trim();
      this.inputMessage = "";

      this.$axios.post("/chat/send", messageDTO).then(function(res) {
        if (res.data && res.data.code === 200 && res.data.data) {
          self.messageList.push(res.data.data);
          self.$nextTick(function() {
            self.scrollToBottom();
          });
          self.$emit("message-sent");
        } else {
          self.$message.error("发送失败");
          self.inputMessage = msgContent;
        }
      }).catch(function(err) {
        console.error("发送消息失败:", err);
        self.$message.error("发送失败，请重试");
        self.inputMessage = msgContent;
      });
    },

    goToProduct: function(productId) {
      if (productId) {
        this.$router.push({
          path: "/product-detail",
          query: { productId: productId }
        });
      }
    },

    formatTime: function(time) {
      if (!time) return "";
      var date = new Date(time);
      var hours = date.getHours().toString().padStart(2, "0");
      var minutes = date.getMinutes().toString().padStart(2, "0");
      return hours + ":" + minutes;
    },

    scrollToBottom: function() {
      var container = this.$refs.messageContainer;
      if (container) {
        container.scrollTop = container.scrollHeight;
      }
    }
  }
};
</script>

<style scoped lang="scss">
.chat-window {
  display: flex;
  flex-direction: column;
  height: 100%;
  width: 100%;
  background-color: #fff;
  overflow: hidden;

  .message-container {
    flex: 1;
    overflow-y: auto;
    padding: 16px;
    background: #fafafa;

    &::-webkit-scrollbar {
      width: 5px;
    }

    &::-webkit-scrollbar-track {
      background: transparent;
    }

    &::-webkit-scrollbar-thumb {
      background: #d9d9d9;
      border-radius: 3px;
    }

    .message-item {
      display: flex;
      align-items: flex-start;
      margin-bottom: 20px;

      &.self {
        flex-direction: row-reverse;

        .message-content {
          align-items: flex-end;
        }

        .message-bubble {
          background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
          color: #fff;
          border-radius: 18px 6px 18px 18px;
          box-shadow: 0 2px 8px rgba(82, 196, 26, 0.3);
        }

        .message-time {
          text-align: right;
        }
      }

      .avatar-wrapper {
        flex-shrink: 0;

        .el-avatar {
          width: 42px;
          height: 42px;
          box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
        }
      }

      .message-content {
        display: flex;
        flex-direction: column;
        margin: 0 12px;
        max-width: 70%;

        .message-bubble {
          padding: 12px 16px;
          border-radius: 6px 18px 18px 18px;
          background-color: #fff;
          word-break: break-word;
          font-size: 14px;
          line-height: 1.6;
          box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);

          .message-image {
            max-width: 200px;
            max-height: 200px;
            border-radius: 8px;
            cursor: pointer;
            display: block;
            margin-top: 4px;
          }

          .product-card {
            display: flex;
            cursor: pointer;
            padding: 10px;
            background-color: #f5f5f5;
            border-radius: 8px;
            transition: all 0.25s;
            margin-top: 4px;

            &:hover {
              background-color: #f0f0f0;
            }

            .product-info {
              .product-name {
                font-size: 13px;
                font-weight: 500;
                color: #333;
                margin-bottom: 4px;
              }

              .product-tag {
                font-size: 11px;
                color: #999;
              }
            }
          }
        }

        .message-time {
          font-size: 11px;
          color: #999;
          margin-top: 6px;
          padding: 0 4px;
        }
      }
    }

    .empty-message {
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
      height: 100%;
      color: #999;

      i {
        font-size: 48px;
        margin-bottom: 12px;
        color: #d9d9d9;
      }

      p {
        margin: 0;
        font-size: 13px;
      }
    }
  }

  .message-input {
    background-color: #fff;
    border-top: 1px solid #e8e8e8;
    flex-shrink: 0;

    .input-area {
      display: flex;
      align-items: flex-end;
      padding: 12px 16px;
      gap: 12px;

      .el-textarea {
        flex: 1;

        :deep(.el-textarea__inner) {
          border-radius: 20px;
          border: 1px solid #e8e8e8;
          padding: 10px 16px;
          font-size: 14px;
          resize: none;
          transition: all 0.3s;
          min-height: 44px;
          max-height: 100px;

          &:focus {
            border-color: #52c41a;
            box-shadow: 0 0 0 2px rgba(82, 196, 26, 0.1);
          }
        }
      }

      .send-btn {
        padding: 12px 22px;
        border-radius: 20px;
        font-weight: 500;
        font-size: 13px;
        background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
        border: none;
        box-shadow: 0 2px 8px rgba(82, 196, 26, 0.3);

        &:hover:not(:disabled) {
          transform: translateY(-1px);
          box-shadow: 0 4px 12px rgba(82, 196, 26, 0.35);
        }

        &:disabled {
          background: #e8e8e8;
          cursor: not-allowed;
          box-shadow: none;
        }
      }
    }
  }
}
</style>
