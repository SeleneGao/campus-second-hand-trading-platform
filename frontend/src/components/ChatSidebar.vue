<template>
  <div class="chat-sidebar">
    <div class="sidebar-toggle" @click="toggleSidebar">
      <div class="toggle-icon">
        <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99" class="badge">
          <i class="el-icon-chat-line-round"></i>
        </el-badge>
      </div>
      <span class="toggle-text">消息</span>
    </div>

    <div v-if="sidebarVisible" class="sidebar-panel">
      <div class="panel-header">
        <h3>消息列表</h3>
        <button class="close-btn" @click="sidebarVisible = false">
          <i class="el-icon-close"></i>
        </button>
      </div>

      <div class="search-box">
        <i class="el-icon-search"></i>
        <input type="text" v-model="searchKeyword" placeholder="搜索会话..." />
      </div>

      <div class="session-list">
        <div
          v-for="session in filteredSessions"
          :key="session.id"
          class="session-item"
          :class="{ active: currentSessionId === session.id, unread: session.unreadCount > 0 }"
          @click="selectSession(session)"
        >
          <div class="avatar-container">
            <el-avatar :src="session.otherUserAvatar || '/logo.png'" size="large">
              <span class="avatar-text">{{ (session.otherUserName && session.otherUserName.charAt(0)) || '?' }}</span>
            </el-avatar>
            <span v-if="session.unreadCount > 0" class="unread-badge">{{ session.unreadCount }}</span>
          </div>
          <div class="session-info">
            <div class="session-name">{{ session.otherUserName || '未知用户' }}</div>
            <div class="session-preview">
              <span class="preview-text">{{ session.lastMessage || '暂无消息' }}</span>
              <span class="preview-time">{{ formatTime(session.lastMessageTime) }}</span>
            </div>
          </div>
        </div>

        <div v-if="filteredSessions.length === 0" class="empty-state">
          <div class="empty-icon">
            <i class="el-icon-message"></i>
          </div>
          <p>暂无消息会话</p>
          <el-button type="primary" size="small" @click="sidebarVisible = false">
            去逛逛
          </el-button>
        </div>
      </div>
    </div>

    <transition name="chat-slide">
      <div v-if="chatWindowVisible" class="chat-panel">
        <div class="chat-panel-header">
          <span class="chat-panel-title">{{ otherUserName }}</span>
          <button class="chat-panel-close" @click="closeChatWindow">
            <i class="el-icon-close"></i>
          </button>
        </div>
        <div class="chat-panel-body">
          <ChatWindow
            v-if="currentSession"
            :session="currentSession"
            :userInfo="userInfo"
            @close="closeChatWindow"
            @message-sent="handleMessageSent"
          />
        </div>
      </div>
    </transition>
  </div>
</template>

<script>
import { getToken, getUserInfo } from "@/utils/storage";
import ChatWindow from "./ChatWindow.vue";

export default {
  name: "ChatSidebar",
  components: {
    ChatWindow
  },
  data() {
    return {
      sidebarVisible: false,
      chatWindowVisible: false,
      sessionList: [],
      currentSessionId: null,
      currentSession: null,
      searchKeyword: "",
      userInfo: {},
      unreadCount: 0
    };
  },
  computed: {
    filteredSessions() {
      if (!this.searchKeyword.trim()) {
        return this.sessionList;
      }
      var keyword = this.searchKeyword.toLowerCase();
      return this.sessionList.filter(function(session) {
        return (session.otherUserName && session.otherUserName.toLowerCase().includes(keyword)) ||
               (session.lastMessage && session.lastMessage.toLowerCase().includes(keyword));
      });
    },
    otherUserName() {
      if (this.currentSession && this.currentSession.otherUserName) {
        return this.currentSession.otherUserName;
      }
      return '聊天';
    }
  },
  created() {
    this.loadUserInfo();
    this.fetchSessionList();
    this.fetchUnreadCount();
  },
  mounted() {
    this.setupWebSocket();
  },
  methods: {
    loadUserInfo() {
      this.userInfo = getUserInfo() || {};
    },

    toggleSidebar() {
      this.sidebarVisible = !this.sidebarVisible;
      if (this.sidebarVisible) {
        this.fetchSessionList();
      }
    },

    closeChatWindow() {
      this.chatWindowVisible = false;
    },

    fetchSessionList() {
      if (!getToken()) return;

      var self = this;
      this.$axios.post("/chat/sessions", {
        current: 1,
        size: 20
      }).then(function(res) {
        if (res.data && res.data.code === 200) {
          self.sessionList = res.data.data || [];
        }
      }).catch(function(err) {
        console.error("获取会话列表失败:", err);
      });
    },

    fetchUnreadCount() {
      if (!getToken()) return;
      var self = this;
      this.$axios.get("/chat/unread").then(function(res) {
        if (res.data && res.data.code === 200) {
          self.unreadCount = res.data.data || 0;
        }
      }).catch(function(err) {
        console.error("获取未读消息数失败:", err);
      });
    },

    selectSession(session) {
      this.currentSessionId = session.id;
      this.currentSession = session;
      this.sidebarVisible = false;
      this.chatWindowVisible = true;
      this.markSessionAsRead(session.id);
    },

    markSessionAsRead(sessionId) {
      var self = this;
      this.$axios.post("/chat/read/" + sessionId).then(function() {
        self.fetchUnreadCount();
        self.fetchSessionList();
      }).catch(function(err) {
        console.error("标记已读失败:", err);
      });
    },

    openChatWithUser(otherUserId, productId) {
      if (!otherUserId) {
        this.$message.warning("请选择正确的用户");
        return;
      }

      if (!getToken()) {
        this.$message.warning("请先登录");
        return;
      }

      var self = this;
      this.$axios.get("/chat/session", {
        params: { otherUserId: otherUserId, productId: productId }
      }).then(function(res) {
        if (res.data && res.data.code === 200 && res.data.data) {
          var session = res.data.data;
          self.currentSessionId = session.id;
          self.currentSession = session;
          self.chatWindowVisible = true;
          self.fetchSessionList();
        } else {
          self.$message.warning((res.data && res.data.msg) || "获取会话失败");
        }
      }).catch(function(err) {
        console.error("创建会话失败:", err);
        self.$message.error("连接失败，请稍后重试");
      });
    },

    handleMessageSent() {
      this.fetchSessionList();
      this.fetchUnreadCount();
    },

    formatTime(time) {
      if (!time) return "";
      var date = new Date(time);
      var now = new Date();
      var diff = now.getTime() - date.getTime();
      var days = Math.floor(diff / (1000 * 60 * 60 * 24));

      if (days === 0) {
        return date.toLocaleTimeString("zh-CN", { hour: "2-digit", minute: "2-digit" });
      } else if (days === 1) {
        return "昨天";
      } else if (days < 7) {
        return days + "天前";
      } else {
        return date.toLocaleDateString("zh-CN");
      }
    },

    setupWebSocket() {
      var token = getToken();
      if (!token) return;

      var wsProtocol = window.location.protocol === "https:" ? "wss:" : "ws:";
      var wsUrl = wsProtocol + "//localhost:21090/ws/chat?token=" + token;
      var self = this;

      try {
        this.websocket = new WebSocket(wsUrl);

        this.websocket.onopen = function() {
          console.log("WebSocket连接已建立");
        };

        this.websocket.onmessage = function(event) {
          try {
            JSON.parse(event.data);
            self.fetchSessionList();
            self.fetchUnreadCount();
          } catch (err) {
            console.error("解析消息失败:", err);
          }
        };

        this.websocket.onerror = function(error) {
          console.error("WebSocket错误:", error);
        };

        this.websocket.onclose = function() {
          console.log("WebSocket连接已关闭");
        };
      } catch (err) {
        console.error("WebSocket初始化失败:", err);
      }
    }
  }
};
</script>

<style scoped lang="scss">
.chat-sidebar {
  position: fixed;
  right: 24px;
  bottom: 60px;
  z-index: 1000;

  .sidebar-toggle {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 14px 20px;
    background: linear-gradient(135deg, #52c41a 0%, #73d13d 50%, #95de64 100%);
    border-radius: 40px;
    box-shadow: 0 4px 16px rgba(82, 196, 26, 0.4);
    cursor: pointer;
    transition: all 0.3s ease;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 6px 20px rgba(82, 196, 26, 0.45);
    }

    .toggle-icon {
      position: relative;

      i {
        font-size: 22px;
        color: #fff;
      }
    }

    .toggle-text {
      font-size: 15px;
      font-weight: 500;
      color: #fff;
      white-space: nowrap;
    }
  }

  .sidebar-panel {
    position: absolute;
    right: 0;
    bottom: 72px;
    width: 360px;
    background: #fff;
    border-radius: 14px;
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
    overflow: hidden;
    border: 1px solid #e8e8e8;
    animation: slideUp 0.3s ease;
  }

  @keyframes slideUp {
    from {
      opacity: 0;
      transform: translateY(16px);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }

  .panel-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px 20px;
    background: linear-gradient(135deg, #52c41a 0%, #73d13d 50%, #95de64 100%);
    color: #fff;

    h3 {
      margin: 0;
      font-size: 16px;
      font-weight: 600;
    }

    .close-btn {
      background: rgba(255, 255, 255, 0.12);
      border: none;
      color: rgba(255, 255, 255, 0.9);
      cursor: pointer;
      padding: 6px;
      border-radius: 50%;
      transition: all 0.25s;

      &:hover {
        background-color: rgba(255, 255, 255, 0.25);
        color: #fff;
        transform: scale(1.08);
      }

      i {
        font-size: 16px;
      }
    }
  }

  .search-box {
    display: flex;
    align-items: center;
    padding: 12px 16px;
    background-color: #fafafa;
    border-bottom: 1px solid #f0f0f0;

    i {
      font-size: 14px;
      color: #999;
      margin-right: 10px;
    }

    input {
      flex: 1;
      border: none;
      background: transparent;
      outline: none;
      font-size: 14px;
      color: #333;

      &::placeholder {
        color: #999;
      }
    }
  }

  .session-list {
    max-height: 400px;
    overflow-y: auto;

    &::-webkit-scrollbar {
      width: 5px;
    }

    &::-webkit-scrollbar-track {
      background: transparent;
    }

    &::-webkit-scrollbar-thumb {
      background: #d9d9d9;
      border-radius: 3px;

      &:hover {
        background: #bfbfbf;
      }
    }

    .session-item {
      display: flex;
      align-items: center;
      padding: 14px 16px;
      cursor: pointer;
      transition: all 0.25s;
      border-bottom: 1px solid #f5f5f5;
      position: relative;

      &:hover {
        background-color: #fafafa;
      }

      &.active {
        background-color: #f6ffed;
        border-left: 3px solid #52c41a;
      }

      &.unread {
        background-color: #fff9f0;

        .session-name {
          font-weight: 600;
        }

        .preview-text {
          color: #333;
        }
      }

      .avatar-container {
        position: relative;
        flex-shrink: 0;

        .el-avatar {
          width: 48px;
          height: 48px;
          background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
          box-shadow: 0 1px 4px rgba(82, 196, 26, 0.2);

          .avatar-text {
            color: #fff;
            font-size: 18px;
            font-weight: 500;
          }
        }

        .unread-badge {
          position: absolute;
          top: -2px;
          right: -8px;
          min-width: 18px;
          height: 18px;
          line-height: 18px;
          font-size: 10px;
          font-weight: 600;
          color: #fff;
          background-color: #ef4444;
          border-radius: 9px;
          padding: 0 5px;
          box-shadow: 0 2px 6px rgba(239, 68, 68, 0.4);
        }
      }

      .session-info {
        flex: 1;
        margin-left: 14px;
        overflow: hidden;

        .session-name {
          font-size: 15px;
          font-weight: 500;
          color: #333;
          margin-bottom: 4px;
        }

        .session-preview {
          display: flex;
          justify-content: space-between;
          align-items: center;

          .preview-text {
            font-size: 13px;
            color: #999;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            max-width: 200px;
          }

          .preview-time {
            font-size: 11px;
            color: #bbb;
            margin-left: 10px;
            flex-shrink: 0;
          }
        }
      }
    }

    .empty-state {
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
      padding: 40px 20px;
      color: #999;

      .empty-icon {
        width: 64px;
        height: 64px;
        background: linear-gradient(135deg, #f0f0f0 0%, #e8e8e8 100%);
        border-radius: 50%;
        display: flex;
        justify-content: center;
        align-items: center;
        margin-bottom: 16px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

        i {
          font-size: 28px;
          color: #bbb;
        }
      }

      p {
        margin: 0;
        font-size: 14px;
        margin-bottom: 20px;
      }
    }
  }
}

.chat-panel {
  position: fixed;
  right: 24px;
  bottom: 80px;
  width: 420px;
  height: 600px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  border: 1px solid #e8e8e8;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  z-index: 1001;

  .chat-panel-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 14px 20px;
    background: linear-gradient(135deg, #52c41a 0%, #73d13d 50%, #95de64 100%);
    color: #fff;
    flex-shrink: 0;

    .chat-panel-title {
      font-size: 16px;
      font-weight: 600;
    }

    .chat-panel-close {
      background: rgba(255, 255, 255, 0.12);
      border: none;
      color: #fff;
      cursor: pointer;
      padding: 6px 10px;
      border-radius: 50%;
      transition: all 0.25s;
      font-size: 16px;

      &:hover {
        background-color: rgba(255, 255, 255, 0.25);
        transform: scale(1.08);
      }
    }
  }

  .chat-panel-body {
    flex: 1;
    overflow: hidden;
  }
}

.chat-slide-enter-active {
  animation: chatSlideIn 0.3s ease;
}

.chat-slide-leave-active {
  animation: chatSlideOut 0.25s ease;
}

@keyframes chatSlideIn {
  from {
    opacity: 0;
    transform: translateX(60px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes chatSlideOut {
  from {
    opacity: 1;
    transform: translateX(0);
  }
  to {
    opacity: 0;
    transform: translateX(60px);
  }
}
</style>
