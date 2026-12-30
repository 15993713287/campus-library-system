<template>
  <el-card shadow="never">
    <div class="filter-bar">
      <el-select v-model="query.operation" placeholder="操作类型" clearable style="width: 160px">
        <el-option label="登录" value="LOGIN" />
        <el-option label="退出" value="LOGOUT" />
        <el-option label="借书" value="BORROW" />
        <el-option label="还书" value="RETURN" />
        <el-option label="新增图书" value="BOOK_ADD" />
        <el-option label="修改图书" value="BOOK_UPDATE" />
        <el-option label="删除图书" value="BOOK_DELETE" />
        <el-option label="新增读者" value="READER_ADD" />
        <el-option label="修改读者" value="READER_UPDATE" />
        <el-option label="删除读者" value="READER_DELETE" />
      </el-select>
      <el-select v-model="query.result" placeholder="结果" clearable style="width: 130px">
        <el-option label="成功" value="SUCCESS" />
        <el-option label="失败" value="FAIL" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="操作人 / 内容关键字" clearable style="width: 220px"
                @keyup.enter="handleSearch" />
      <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
    </div>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="id" label="日志号" width="80" align="center" />
      <el-table-column prop="operator" label="操作人" width="110" />
      <el-table-column prop="username" label="账号" width="110" />
      <el-table-column prop="operation" label="操作类型" width="120" align="center">
        <template #default="{ row }">
          <el-tag size="small" :type="opTagType(row.operation)">{{ opText(row.operation) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="detail" label="操作内容" min-width="240" show-overflow-tooltip />
      <el-table-column label="结果" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.result === 'SUCCESS' ? 'success' : 'danger'" size="small">
            {{ row.result === 'SUCCESS' ? '成功' : '失败' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="method" label="接口" width="170" show-overflow-tooltip />
      <el-table-column prop="createTime" label="操作时间" width="170" />
    </el-table>

    <div class="pagination-wrap">
      <el-pagination background layout="total, prev, pager, next, sizes" :total="total"
                     v-model:current-page="query.pageNo" v-model:page-size="query.pageSize"
                     :page-sizes="[10, 20, 50]" @current-change="loadList" @size-change="handleSearch" />
    </div>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Refresh, Search } from '@element-plus/icons-vue'
import { getLogPage } from '../api'

const loading = ref(false)
const list = ref([])
const total = ref(0)

const query = reactive({ pageNo: 1, pageSize: 10, operation: '', result: '', keyword: '' })

const opTextMap = {
  LOGIN: '登录', LOGOUT: '退出', BORROW: '借书', RETURN: '还书',
  BOOK_ADD: '新增图书', BOOK_UPDATE: '修改图书', BOOK_DELETE: '删除图书',
  READER_ADD: '新增读者', READER_UPDATE: '修改读者', READER_DELETE: '删除读者'
}
const opText = (op) => opTextMap[op] || op
const opTagType = (op) => (op && op.startsWith('BOOK') ? 'primary' : op && op.startsWith('READER') ? 'warning' : 'info')

const loadList = async () => {
  loading.value = true
  try {
    const res = await getLogPage({
      pageNo: query.pageNo,
      pageSize: query.pageSize,
      operation: query.operation || undefined,
      result: query.result || undefined,
      keyword: query.keyword || undefined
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
  query.operation = ''
  query.result = ''
  query.keyword = ''
  query.pageNo = 1
  loadList()
}

onMounted(loadList)
</script>

<style scoped>
.filter-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
}
</style>
