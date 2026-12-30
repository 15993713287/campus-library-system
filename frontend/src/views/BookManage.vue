<template>
  <el-card shadow="never">
    <div class="filter-bar">
      <el-input v-model="query.keyword" placeholder="书名 / 作者 / ISBN" clearable style="width: 240px"
                @keyup.enter="handleSearch" />
      <el-select v-model="query.category" placeholder="全部分类" clearable style="width: 150px">
        <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
      </el-select>
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 130px">
        <el-option label="上架" :value="1" />
        <el-option label="下架" :value="0" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
    </div>

    <div class="toolbar">
      <span class="tip">共 {{ total }} 种图书</span>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增图书</el-button>
    </div>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="isbn" label="ISBN" width="150" />
      <el-table-column prop="title" label="书名" min-width="180" show-overflow-tooltip />
      <el-table-column prop="author" label="作者" width="150" show-overflow-tooltip />
      <el-table-column prop="publisher" label="出版社" width="160" show-overflow-tooltip />
      <el-table-column prop="category" label="分类" width="90" />
      <el-table-column prop="price" label="定价" width="90">
        <template #default="{ row }">￥{{ Number(row.price || 0).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="馆藏/可借" width="110" align="center">
        <template #default="{ row }">
          <span>{{ row.totalStock }} / </span>
          <span :style="{ color: row.availableStock === 0 ? '#f56c6c' : '#67c23a', fontWeight: 600 }">
            {{ row.availableStock }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" align="center" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination background layout="total, prev, pager, next, sizes" :total="total"
                     v-model:current-page="query.pageNo" v-model:page-size="query.pageSize"
                     :page-sizes="[5, 10, 20, 50]" @current-change="loadList" @size-change="handleSearch" />
    </div>

    <!-- 新增 / 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑图书' : '新增图书'" width="580px"
               @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="ISBN" prop="isbn">
          <el-input v-model="form.isbn" placeholder="同一 ISBN 只能登记一次" />
        </el-form-item>
        <el-form-item label="书名" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="作者" prop="author">
          <el-input v-model="form.author" />
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="出版社">
              <el-input v-model="form.publisher" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类">
              <el-input v-model="form.category" placeholder="如 计算机 / 文学" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="定价">
              <el-input-number v-model="form.price" :min="0" :precision="2" :step="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="馆藏总数" prop="totalStock">
              <el-input-number v-model="form.totalStock" :min="1" :max="999" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-alert v-if="form.id" :title="`可借册数由系统按“馆藏总数 - 在借册数”自动计算，当前可借 ${form.availableStock} 册`"
                  type="info" :closable="false" show-icon />
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { addBook, deleteBook, getBookPage, getCategories, updateBook } from '../api'

const loading = ref(false)
const submitting = ref(false)
const list = ref([])
const total = ref(0)
const categories = ref([])

const query = reactive({
  pageNo: 1,
  pageSize: 10,
  keyword: '',
  category: '',
  status: null
})

const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({
  id: null,
  isbn: '',
  title: '',
  author: '',
  publisher: '',
  category: '',
  price: 0,
  totalStock: 1,
  availableStock: 0,
  status: 1
})

const rules = {
  isbn: [
    { required: true, message: '请输入 ISBN', trigger: 'blur' },
    { pattern: /^[0-9\-Xx]{10,20}$/, message: 'ISBN 为 10~20 位数字、- 或 X', trigger: 'blur' }
  ],
  title: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
  totalStock: [{ required: true, message: '请输入馆藏总数', trigger: 'blur' }]
}

const loadList = async () => {
  loading.value = true
  try {
    const res = await getBookPage({
      pageNo: query.pageNo,
      pageSize: query.pageSize,
      keyword: query.keyword,
      category: query.category,
      status: query.status
    })
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  const res = await getCategories()
  categories.value = res.data
}

const handleSearch = () => {
  query.pageNo = 1
  loadList()
}

const handleReset = () => {
  query.keyword = ''
  query.category = ''
  query.status = null
  query.pageNo = 1
  loadList()
}

const openDialog = (row) => {
  if (row) {
    Object.assign(form, row)
  }
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(form, {
    id: null, isbn: '', title: '', author: '', publisher: '', category: '',
    price: 0, totalStock: 1, availableStock: 0, status: 1
  })
  formRef.value && formRef.value.clearValidate()
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      if (form.id) {
        await updateBook(form)
        ElMessage.success('修改成功')
      } else {
        await addBook(form)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadList()
      loadCategories()
    } finally {
      submitting.value = false
    }
  })
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(
    `确定删除《${row.title}》吗？已有借阅记录的图书不能删除，只能改为下架。`,
    '删除确认',
    { type: 'warning' }
  )
  await deleteBook(row.id)
  ElMessage.success('删除成功')
  loadList()
}

onMounted(() => {
  loadList()
  loadCategories()
})
</script>

<style scoped>
.tip {
  color: #909399;
  font-size: 13px;
}
</style>
