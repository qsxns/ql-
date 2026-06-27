<template>
  <el-card header="消息通知">
    <div v-if="!notifications.length" class="empty">暂无通知</div>
    <el-timeline v-else>
      <el-timeline-item
        v-for="n in notifications" :key="n.id"
        :timestamp="formatTime(n.createdAt)"
        :type="n.isRead ? 'info' : 'primary'"
        :hollow="!!n.isRead"
      >
        <el-card :class="['msg-card', { unread: !n.isRead }]">
          <strong>{{ n.title }}</strong>
          <p>{{ n.content }}</p>
          <el-button v-if="!n.isRead" size="small" type="primary" text @click="doRead(n.id)">标为已读</el-button>
          <el-tag v-else size="small" type="info">已读</el-tag>
        </el-card>
      </el-timeline-item>
    </el-timeline>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getNotifications, markAsRead } from '../api'

const user = JSON.parse(localStorage.getItem('user') || '{}')
const userId = user.id || useRoute().params.userId || 1
const notifications = ref([])

const load = async () => {
  try {
    const res = await getNotifications(userId)
    notifications.value = res.data.data || []
  } catch (_) {}
}
const doRead = async (id) => {
  try { await markAsRead(id); load() } catch (_) {}
}
const formatTime = (t) => t ? new Date(t).toLocaleString() : ''

onMounted(load)
</script>

<style scoped>
.msg-card { margin-bottom: 4px; }
.msg-card.unread { border-left: 3px solid #409eff; }
.msg-card p { color: #666; font-size: 14px; margin: 6px 0; }
.empty { text-align:center; color:#999; padding:60px 0; }
</style>
