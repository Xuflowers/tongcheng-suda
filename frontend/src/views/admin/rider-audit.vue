<template>
  <div class="page-container">
    <el-page-header content="骑手资质审核" @back="$router.push('/admin')" />

    <el-card class="main-card">
      <el-form :inline="true" @submit.prevent>
        <el-form-item label="审核状态">
          <el-select v-model="query.auditStatus" placeholder="全部" clearable style="width: 140px">
            <el-option label="待审核" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已驳回" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="手机号或真实姓名" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="rows" v-loading="loading" border stripe>
        <el-table-column prop="realName" label="真实姓名" width="110" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="idCard" label="身份证号" width="180" />
        <el-table-column prop="healthCertNo" label="健康证号" width="140">
          <template #default="{ row }">{{ row.healthCertNo || '-' }}</template>
        </el-table-column>
        <el-table-column label="审核状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.auditStatus)">{{ statusText(row.auditStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditRemark" label="审核备注" min-width="160" show-overflow-tooltip />
        <el-table-column label="接单开关" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.acceptEnabled === 1 ? 'success' : 'info'" size="small">
              {{ row.acceptEnabled === 1 ? '开启' : '关闭' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center">
          <template #default="{ row }">
            <template v-if="row.auditStatus === 'PENDING'">
              <el-button link type="primary" @click="openAudit(row, true)">通过</el-button>
              <el-button link type="danger" @click="openAudit(row, false)">驳回</el-button>
            </template>
            <span v-else class="done-text">已处理</span>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无骑手申请" />
        </template>
      </el-table>

      <el-pagination
        class="pager"
        layout="total, prev, pager, next"
        :total="total"
        :page-size="query.size"
        :current-page="query.page"
        @current-change="handlePageChange"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="approved ? '审核通过' : '审核驳回'" width="460px">
      <el-form label-width="90px">
        <el-form-item label="骑手">
          <span>{{ currentRow?.realName }}（{{ currentRow?.phone }}）</span>
        </el-form-item>
        <el-form-item label="审核备注" :required="!approved">
          <el-input
            v-model="remark"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
            :placeholder="approved ? '选填' : '请填写驳回原因'"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button :type="approved ? 'primary' : 'danger'" :loading="submitting" @click="submitAudit">
          确认{{ approved ? '通过' : '驳回' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { auditRider, listRiders } from '@/api/adminRider'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const approved = ref(true)
const remark = ref('')
const currentRow = ref(null)

const query = reactive({ auditStatus: 'PENDING', keyword: '', page: 1, size: 10 })

const statusText = (s) => ({ PENDING: '待审核', APPROVED: '已通过', REJECTED: '已驳回' }[s] || s)
const statusType = (s) => ({ PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }[s] || 'info')

async function loadData() {
  loading.value = true
  try {
    const res = await listRiders({ ...query, keyword: query.keyword || undefined, auditStatus: query.auditStatus || undefined })
    rows.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.page = 1
  loadData()
}

function handleReset() {
  query.auditStatus = 'PENDING'
  query.keyword = ''
  query.page = 1
  loadData()
}

function handlePageChange(page) {
  query.page = page
  loadData()
}

function openAudit(row, isApproved) {
  currentRow.value = row
  approved.value = isApproved
  remark.value = ''
  dialogVisible.value = true
}

async function submitAudit() {
  if (!approved.value && !remark.value.trim()) {
    ElMessage.warning('驳回时必须填写原因')
    return
  }
  submitting.value = true
  try {
    await auditRider(currentRow.value.userId, { approved: approved.value, remark: remark.value })
    ElMessage.success(approved.value ? '已通过审核' : '已驳回')
    dialogVisible.value = false
    await loadData()
  } finally {
    submitting.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.main-card {
  margin-top: 16px;
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}

.done-text {
  color: #909399;
  font-size: 12px;
}
</style>
