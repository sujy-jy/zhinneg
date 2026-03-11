<template>
  <div>
    <div style="margin-bottom: 10px" v-if="selection.length > 0">
       <el-button type="success" size="small" @click="$emit('batch-pass', selection)">批量通过({{ selection.length }})</el-button>
       <el-button type="danger" size="small" @click="$emit('batch-reject', selection)">批量驳回({{ selection.length }})</el-button>
    </div>
    <el-table 
      :data="Array.isArray(data) ? data : []" 
      v-loading="loading" 
      stripe 
      style="width: 100%" 
      :header-cell-style="{ background: '#f0f9f4', color: '#2c3e50' }"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" />
      <el-table-column prop="username" label="姓名" width="120" />
    <el-table-column prop="phoneNumber" label="手机号" width="150" />
    <el-table-column prop="applyRemark" label="申请备注" min-width="150" show-overflow-tooltip />
    <el-table-column prop="applyTime" label="申请时间" width="180">
      <template #default="{row}">
        {{ formatDate(row.applyTime) }}
      </template>
    </el-table-column>
    <el-table-column prop="statusText" label="状态" width="100">
        <template #default="{row}">
            <el-tag type="warning">待审核</el-tag>
        </template>
    </el-table-column>
    <el-table-column label="操作" min-width="200" fixed="right">
      <template #default="{row}">
        <el-button type="success" size="small" @click="$emit('audit-pass', row)">通过</el-button>
        <el-button type="danger" size="small" @click="$emit('audit-reject', row)">驳回</el-button>
      </template>
    </el-table-column>
  </el-table>
  </div>
</template>

<script>
export default {
  name: 'AuditTable',
  props: {
    data: {
      type: Array,
      default: () => []
    },
    loading: {
      type: Boolean,
      default: false
    }
  },
  emits: ['audit-pass', 'audit-reject', 'batch-pass', 'batch-reject'],
  data() {
    return {
      selection: []
    }
  },
  watch: {
    data: {
      immediate: true,
      handler(newVal) {
        // 确保 data 始终是数组
        if (!Array.isArray(newVal)) {
          console.warn('AuditTable data prop is not an array:', newVal)
        }
      }
    }
  },
  methods: {
    handleSelectionChange(val) {
      this.selection = val
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      return new Date(dateStr).toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }
  }
}
</script>
