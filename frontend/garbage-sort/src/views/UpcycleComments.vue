<template>
  <div class="upcycle-comments">
    <div class="header">
      <el-page-header>
        <template #content>
          <span class="header-title">评论汇总</span>
        </template>
      </el-page-header>
    </div>
    <el-card>
      <el-form :inline="true" class="filters">
        <el-form-item label="项目ID">
          <el-input v-model="filters.projectId" placeholder="可选" />
        </el-form-item>
        <el-form-item label="关键字">
          <el-input v-model="filters.q" placeholder="按内容搜索" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="load">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="items" stripe style="width: 100%">
        <el-table-column prop="projectTitle" label="项目" min-width="220">
          <template #default="scope">{{ scope.row.projectTitle }} <el-tag size="small" type="info">{{ scope.row.projectCategory }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="content" label="评论内容" min-width="300" />
        <el-table-column prop="createdAt" label="时间" width="180" />
      </el-table>
      <div class="pager">
        <el-pagination background layout="prev, pager, next" :page-size="page.size" :total="page.total" :current-page="page.index + 1" @current-change="changePage" />
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { upcycleAPI } from '@/api/garbage'
export default {
  name: 'UpcycleComments',
  setup() {
    const filters = reactive({ projectId: '', q: '' })
    const items = ref([])
    const page = reactive({ index: 0, size: 10, total: 0 })
    const load = () => {
      const params = { page: page.index, size: page.size }
      if (filters.projectId) params.projectId = Number(filters.projectId)
      if (filters.q) params.q = filters.q
      upcycleAPI.commentsAll(params).then(res => {
        const data = res.data || res
        items.value = Array.isArray(data.content) ? data.content : []
        page.total = data.totalElements || 0
      })
    }
    const reset = () => { filters.projectId=''; filters.q=''; page.index=0; load() }
    const changePage = (p) => { page.index = p - 1; load() }
    onMounted(load)
    return { filters, items, page, load, reset, changePage }
  }
}
</script>

<style scoped>
.upcycle-comments { padding: 20px; }
.filters { margin-bottom: 12px; }
.pager { display: flex; justify-content: center; margin-top: 12px; }
.header-title { font-size: 20px; font-weight: bold; }
</style>