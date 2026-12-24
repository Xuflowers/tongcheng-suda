<template>
  <AppLayout title="地址簿" subtitle="维护常用取件与收件地址，下单时一键带入">
    <div class="page-stack">
      <section class="panel">
        <div class="panel-head">
          <div>
            <p class="panel-title">
              常用地址
              <small>{{ list.length }} 条</small>
            </p>
            <p class="panel-sub">首个地址自动设为默认；默认地址在列表中置顶</p>
          </div>
          <el-button type="primary" :icon="Plus" @click="openCreate">新增地址</el-button>
        </div>

        <div class="panel-body" v-loading="loading">
          <div v-if="sortedList.length" class="address-grid">
            <article
              v-for="item in sortedList"
              :key="item.id"
              class="address-card"
              :class="{ 'is-default': item.isDefault === 1 }"
            >
              <div class="address-top">
                <span class="avatar" :class="{ green: item.isDefault === 1 }">
                  {{ (item.contactName || '?').slice(0, 1) }}
                </span>
                <div class="address-person">
                  <b>{{ item.contactName }}</b>
                  <span>{{ item.contactPhone }}</span>
                </div>
                <span v-if="item.isDefault === 1" class="chip brand">默认</span>
              </div>

              <p class="address-detail">{{ item.detailAddress }}</p>

              <p class="address-meta">
                <el-icon><Location /></el-icon>
                {{ coord(item.longitude) }}, {{ coord(item.latitude) }}
              </p>

              <div class="address-actions">
                <el-button link type="primary" @click="openEdit(item)">编辑</el-button>
                <el-button
                  link
                  type="primary"
                  :disabled="item.isDefault === 1"
                  @click="handleSetDefault(item)"
                >
                  设为默认
                </el-button>
                <el-button link type="danger" @click="handleDelete(item)">删除</el-button>
              </div>
            </article>
          </div>

          <div v-else-if="!loading" class="empty-box">
            <span class="empty-icon"><el-icon><Location /></el-icon></span>
            <b>还没有保存地址</b>
            <p>新增取件与收件地址后，下单时可直接带入联系人、电话与经纬度</p>
          </div>
        </div>
      </section>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑地址' : '新增地址'" width="520px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="form.contactName" maxlength="50" placeholder="取件 / 收件联系人" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" maxlength="11" placeholder="11 位手机号" />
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
  </AppLayout>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Location, Plus } from '@element-plus/icons-vue'
import AppLayout from '@/components/AppLayout.vue'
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

const sortedList = computed(() =>
  [...list.value].sort((a, b) => (b.isDefault === 1 ? 1 : 0) - (a.isDefault === 1 ? 1 : 0))
)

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

function coord(value) {
  return Number(value || 0).toFixed(4)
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
  Object.assign(
    form,
    emptyForm(),
    row
      ? {
          id: row.id,
          contactName: row.contactName,
          contactPhone: row.contactPhone,
          detailAddress: row.detailAddress,
          longitude: Number(row.longitude),
          latitude: Number(row.latitude),
          isDefault: row.isDefault
        }
      : {}
  )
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
.address-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}

.address-card {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 18px;
  border: 1px solid var(--line);
  border-radius: 14px;
  background: #fff;
  transition: 0.2s;
}

.address-card:hover {
  border-color: var(--brand-200);
  box-shadow: var(--shadow);
}

.address-card.is-default {
  background: linear-gradient(180deg, #fffaf5, #fff 55%);
  border-color: var(--brand-100);
}

.address-top {
  display: flex;
  align-items: center;
  gap: 10px;
}

.address-top .avatar {
  width: 36px;
  height: 36px;
  font-size: 14px;
}

.address-person {
  min-width: 0;
  flex: 1;
}

.address-person b {
  display: block;
  font-size: 14px;
  font-weight: 600;
}

.address-person span {
  display: block;
  margin-top: 2px;
  font-size: 12px;
  color: var(--text-3);
  font-variant-numeric: tabular-nums;
}

.address-detail {
  min-height: 42px;
  font-size: 13.5px;
  line-height: 1.6;
  color: var(--text-2);
}

.address-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11.5px;
  color: var(--text-3);
  font-variant-numeric: tabular-nums;
}

.address-actions {
  display: flex;
  align-items: center;
  gap: 4px;
  padding-top: 12px;
  border-top: 1px dashed var(--line);
}

.address-actions .el-button + .el-button {
  margin-left: 0;
}
</style>
