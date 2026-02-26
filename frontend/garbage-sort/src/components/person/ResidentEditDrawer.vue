<template>
  <el-drawer
    v-model="visible"
    title="编辑住户信息"
    direction="rtl"
    size="500px"
    @close="handleClose"
  >
    <el-form :model="form" ref="formRef" label-width="100px" :rules="rules">
      <el-form-item label="姓名" prop="username">
        <el-input v-model="form.username" disabled placeholder="用户名不可修改" />
      </el-form-item>
      <el-form-item label="手机号" prop="phoneNumber">
        <el-input v-model="form.phoneNumber" />
      </el-form-item>
      <el-form-item label="紧急联系人" prop="emergencyContact">
        <el-input v-model="form.emergencyContact" />
      </el-form-item>
      <el-form-item label="紧急电话" prop="emergencyPhone">
        <el-input v-model="form.emergencyPhone" />
      </el-form-item>
      <el-form-item label="房间信息">
        <el-input v-model="form.roomInfo" disabled />
      </el-form-item>
      <el-form-item label="标签" prop="tags">
        <el-input v-model="form.tags" placeholder="多个标签用逗号分隔" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div style="flex: auto">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="save" :loading="loading">保存</el-button>
      </div>
    </template>
  </el-drawer>
</template>

<script>
import { reactive, watch, ref } from 'vue'

export default {
  name: 'ResidentEditDrawer',
  props: {
    modelValue: {
      type: Boolean,
      default: false
    },
    resident: {
      type: Object,
      default: () => ({})
    },
    loading: {
      type: Boolean,
      default: false
    }
  },
  emits: ['update:modelValue', 'save'],
  setup(props, { emit }) {
    const visible = ref(false)
    const form = reactive({
      id: '',
      username: '',
      phoneNumber: '',
      emergencyContact: '',
      emergencyPhone: '',
      roomInfo: '',
      tags: ''
    })
    
    const rules = {
      phoneNumber: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
    }

    watch(() => props.modelValue, (val) => {
      visible.value = val
      if (val && props.resident) {
        Object.assign(form, props.resident)
      }
    })
    
    watch(visible, (val) => {
      emit('update:modelValue', val)
    })

    const handleClose = () => {
      visible.value = false
    }

    const save = () => {
      emit('save', { ...form })
    }

    return {
      visible,
      form,
      rules,
      handleClose,
      save
    }
  }
}
</script>
