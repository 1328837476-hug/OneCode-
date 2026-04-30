<template>
  <div class="app-manage-page">
    <div class="page-header">
      <div class="page-title">
        <AppstoreOutlined />
        <h1>应用管理</h1>
      </div>
      <p class="page-desc">管理系统中的所有应用</p>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <div class="search-wrapper">
        <SearchOutlined class="search-icon" />
        <a-input
          v-model:value="searchParams.appName"
          placeholder="按应用名称搜索..."
          class="search-input"
          @pressEnter="doSearch"
        />
      </div>
      <a-button type="primary" @click="doSearch" class="search-btn">
        <template #icon><SearchOutlined /></template>
        搜索
      </a-button>
    </div>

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
          <template v-if="column.key === 'cover'">
            <div class="cover-cell">
              <img v-if="record.cover" :src="record.cover" :alt="record.appName" />
              <div v-else class="cover-placeholder">
                <CodeOutlined />
              </div>
            </div>
          </template>
          <template v-else-if="column.key === 'codeGenType'">
            <a-tag :class="['type-tag', record.codeGenType?.toLowerCase()]">
              {{ record.codeGenType === 'HTML' ? 'HTML' : '多文件' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'priority'">
            <a-tag :class="['priority-tag', { featured: record.priority === 99 }]">
              {{ record.priority === 99 ? '★ 精选' : record.priority }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'user'">
            <span class="user-name">{{ record.user?.userName || '未知' }}</span>
          </template>
          <template v-else-if="column.key === 'createTime'">
            <span class="time-text">{{ dayjs(record.createTime).format('YYYY-MM-DD HH:mm') }}</span>
          </template>
          <template v-else-if="column.key === 'action'">
            <div class="action-buttons">
              <a-button type="text" size="small" @click="doEdit(record.id)" class="action-btn edit">
                <EditOutlined /> 编辑
              </a-button>
              <a-popconfirm
                title="确定要删除这个应用吗？"
                ok-text="确定"
                cancel-text="取消"
                @confirm="doDelete(record.id)"
              >
                <a-button type="text" size="small" class="action-btn delete">
                  <DeleteOutlined /> 删除
                </a-button>
              </a-popconfirm>
              <a-button
                type="text"
                size="small"
                @click="doSetFeatured(record)"
                :class="['action-btn', record.priority === 99 ? 'unfeature' : 'feature']"
              >
                <StarOutlined :theme="record.priority === 99 ? 'filled' : 'outlined'" />
                {{ record.priority === 99 ? '取消精选' : '设为精选' }}
              </a-button>
            </div>
          </template>
        </template>
      </a-table>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  AppstoreOutlined,
  SearchOutlined,
  EditOutlined,
  DeleteOutlined,
  StarOutlined,
  CodeOutlined,
} from '@ant-design/icons-vue'
import { deleteAppByAdmin, getAppVoPageByAdmin, updateAppByAdmin } from '@/api/yingyongguanli'
import dayjs from 'dayjs'

const router = useRouter()

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 120 },
  { title: '封面', key: 'cover', width: 100 },
  { title: '应用名称', dataIndex: 'appName', key: 'appName' },
  { title: '类型', key: 'codeGenType', width: 100 },
  { title: '优先级', key: 'priority', width: 100 },
  { title: '创建者', key: 'user', width: 140 },
  { title: '创建时间', key: 'createTime', width: 160 },
  { title: '操作', key: 'action', width: 260 },
]

const loading = ref(false)
const data = ref<API.AppVO[]>([])
const total = ref(0)

const searchParams = reactive({
  pageNum: 1,
  pageSize: 10,
  appName: '',
})

const pagination = computed(() => ({
  current: searchParams.pageNum,
  pageSize: searchParams.pageSize,
  total: total.value,
  showSizeChanger: true,
  showTotal: (total: number) => `共 ${total} 条`,
}))

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAppVoPageByAdmin({ ...searchParams })
    if (res.data.data) {
      data.value = res.data.data.records ?? []
      total.value = res.data.data.totalRow ?? 0
    } else {
      message.error(res.data.message || 'Failed to load')
    }
  } catch {
    message.error('Failed to load data')
  } finally {
    loading.value = false
  }
}

const doTableChange = (page: { current: number, pageSize: number }) => {
  searchParams.pageNum = page.current
  searchParams.pageSize = page.pageSize
  fetchData()
}

const doSearch = () => {
  searchParams.pageNum = 1
  fetchData()
}

const doEdit = (id: any) => {
  router.push(`/app/edit/${id}`)
}

const doDelete = async (id: any) => {
  if (!id) return
  const res = await deleteAppByAdmin({ id })
  if (res.data.code === 0) {
    message.success('删除成功')
    fetchData()
  } else {
    message.error('删除失败')
  }
}

const doSetFeatured = async (record: API.AppVO) => {
  const newPriority = record.priority === 99 ? 0 : 99
  const res = await updateAppByAdmin({
    id: record.id,
    appName: record.appName,
    cover: record.cover,
    priority: newPriority,
  })
  if (res.data.code === 0) {
    message.success(newPriority === 99 ? '已设为精选' : '已取消精选')
    fetchData()
  } else {
    message.error('操作失败')
  }
}

onMounted(() => { fetchData() })
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=JetBrains+Mono:wght@400;500;600&family=Space+Grotesk:wght@400;500;600;700&display=swap');

.app-manage-page {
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
  --color-accent-2: #10b981;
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

/* 搜索区域 */
.search-section {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
}

.search-wrapper {
  flex: 1;
  position: relative;
  max-width: 400px;
}

.search-icon {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--color-text-muted);
  z-index: 1;
}

.search-input {
  width: 100%;
  padding-left: 42px !important;
  background: var(--color-surface) !important;
  border: 1px solid var(--color-border) !important;
  border-radius: 10px !important;
  font-family: var(--font-display) !important;
  color: var(--color-text) !important;
}

.search-input::placeholder {
  color: var(--color-text-muted) !important;
}

.search-btn {
  background: var(--color-accent) !important;
  border: none !important;
  border-radius: 10px !important;
  font-family: var(--font-display) !important;
  font-weight: 600 !important;
}

/* 表格 */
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
  letter-spacing: 0.05em;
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

/* 单元格样式 */
.cover-cell {
  width: 60px;
  height: 40px;
  border-radius: 6px;
  overflow: hidden;
}

.cover-cell img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  background: rgba(255,255,255,0.05);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-text-muted);
}

.type-tag {
  font-family: var(--font-mono);
  font-size: 11px;
  font-weight: 600;
  border: none;
  border-radius: 6px;
  padding: 4px 10px;
}

.type-tag.html {
  background: rgba(59, 130, 246, 0.15);
  color: #60a5fa;
}

.type-tag.multi_file, .type-tag.multi {
  background: rgba(16, 185, 129, 0.15);
  color: #34d399;
}

.priority-tag {
  font-family: var(--font-mono);
  font-size: 11px;
  font-weight: 600;
  border: none;
  border-radius: 6px;
  padding: 4px 10px;
  background: rgba(255,255,255,0.05);
  color: var(--color-text-muted);
}

.priority-tag.featured {
  background: rgba(245, 158, 11, 0.15);
  color: var(--color-accent);
}

.user-name {
  font-family: var(--font-display);
  font-size: 13px;
  color: var(--color-text);
}

.time-text {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-text-muted);
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 4px;
}

.action-btn {
  font-family: var(--font-display) !important;
  font-size: 12px !important;
  border-radius: 6px !important;
  transition: all 0.2s ease !important;
}

.action-btn.edit {
  color: var(--color-text) !important;
}

.action-btn.edit:hover {
  background: rgba(255,255,255,0.05) !important;
  color: var(--color-text) !important;
}

.action-btn.delete {
  color: #ef4444 !important;
}

.action-btn.delete:hover {
  background: rgba(239, 68, 68, 0.1) !important;
}

.action-btn.feature,
.action-btn.unfeature {
  color: var(--color-accent) !important;
}

.action-btn.feature:hover,
.action-btn.unfeature:hover {
  background: rgba(245, 158, 11, 0.1) !important;
}
</style>
