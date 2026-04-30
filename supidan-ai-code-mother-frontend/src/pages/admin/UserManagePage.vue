<template>
  <div id="UserManage" class="user-manage-page">
    <div class="page-header">
      <div class="page-title">
        <UserOutlined />
        <h1>用户管理</h1>
      </div>
      <p class="page-desc">管理系统中的所有用户</p>
    </div>

    <!-- 搜索区域 -->
    <a-form layout="inline" :model="searchParams" @finish="doSearch" class="search-form">
      <a-form-item label="账号">
        <a-input v-model:value="searchParams.userAccount" placeholder="输入账号" class="search-input" />
      </a-form-item>
      <a-form-item label="用户名">
        <a-input v-model:value="searchParams.userName" placeholder="输入用户名" class="search-input" />
      </a-form-item>
      <a-form-item>
        <a-button type="primary" html-type="submit">
          <template #icon><SearchOutlined /></template>
          搜索
        </a-button>
      </a-form-item>
    </a-form>

    <!-- 表格 -->
    <div class="table-container">
      <a-table
        :columns="columns"
        :data-source="data"
        :pagination="pagination"
        :loading="loading"
        @change="doTableChange"
        class="data-table"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.dataIndex === 'userAvatar'">
            <div class="avatar-cell">
              <img v-if="record.userAvatar" :src="record.userAvatar" :alt="record.userName" />
              <UserOutlined v-else class="avatar-placeholder" />
            </div>
          </template>
          <template v-else-if="column.dataIndex === 'userRole'">
            <a-tag :color="record.userRole === 'admin' ? 'green' : 'blue'">
              {{ record.userRole === 'admin' ? '管理员' : '普通用户' }}
            </a-tag>
          </template>
          <template v-else-if="column.dataIndex === 'createTime'">
            <span class="time-text">{{ dayjs(record.createTime).format('YYYY-MM-DD HH:mm') }}</span>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-popconfirm
              title="确定要删除这个用户吗？"
              ok-text="确定"
              cancel-text="取消"
              @confirm="doDelete(record.id)"
            >
              <a-button danger size="small">删除</a-button>
            </a-popconfirm>
          </template>
        </template>
      </a-table>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { message } from 'ant-design-vue'
import { UserOutlined, SearchOutlined } from '@ant-design/icons-vue'
import { deleteUser, listUserVoBypage } from '@/api/yonghuguanli'
import dayjs from 'dayjs'

const columns = [
  { title: 'ID', dataIndex: 'id', width: 100 },
  { title: '账号', dataIndex: 'userAccount', width: 150 },
  { title: '用户名', dataIndex: 'userName', width: 150 },
  { title: '头像', dataIndex: 'userAvatar', width: 100 },
  { title: '简介', dataIndex: 'userProfile', ellipsis: true },
  { title: '角色', dataIndex: 'userRole', width: 100 },
  { title: '创建时间', dataIndex: 'createTime', width: 160 },
  { title: '操作', key: 'action', width: 100 },
]

const loading = ref(false)
const data = ref<API.UserVO[]>([])
const total = ref(0)

const searchParams = reactive<API.UserQueryRequest>({
  pageNum: 1,
  pageSize: 10,
  userAccount: '',
  userName: '',
})

const pagination = computed(() => ({
  current: searchParams.pageNum ?? 1,
  pageSize: searchParams.pageSize ?? 10,
  total: total.value,
  showSizeChanger: true,
  showTotal: (total: number) => `共 ${total} 条`,
}))

const fetchData = async () => {
  loading.value = true
  try {
    const res = await listUserVoBypage({ ...searchParams })
    if (res.data.data) {
      data.value = res.data.data.records ?? []
      total.value = res.data.data.totalRow ?? 0
    } else {
      message.error('获取数据失败')
    }
  } catch {
    message.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

const doTableChange = (page: any) => {
  searchParams.pageNum = page.current
  searchParams.pageSize = page.pageSize
  fetchData()
}

const doSearch = () => {
  searchParams.pageNum = 1
  fetchData()
}

const doDelete = async (id: any) => {
  if (!id) return
  const res = await deleteUser({ id })
  if (res.data.code === 0) {
    message.success('删除成功')
    fetchData()
  } else {
    message.error('删除失败')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=JetBrains+Mono:wght@400;500;600&family=Space+Grotesk:wght@400;500;600;700&display=swap');

.user-manage-page {
  padding: 32px;
  max-width: 1400px;
  margin: 0 auto;
  --font-mono: 'JetBrains Mono', monospace;
  --font-display: 'Space Grotesk', sans-serif;
  --color-bg: #09090b;
  --color-surface: rgba(255, 255, 255, 0.03);
  --color-border: rgba(255, 255, 255, 0.08);
  --color-text: #e4e4e7;
  --color-text-muted: #71717a;
  --color-accent: #f59e0b;
}

.page-header {
  margin-bottom: 32px;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 16px;
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text);
  margin: 0 0 8px;
}

.page-title :deep(.anticon) {
  font-size: 28px;
  color: var(--color-accent);
}

.page-desc {
  font-family: var(--font-display);
  font-size: 14px;
  color: var(--color-text-muted);
  margin: 0;
}

.search-form {
  margin-bottom: 24px;
}

.search-input {
  width: 160px;
}

.table-container {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: 16px;
  overflow: hidden;
}

:deep(.ant-table) {
  background: transparent !important;
}

:deep(.ant-table-thead > tr > th) {
  background: rgba(255,255,255,0.02) !important;
  border-bottom: 1px solid var(--color-border) !important;
  font-family: var(--font-mono) !important;
  font-size: 11px !important;
  font-weight: 600 !important;
  color: var(--color-text-muted) !important;
  text-transform: uppercase;
}

:deep(.ant-table-tbody > tr > td) {
  border-bottom: 1px solid var(--color-border) !important;
  padding: 16px !important;
}

:deep(.ant-table-tbody > tr:hover > td) {
  background: rgba(255,255,255,0.01) !important;
}

:deep(.ant-pagination) {
  padding: 16px !important;
  margin: 0 !important;
}

:deep(.ant-pagination-item) {
  background: var(--color-surface) !important;
  border-color: var(--color-border) !important;
}

:deep(.ant-pagination-item a) {
  color: var(--color-text) !important;
}

:deep(.ant-pagination-item-active) {
  border-color: var(--color-accent) !important;
}

.avatar-cell {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
}

.avatar-cell img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-surface);
  color: var(--color-text-muted);
  font-size: 20px;
}

.time-text {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-muted);
}
</style>
