<template>
  <div class="page-container">
    <el-page-header content="地址簿" @back="$router.push('/sender')" />

    <el-card class="main-card">
      <div class="toolbar">
        <el-button type="primary" @click="openCreate">新增地址</el-button>
        <span class="tip">首个地址会自动设为默认；默认地址在地址簿中置顶</span>
      </div>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="contactName" label="联系人" width="120" />
        <el-table-column prop="contactPhone" label="联系电话" width="140" />
        <el-table-column prop="detailAddress" label="详细地址" min-width="240" show-overflow-tooltip />
        <el-table-column label="经纬度" width="180">
          <template #default="{ row }">
            {{ row.longitude }}, {{ row.latitude }}
          </template>
        </el-table-column>
        <el-table-column label="默认" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isDefault === 1" type="success">默认</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="primary" :disabled="row.isDefault === 1" @click="handleSetDefault(row)">
              设为默认
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="还没有地址，点击「新增地址」添加" />
        </template>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑地址' : '新增地址'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="form.contactName" maxlength="50" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" maxlength="11" />
        </el-form-item>
        <el-form-item label="详细地址" prop="detailAddress">
          <el-input v-model="form.detailAddress" type="textarea" :rows="2" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="经度" prop="longitude">
          <el-input-number v-model="form.longitude" :precision="6" :step="0.0001" :min="-180" :max="180" />
        </el-form-item>
        <el-form-item label="纬度" prop="latitude">
          <el-input-number v-model="form.latitude" :precision="6" :step="0.0001" :min="-90" :max="90" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createAddress,
  deleteAddress,
  listAddresses,
  setDefaultAddress,
  updateAddress
} from '@/api/address'

const list = ref([])
const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const formRef = ref()

const emptyForm = () => ({
  id: null,
  contactName: '',
  contactPhone: '',
  detailAddress: '',
  longitude: null,
  latitude: null,
  isDefault: 0
})

const form = reactive(emptyForm())

const rules = {
  contactName: [{ required: true, message: '请输入联系人姓名', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '联系电话格式不正确', trigger: 'blur' }
  ],
  detailAddress: [{ required: true, message: '请输入详细地址', trigger: 'blur' }],
  longitude: [{ required: true, message: '请输入经度', trigger: 'change' }],
  latitude: [{ required: true, message: '请输入纬度', trigger: 'change' }]
}

async function loadList() {
  loading.value = true
  try {
    const res = await listAddresses()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

function resetForm(row) {
  Object.assign(form, emptyForm(), row ? {
    id: row.id,
    contactName: row.contactName,
    contactPhone: row.contactPhone,
    detailAddress: row.detailAddress,
    longitude: Number(row.longitude),
    latitude: Number(row.latitude),
    isDefault: row.isDefault
  } : {})
}

function openCreate() {
  resetForm(null)
  dialogVisible.value = true
}

function openEdit(row) {
  resetForm(row)
  dialogVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      contactName: form.contactName,
      contactPhone: form.contactPhone,
      detailAddress: form.detailAddress,
      longitude: form.longitude,
      latitude: form.latitude,
      isDefault: form.isDefault
    }
    if (form.id) {
      await updateAddress(form.id, payload)
      ElMessage.success('地址已更新')
    } else {
      await createAddress(payload)
      ElMessage.success('地址已添加')
    }
    dialogVisible.value = false
    await loadList()
  } finally {
    submitting.value = false
  }
}

async function handleSetDefault(row) {
  await setDefaultAddress(row.id)
  ElMessage.success('已设为默认地址')
  await loadList()
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除「${row.detailAddress}」吗？`, '提示', { type: 'warning' })
  await deleteAddress(row.id)
  ElMessage.success('已删除')
  await loadList()
}

onMounted(loadList)
</script>

<style scoped>
.main-card {
  margin-top: 16px;
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.tip {
  color: #909399;
  font-size: 12px;
}
</style>
