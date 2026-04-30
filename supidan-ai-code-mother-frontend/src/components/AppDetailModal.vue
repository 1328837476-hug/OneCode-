<template>
  <a-modal
    v-model:open="visible"
    title="应用详情"
    :footer="null"
    centered
    width="480px"
    @cancel="handleClose"
  >
    <div class="app-detail-content" v-if="app">
      <!-- 应用基础信息 -->
      <div class="detail-section">
        <h4 class="section-title">应用基础信息</h4>
        <div class="info-row">
          <span class="info-label">创建者：</span>
          <div class="creator-info">
            <img v-if="app.user?.userAvatar" :src="app.user.userAvatar" class="creator-avatar" />
            <UserOutlined v-else class="creator-avatar-placeholder" />
            <span>{{ app.user?.userName || '未知用户' }}</span>
          </div>
        </div>
        <div class="info-row">
          <span class="info-label">创建时间：</span>
          <span>{{ app.createTime ? dayjs(app.createTime).format('YYYY-MM-DD HH:mm') : '-' }}</span>
        </div>
      </div>

      <!-- 操作栏（仅本人或管理员可见） -->
      <div class="detail-section" v-if="showActions">
        <h4 class="section-title">操作</h4>
        <div class="action-buttons">
          <a-button type="primary" @click="handleEdit">
            <template #icon><EditOutlined /></template>
            修改
          </a-button>
          <a-popconfirm
            title="确定要删除这个应用吗？"
            ok-text="确定"
            cancel-text="取消"
            @confirm="handleDelete"
          >
            <a-button danger :loading="loading">
              <template #icon><DeleteOutlined /></template>
              删除
            </a-button>
          </a-popconfirm>
        </div>
      </div>
    </div>
  </a-modal>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { UserOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons-vue'
import { deleteUsingDelete } from '@/api/yingyongguanli'
import { userLoginUserStore } from '@/stores/loginUser'
import dayjs from 'dayjs'

interface Props {
    app: API.AppVO | null
    canOperate: boolean
}

const props = defineProps<Props>()

const emit = defineEmits<{
  (e: 'update:open', value: boolean): void
  (e: 'deleted'): void
}>()

const router = useRouter()
const loginUserStore = userLoginUserStore()
const loading = ref(false)

const visible = computed({
  get: () => props.app !== null,
  set: (val) => {
    if (!val) {
      emit('update:open', false)
    }
  }
})

const showActions = computed(() => props.canOperate)

const handleClose = () => {
  emit('update:open', false)
}

const handleEdit = () => {
  if (!props.app?.id) return
  router.push(`/app/edit/${props.app.id}`)
}

const handleDelete = async () => {
  if (!props.app?.id) return
  loading.value = true
  try {
    const res = await deleteUsingDelete({ id: props.app.id })
    if (res.data.code === 0) {
      message.success('删除成功')
      emit('deleted')
      handleClose()
    } else {
      message.error(res.data.message || '删除失败')
    }
  } catch {
    message.error('删除失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.app-detail-content {
  padding: 8px 0;
}

.detail-section {
  margin-bottom: 24px;
}

.detail-section:last-child {
  margin-bottom: 0;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text);
  margin: 0 0 16px 0;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--color-border);
}

.info-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.info-row:last-child {
  margin-bottom: 0;
}

.info-label {
  color: var(--color-text-muted);
  font-size: 14px;
  flex-shrink: 0;
}

.creator-info {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--color-text);
  font-size: 14px;
}

.creator-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  object-fit: cover;
}

.creator-avatar-placeholder {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: var(--color-surface);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-text-muted);
}

.action-buttons {
  display: flex;
  gap: 12px;
}
</style>
