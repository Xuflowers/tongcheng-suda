<template>
  <AppLayout title="骑手审核" subtitle="核验实名与健康证，通过或驳回骑手申请">
    <div class="page-stack">
      <section class="panel">
        <div class="panel-body">
          <el-form :inline="true" class="filter-bar" @submit.prevent>
            <el-form-item label="审核状态">
              <el-select v-model="query.auditStatus" placeholder="全部" clearable class="w-150">
                <el-option label="待审核" value="PENDING" />
                <el-option label="已通过" value="APPROVED" />
                <el-option label="已驳回" value="REJECTED" />
              </el-select>
            </el-form-item>
            <el-form-item label="关键词">
              <el-input v-model="query.keyword" placeholder="手机号或真实姓名" clearable class="w-220" />
            </el-form-item>
            <el-form-item class="filter-actions">
              <el-button type="primary" @click="handleSearch">查询</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </section>

      <section class="panel">
        <div class="panel-head">
          <div>
            <p class="panel-title">
              骑手申请
              <small>{{ total }} 人</small>
            </p>
            <p class="panel-sub">驳回时必须填写原因；驳回后骑手无法开启接单开关</p>
          </div>
          <el-button :loading="loading" @click="loadData">刷新</el-button>
        </div>

        <el-table :data="rows" v-loading="loading">
          <el-table-column label="骑手" min-width="200">
            <template #default="{ row }">
              <div class="rider-cell">
                <span class="avatar">{{ (row.realName || '?').slice(0, 1) }}</span>
                <div class="stack-6">
                  <b>{{ row.realName }}</b>
                  <span class="text-xs muted">{{ row.phone }}</span>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="身份证号" width="190">
            <template #default="{ row }">
              <span class="mono">{{ row.idCard }}</span>
            </template>
          </el-table-column>

          <el-table-column label="健康证号" width="150">
            <template #default="{ row }">
              <span class="text-sm">{{ row.healthCertNo || '未填写' }}</span>
            </template>
          </el-table-column>

          <el-table-column label="审核状态" width="116" align="center">
            <template #default="{ row }">
              <StatusTag kind="audit" :status="row.auditStatus" />
            </template>
          </el-table-column>

          <el-table-column label="接单开关" width="104" align="center">
            <template #default="{ row }">
              <span class="chip" :class="{ green: row.acceptEnabled === 1 }">
                {{ row.acceptEnabled === 1 ? '开启' : '关闭' }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="审核备注" min-width="160" show-overflow-tooltip>
            <template #default="{ row }">
              <span class="text-sm muted">{{ row.auditRemark || '—' }}</span>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="140" align="center" fixed="right">
            <template #default="{ row }">
              <template v-if="row.auditStatus === 'PENDING'">
                <el-button link type="primary" @click="openAudit(row, true)">通过</el-button>
                <el-button link type="danger" @click="openAudit(row, false)">驳回</el-button>
              </template>
              <span v-else class="muted text-xs">已处理</span>
            </template>
          </el-table-column>

          <template #empty>
            <div class="empty-box">
              <span class="empty-icon"><el-icon><Medal /></el-icon></span>
              <b>暂无骑手申请</b>
              <p>切换审核状态或清空关键词后再查询</p>
            </div>
          </template>
        </el-table>

        <div class="panel-foot">
          <span class="muted text-sm">仅管理员可执行审核操作</span>
          <el-pagination
            layout="total, prev, pager, next"
            :total="total"
            :page-size="query.size"
            :current-page="query.page"
            @current-change="handlePageChange"
          />
        </div>
      </section>
    </div>

    <el-dialog v-model="dialogVisible" :title="approved ? '审核通过' : '审核驳回'" width="460px" append-to-body>
      <div class="audit-person">
        <span class="avatar">{{ (currentRow?.realName || '?').slice(0, 1) }}</span>
        <div>
          <b>{{ currentRow?.realName }}</b>
          <span>{{ currentRow?.phone }}</span>
        </div>
        <span class="chip" :class="{ brand: approved }">{{ approved ? '通过后即可接单' : '需填写驳回原因' }}</span>
      </div>

      <el-form label-position="top">
        <el-form-item :label="approved ? '审核备注（选填）' : '驳回原因（必填）'" :required="!approved">
          <el-input
            v-model="remark"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
            :placeholder="approved ? '例如：资料齐全，审核通过' : '例如：健康证已过期，请重新提交'"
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
  </AppLayout>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Medal } from '@element-plus/icons-vue'
import AppLayout from '@/components/AppLayout.vue'
import StatusTag from '@/components/StatusTag.vue'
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

async function loadData() {
  loading.value = true
  try {
    const res = await listRiders({
      ...query,
      keyword: query.keyword || undefined,
      auditStatus: query.auditStatus || undefined
    })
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
.w-150 {
  width: 150px;
}

.w-220 {
  width: 220px;
}

.filter-actions {
  margin-left: auto;
}

.rider-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.rider-cell b {
  font-size: 13.5px;
  font-weight: 600;
}

.audit-person {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  margin-bottom: 18px;
  border-radius: 12px;
  background: #fafbfd;
  border: 1px solid var(--line);
}

.audit-person > div > b {
  display: block;
  font-size: 14px;
}

.audit-person > div > span {
  display: block;
  margin-top: 3px;
  font-size: 12px;
  color: var(--text-3);
}

.audit-person .chip {
  margin-left: auto;
}

.audit-person > div:first-of-type {
  flex: 1;
}

@media (max-width: 760px) {
  .filter-actions {
    margin-left: 0;
  }

  .w-150,
  .w-220 {
    width: 100%;
  }
}
</style>
