<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getChatHistory,
  getChatSessions,
  getNotificationList,
  markNotificationRead,
  sendChatMessage,
  type ChatMessage,
  type ChatSession,
  type Notification,
} from '../../api/interaction'
import { CHAT_MESSAGE_TYPE, NOTIFICATION_READ, notificationTypeLabel } from '../../constants/interaction'
import { useAuthStore } from '../../stores/auth'
import type { EntityId } from '../../types/id'
import { sameId } from '../../utils/id'
import { useUserDisplayName } from '../../composables/useUserDisplayName'
import UserAvatar from '../../components/UserAvatar.vue'

const authStore = useAuthStore()
const { displayName, prefetch } = useUserDisplayName()
const loading = ref(false)
const notifications = ref<Notification[]>([])
const sessions = ref<ChatSession[]>([])
const activeSessionId = ref<EntityId | null>(null)
const messages = ref<ChatMessage[]>([])
const chatLoading = ref(false)
const draft = ref('')

const myUserId = computed(() => authStore.userInfo?.id)

const activeSession = computed(() =>
  sessions.value.find((item) => sameId(item.id, activeSessionId.value)),
)

const peerUserId = (session: ChatSession) => {
  if (myUserId.value == null) return session.user2Id
  return sameId(session.user1Id, myUserId.value) ? session.user2Id : session.user1Id
}

const load = async () => {
  loading.value = true
  try {
    const [noticeRes, sessionRes] = await Promise.all([getNotificationList(), getChatSessions()])
    notifications.value = noticeRes.data || []
    sessions.value = sessionRes.data || []
    await prefetch(sessions.value.flatMap((item) => [item.user1Id, item.user2Id]))
  } finally {
    loading.value = false
  }
}

const handleRead = async (id: EntityId) => {
  await markNotificationRead(id)
  ElMessage.success('已标记为已读')
  await load()
}

const openSession = async (session: ChatSession) => {
  activeSessionId.value = session.id
  chatLoading.value = true
  try {
    const res = await getChatHistory(session.id)
    messages.value = res.data || []
    await prefetch(messages.value.map((item) => item.senderId))
  } finally {
    chatLoading.value = false
  }
}

const sendMessage = async () => {
  const session = activeSession.value
  const content = draft.value.trim()
  if (!session || !content) return

  await sendChatMessage({
    sessionId: session.id,
    receiverId: peerUserId(session),
    content,
    type: CHAT_MESSAGE_TYPE.TEXT,
  })
  draft.value = ''
  ElMessage.success('消息已发送')
  await openSession(session)
  await load()
}

onMounted(load)
</script>

<template>
  <div class="page th-page" v-loading="loading">
    <div class="th-page-header">
      <h1 class="th-page-title">消息中心</h1>
      <p class="th-page-subtitle">系统通知与私信会话</p>
    </div>
    <el-card header="系统通知" class="block" shadow="hover">
      <el-empty v-if="notifications.length === 0" description="暂无通知" />
      <div v-for="item in notifications" :key="item.id" class="row">
        <div class="content">
          <p>
            <el-tag size="small" type="info">{{ notificationTypeLabel(item.type) }}</el-tag>
            {{ item.content }}
          </p>
          <span class="time">{{ item.createTime }}</span>
        </div>
        <el-button
          v-if="item.isRead === NOTIFICATION_READ.UNREAD"
          size="small"
          @click="handleRead(item.id)"
        >
          标为已读
        </el-button>
      </div>
    </el-card>

    <el-row :gutter="16">
      <el-col :span="10">
        <el-card header="私信会话" class="block" shadow="hover">
          <el-empty v-if="sessions.length === 0" description="暂无会话" />
          <div
            v-for="item in sessions"
            :key="item.id"
            class="session-item"
            :class="{ active: activeSessionId === item.id }"
            @click="openSession(item)"
          >
            <div class="session-title">
              <UserAvatar :user-id="peerUserId(item)" :size="36" />
              <span>与 {{ displayName(peerUserId(item)) }} 的会话</span>
            </div>
            <p class="session-preview">{{ item.lastMessage || '暂无消息' }}</p>
            <span class="time">{{ item.lastMessageTime || item.updateTime }}</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="14">
        <el-card header="聊天记录" class="block" shadow="hover" v-loading="chatLoading">
          <el-empty v-if="!activeSessionId" description="请选择左侧会话" />
          <template v-else>
            <div class="chat-box">
              <div
                v-for="msg in messages"
                :key="msg.id || `${msg.createTime}-${msg.content}`"
                class="msg"
                :class="{ mine: msg.senderId === myUserId }"
              >
                <div class="sender">
                  <UserAvatar :user-id="msg.senderId" :size="28" />
                  <span>{{ displayName(msg.senderId) }}</span>
                </div>
                <p>{{ msg.content }}</p>
                <span class="time">{{ msg.createTime }}</span>
              </div>
            </div>
            <div class="composer">
              <el-input
                v-model="draft"
                type="textarea"
                :rows="2"
                placeholder="输入消息..."
                @keyup.enter.ctrl="sendMessage"
              />
              <el-button type="primary" class="send-btn" @click="sendMessage">发送</el-button>
            </div>
          </template>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.page {
  max-width: 1000px;
  margin: 0 auto;
}

.block {
  margin-bottom: 16px;
}

.row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid var(--border-light);
}

.content p {
  margin: 0 0 6px;
}

.time {
  color: var(--text-muted);
  font-size: 12px;
}

.session-item {
  padding: 12px 14px;
  border-radius: var(--card-radius-sm);
  cursor: pointer;
  margin-bottom: 8px;
  border: 1px solid var(--border-light);
  transition: all var(--transition-fast);
}

.session-item:hover {
  border-color: var(--th-navy-600);
  background: rgba(26, 58, 92, 0.04);
}

.session-item.active {
  border-color: var(--th-navy-600);
  background: rgba(26, 58, 92, 0.08);
}

.session-title {
  margin: 0 0 4px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--text-primary);
}

.session-preview {
  margin: 0 0 4px;
  color: var(--text-secondary);
  font-size: 13px;
}

.chat-box {
  max-height: 360px;
  overflow-y: auto;
  margin-bottom: 12px;
}

.msg {
  margin-bottom: 12px;
  padding: 10px 14px;
  background: var(--page-bg);
  border-radius: var(--card-radius-sm);
  max-width: 85%;
}

.msg.mine {
  margin-left: auto;
  background: rgba(26, 58, 92, 0.08);
  border-left: 3px solid var(--th-gold-500);
}

.sender {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
  font-size: 12px;
  color: var(--text-muted);
}

.composer {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.send-btn {
  align-self: flex-end;
}

@media (max-width: 768px) {
  .page :deep(.el-col) {
    max-width: 100%;
    flex: 0 0 100%;
  }
}
</style>
