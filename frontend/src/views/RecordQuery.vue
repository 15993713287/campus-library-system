<template>
  <el-card shadow="never">
    <div class="filter-bar">
      <el-input v-model="query.keyword" placeholder="书名 / ISBN / 读者姓名 / 证号" clearable style="width: 260px"
                @keyup.enter="handleSearch" />
      <el-select v-model="query.state" placeholder="全部状态" clearable style="width: 140px">
        <el-option label="在借" value="borrowing" />
        <el-option label="已逾期" value="overdue" />
        <el-option label="已归还" value="returned" />
      </el-select>
      <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="借出开始日期"
                      end-placeholder="借出结束日期" value-format="YYYY-MM-DD" style="width: 260px" />
      <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
    </div>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="id" label="记录号" width="80" align="center" />
      <el-table-column prop="bookTitle" label="书名" min-width="190" show-overflow-tooltip />
      <el-table-column prop="isbn" label="ISBN" width="140" />
      <el-table-column prop="readerName" label="读者" width="100" />
      <el-table-column prop="readerNo" label="借书证号" width="120" />
      <el-table-column prop="borrowDate" label="借出日期" width="110" />
      <el-table-column prop="dueDate" label="应还日期" width="110" />
      <el-table-column prop="returnDate" label="归还日期" width="110">
        <template #default="{ row }">{{ row.returnDate || '—' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="110" align="center" fixed="right">
        <template #default="{ row }">
          <el-tag v-if="row.stateText === '已逾期'" type="danger" size="small">逾期 {{ row.overdueDays }} 天</el-tag>
          <el-tag v-else-if="row.stateText === '在借'" type="success" size="small">在借</el-tag>
          <el-tag v-else type="info" size="small">已归还</el-tag>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination background layout="total, prev, pager, next, sizes" :total="total"
                     v-model:current-page="query.pageNo" v-model:page-size="query.pageSize"
                     :page-sizes="[5, 10, 20, 50]" @current-change="loadList" @size-change="handleSearch" />
    </div>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Refresh, Search } from '@element-plus/icons-vue'
import { getRecordPage } from '../api'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const dateRange = ref([])

const query = reactive({ pageNo: 1, pageSize: 10, keyword: '', state: '' })

const loadList = async () => {
  loading.value = true
  try {
    const res = await getRecordPage({
      pageNo: query.pageNo,
      pageSize: query.pageSize,
      keyword: query.keyword,
      state: query.state,
      startDate: dateRange.value && dateRange.value.length === 2 ? dateRange.value[0] : undefined,
      endDate: dateRange.value && dateRange.value.length === 2 ? dateRange.value[1] : undefined
    })
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.pageNo = 1
  loadList()
}

const handleReset = () => {
  query.keyword = ''
  query.state = ''
  dateRange.value = []
  query.pageNo = 1
  loadList()
}

onMounted(loadList)
</script>
