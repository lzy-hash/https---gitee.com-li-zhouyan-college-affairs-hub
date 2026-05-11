import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getMessages, markRead, markAllRead, getUnreadCount } from '@/api/message'

export const useMessageStore = defineStore('message', () => {
  const messages = ref([])
  const unreadCount = ref(0)
  const total = ref(0)
  const loading = ref(false)
  
  // 获取消息列表
  async function fetchMessages(params = {}) {
    loading.value = true
    try {
      const res = await getMessages(params)
      messages.value = res.data.records || []
      total.value = res.data.total || 0
      unreadCount.value = res.data.unreadCount || 0
      return res.data
    } finally {
      loading.value = false
    }
  }
  
  // 获取未读数量
  async function fetchUnreadCount() {
    try {
      const res = await getUnreadCount()
      unreadCount.value = res.data.total || 0
      return res.data
    } catch (e) {
      return { total: 0 }
    }
  }
  
  // 标记已读
  async function markMessageRead(id) {
    await markRead(id)
    const msg = messages.value.find(m => m.id === id)
    if (msg && !msg.isRead) {
      msg.isRead = true
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    }
  }
  
  // 全部已读
  async function markAllMessageRead() {
    await markAllRead()
    messages.value.forEach(m => m.isRead = true)
    unreadCount.value = 0
  }
  
  return {
    messages,
    unreadCount,
    total,
    loading,
    fetchMessages,
    fetchUnreadCount,
    markMessageRead,
    markAllMessageRead
  }
})
