<template>
  <div>
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>办理借书</span>
          <span class="tip">借期 30 天，同一本书归还前不能重复借</span>
        </div>
      </template>

      <el-form :model="borrowForm" label-width="80px" inline>
        <el-form-item label="读者">
          <el-select v-model="borrowForm.readerId" placeholder="选择读者" filterable style="width: 260px">
            <el-option v-for="r in readers" :key="r.id" :value="r.id"
                       :label="`${r.readerNo} ${r.name}（${r.department}）`" />
          </el-select>
        </el-form-item>
        <el-form-item label="图书">
          <el-select v-model="borrowForm.bookId" placeholder="选择图书（仅显示可借）" filterable style="width: 320px">
            <el-option v-for="b in books" :key="b.id" :value="b.id"
                       :label="`${b.title} —— ${b.author}（可借 ${b.availableStock}）`" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" :icon="Check" @click="handleBorrow">确认借出</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top: 16px">
      <template #header>
        <div class="card-header">
          <span>当前在借（点“归还”即办理还书，库存自动回补）</span>
          <div>
            <el-input v-model="keyword" placeholder="书名 / 读者" clearable style="width: 200px"
                      @keyup.enter="loadBorrowing" />
            <el-button :icon="Refresh" style="margin-left: 8px" @click="reloadAll">刷新</el-button>
          </div>
        </div>
      </template>

      <el-table :data="borrowing" v-loading="loading" border stripe>
        <el-table-column prop="bookTitle" label="书名" min-width="200" show-overflow-tooltip />
        <el-table-column prop="readerName" label="读者" width="110" />
        <el-table-column prop="readerNo" label="借书证号" width="130" />
        <el-table-column prop="borrowDate" label="借出日期" width="120" />
        <el-table-column prop="dueDate" label="应还日期" width="120" />
        <el-table-column label="状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.stateText === '已逾期'" type="danger" size="small">
              逾期 {{ row.overdueDays }} 天
            </el-tag>
            <el-tag v-else type="success" size="small">在借</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="110" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleReturn(row)">归还</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination background layout="total, prev, pager, next" :total="total"
                       v-model:current-page="query.pageNo" :page-size="query.pageSize"
                       @current-change="loadBorrowing" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, Refresh } from '@element-plus/icons-vue'
import { borrowBook, getBookOptions, getReaderOptions, getRecordPage, returnBook } from '../api'

const readers = ref([])
const books = ref([])
const borrowing = ref([])
const total = ref(0)
const loading = ref(false)
const submitting = ref(false)
const keyword = ref('')

const borrowForm = reactive({ readerId: null, bookId: null })
const query = reactive({ pageNo: 1, pageSize: 10 })

const loadBorrowing = async () => {
  loading.value = true
  try {
    const res = await getRecordPage({
      pageNo: query.pageNo,
      pageSize: query.pageSize,
      keyword: keyword.value,
      state: 'borrowing'
    })
    borrowing.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const loadOptions = async () => {
  const [r, b] = await Promise.all([getReaderOptions(), getBookOptions()])
  readers.value = r.data
  books.value = b.data
}

const reloadAll = () => {
  loadBorrowing()
  loadOptions()
}

const handleBorrow = async () => {
  if (!borrowForm.readerId) return ElMessage.warning('请选择读者')
  if (!borrowForm.bookId) return ElMessage.warning('请选择图书')
  submitting.value = true
  try {
    await borrowBook({ ...borrowForm })
    ElMessage.success('借阅成功')
    borrowForm.bookId = null
    query.pageNo = 1
    reloadAll()
  } finally {
    submitting.value = false
  }
}

const handleReturn = async (row) => {
  await ElMessageBox.confirm(
    `确认读者「${row.readerName}」归还《${row.bookTitle}》吗？`,
    '归还确认',
    { type: 'warning' }
  )
  await returnBook(row.id)
  ElMessage.success('归还成功，库存已回补')
  reloadAll()
}

onMounted(() => {
  reloadAll()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.tip {
  color: #909399;
  font-size: 12px;
}
</style>
